package io.github.rasagyavatsal.homeoremedica

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.rasagyavatsal.homeoremedica.robots.auth
import io.github.rasagyavatsal.homeoremedica.robots.chat
import io.github.rasagyavatsal.homeoremedica.robots.notice
import io.github.rasagyavatsal.homeoremedica.robots.rail
import io.github.rasagyavatsal.homeoremedica.robots.start
import io.github.rasagyavatsal.homeoremedica.support.Accounts
import io.github.rasagyavatsal.homeoremedica.support.AppRule
import io.github.rasagyavatsal.homeoremedica.support.Server
import io.github.rasagyavatsal.homeoremedica.support.eventually
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountTest {
    @get:Rule val app = AppRule()

    @Test
    fun keepsNewAccountsGatedUntilEmailIsVerified() {
        val user = Accounts.newUser()
        app.auth {
            isShown()
            createAccount(user)
            checkVerification()
            seesNotice("not verified yet")
        }

        Accounts.follow(Accounts.emailedLink(user.email, "VERIFY_EMAIL"))
        // The app checks again when it comes back, as after following the link in a mail app.
        app.leaveAndComeBack()

        app.notice { acknowledge() }
        app.chat { askAndWait("cannot bear to be touched") }
        eventually { assertEquals(listOf("cannot bear to be touched"), Server.chatTitles(user)) }
        app.rail {
            lists("cannot bear to be touched")
            account { offersNoVerificationEmail() }
        }
    }

    @Test
    fun signsOutBackToTheMandatorySignInScreenAndRestoresChatsOnSignIn() {
        val user = app.start()
        app.chat { askAndWait("aversion to company") }
        eventually { assertEquals(listOf("aversion to company"), Server.chatTitles(user)) }

        app.rail { account { signOut() } }
        app.auth {
            isShown()
            signIn(user)
        }
        app.rail { lists("aversion to company") }
    }

    @Test
    fun sendsAPasswordResetLink() {
        val user = Accounts.createUser()
        app.auth {
            isShown()
            resetPassword(user.email)
        }
        Accounts.emailedLink(user.email, "PASSWORD_RESET")
    }

    @Test
    fun deletesTheAccountAndReturnsToMandatorySignIn() {
        val user = app.start()
        app.chat { askAndWait("fear of thunderstorms") }
        eventually { assertEquals(listOf("fear of thunderstorms"), Server.chatTitles(user)) }

        app.rail { account { deleteAccount() } }
        app.auth {
            isShown()
            seesNotice("Your account and its chats were deleted.")
        }
        eventually { assertNull(Accounts.token(user)) }
    }
}
