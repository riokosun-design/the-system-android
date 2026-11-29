package com.thesystem.app.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * SOLO LEVELING SYSTEM INTERVENTION — the un-dismissible full-screen overlay
 * drawn over sealed apps (v1.0.1 §7 redesign).
 *
 * Premium craft spec: deep obsidian backdrop (#05070B @ 96%), a glowing
 * padlock emblem, cyan/crimson targeting brackets, a thin divider, ONE
 * punchy directive line, and a full-width bordered RETURN key (accent 15%
 * fill, 1.5dp frame). Zero cluttered text, zero default Android styling.
 *
 * Pure framework views (no Compose inside a WindowManager): rock-solid on
 * 2GB devices, zero allocation churn after attach. Added by
 * [SystemDisciplineService] as TYPE_ACCESSIBILITY_OVERLAY — no
 * SYSTEM_ALERT_WINDOW grant needed.
 */
class SystemLockOverlayView(
    context: Context,
    accent: Int,
    header: String,
    body: String,
    cta: String,
    onCta: () -> Unit,
) : FrameLayout(context) {

    private val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3.5f)
        color = accent
        // the holographic glow riding the brackets + emblem
        setShadowLayer(dp(8f), 0f, 0f, accent)
    }
    private val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.75f)
        color = withAlpha(accent, 0.16f)
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = withAlpha(CRIMSON, 0.55f)
    }
    private val emblemStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        color = accent
        setShadowLayer(dp(10f), 0f, 0f, accent)
    }
    private val emblemFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = withAlpha(accent, 0.16f)
    }

    init {
        // deep obsidian backdrop — #05070B @ 96%
        setBackgroundColor(Color.argb(245, 5, 7, 11))
        isClickable = true      // swallow every touch that lands here
        isFocusable = true
        setWillNotDraw(false)
        setLayerType(LAYER_TYPE_SOFTWARE, null)   // shadowLayer glow needs it

        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val side = dp(30f).toInt()
            // top reserve keeps the directive clear of the drawn emblem
            setPadding(side, dp(150f).toInt(), side, dp(28f).toInt())
        }

        fun label(text: String, sizeSp: Float, color: Int, spacing: Float, bold: Boolean = true): TextView =
            TextView(context).apply {
                this.text = text
                setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
                setTextColor(color)
                typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                letterSpacing = spacing
                gravity = Gravity.CENTER
            }

        // ── header ──
        column.addView(label(header, 14f, accent, 0.18f))

        // ── thin accent divider ──
        column.addView(
            View(context).apply { setBackgroundColor(withAlpha(accent, 0.6f)) },
            LinearLayout.LayoutParams(dp(56f).toInt(), dp(1.5f).toInt()).apply {
                topMargin = dp(16f).toInt()
            },
        )

        // ── the single punchy directive line ──
        column.addView(label(body, 13.5f, Color.argb(235, 255, 255, 255), 0.02f, bold = false).apply {
            setLineSpacing(0f, 1.4f)
            setPadding(0, dp(18f).toInt(), 0, 0)
        })

        // ── full-width bordered RETURN key: 15% fill, 1.5dp frame ──
        val keyBg = GradientDrawable().apply {
            setColor(withAlpha(accent, 0.15f))
            setStroke(dp(1.5f).toInt(), accent)
            cornerRadius = dp(10f)
        }
        val key = TextView(context).apply {
            text = cta
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.14f
            gravity = Gravity.CENTER
            background = keyBg
            setPadding(0, dp(15f).toInt(), 0, dp(15f).toInt())
            setOnClickListener { onCta() }
        }
        column.addView(
            key,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(30f).toInt() },
        )

        column.addView(
            label("THE SYSTEM IS WATCHING", 9.5f, Color.DKGRAY, 0.22f).apply {
                setPadding(0, dp(28f).toInt(), 0, 0)
            },
        )

        addView(
            column,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT),
        )
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density

    private fun withAlpha(color: Int, a: Float): Int =
        Color.argb((a * 255).toInt(), Color.red(color), Color.green(color), Color.blue(color))

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val inset = dp(16f)
        val arm = dp(34f)

        // ── corner brackets (glowing) ──
        // ┌
        canvas.drawLine(inset, inset + arm, inset, inset, bracketPaint)
        canvas.drawLine(inset, inset, inset + arm, inset, bracketPaint)
        // ┐
        canvas.drawLine(w - inset - arm, inset, w - inset, inset, bracketPaint)
        canvas.drawLine(w - inset, inset, w - inset, inset + arm, bracketPaint)
        // └
        canvas.drawLine(inset, h - inset - arm, inset, h - inset, bracketPaint)
        canvas.drawLine(inset, h - inset, inset + arm, h - inset, bracketPaint)
        // ┘
        canvas.drawLine(w - inset - arm, h - inset, w - inset, h - inset, bracketPaint)
        canvas.drawLine(w - inset, h - inset, w - inset, h - inset - arm, bracketPaint)

        // ── inner hairline frame ──
        val inner = dp(26f)
        canvas.drawRect(inner, inner, w - inner, h - inner, hairlinePaint)

        // ── crimson targeting ticks at edge midpoints ──
        val tick = dp(14f)
        canvas.drawLine(w / 2f - tick, inset, w / 2f + tick, inset, tickPaint)
        canvas.drawLine(w / 2f - tick, h - inset, w / 2f + tick, h - inset, tickPaint)
        canvas.drawLine(inset, h / 2f - tick, inset, h / 2f + tick, tickPaint)
        canvas.drawLine(w - inset, h / 2f - tick, w - inset, h / 2f + tick, tickPaint)

        // ── glowing padlock emblem, top center ──
        val cx = w / 2f
        val top = dp(52f)
        val shackleR = dp(15f)
        // shackle (open arc)
        canvas.drawArc(
            RectF(cx - shackleR, top, cx + shackleR, top + shackleR * 2f),
            180f, 180f, false, emblemStroke,
        )
        // body
        val bw = dp(21f); val bt = top + shackleR + dp(2f); val bb = bt + dp(26f)
        canvas.drawRoundRect(RectF(cx - bw, bt, cx + bw, bb), dp(5f), dp(5f), emblemFill)
        canvas.drawRoundRect(RectF(cx - bw, bt, cx + bw, bb), dp(5f), dp(5f), emblemStroke)
        // keyhole
        canvas.drawCircle(cx, bt + dp(12f), dp(3f), emblemStroke)
    }

    companion object {
        const val ACCENT_CYAN = 0xFF00F0FF.toInt()
        const val ACCENT_RED = 0xFFFF1744.toInt()
        private const val CRIMSON = 0xFFFF1744.toInt()

        /** §5 + v1.0.1 §7 — quest-locked social media: SYSTEM INTERVENTION. */
        fun socialLock(context: Context, appLabel: String, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_CYAN,
                header = "[ ! ] SYSTEM INTERVENTION [ ! ]",
                body = "Distraction sealed. $appLabel unlocks the moment today's Daily Quests are complete.",
                cta = "RETURN TO THE SYSTEM",
                onCta = onCta,
            )

        /** §6 — crimson SYSTEM VIOLATION: adult content intercepted. */
        fun pornViolation(context: Context, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_RED,
                header = "[ ! ] SYSTEM VIOLATION [ ! ]",
                body = "Corrupted impulse sealed. This route is closed — regain control immediately.",
                cta = "RETURN TO TRAINING",
                onCta = onCta,
            )

        /** vC56 §2 + v1.0.1 §7 — Instagram Reels killed on sight. */
        fun reelsKilled(context: Context, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_RED,
                header = "[ ! ] SYSTEM INTERVENTION [ ! ]",
                body = "Reels dopamine trap blocked. Stay focused, Hunter.",
                cta = "RETURN TO THE SYSTEM",
                onCta = onCta,
            )

        /** vC56 §2 + v1.0.1 §7 — YouTube Shorts killed on sight. */
        fun shortsKilled(context: Context, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_RED,
                header = "[ ! ] SYSTEM INTERVENTION [ ! ]",
                body = "Shorts dopamine trap blocked. Stay focused, Hunter.",
                cta = "RETURN TO THE SYSTEM",
                onCta = onCta,
            )

        /** vC54 §1/§2 — a live quest window seals the toggled entertainment apps. */
        fun questWindowLock(context: Context, appLabel: String, windowTitle: String, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_CYAN,
                header = "[ ◷ ] QUEST WINDOW LIVE [ ◷ ]",
                body = "\"$windowTitle\" is running — $appLabel stays sealed until the block completes.",
                cta = "COMPLETE THE BLOCK",
                onCta = onCta,
            )

        /** vC54 §3 — crimson lockdown: the watchdog's sentence, counters included. */
        fun lockdownLock(context: Context, appLabel: String, ledger: String, onCta: () -> Unit) =
            SystemLockOverlayView(
                context = context,
                accent = ACCENT_RED,
                header = "[ ▮ ] CRIMSON LOCKDOWN [ ▮ ]",
                body = "The watchdog caught a breach, hunter. $appLabel stays sealed until the redemption gauntlet clears.\n\n$ledger",
                cta = "FACE THE GAUNTLET",
                onCta = onCta,
            )
    }
}
