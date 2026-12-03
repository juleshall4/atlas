package com.atlas.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import com.atlas.speech.Dictation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sin

/**
 * The bars that show Atlas listening. Until you start speaking, the flat bars pulse slowly to show Atlas is
 * ready, then blend into how loud each moment was, newest sliding in on the right. While Atlas writes, the
 * bars settle into a slow wave.
 */
class Waveform(context: Context) : View(context) {
    private val levels = FloatArray(MAX_BARS)
    private val bar = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private var startedAt = SystemClock.uptimeMillis()
    private var addedAt = startedAt
    /** When speech started, or null while Atlas still waits for it. */
    private var speakingAt: Long? = null
    private var writingSince = 0L
    private var ink = 0

    var writing = false
        set(value) {
            if (value && !field) writingSince = SystemClock.uptimeMillis()
            field = value
            invalidate()
        }

    fun colour(ink: Int) {
        this.ink = ink
        invalidate()
    }

    /** Adds the loudness of the newest moment, from 0 to 1. [speaking] once speech has started. */
    fun add(level: Float, speaking: Boolean) {
        val previous = levels[MAX_BARS - 1]
        System.arraycopy(levels, 1, levels, 0, MAX_BARS - 1)
        // Loudness is heard on a log scale: -50 dB is silence and -10 dB is a raised voice.
        val loudness = ((20 * log10(level.coerceAtLeast(1e-6f)) + 50) / 40).coerceIn(0f, 1f)
        // Eased towards the new loudness, so one loud or quiet frame does not flicker.
        levels[MAX_BARS - 1] = previous + (loudness - previous) * EASING
        addedAt = SystemClock.uptimeMillis()
        if (speaking && speakingAt == null) speakingAt = addedAt
        invalidate()
    }

    fun clear() {
        levels.fill(0f)
        startedAt = SystemClock.uptimeMillis()
        addedAt = startedAt
        speakingAt = null
        writing = false
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val density = resources.displayMetrics.density
        val width = BAR_DP * density
        val step = width + GAP_DP * density
        val count = ((this.width * WIDTH_SHARE + GAP_DP * density) / step).toInt().coerceIn(1, MAX_BARS - 1)
        val total = count * step - GAP_DP * density
        val tallest = height * 0.6f
        val start = (this.width - total) / 2
        val middle = height / 2f
        // Between frames, the bars slide one place left, so the newest comes in smoothly from the right.
        val slide = if (writing) 0f else (1 - ((now - addedAt) / Dictation.FRAME_MILLIS.toFloat()).coerceIn(0f, 1f)) * step
        val pulse = PULSE_LEVEL * ((1 - cos((now - startedAt) / 1000.0 / PULSE_SECONDS * 2 * PI)) / 2).toFloat()
        val spoken = speakingAt?.let { ((now - it) / BLEND_MILLIS.toFloat()).coerceIn(0f, 1f) } ?: 0f
        val phase = (now - writingSince) / 1000.0 * 2 * PI
        // One bar more than fits, so a bar is always coming in as another goes out.
        for (index in -1 until count) {
            val left = start + index * step + slide
            val level = when {
                writing -> (0.15 + 0.1 * sin(phase - index * 0.4)).toFloat()
                else -> pulse * (1 - spoken) + levels[MAX_BARS - count + index] * spoken
            }
            // The bars fade out at both ends, so none pops in or out.
            val edge = minOf(left + width - start, start + total - left) / (FADE_BARS * step)
            bar.color = ink
            bar.alpha = (edge.coerceIn(0f, 1f) * 255).toInt()
            if (bar.alpha == 0) continue
            val half = (width + level * (tallest - width)) / 2
            rect.set(left, middle - half, left + width, middle + half)
            canvas.drawRoundRect(rect, width / 2, width / 2, bar)
        }
        if (isShown) postInvalidateOnAnimation()
    }

    companion object {
        private const val MAX_BARS = 160
        private const val BAR_DP = 3f
        private const val GAP_DP = 3f
        /** The bars cover this much of the strip's width. */
        private const val WIDTH_SHARE = 0.6f
        /** How far each new loudness moves a bar towards it. */
        private const val EASING = 0.6f
        /** One slow breath of the waiting pulse. */
        private const val PULSE_SECONDS = 1.6
        /** The pulse grows the bars to this share of a loud bar, so it stays gentle. */
        private const val PULSE_LEVEL = 0.12f
        /** The time the pulse takes to blend into speech. */
        private const val BLEND_MILLIS = 350
        /** How many bars at each end fade out. */
        private const val FADE_BARS = 3f
    }
}
