# HomeoRemedica for Android (Archived)

This repository is archived and the Android app has been discontinued. Development continues solely on the web under the new product name **HomoeoLM** at <https://homoeolm.web.app> ([homoeolm-web](https://github.com/rasagyavatsal/homoeolm-web) and [homoeolm-server](https://github.com/rasagyavatsal/homoeolm-server)).

Native Kotlin and Jetpack Compose client for HomeoRemedica. Historical reference only; not medical advice.

## Build

Requires JDK 17+ and the Android SDK (compileSdk 37); the Gradle wrapper fetches the rest.

```sh
./gradlew testDebugUnitTest assembleDebug   # APK in app/build/outputs/apk/debug/
adb reverse tcp:8000 tcp:8000 && ./gradlew installDebug -Phomeoremedica.apiBaseUrl=http://127.0.0.1:8000
```

Debug builds use the dev server and Firebase project (`homeoremedica-dev-1`), release builds prod
(`homeoremedica`); the second command points a build at `npm start` in homeoremedica-server from
the device through `adb reverse`. Debug builds allow plain HTTP to `localhost` and `127.0.0.1` only.

Accounts need `app/src/debug/google-services.json` (dev) and `app/src/release/google-services.json`
(prod). Without them, chats stay on the device. Each comes from the Android app
`com.rasagyavatsal.homeoremedica` in that Firebase project, registered with the SHA-1 of the debug key
(dev), or of the upload key and Play's signing key (prod).

## Device

```sh
make              # list the commands
make run          # build, install and open the app
make local        # the same, against npm start on this machine
make emu          # open the screen with scrcpy
make logs         # follow the app's log
make shot         # screenshot to build/screenshots/
make test         # unit tests
make e2e          # end-to-end tests; TEST=ChatTest runs one class
```

`make e2e` starts homeoremedica-server's e2e server and the Firebase emulators unless they are running,
so it needs homeoremedica-server checked out beside this repository (or `SERVER_DIR`) with `npm install`,
plus Node and Java. The device reaches them through `adb reverse`.

The e2e tests can also run on GitHub Actions, on an emulator there, but only when started by hand from the
Actions tab or with `gh workflow run e2e.yml`. It takes an optional test class, like `TEST`, and the
homeoremedica-server branch to test against, `main` by default. The reports and the server and emulator
logs are saved with the run.

### Remote emulator

To run the emulator on another Linux machine, install the Android SDK there, and run
`emulator -avd <name> -no-window -ports 5554,5555` as a systemd user service named `android-emulator`,
with lingering on:

```sh
loginctl enable-linger
```

Before its first boot, copy this machine's `~/.android/adbkey` and `adbkey.pub` to that machine's
`~/.android/`. Then put its SSH address in `local.mk`:

```make
EMULATOR_HOST = user@192.168.1.20
```

The make commands start it and tunnel adb over SSH; `make local` still reaches `npm start` here through
`adb reverse`. On that machine itself, leave `EMULATOR_HOST` unset: the same commands start, stop and
restart the service there.

```sh
make connect      # connect adb without a window
make disconnect   # close the tunnel, leave the emulator running
make restart      # restart the emulator
make stop         # stop it
```

## Release

```sh
./gradlew publishBundle    # upload to Play's internal testing
./gradlew publishListing   # update the store listing from app/src/main/play
```

These need `keystore.properties` with the upload key (copy `keystore.properties.example`) and a Play
service account key named by `homeoremedica.playCredentials` in `~/.gradle/gradle.properties` or held in
`ANDROID_PUBLISHER_CREDENTIALS`. `versionCode` is set one above Play's highest, so upload this way.

Merging release-please's PR on `main` tags a `v*` release and bumps `version.txt`; the `Deploy` workflow
then runs `./gradlew test publishBundle` with the secrets `ANDROID_KEYSTORE_BASE64`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` and `PLAY_SERVICE_ACCOUNT_JSON`.

## License

[MIT](LICENSE).
