package ir.unofficial.rubikaplus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RubikaRubinoFeedScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onOpenChat: (String) -> Unit,
    onUpdate: (CoreSnapshot) -> Unit,
    onToast: (String) -> Unit,
) {
    val keywords = snapshot.privacy.mutedKeywords
    val allChannelMsgs = remember(snapshot.dialogs) {
        snapshot.dialogs.filter { it.category == "channel" }.flatMap { d -> d.messages.map { m -> d to m } }
    }
    val visiblePosts = remember(allChannelMsgs, keywords) {
        allChannelMsgs.filter { (_, m) -> keywords.none { kw -> m.text.contains(kw, ignoreCase = true) } }
    }
    val blockedAdsCount = allChannelMsgs.size - visiblePosts.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.DynamicFeed, contentDescription = null, tint = palette.accent)
                Column {
                    Text("روبینو و ویترین کانال‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text("فید یکپارچه بدون تبلیغات مزاحم", fontSize = 11.5.sp, color = palette.textMuted)
                }
            }
            if (blockedAdsCount > 0) {
                Surface(color = palette.accentSoft, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        "$blockedAdsCount تبلیغ فیلتر شد",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (visiblePosts.isEmpty()) {
                item {
                    Text("هنوز پستی در کانال‌ها همگام‌سازی نشده است.", color = palette.textMuted, fontSize = 13.sp)
                }
            }
            items(visiblePosts, key = { "${it.first.id}-${it.second.id}" }) { (dlg, msg) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surface)
                        .border(0.6.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(ThemeEngine.parseHexColor(dlg.avatarHex, palette.accent)),
                            contentAlignment = Alignment.Center,
                        ) { Text(dlg.avatarInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(dlg.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                if (dlg.verified) Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                            }
                            Text("${msg.time} ${msg.views?.let { "• 👁 $it" }.orEmpty()}", fontSize = 11.sp, color = palette.textMuted)
                        }
                    }
                    Text(msg.text, fontSize = 14.sp, color = palette.textPrimary, lineHeight = 21.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = palette.surfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable {
                                onUpdate(NativeBridge.toggleReaction(dlg.id, msg.id, "❤️"))
                            },
                        ) {
                            Text("❤️ پسندیدن", fontSize = 11.5.sp, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Surface(
                            color = palette.surfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable {
                                onUpdate(NativeBridge.toggleBookmark(dlg.id, msg.id))
                                onToast("وضعیت نشانک بروزرسانی شد")
                            },
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = if (msg.bookmarked) palette.warning else palette.textMuted, modifier = Modifier.size(14.dp))
                                Text(if (msg.bookmarked) "ذخیره‌شده" else "ذخیره", fontSize = 11.5.sp, color = palette.textPrimary)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(onClick = { onOpenChat(dlg.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text("ورود به کانال", fontSize = 11.5.sp, color = palette.accent)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RubikaVoiceChatStageScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onToast: (String) -> Unit,
) {
    var customRoomTitle by remember { mutableStateOf("") }
    val room = snapshot.voiceRoom

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = palette.accent)
            Column {
                Text("استیج ویس‌چت روبیکا", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text("اتاق گفتگوی صوتی با قابلیت بالا بردن دست", fontSize = 11.5.sp, color = palette.textMuted)
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (room == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surface)
                        .border(0.6.dp, palette.border, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("راه‌اندازی اتاق صوتی جدید", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    OutlinedTextField(
                        value = customRoomTitle,
                        onValueChange = { customRoomTitle = it },
                        label = { Text("عنوان اتاق (مثلاً نقد فیلم هفته)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            val title = customRoomTitle.ifBlank { "ویس‌چت دوستانه روبیکا" }
                            onUpdate(NativeBridge.startVoiceRoom("chat-1", title))
                            customRoomTitle = ""
                            onToast("اتاق ویس‌چت فعال شد")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("شروع ویس‌چت") }
                }

                Text("شروع سریع برای گروه‌ها و کانال‌ها:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                snapshot.dialogs.filter { it.category == "group" || it.category == "channel" }.forEach { dlg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surface)
                            .clickable { onUpdate(NativeBridge.startVoiceRoom(dlg.id, "ویس‌چت ${dlg.title}")) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(dlg.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text(dlg.subtitle, fontSize = 11.5.sp, color = palette.textMuted)
                        }
                        Text("پیوستن", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surface)
                        .border(0.8.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("● زنده • ${room.title}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            Text("${room.speakers.size} سخنران • ${room.listeners} شنونده • شروع ${room.startedAt}", fontSize = 12.sp, color = palette.textMuted)
                        }
                    }

                    Text("سخنرانان روی استیج", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        room.speakers.forEachIndexed { idx, sp ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(if (idx == 0) palette.accentSoft else palette.surfaceElevated)
                                        .border(if (idx == 0 && !room.muted) 2.dp else 1.dp, if (idx == 0 && !room.muted) palette.accent else palette.border, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(sp.take(1), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(sp, fontSize = 12.sp, color = palette.textPrimary)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onUpdate(NativeBridge.voiceRoomAction("voice_room_toggle_hand")) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.handRaised) palette.warning else palette.surfaceElevated,
                                contentColor = if (room.handRaised) Color.Black else palette.textPrimary,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.PanTool, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (room.handRaised) "دست بالاست" else "بالا بردن دست", fontSize = 11.5.sp)
                        }
                        Button(
                            onClick = { onUpdate(NativeBridge.voiceRoomAction("voice_room_toggle_mute")) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.muted) palette.surfaceElevated else palette.accent,
                                contentColor = if (room.muted) palette.textPrimary else Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(if (room.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (room.muted) "بی‌صدا" else "میکروفون باز", fontSize = 11.5.sp)
                        }
                    }
                    Button(
                        onClick = {
                            onUpdate(NativeBridge.voiceRoomAction("voice_room_end"))
                            onToast("از اتاق ویس‌چت خارج شدید")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("خروج از ویس‌چت", fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}
