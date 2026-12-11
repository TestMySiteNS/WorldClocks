package com.example.worldclocks

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** An analog clock that shows the current time in [timeZone] and redraws every second. */
class AnalogClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var timeZone: TimeZone = TimeZone.getDefault()
        set(value) {
            field = value
            invalidate()
        }

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#4FC3F7")
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val hourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val minutePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val secondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        color = Color.parseColor("#FF5252")
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF5252") }

    private val ticker = object : Runnable {
        override fun run() {
            invalidate()
            // Schedule the next redraw right at the start of the next second.
            postDelayed(this, 1000 - System.currentTimeMillis() % 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(ticker)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(ticker)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = min(width, height) / 2f * 0.92f
        if (r <= 0f) return

        val cal = Calendar.getInstance(timeZone)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        // Light face during the day (6am–6pm), dark face at night.
        val isDay = hour in 6..17
        val ink = if (isDay) Color.parseColor("#1B2631") else Color.parseColor("#ECEFF1")
        facePaint.color = if (isDay) Color.parseColor("#F5F7FA") else Color.parseColor("#1E2A38")
        tickPaint.color = ink
        numberPaint.color = ink
        hourPaint.color = ink
        minutePaint.color = ink

        // Face and rim
        canvas.drawCircle(cx, cy, r, facePaint)
        rimPaint.strokeWidth = r * 0.04f
        canvas.drawCircle(cx, cy, r, rimPaint)

        // Minute and hour tick marks
        for (i in 0 until 60) {
            val isHourMark = i % 5 == 0
            val len = if (isHourMark) r * 0.12f else r * 0.05f
            tickPaint.strokeWidth = if (isHourMark) r * 0.025f else r * 0.01f
            val a = Math.toRadians(i * 6.0)
            val outer = r * 0.92f
            canvas.drawLine(
                cx + (outer * sin(a)).toFloat(), cy - (outer * cos(a)).toFloat(),
                cx + ((outer - len) * sin(a)).toFloat(), cy - ((outer - len) * cos(a)).toFloat(),
                tickPaint
            )
        }

        // Numbers 1–12
        numberPaint.textSize = r * 0.17f
        val textOffset = (numberPaint.descent() + numberPaint.ascent()) / 2
        for (n in 1..12) {
            val a = Math.toRadians(n * 30.0)
            val nr = r * 0.66f
            canvas.drawText(
                n.toString(),
                cx + (nr * sin(a)).toFloat(),
                cy - (nr * cos(a)).toFloat() - textOffset,
                numberPaint
            )
        }

        // Hands
        val hourAngle = (hour % 12 + minute / 60f) * 30f
        val minuteAngle = (minute + second / 60f) * 6f
        val secondAngle = second * 6f

        hourPaint.strokeWidth = r * 0.06f
        minutePaint.strokeWidth = r * 0.04f
        secondPaint.strokeWidth = r * 0.015f

        drawHand(canvas, cx, cy, hourAngle, r * 0.48f, r * 0.08f, hourPaint)
        drawHand(canvas, cx, cy, minuteAngle, r * 0.72f, r * 0.1f, minutePaint)
        drawHand(canvas, cx, cy, secondAngle, r * 0.8f, r * 0.15f, secondPaint)

        canvas.drawCircle(cx, cy, r * 0.05f, centerPaint)
    }

    private fun drawHand(
        canvas: Canvas, cx: Float, cy: Float,
        angleDeg: Float, length: Float, tail: Float, paint: Paint
    ) {
        val a = Math.toRadians(angleDeg.toDouble())
        val s = sin(a).toFloat()
        val c = cos(a).toFloat()
        canvas.drawLine(cx - tail * s, cy + tail * c, cx + length * s, cy - length * c, paint)
    }
}
