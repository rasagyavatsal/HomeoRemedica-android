package io.github.rasagyavatsal.homeoremedica.robots

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performTextInput
import io.github.rasagyavatsal.homeoremedica.support.AppRule
import io.github.rasagyavatsal.homeoremedica.support.TestUser

/** The mandatory sign-in and email-verification gates. */
class AuthRobot(rule: ComposeTestRule) : Robot(rule) {
    fun isShown() {
        waitFor(button("Sign in"))
        rule.onAllNodes(hasContentDescription("Close")).assertCountEquals(0)
        rule.onAllNodes(hasContentDescription("Message")).assertCountEquals(0)
    }

    fun isVerifyShown() {
        waitFor(button("I verified my email"))
        rule.onAllNodes(hasContentDescription("Close")).assertCountEquals(0)
        rule.onAllNodes(hasContentDescription("Message")).assertCountEquals(0)
    }

    fun seesNotice(text: String) = waitFor(hasText(text, substring = true))

    fun signIn(user: TestUser) {
        fill(user.email, user.password)
        tap(button("Sign in"))
        waitForNo(button("Sign in"))
    }

    fun createAccount(user: TestUser) {
        tap(button("Create an account"))
        fill(user.email, user.password)
        tap(button("Create an account"))
        isVerifyShown()
    }

    fun checkVerification() = tap(button("I verified my email"))

    fun resetPassword(email: String) {
        tap(button("Forgot password?"))
        field("Email", email)
        tap(button("Send reset link"))
        waitFor(hasText("If an account uses $email, a reset link is on its way."))
    }

    private fun fill(email: String, password: String) {
        field("Email", email)
        field("Password", password)
    }

    private fun field(label: String, value: String) {
        val matcher = hasText(label) and hasSetTextAction()
        waitFor(matcher)
        rule.onNode(matcher).performTextInput(value)
    }
}

fun AppRule.auth(block: AuthRobot.() -> Unit) = AuthRobot(compose).apply(block)
