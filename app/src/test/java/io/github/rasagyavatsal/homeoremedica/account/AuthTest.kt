package io.github.rasagyavatsal.homeoremedica.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthTest {
    @Test
    fun showsTheWebAppsMessages() {
        assertEquals("The email or password is incorrect.", authErrorMessage("ERROR_INVALID_CREDENTIAL"))
        assertEquals("An account with this email already exists. Sign in instead.", authErrorMessage("ERROR_EMAIL_ALREADY_IN_USE"))
        assertEquals(SIGN_IN_FAILED, authErrorMessage("ERROR_SOMETHING_NEW"))
        assertEquals(SIGN_IN_FAILED, authErrorMessage(null))
    }

    @Test
    fun saysNothingWhenTheGoogleSheetIsClosed() {
        assertNull(authErrorMessage(CANCELLED))
    }

    @Test
    fun checksTheFormBeforeSending() {
        assertEquals("Enter a valid email address.", authFormError("someone", "secret", signingUp = false))
        assertEquals("Enter your password.", authFormError("a@b.co", "", signingUp = false))
        assertEquals("Choose a password of at least 6 characters.", authFormError("a@b.co", "short", signingUp = true))
        assertNull(authFormError("a@b.co", "short", signingUp = false))
        // A reset needs only the email.
        assertNull(authFormError("a@b.co", null, signingUp = false))
    }

    @Test
    fun latchesAutoOpenSignInSoAccountCreationCannotCloseDialogMidFlight() {
        val signedOut = resolveSignInPrompt(SignInPrompt(), ready = true, available = true, account = null)
        assertEquals(SignInPrompt(open = true, prompted = true), signedOut)

        // Once latched open, emitting a new unverified account does not clear open before onClose runs.
        val unverified = Account("u1", "a@b.co", null, verified = false, anonymous = false)
        assertEquals(signedOut, resolveSignInPrompt(signedOut, ready = true, available = true, account = unverified))

        // Already signed-in users mark prompted without opening, so signing out later stays dismissed.
        val signedIn = resolveSignInPrompt(SignInPrompt(), ready = true, available = true, account = unverified)
        assertEquals(SignInPrompt(open = false, prompted = true), signedIn)

        assertEquals(SignInPrompt(open = false, prompted = true), resolveSignInPrompt(SignInPrompt(), ready = true, available = false, account = null))
        assertEquals(SignInPrompt(), resolveSignInPrompt(SignInPrompt(), ready = false, available = true, account = null))
    }
}
