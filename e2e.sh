#!/bin/sh
# Runs the end-to-end tests in app/src/androidTest (`make e2e`) on the device adb sees, against the API's
# e2e server, which scripts the answers, and the Firebase emulators, which hold the accounts. It starts them
# on this machine unless they are already running, and stops what it started when the tests end. The device
# reaches them through `adb reverse`, so a remote emulator works too.
#
# The e2e server and the emulators' config come from a checkout of HomeoRemedica-server, beside this
# repository unless SERVER_DIR names another path.
#
# Arguments go to Gradle, for example a single class:
#     ./e2e.sh -Pandroid.testInstrumentationRunnerArguments.class=io.github.rasagyavatsal.homeoremedica.ChatTest
set -eu
cd "$(dirname "$0")"
logs=build/e2e
mkdir -p "$logs"

server=${SERVER_DIR:-../HomeoRemedica-server}
if [ ! -f "$server/e2e/server.ts" ]; then
  echo "No HomeoRemedica-server checkout at $server; clone it there or set SERVER_DIR." >&2
  exit 1
fi

# From a terminal, each job gets its own process group, so stopping the group stops the processes it
# started too. Without one (CI, a cloud session) there is no job control: the jobs share this script's
# group and ignore SIGINT, so each job and the processes under it get SIGTERM instead. No `--` before
# the group: dash, Linux's /bin/sh, rejects it.
set -m 2>/dev/null || true
jobs=
descendants() { for child in $(pgrep -P "$1"); do echo "$child"; descendants "$child"; done; }
stop() {
  for job in $jobs; do
    case $- in
      *m*) kill -INT "-$job" 2>/dev/null || true ;;
      *) kill -TERM "$job" $(descendants "$job") 2>/dev/null || true ;;
    esac
  done
  wait 2>/dev/null || true
}
trap stop EXIT
trap 'exit 130' INT TERM

up() { curl -fs -o /dev/null "$1"; }

await() {
  tries=0
  until up "$1"; do
    tries=$((tries + 1))
    if [ "$tries" -ge 180 ]; then echo "$2 did not start; see $logs/." >&2; exit 1; fi
    sleep 1
  done
}

if ! up http://127.0.0.1:9099/; then
  echo "Starting the Firebase emulators"
  # The Firestore emulator needs Java. e2e-keep-alive.cjs explains itself.
  keep_alive="$PWD/e2e-keep-alive.cjs"
  (cd "$server" && NODE_OPTIONS="--require \"$keep_alive\"" exec npx --yes firebase-tools@15.32.1 \
    emulators:start --config e2e/firebase.json --project demo-homeoremedica --only auth,firestore) >"$logs/emulators.log" 2>&1 &
  jobs="$jobs $!"
  await http://127.0.0.1:9099/ "The Firebase Auth emulator"
  await http://127.0.0.1:8086/ "The Firestore emulator"
fi

if ! up http://127.0.0.1:8100/api/health; then
  echo "Starting the e2e server"
  (cd "$server" && exec node e2e/server.ts) >"$logs/server.log" 2>&1 &
  jobs="$jobs $!"
  await http://127.0.0.1:8100/api/health "The e2e server"
fi

for port in 8100 9099; do adb reverse "tcp:$port" "tcp:$port" >/dev/null; done
results=app/build/outputs/androidTest-results/connected
rm -rf "$results"
./gradlew connectedDebugAndroidTest -PHomeoRemedica.e2e "$@"

# Gradle reports success when the device drops mid-run, so check the results and the device too.
ok=true
if [ "$(adb get-state 2>/dev/null || true)" != device ]; then
  echo "The device went offline during the tests." >&2
  ok=false
fi
if ! find "$results" -name 'TEST-*.xml' 2>/dev/null | grep -q .; then
  echo "The tests wrote no results to $results." >&2
  ok=false
fi
failed=$(find "$results" -name 'TEST-*.xml' -exec grep -lE '(failures|errors)="[1-9]' {} + 2>/dev/null || true)
if [ -n "$failed" ]; then
  echo "The test run failed or stopped early; see $failed" >&2
  ok=false
fi
$ok
