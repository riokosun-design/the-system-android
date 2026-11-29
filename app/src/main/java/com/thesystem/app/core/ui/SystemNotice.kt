package com.thesystem.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesystem.app.core.theme.PaperWhite
import com.thesystem.app.core.theme.SystemMono
import java.time.LocalDate
import kotlin.math.abs

/**
 * THE SYSTEM — global notification window (§2.2 redesign).
 * Authentic Solo Leveling System Window: sharp cut corners, electric-blue
 * frame, corner brackets, scanline header, cold authoritative directives.
 * Zero motivational fluff — the System commands, it does not cheer.
 */
data class SystemNotice(
    val title: String,
    val body: String,
    val cta: String = "ACKNOWLEDGE",
    val spinning: Boolean = false,
)

// v1.0.1 §5 — the directive's frame color, exactly: #00F0FF
private val SystemCyan = Color(0xFF00F0FF)
private val WindowBg = Color(0xF0080C12)        // cyber-glass #080C12 @ 94%

/**
 * v1.0.1 §5 — high-craft Solo Leveling modal: cyber-glass body, double-line
 * holographic frame with a soft outer glow, centered badge header, thin cyan
 * divider, and a full-width bordered ACKNOWLEDGE key. Zero Material chrome.
 */
@Composable
fun SystemNoticeOverlay(notice: SystemNotice?, onDismiss: () -> Unit) {
    if (notice == null) return
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.86f)
                // soft outer cyan glow
                .shadow(elevation = 28.dp, shape = shape, ambientColor = SystemCyan, spotColor = SystemCyan)
                // double-line holographic frame: halo line + primary line
                .border(1.dp, SystemCyan.copy(alpha = 0.20f), shape)
                .padding(5.dp)
                .border(1.5.dp, SystemCyan.copy(alpha = 0.85f), shape)
                .background(WindowBg, shape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ── centered badge header ──
            Text(
                "[ ! ]  ${notice.title.uppercase()}  [ ! ]",
                color = SystemCyan, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp, fontFamily = SystemMono, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            // ── thin cyan divider ──
            Box(
                Modifier
                    .fillMaxWidth(0.55f)
                    .height(1.dp)
                    .background(SystemCyan.copy(alpha = 0.55f)),
            )
            Spacer(Modifier.height(16.dp))
            // ── directive body — cold, authoritative, centered ──
            Text(
                notice.body,
                color = PaperWhite, fontSize = 13.sp, lineHeight = 21.sp,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
                fontFamily = SystemMono, letterSpacing = 0.3.sp,
            )
            Spacer(Modifier.height(22.dp))
            // ── full-width cyan-bordered key: 15% glow fill, 1.5dp frame ──
            Box(
                Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, SystemCyan, RoundedCornerShape(10.dp))
                    .background(SystemCyan.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    notice.cta.uppercase(),
                    color = PaperWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp, fontFamily = SystemMono,
                )
            }
        }
    }
}

/** §2.2: cold System directives — zero motivational speeches. */
object NoticeTemplates {

    private val LOGIN = listOf(
        "[NOTICE: Daily Quest parameters initialized.\nComplete all objectives before 00:00 or the penalty protocol engages.]",
        "[DIRECTIVE: Objectives uploaded.\nExecution is mandatory. Excuses are not logged.]",
        "[NOTICE: Streak integrity verified.\nMaintain the chain. Failure resets the counter.]",
        "[DIRECTIVE: Today's workload assigned.\nRep count, mental training, arena conduct — all measured.]",
        "[NOTICE: The System does not negotiate.\nComplete. Verify. Advance.]",
        "[DIRECTIVE: Hunter status nominal.\nNew objectives queued. Deviation is penalized.]",
        "[NOTICE: Training window open.\nUnused slots decay at midnight. No extensions exist.]",
        "[DIRECTIVE: Two weapons sharpened daily — body and mind.\nBoth checked at 00:00.]",
    )

    private val MISSED = listOf(
        "[WARNING: Objective lapse detected.\nMissing another day increases the penalty tier. Resume immediately.]",
        "[ALERT: Streak broken at quest deadline.\nXP decay protocol is armed. Today's objectives remain mandatory.]",
        "[WARNING: The System logged your absence.\nFurther gaps trigger XP decay and rank degradation.]",
        "[ALERT: Inactivity threshold reached.\nPenalty count active. Close today's quests to reset the clock.]",
    )

    private val ARENA_LOSS = listOf(
        "[RESULT: Defeat recorded.\nRep differential archived. Train. Return.]",
        "[RESULT: Objective failed.\nThe arena keeps no excuses — only records.]",
        "[RESULT: Loss logged.\nAnalysis complete: output insufficient. RECOMMEND: training.]",
        "[RESULT: Combat concluded. You stand second.\nRematch window open.]",
    )

    /** Day-seeded: same message all day, rotates across days. */
    fun dailyLogin(): String {
        val seed = (LocalDate.now().toEpochDay() % 10000).toInt()
        return LOGIN[abs(seed) % LOGIN.size]
    }

    fun missedWorkout(): String {
        val seed = ((LocalDate.now().toEpochDay() + 1) % 10000).toInt()
        return MISSED[abs(seed) % MISSED.size]
    }

    fun arenaLoss(): String {
        val seed = (System.nanoTime() % 100000).toInt()
        return ARENA_LOSS[abs(seed) % ARENA_LOSS.size]
    }
}
