package com.thesystem.app.ui.tabs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.thesystem.app.Routes
import com.thesystem.app.core.theme.*
import com.thesystem.app.core.ui.SystemMotion
import com.thesystem.app.core.ui.pressScale
import com.thesystem.app.core.ui.rememberSystemHaptics
import com.thesystem.app.data.model.UserDto
import com.thesystem.app.ui.arena.ArenaScreen
import com.thesystem.app.ui.chess.ChessHubScreen
import com.thesystem.app.ui.dashboard.DashboardScreen
import com.thesystem.app.ui.rank.RankScreen
import com.thesystem.app.ui.squad.SquadChatsScreen

/**
 * v1.0.1 §2 — 5-slot rail. VAULT (profile & body stats) vacated the bottom
 * bar and now stands at the top of the command drawer. The training catalog,
 * the Black Room and the Supply door are reached from inside screens — they
 * are not tabs.
 */
enum class SystemTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Status", Icons.Default.Dashboard),
    RANK("Rank", Icons.Default.MilitaryTech),
    ARENA("Arena", Icons.Default.Whatshot),
    CHESS("Chess", Icons.Default.Extension),
    SQUAD("Squad", Icons.Default.Groups),
}

@Composable
fun MainTabs(
    profile: UserDto,
    nav: NavHostController,
    onSignOut: () -> Unit,
    initialTab: SystemTab = SystemTab.DASHBOARD,
) {
    // §1.2: rememberSaveable — popping back from a pushed screen (chess game,
    // puzzle, wallet…) restores the SAME tab, never resets to STATUS.
    var tab by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(initialTab) }
    val haptics = rememberSystemHaptics()
    val hubVm: com.thesystem.app.ui.arena.NotificationsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val hub by hubVm.state.collectAsStateWithLifecycle()
    var hubOpen by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = InkBlack,
        bottomBar = {
            SystemBottomBar(
                selected = tab,
                onSelect = { t -> if (t != tab) { haptics.select(); tab = t } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // ── GLOBAL COMMAND HEADER (2026-10-20 spec §2) — one unified,
            //    compact row: statusBarsPadding + exactly 56.dp, brand left,
            //    bell right on the same horizontal plane, hairline under.
            //    Child screens carry NO duplicate statusBarsPadding. ────────
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(InkBlack),
            ) {
                Row(
                    Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // §3 v1.0 — the hamburger: every door of the System lives
                    // behind this mark now.
                    Box(
                        Modifier.size(38.dp).pressScale(0.88f).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { haptics.tick(); drawerOpen = true },
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Menu, contentDescription = "system menu",
                            tint = PaperWhite, modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "THE SYSTEM",
                        color = PaperWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                        modifier = Modifier.weight(1f),
                    )
                    NotificationBell(
                        // badge = war invites + unread system notices (server-stamped)
                        count = hub.badgeCount,
                        onClick = { haptics.select(); hubOpen = true },
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(LineSoft))
            }
            // ── vC54 §3 — CRIMSON LOCKDOWN BANNER: while the watchdog's
            //    sentence stands, the redemption ledger rides on EVERY tab,
            //    refreshed live. Tap → return to the protocol. ────────────────
            val lockCtx = androidx.compose.ui.platform.LocalContext.current
            var lockdownPulse by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    kotlinx.coroutines.delay(5_000)
                    lockdownPulse++
                }
            }
            val lockdownLedger = remember(lockdownPulse) {
                if (com.thesystem.app.service.PenaltyLockdown.isActive(lockCtx)) {
                    com.thesystem.app.service.PenaltyLockdown.bannerLine(lockCtx)
                } else null
            }
            lockdownLedger?.let { ledger ->
                CrimsonLockdownBanner(ledger = ledger) {
                    haptics.select()
                    tab = SystemTab.DASHBOARD
                }
            }
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    (fadeIn(SystemMotion.snap) + slideInVertically(tween(360)) { it / 28 })
                        .togetherWith(fadeOut(SystemMotion.snap))
                },
                label = "tabSwitch",
                modifier = Modifier.weight(1f),
            ) { t ->
                when (t) {
                    SystemTab.DASHBOARD -> DashboardScreen(nav = nav)
                    SystemTab.RANK -> RankScreen()
                    SystemTab.ARENA -> ArenaScreen(nav = nav)
                    SystemTab.CHESS -> ChessHubScreen(nav = nav)
                    SystemTab.SQUAD -> SquadChatsScreen(nav = nav)
                }
            }
        }
    }

    if (hubOpen) {
        WarInviteHub(
            state = hub,
            onRespond = { c, accept ->
                hubVm.respond(c, accept) { battleId ->
                    hubOpen = false
                    nav.navigate(Routes.battle(battleId))
                }
            },
            onMarkRead = { hubVm.markNoticesRead() },
            onDismiss = { hubOpen = false; hubVm.clearNotice() },
        )
    }

    // §3 v1.0 — the command drawer
    if (drawerOpen) {
        SystemDrawer(
            isAdmin = profile.isAdmin,
            onDismiss = { drawerOpen = false },
            onNavigate = { route ->
                drawerOpen = false
                haptics.select()
                nav.navigate(route)
            },
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// §3 v1.0 — SYSTEM DRAWER: #0B0E14 glass, #00F0FF cyan edge, staggered slide-in
// ═══════════════════════════════════════════════════════════════════════════
private val DrawerInk = Color(0xFF0B0E14)
private val DrawerCyan = Color(0xFF00F0FF)

private data class DrawerDoor(val label: String, val sigil: ImageVector, val route: String)

@Composable
private fun SystemDrawer(isAdmin: Boolean, onDismiss: () -> Unit, onNavigate: (String) -> Unit) {
    val doors = buildList {
        // v1.0.1 §2 — the Vault left the bottom rail; it owns the drawer's top door
        add(DrawerDoor("VAULT — PROFILE & BODY STATS", Icons.Default.Person, Routes.VAULT))
        add(DrawerDoor("LIVE LEADERBOARDS", Icons.Default.EmojiEvents, Routes.LEADERBOARDS))
        add(DrawerDoor("MEDAL TRIALS", Icons.Default.MilitaryTech, Routes.MEDAL_TRIALS))
        add(DrawerDoor("DUNGEON PROTOCOLS", Icons.Default.Lock, Routes.DUNGEON_PROTOCOLS))
        add(DrawerDoor("BLACK ROOM", Icons.Default.NightsStay, Routes.BLACK_ROOM))
        add(DrawerDoor("MARKETPLACE", Icons.Default.Storefront, Routes.MARKET))
        add(DrawerDoor("BROTHERHOOD HUB", Icons.Default.Groups, Routes.SQUAD_COMMAND))
        add(DrawerDoor("SETTINGS & DISCIPLINE", Icons.Default.Tune, Routes.DISCIPLINE))
        if (isAdmin) add(DrawerDoor("ADMIN PANEL", Icons.Default.AdminPanelSettings, Routes.ADMIN))
    }

    // backdrop scrim — tap anywhere outside to dismiss
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(292.dp)
                    .background(DrawerInk.copy(alpha = 0.94f))
                    // the cyan edge glow — a 1.5dp vertical blade on the drawer lip
                    .drawBehind {
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(DrawerCyan.copy(alpha = 0.85f), Color.Transparent),
                                startX = size.width - 6.dp.toPx(), endX = size.width,
                            ),
                            topLeft = androidx.compose.ui.geometry.Offset(size.width - 6.dp.toPx(), 0f),
                            size = androidx.compose.ui.geometry.Size(6.dp.toPx(), size.height),
                        )
                    }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Text("THE SYSTEM", color = PaperWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("COMMAND MENU", color = DrawerCyan, fontSize = 9.sp, letterSpacing = 3.sp)
                Spacer(Modifier.height(22.dp))
                doors.forEachIndexed { i, door ->
                    // staggered slide-in: each door arrives 40ms after the last
                    var shown by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(40L * i)
                        shown = true
                    }
                    val slide by animateFloatAsState(
                        targetValue = if (shown) 0f else -36f,
                        animationSpec = tween(280), label = "doorSlide$i",
                    )
                    val fade by animateFloatAsState(
                        targetValue = if (shown) 1f else 0f,
                        animationSpec = tween(280), label = "doorFade$i",
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = slide.dp.toPx(); alpha = fade }
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .clickable { onNavigate(door.route) }
                            .padding(horizontal = 12.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(door.sigil, contentDescription = null, tint = DrawerCyan, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(door.label, color = PaperWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "RISE. OR DECAY.",
                    color = FaintGray, fontSize = 9.sp, letterSpacing = 3.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            // tap-through zone right of the drawer
            Box(Modifier.weight(1f).fillMaxHeight().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ))
        }
    }
}

/** The bell — dim when silent, white when invites wait, cyan badge carries the count. */
@Composable
private fun NotificationBell(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(38.dp).pressScale(0.88f).clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (count > 0) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
            contentDescription = "war invites",
            tint = if (count > 0) PaperWhite else FaintGray,
            modifier = Modifier.size(21.dp),
        )
        if (count > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-1).dp)
                    .size(15.dp)
                    .background(SkyBlue, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${count.coerceAtMost(9)}",
                    color = InkBlack, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Invite hub — accept spawns the battle server-side (mig 028), then both drop in. */
@Composable
private fun WarInviteHub(
    state: com.thesystem.app.ui.arena.NotificationsViewModel.HubState,
    onRespond: (com.thesystem.app.data.model.MatchChallengeDto, Boolean) -> Unit,
    onMarkRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    val unread = state.notices.count { it.readAt == null }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelGray,
        title = { Text("WAR INVITES", color = PaperWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                state.answered?.let { Text(it, color = LabelGray, fontSize = 12.sp) ; Spacer(Modifier.height(6.dp)) }
                state.error?.let { Text(it, color = LabelGray, fontSize = 12.sp); Spacer(Modifier.height(6.dp)) }
                if (state.incoming.isEmpty()) {
                    Text(
                        "No pending challenges. When a hunter calls you out by name, it lands here within seconds.",
                        color = LabelGray, fontSize = 12.sp, lineHeight = 17.sp,
                    )
                } else {
                    state.incoming.forEach { c ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(Color(0xFF121417), RoundedCornerShape(10.dp))
                                .padding(12.dp),
                        ) {
                            Text(c.challengerLabel, color = PaperWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                (if (c.exercise == "SQUAT") "Squat war" else "Push-up war") + " · ${c.durationSec}s",
                                color = LabelGray, fontSize = 12.sp,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.weight(1f)) {
                                    com.thesystem.app.core.ui.GhostButton(
                                        if (state.busyId == c.id) "…" else "DECLINE",
                                        { onRespond(c, false) }, Modifier.fillMaxWidth(),
                                    )
                                }
                                Box(Modifier.weight(1f)) {
                                    com.thesystem.app.core.ui.NeonButton(
                                        if (state.busyId == c.id) "…" else "ACCEPT",
                                        { onRespond(c, true) }, Modifier.fillMaxWidth(), color = SkyBlue,
                                    )
                                }
                            }
                        }
                    }
                }
                // ── 0.22.0 SYSTEM NOTICES — server-stamped decisions (money rail, support) ──
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "SYSTEM NOTICES",
                        color = PaperWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (unread > 0) {
                        Text(
                            "MARK ALL READ",
                            color = SkyBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.pressScale(0.9f).clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onMarkRead,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (state.notices.isEmpty()) {
                    Text("No notices yet. Payment, withdrawal & support decisions land here.", color = LabelGray, fontSize = 11.sp, lineHeight = 16.sp)
                } else {
                    state.notices.forEach { n ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .background(
                                    if (n.readAt == null) Color(0xFF121417) else Color(0xFF121417).copy(alpha = 0.45f),
                                    RoundedCornerShape(8.dp),
                                )
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (n.readAt == null) {
                                Box(Modifier.size(6.dp).background(SkyBlue, CircleShape))
                                Spacer(Modifier.width(8.dp))
                            }
                            Column {
                                Text(n.title, color = PaperWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                n.body?.let {
                                    Spacer(Modifier.height(2.dp))
                                    Text(it, color = LabelGray, fontSize = 11.sp, lineHeight = 15.sp)
                                }
                                Text(n.createdAt?.take(16)?.replace('T', ' ') ?: "", color = FaintGray, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("CLOSE", color = LabelGray) }
        },
    )
}

/** MONOCHROME TAB RAIL — flat black, hairline top; 2dp white underline on active. */
@Composable
private fun SystemBottomBar(selected: SystemTab, onSelect: (SystemTab) -> Unit) {
    val tabs = SystemTab.entries
    Column(
        Modifier
            .fillMaxWidth()
            .background(InkBlack)
            .navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(LineSoft))
        Row(Modifier.fillMaxWidth().height(60.dp)) {
            tabs.forEach { t ->
                val isSel = t == selected
                val tint = if (isSel) PaperWhite else FaintGray
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pressScale(0.9f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(t) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(t.icon, contentDescription = t.label, tint = tint, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(
                        t.label.uppercase(),
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .height(2.dp)
                            .width(22.dp)
                            .background(if (isSel) PaperWhite else androidx.compose.ui.graphics.Color.Transparent)
                    )
                }
            }
        }
    }
}

/**
 * vC54 §3 — CRIMSON LOCKDOWN BANNER: the watchdog's sentence in one glance.
 * Crimson on black-crimson glass, exact hard-edge System language; the ledger
 * line is the whole redemption gauntlet: quests, rated chess, arena wins.
 */
@Composable
private fun CrimsonLockdownBanner(ledger: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF2B060F))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "PENALTY LOCKDOWN",
                color = Color(0xFFFF1744), fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                "REDEMPTION GAUNTLET",
                color = Color(0xFFFF1744).copy(alpha = 0.75f), fontSize = 9.sp,
                letterSpacing = 1.2.sp,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            ledger,
            color = PaperWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
        )
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFFF1744).copy(alpha = 0.45f)))
    }
}
