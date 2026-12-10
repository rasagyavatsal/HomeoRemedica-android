package io.github.rasagyavatsal.homeoremedica.robots

import androidx.compose.ui.test.hasContentDescription
import androidx.test.espresso.Espresso
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.performTouchInput
import io.github.rasagyavatsal.homeoremedica.support.AppRule

/**
 * The chats: an expanded navigation rail, modal over the chat on phones and docked beside it on wide
 * screens, so the same steps work on both.
 */
class RailRobot(rule: ComposeTestRule) : Robot(rule) {
    fun open() {
        if (!exists(button("New chat"))) tap(hasContentDescription("Open chats"))
        waitFor(button("New chat"))
    }

    /** Close phones' panel with Back; the docked rail on wide screens, which has no close button, stays. */
    fun close() {
        if (exists(hasContentDescription("Close chats"))) {
            Espresso.pressBack()
            waitForNo(button("New chat"))
        }
    }

    /** Drag the chat sideways, which pulls the rail in. */
    fun swipeOpen() {
        rule.onRoot().performTouchInput { swipeRight(startX = width * 0.2f, endX = width * 0.9f) }
        waitFor(button("New chat"))
    }

    /** Drag phones' panel back out of the way, towards the start edge. */
    fun swipeClosed() {
        rule.onNode(hasContentDescription("Chats")).performTouchInput { swipeLeft(startX = width * 0.9f, endX = 0f) }
        waitForNo(button("New chat"))
    }

    /** Start a new chat, which closes the rail. */
    fun newChat() = tap(button("New chat"))

    /** Open the chat titled [title], which closes the rail. */
    fun openChat(title: String) = tap(chat(title))

    /** Delete the chat titled [title] from its menu, which the snackbar that follows can undo. */
    fun delete(title: String) {
        waitFor(chat(title))
        tap(hasContentDescription("Actions for “$title”"))
        tap(button("Delete chat"))
        waitForNo(chat(title))
    }

    fun lists(vararg titles: String) = titles.forEach { waitFor(chat(it)) }

    fun isEmpty() = waitFor(hasText("Your chats will appear here."))

    /** The account at the foot of the chats. */
    fun account(block: AccountRobot.() -> Unit) = AccountRobot(rule).apply(block)

    private fun chat(title: String) = hasText(title) and hasClickLabel("Open chat")
}

fun AppRule.rail(block: RailRobot.() -> Unit) = RailRobot(compose).apply {
    open()
    block()
}
