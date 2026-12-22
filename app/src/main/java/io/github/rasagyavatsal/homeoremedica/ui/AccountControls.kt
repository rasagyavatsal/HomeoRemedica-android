package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import io.github.rasagyavatsal.homeoremedica.ui.theme.themeFade
import androidx.compose.material3.Surface
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MenuGroupShapes
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Button
import androidx.compose.material3.toShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.rasagyavatsal.homeoremedica.BuildConfig
import io.github.rasagyavatsal.homeoremedica.account.Account
import io.github.rasagyavatsal.homeoremedica.api.ApiException
import io.github.rasagyavatsal.homeoremedica.api.BillingStatus
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The rail's profile: a guest, or the signed-in [account], which opens the legal pages, what can be done, and
 * the app's version. [onSignIn] is null when this build has no accounts.
 */
@Composable
fun AccountControls(
    account: Account?,
    onSignIn: (() -> Unit)?,
    onResendVerification: () -> Unit,
    onSignOut: () -> Unit,
    /** Asks first, in [DeleteAccountDialog]. */
    onDeleteAccount: () -> Unit,
    billing: BillingStatus? = null,
) {
    val colors = MaterialTheme.colorScheme
    if (account == null || account.anonymous) {
        AccountMenu(
            "Guest",
            avatar = { Icon(Icons.User, contentDescription = null, Modifier.size(20.dp)) },
            avatarColor = colors.secondaryContainer,
            avatarContent = colors.onSecondaryContainer,
            actions = listOfNotNull(onSignIn?.let { AccountAction(Icons.SignIn, "Sign in to sync chats", onClick = it) }),
        )
        return
    }
    val label = account.email ?: account.name ?: "Signed in"
    AccountMenu(
        label,
        avatar = { Text(label.take(1).uppercase(), style = MaterialTheme.typography.titleMediumEmphasized) },
        avatarColor = colors.primaryContainer,
        avatarContent = colors.onPrimaryContainer,
        billing = billing?.takeIf { it.enabled && account.verified },
        actions = listOfNotNull(
            if (!account.verified) AccountAction(Icons.Mail, "Resend verification email", onClick = onResendVerification) else null,
            AccountAction(Icons.SignOut, "Sign out", onClick = onSignOut),
            AccountAction(Icons.Trash, "Delete account…", danger = true, onClick = onDeleteAccount),
        ),
    )
}

/** Confirms deleting the account; [onDelete] throws [ApiException] with a message to show if it fails. */
@Composable
fun DeleteAccountDialog(onDelete: suspend () -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var working by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!working) onClose() },
        icon = { Icon(Icons.Trash, contentDescription = null) },
        title = { Text("Delete your account?", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("This permanently deletes the account and every chat saved to it. It cannot be undone.")
                Text(
                    "If you have an active subscription, cancel it on our website first so it does not renew.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                error?.let { FormMessage(it) }
            }
        },
        confirmButton = {
            // The destructive action, filled in the error colour so it cannot be mistaken.
            Button(
                {
                    working = true
                    error = null
                    scope.launch {
                        try {
                            onDelete()
                        } catch (failure: ApiException) {
                            error = failure.message
                            working = false
                        }
                    }
                },
                shapes = ButtonDefaults.shapes(),
                enabled = !working,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
            ) {
                Text(if (working) "Deleting…" else "Delete account")
            }
        },
        dismissButton = { TextButton(onClose, shapes = ButtonDefaults.shapes(), enabled = !working) { Text("Cancel") } },
        properties = DialogProperties(dismissOnBackPress = !working, dismissOnClickOutside = !working),
    )
}


/** One thing the account menu offers; choosing it closes the menu first. */
private class AccountAction(val icon: ImageVector, val text: String, val danger: Boolean = false, val onClick: () -> Unit)

/**
 * The profile as an interactive list item, which opens the legal pages, the [actions] and the version: in a modal
 * bottom sheet of segmented lists on phones, with the theme too, and in a menu of grouped items on wide screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountMenu(
    label: String,
    avatar: @Composable () -> Unit,
    avatarColor: Color,
    avatarContent: Color,
    actions: List<AccountAction>,
    billing: BillingStatus? = null,
) {
    val compact = LocalCompact.current
    val openLegal = LocalOpenLegal.current
    var open by remember { mutableStateOf(false) }
    val legal = listOf(
        AccountAction(Icons.Document, LegalPageName.Terms.title) { openLegal(LegalPageName.Terms) },
        AccountAction(Icons.Shield, LegalPageName.Privacy.title) { openLegal(LegalPageName.Privacy) },
    )

    Box {
        ListItem(
            onClick = { open = !open },
            leadingContent = { Avatar(avatar, avatarColor, avatarContent, 40.dp) },
            shapes = ListItemDefaults.shapes(shape = CircleShape),
            colors = ListItemDefaults.colors(containerColor = if (compact) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent),
            contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    onClick(label = "Account", action = null)
                    stateDescription = if (open) "Expanded" else "Collapsed"
                },
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (open && compact) {
            SettingsPage(
                label = label,
                avatar = avatar,
                avatarColor = avatarColor,
                avatarContent = avatarContent,
                actions = actions,
                legal = legal,
                billing = billing,
                onClose = { open = false },
            )
        } else {
            DropdownMenuPopup(open, { open = false }, Modifier.semantics { paneTitle = "Account" }) {
                val close = { open = false }
                if (billing != null) {
                    PlanSummary(billing, Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    Spacer(Modifier.height(MenuDefaults.GroupSpacing))
                }
                val groups = listOfNotNull(legal, actions.takeIf { it.isNotEmpty() }).size
                var group = 0
                MenuGroup(legal, MenuDefaults.groupShape(group++, groups), close)
                if (actions.isNotEmpty()) {
                    Spacer(Modifier.height(MenuDefaults.GroupSpacing))
                    MenuGroup(actions, MenuDefaults.groupShape(group, groups), close)
                }
                Version(Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
    }
}

/**
 * Full-screen Material 3 Expressive settings and account page on phones: a large flexible top app bar that collapses
 * as it scrolls, a profile card, theme picker, segmented account actions, legal links and version.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPage(
    label: String,
    avatar: @Composable () -> Unit,
    avatarColor: Color,
    avatarContent: Color,
    actions: List<AccountAction>,
    legal: List<AccountAction>,
    billing: BillingStatus?,
    onClose: () -> Unit,
) {
    FullScreenDialog(onClose) { close ->
        BarsFollowTheme()
        val colors = MaterialTheme.colorScheme
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        Scaffold(
            modifier = Modifier
                .themeFade(colors.surface)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .semantics { paneTitle = "Settings" },
            topBar = {
                LargeFlexibleTopAppBar(
                    title = { Text("Settings", modifier = Modifier.semantics { heading() }) },
                    navigationIcon = {
                        IconButton(close, shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.ArrowLeft, contentDescription = "Back")
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ListItem(
                            leadingContent = { Avatar(avatar, avatarColor, avatarContent, 44.dp) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.titleMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (billing != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingsSectionLabel("Plan")
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = colors.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                PlanSummary(billing, Modifier.padding(16.dp))
                            }
                        }
                    }
                    if (actions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingsSectionLabel("Account")
                            SegmentedActions(actions, close)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionLabel("Appearance")
                        ThemePicker()
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionLabel("About")
                        SegmentedActions(legal, close)
                    }
                    Version(Modifier.padding(top = 4.dp, bottom = 16.dp))
                }
            }
        }
    }
}

/** Read-only plan and usage readout with plain, unlinked website notice (Play consumption-only safe). */
@Composable
private fun PlanSummary(billing: BillingStatus, modifier: Modifier = Modifier) {
    val planName = if (billing.plan == "pro") "Pro" else "Free"
    val fastText = if (billing.usage.fastLimit == null) {
        "Fast: Unlimited"
    } else {
        "Fast: ${billing.usage.fastUsed} / ${billing.usage.fastLimit}"
    }
    val deepText = "Deep: ${billing.usage.deepUsed} / ${billing.usage.deepLimit}"
    val endsDate = if (billing.cancelAtPeriodEnd) formatBillingDate(billing.currentPeriodEnd) else null
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$planName plan", style = MaterialTheme.typography.titleSmallEmphasized, color = MaterialTheme.colorScheme.onSurface)
        Text("$fastText · $deepText", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!endsDate.isNullOrEmpty()) {
            Text("Ends $endsDate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "To upgrade or manage your plan, visit homeoremedica.com and sign in with the same account.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val BillingDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.forLanguageTag("en-IN"))

private fun formatBillingDate(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return runCatching { Instant.parse(iso).atZone(ZoneId.systemDefault()).format(BillingDateFormat) }.getOrNull()
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
    )
}

/** The [actions] as one segmented list, in the account sheet. */
@Composable
private fun SegmentedActions(actions: List<AccountAction>, close: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        actions.forEachIndexed { index, action ->
            SegmentedListItem(
                onClick = {
                    close()
                    action.onClick()
                },
                shapes = ListItemDefaults.segmentedShapes(index, actions.size),
                leadingContent = { Icon(action.icon, contentDescription = null) },
                colors = if (action.danger) {
                    ListItemDefaults.segmentedColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.error,
                        leadingContentColor = colors.error,
                    )
                } else {
                    ListItemDefaults.segmentedColors(containerColor = colors.surfaceContainerHigh)
                },
                modifier = Modifier.semantics { role = Role.Button },
            ) {
                Text(action.text)
            }
        }
    }
}

/** The [actions] as one group of the account menu. */
@Composable
private fun MenuGroup(actions: List<AccountAction>, shape: MenuGroupShapes, close: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    DropdownMenuGroup(shape) {
        actions.forEachIndexed { index, action ->
            DropdownMenuItem(
                onClick = {
                    close()
                    action.onClick()
                },
                text = { Text(action.text) },
                shape = MenuDefaults.itemShape(index, actions.size).shape,
                leadingIcon = { Icon(action.icon, contentDescription = null) },
                colors = if (action.danger) MenuDefaults.itemColors(textColor = colors.error, leadingIconColor = colors.error) else MenuDefaults.itemColors(),
            )
        }
    }
}

/** The profile's picture: its initial or a person, in a six-sided cookie from Material's shape library. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Avatar(content: @Composable () -> Unit, color: Color, contentColor: Color, size: Dp) {
    Surface(Modifier.size(size), shape = MaterialShapes.Cookie6Sided.toShape(), color = color, contentColor = contentColor) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun Version(modifier: Modifier) {
    Text(
        "v${BuildConfig.VERSION_NAME}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
