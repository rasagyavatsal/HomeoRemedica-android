package io.github.rasagyavatsal.homeoremedica.support

// What the app's end-to-end tests agree on with homeoremedica-server/e2e/scenario.ts.

/** A question containing this streams its answer slowly enough to be stopped. */
const val SLOW = "[slow]"

/** A question containing this fails the first time it is asked and is answered after that. */
const val FAIL_ONCE = "[fail once]"

/** Questions each client may ask a minute. */
const val CHAT_LIMIT = 5

/** Text present in every scripted HomoeoLM-1 answer. */
const val ANSWER = "Kent's Repertory lists irritability under Nux vomica"

/** How long a test waits for the app or the server before failing. */
const val TIMEOUT = 15_000L

/** Retry [check] until it stops throwing, for state the app saves in the background. */
fun <T> eventually(timeout: Long = TIMEOUT, check: () -> T): T {
    val deadline = System.currentTimeMillis() + timeout
    while (true) {
        try {
            return check()
        } catch (failure: Throwable) {
            if (System.currentTimeMillis() > deadline) throw failure
            Thread.sleep(250)
        }
    }
}
