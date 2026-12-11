package com.example.clock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Analog clock face with a smoothly sweeping second hand. */
class ClockView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val dim = 0xFF8B93A1.toInt()
    private val fg = 0xFFE8EAED.toInt()
    private val accent = 0xFF4F9DFF.toInt()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    override fun onMeasure(w: Int, h: Int) {
        val size = min(MeasureSpec.getSize(w), MeasureSpec.getSize(h))
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        val c = width / 2f
        val r = c - 8f
        paint.style = Paint.Style.STROKE
        paint.color = dim; paint.strokeWidth = 6f
        canvas.drawCircle(c, c, r, paint)

        for (i in 0 until 60) {
            val big = i % 5 == 0
            paint.color = if (big) fg else dim
            paint.strokeWidth = if (big) 5f else 2f
            val a = i * Math.PI / 30
            val r1 = r - 14f
            val r2 = r - if (big) 40f else 26f
            canvas.drawLine(
                c + (sin(a) * r1).toFloat(), c - (cos(a) * r1).toFloat(),
                c + (sin(a) * r2).toFloat(), c - (cos(a) * r2).toFloat(), paint
            )
        }

        val now = Calendar.getInstance()
        val sec = now.get(Calendar.SECOND) + now.get(Calendar.MILLISECOND) / 1000f
        val mins = now.get(Calendar.MINUTE) + sec / 60f
        val hour = (now.get(Calendar.HOUR) % 12) + mins / 60f
        hand(canvas, c, hour / 12f, r * 0.5f, 12f, fg)
        hand(canvas, c, mins / 60f, r * 0.75f, 8f, fg)
        hand(canvas, c, sec / 60f, r * 0.82f, 3f, accent)

        paint.style = Paint.Style.FILL
        paint.color = accent
        canvas.drawCircle(c, c, 11f, paint)

        postInvalidateOnAnimation()
    }

    private fun hand(canvas: Canvas, c: Float, frac: Float, len: Float, w: Float, color: Int) {
        val a = frac * 2 * Math.PI
        paint.color = color; paint.strokeWidth = w; paint.style = Paint.Style.STROKE
        canvas.drawLine(
            c - (sin(a) * len * 0.12).toFloat(), c + (cos(a) * len * 0.12).toFloat(),
            c + (sin(a) * len).toFloat(), c - (cos(a) * len).toFloat(), paint
        )
    }
}
