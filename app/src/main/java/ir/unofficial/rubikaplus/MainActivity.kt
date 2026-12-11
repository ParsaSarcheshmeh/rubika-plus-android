package ir.unofficial.rubikaplus

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class RubikaTab { Chats, Rubino, Voice, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialSnapshot = NativeBridge.initCore(filesDir.absolutePath)

        setContent {
            var snapshot by remember { mutableStateOf(initialSnapshot) }

            LaunchedEffect(snapshot.privacy.screenShield) {
                if (snapshot.privacy.screenShield) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val palette = ThemeEngine.paletteFor(snapshot.prefs.themeSkin, snapshot.prefs.accentHex)
            val colorScheme = if (palette.isLight) {
                lightColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            } else {
                darkColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = scaledTypography(snapshot.prefs.fontScale),
                ) {
                    RubikaPlusRoot(snapshot = snapshot, palette = palette, onUpdate = { snapshot = it })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RubikaPlusRoot(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    var unlocked by remember { mutableStateOf(!snapshot.prefs.hasPin) }
    var activeTab by remember { mutableStateOf(RubikaTab.Chats) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("all") }
    var showArchived by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var bossDecoy by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var chatContextTarget by remember { mutableStateOf<ChatDialog?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun triggerSyncDialogs(quiet: Boolean = false) {
        if (syncing || snapshot.auth.mode != "user") return
        syncing = true
        scope.launch {
            val updated = withContext(Dispatchers.IO) { NativeBridge.syncDialogs() }
            syncing = false
            onUpdate(updated)
            if (!quiet && !updated.auth.errorMessage.isNullOrBlank()) toast(updated.auth.errorMessage)
        }
    }

    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode) {
        if (snapshot.signedIn && snapshot.auth.mode == "user" && snapshot.dialogs.isEmpty()) triggerSyncDialogs()
    }

    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode, snapshot.prefs.autoSyncSecs) {
        val interval = snapshot.prefs.autoSyncSecs
        if (snapshot.signedIn && snapshot.auth.mode == "user" && interval > 0) {
            while (true) {
                delay(interval * 1000L)
                triggerSyncDialogs(quiet = true)
            }
        }
    }

    LaunchedEffect(activeChatId, snapshot.auth.mode) {
        val cid = activeChatId
        if (cid != null && snapshot.auth.mode == "user" && cid != "saved") {
            val updated = withContext(Dispatchers.IO) { NativeBridge.loadHistory(cid) }
            onUpdate(updated)
        }
    }

    BackHandler(enabled = activeChatId != null || bossDecoy || activeTab != RubikaTab.Chats) {
        when {
            bossDecoy -> bossDecoy = false
            activeChatId != null -> activeChatId = null
            activeTab != RubikaTab.Chats -> activeTab = RubikaTab.Chats
        }
    }

    if (bossDecoy) {
        BossDecoyOverlay { bossDecoy = false }
        return
    }
    if (!snapshot.signedIn) {
        SignInScreen(snapshot = snapshot, palette = palette, onUpdate = onUpdate)
        return
    }
    if (snapshot.prefs.hasPin && !unlocked) {
        AppLockScreen(palette = palette, brandLabel = "روبیکا پلاس", onUnlockSuccess = { unlocked = true })
        return
    }

    val fast = snapshot.prefs.fastMotion
    val animDuration = if (fast) 150 else 250

    Box(modifier = Modifier.fillMaxSize().background(palette.bg)) {
        LivingCanvasBackground(wallpaper = snapshot.prefs.wallpaper, palette = palette)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp
            if (isWide) {
                val currentChatId = activeChatId ?: snapshot.dialogs.firstOrNull()?.id
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.width(345.dp).fillMaxSize().border(0.5.dp, palette.border)) {
                        when (activeTab) {
                            RubikaTab.Chats -> RubikaChatListScreen(
                                snapshot, palette, searchQuery, selectedFolder, showArchived, currentChatId, syncing,
                                { searchQuery = it }, { selectedFolder = it }, { showArchived = !showArchived },
                                { activeChatId = it }, { chatContextTarget = it },
                                { d, act ->
                                    val f = when (act) {
                                        "archive" -> "archived"; "pin" -> "pinned"; "mute" -> "muted"; "unread" -> "marked_unread"; else -> act
                                    }
                                    onUpdate(NativeBridge.chatToggle(d.id, f))
                                },
                                { showSavedSheet = true }, { triggerSyncDialogs() }, { activeTab = RubikaTab.Settings },
                            )
                            RubikaTab.Rubino -> RubikaRubinoFeedScreen(snapshot, palette, { activeChatId = it; activeTab = RubikaTab.Chats }, onUpdate, toast)
                            RubikaTab.Voice -> RubikaVoiceChatStageScreen(snapshot, palette, onUpdate, toast)
                            RubikaTab.Settings -> SettingsScreen(
                                snapshot, palette, "روبیکا پلاس", false, { activeTab = RubikaTab.Chats },
                                onUpdate, { triggerSyncDialogs() }, { unlocked = false }, { bossDecoy = true },
                                { onUpdate(NativeBridge.authLogout()); activeChatId = null }, toast,
                            )
                        }
                        RubikaFloatingPillBar(
                            activeTab = activeTab,
                            palette = palette,
                            hasLiveVoice = snapshot.voiceRoom != null,
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
                            onSelect = { activeTab = it },
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val dialog = snapshot.dialogs.find { it.id == currentChatId }
                        if (dialog != null) {
                            CleanConversationScreen(
                                dialog, snapshot, palette, false, { activeChatId = null }, onUpdate,
                                { txt, rep, silent, sched ->
                                    scope.launch {
                                        onUpdate(withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched) })
                                    }
                                },
                                { v -> onUpdate(NativeBridge.startMeet(dialog.id, v)) },
                                { activeTab = RubikaTab.Settings }, toast,
                            )
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = activeChatId,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally(tween(animDuration)) { -it / 4 } + fadeIn(tween(animDuration))) togetherWith
                                (slideOutHorizontally(tween(animDuration)) { it / 6 } + fadeOut(tween(animDuration)))
                        } else {
                            (slideInHorizontally(tween(animDuration)) { it / 6 } + fadeIn(tween(animDuration))) togetherWith
                                (slideOutHorizontally(tween(animDuration)) { -it / 4 } + fadeOut(tween(animDuration)))
                        }
                    },
                    label = "rubika-nav",
                ) { chatId ->
                    if (chatId != null) {
                        val dialog = snapshot.dialogs.find { it.id == chatId }
                        if (dialog != null) {
                            CleanConversationScreen(
                                dialog, snapshot, palette, true, { activeChatId = null }, onUpdate,
                                { txt, rep, silent, sched ->
                                    scope.launch {
                                        onUpdate(withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched) })
                                    }
                                },
                                { v -> onUpdate(NativeBridge.startMeet(dialog.id, v)) },
                                { activeChatId = null; activeTab = RubikaTab.Settings }, toast,
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (activeTab) {
                                RubikaTab.Chats -> RubikaChatListScreen(
                                    snapshot, palette, searchQuery, selectedFolder, showArchived, null, syncing,
                                    { searchQuery = it }, { selectedFolder = it }, { showArchived = !showArchived },
                                    { activeChatId = it }, { chatContextTarget = it },
                                    { d, act ->
                                        val f = when (act) {
                                            "archive" -> "archived"; "pin" -> "pinned"; "mute" -> "muted"; "unread" -> "marked_unread"; else -> act
                                        }
                                        onUpdate(NativeBridge.chatToggle(d.id, f))
                                    },
                                    { showSavedSheet = true }, { triggerSyncDialogs() }, { activeTab = RubikaTab.Settings },
                                )
                                RubikaTab.Rubino -> RubikaRubinoFeedScreen(snapshot, palette, { activeChatId = it }, onUpdate, toast)
                                RubikaTab.Voice -> RubikaVoiceChatStageScreen(snapshot, palette, onUpdate, toast)
                                RubikaTab.Settings -> SettingsScreen(
                                    snapshot, palette, "روبیکا پلاس", false, { activeTab = RubikaTab.Chats },
                                    onUpdate, { triggerSyncDialogs() }, { unlocked = false }, { bossDecoy = true },
                                    { onUpdate(NativeBridge.authLogout()); activeChatId = null }, toast,
                                )
                            }

                            RubikaFloatingPillBar(
                                activeTab = activeTab,
                                palette = palette,
                                hasLiveVoice = snapshot.voiceRoom != null,
                                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp),
                                onSelect = { activeTab = it },
                            )
                        }
                    }
                }
            }
        }

        FloatingMeetBubbleOverlay(
            meet = snapshot.activeMeet,
            palette = palette,
            fastMotion = fast,
            onToggleMute = { onUpdate(NativeBridge.meetAction("mute")) },
            onToggleVideo = { onUpdate(NativeBridge.meetAction("video")) },
            onEndMeet = { onUpdate(NativeBridge.meetAction("end")); toast("تماس پایان یافت") },
            onToast = toast,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 86.dp),
        )
    }

    if (chatContextTarget != null) {
        val dlg = chatContextTarget!!
        ModalBottomSheet(onDismissRequest = { chatContextTarget = null }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(dlg.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                listOf(
                    Triple(Icons.Rounded.PushPin, if (dlg.pinned) "حذف سنجاق" else "سنجاق", "pinned"),
                    Triple(Icons.Rounded.NotificationsOff, if (dlg.muted) "فعال‌سازی اعلان" else "بی‌صدا", "muted"),
                    Triple(Icons.Rounded.Star, if (dlg.favorite) "حذف علاقه‌مندی" else "علاقه‌مندی", "favorite"),
                    Triple(Icons.Rounded.MarkChatUnread, "علامت خوانده‌نشده", "marked_unread"),
                    Triple(Icons.Rounded.Archive, if (dlg.archived) "خروج از بایگانی" else "بایگانی", "archived"),
                ).forEach { (ic, lbl, field) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated)
                            .clickable { onUpdate(NativeBridge.chatToggle(dlg.id, field)); chatContextTarget = null }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(ic, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                        Text(lbl, fontSize = 13.5.sp, color = palette.textPrimary)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showSavedSheet) {
        SavedMessagesSheet(
            snapshot, palette, { showSavedSheet = false },
            { onUpdate(NativeBridge.saveNote(it)); toast("ذخیره شد ★") },
            { activeChatId = it; showSavedSheet = false },
            { cid, mid -> onUpdate(NativeBridge.toggleBookmark(cid, mid)) },
        )
    }
}

@Composable
private fun RubikaFloatingPillBar(
    activeTab: RubikaTab,
    palette: PlusPalette,
    hasLiveVoice: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (RubikaTab) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(palette.surface.copy(alpha = 0.96f))
            .border(0.7.dp, palette.border, RoundedCornerShape(26.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillNavItem(Icons.Rounded.ChatBubbleOutline, "پیام‌رسان", activeTab == RubikaTab.Chats, palette) { onSelect(RubikaTab.Chats) }
        PillNavItem(Icons.Rounded.DynamicFeed, "روبینو", activeTab == RubikaTab.Rubino, palette) { onSelect(RubikaTab.Rubino) }
        PillNavItem(Icons.Rounded.GraphicEq, if (hasLiveVoice) "زنده ●" else "ویس‌چت", activeTab == RubikaTab.Voice, palette) { onSelect(RubikaTab.Voice) }
        PillNavItem(Icons.Rounded.Settings, "تنظیمات", activeTab == RubikaTab.Settings, palette) { onSelect(RubikaTab.Settings) }
    }
}

@Composable
private fun PillNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    palette: PlusPalette,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) palette.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = label, tint = if (active) palette.accent else palette.textMuted, modifier = Modifier.size(19.dp))
        if (active) {
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
        }
    }
}

@Composable
private fun RubikaChatListScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    searchQuery: String,
    selectedFolder: String,
    showArchived: Boolean,
    selectedChatId: String?,
    syncing: Boolean,
    onSearchChange: (String) -> Unit,
    onFolderChange: (String) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenChat: (String) -> Unit,
    onLongPressChat: (ChatDialog) -> Unit,
    onSwipeChat: (ChatDialog, String) -> Unit,
    onOpenSaved: () -> Unit,
    onSyncDialogs: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val activeFolders = remember(snapshot.folders) { snapshot.folders.filter { it.enabled } }
    val archivedCount = remember(snapshot.dialogs) { snapshot.dialogs.count { it.archived } }
    val activeFolderObj = activeFolders.find { it.id == selectedFolder }

    val filtered = remember(snapshot.dialogs, searchQuery, selectedFolder, showArchived, activeFolderObj) {
        snapshot.dialogs.filter { d ->
            val archiveOk = if (showArchived) d.archived else !d.archived
            val folderOk = if (activeFolderObj == null || activeFolderObj.id == "all") true else {
                (!activeFolderObj.unreadOnly || d.unread > 0 || d.markedUnread) &&
                    (!activeFolderObj.favoritesOnly || d.favorite) &&
                    (activeFolderObj.categories.isEmpty() || d.category in activeFolderObj.categories)
            }
            val qOk = searchQuery.isBlank() || d.title.contains(searchQuery, true) || d.lastMessage.contains(searchQuery, true)
            archiveOk && folderOk && qOk
        }.sortedByDescending { it.pinned }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(palette.surface).padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandEmblem(iconStyle = snapshot.prefs.appIcon, palette = palette, size = 34.dp)
                    Column {
                        Text("روبیکا پلاس", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            if (snapshot.auth.mode == "user") (if (syncing) "همگام‌سازی..." else "متصل • زنده") else "پیش‌نمایش آفلاین",
                            fontSize = 11.sp,
                            color = palette.accent,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = palette.accentSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable(onClick = onOpenSettings),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                            Text("${snapshot.privacy.blockedCount}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        }
                    }
                    if (snapshot.auth.mode == "user") {
                        IconButton(onClick = onSyncDialogs, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onOpenSaved, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Optional Quick Contacts Story-Ring Strip
            if (snapshot.prefs.showStoriesStrip && snapshot.dialogs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    snapshot.dialogs.take(8).forEach { dlg ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(56.dp).clickable { onOpenChat(dlg.id) },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (dlg.online || dlg.unread > 0) palette.accent else palette.border, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(ThemeEngine.parseHexColor(dlg.avatarHex, palette.accent)),
                                contentAlignment = Alignment.Center,
                            ) { Text(dlg.avatarInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            Spacer(Modifier.height(3.dp))
                            Text(dlg.title, fontSize = 10.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().background(palette.surface).padding(horizontal = 14.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(palette.surfaceElevated).padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) Text("جستجو در روبیکا...", color = palette.textMuted, fontSize = 13.sp)
                        BasicTextField(
                            value = searchQuery, onValueChange = onSearchChange, singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                            cursorBrush = SolidColor(palette.accent), modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp).clickable { onSearchChange("") })
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(palette.surface).horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                activeFolders.forEach { fld ->
                    val active = selectedFolder == fld.id
                    Surface(
                        color = if (active) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { onFolderChange(fld.id) },
                    ) {
                        Text(fld.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)

            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 94.dp)) {
                if (archivedCount > 0 || showArchived) {
                    item(key = "archive-bar") {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleArchived).padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Archive, contentDescription = null, tint = palette.accent)
                            Text(if (showArchived) "بازگشت به گفتگوها" else "بایگانی ($archivedCount)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    }
                }
                itemsIndexed(filtered, key = { _, d -> d.id }) { idx, dialog ->
                    CleanDialogRow(
                        dialog, palette, snapshot.prefs, snapshot.privacy.streamerMode,
                        dialog.id == selectedChatId, idx < filtered.lastIndex,
                        { onOpenChat(dialog.id) }, { onLongPressChat(dialog) }, { act -> onSwipeChat(dialog, act) },
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onOpenSaved,
            containerColor = palette.accent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 16.dp, bottom = 84.dp),
        ) { Icon(Icons.Rounded.Edit, contentDescription = "یادداشت") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedMessagesSheet(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onRemoveBookmark: (String, String) -> Unit,
) {
    var noteDraft by remember { mutableStateOf("") }
    val savedItems = remember(snapshot.dialogs) {
        snapshot.dialogs.flatMap { d -> d.messages.filter { it.bookmarked }.map { m -> d to m } }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("پیام‌های ذخیره‌شده", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).padding(horizontal = 12.dp, vertical = 10.dp)) {
                    if (noteDraft.isEmpty()) Text("یادداشت جدید...", color = palette.textMuted, fontSize = 13.sp)
                    BasicTextField(value = noteDraft, onValueChange = { noteDraft = it }, textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily), cursorBrush = SolidColor(palette.accent), modifier = Modifier.fillMaxWidth())
                }
                Surface(color = palette.accent, shape = RoundedCornerShape(12.dp), modifier = Modifier.clickable {
                    if (noteDraft.isNotBlank()) { onSaveNote(noteDraft); noteDraft = "" }
                }) { Text("ذخیره ★", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) }
            }
            LazyColumn(modifier = Modifier.fillMaxWidth().height(250.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(savedItems, key = { _, p -> "${p.first.id}-${p.second.id}" }) { _, (dlg, msg) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).clickable { onOpenChat(dlg.id) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${dlg.title} • ${msg.time}", fontSize = 11.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
                            Text(msg.text, fontSize = 13.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { onRemoveBookmark(dlg.id, msg.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun BossDecoyOverlay(onUnlock: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F172A)) {
        Column(modifier = Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(12.dp))
            Text("یادداشت‌های روزانه", color = Color(0xFFE2E8F0), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onUnlock, shape = RoundedCornerShape(12.dp)) { Text("بازگشت", color = Color(0xFF38BDF8)) }
        }
    }
}
