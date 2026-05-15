package com.example.gandha_siri.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class GrowthGraphView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(111, 67, 40)
        strokeWidth = 3f
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(47, 93, 58)
        strokeWidth = 6f
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(46, 27, 18)
        textSize = 30f
    }

    private var ageYears: Int = 0
    private var girthCm: Float = 30f

    fun setGrowth(ageYears: Int, girthCm: Float) {
        this.ageYears = ageYears.coerceAtLeast(0)
        this.girthCm = girthCm.coerceAtLeast(1f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = 54f
        val right = width - 28f
        val top = 28f
        val bottom = height - 46f
        val maxGirth = max(120f, girthCm + 20f)
        val years = max(5, ageYears)

        canvas.drawText("Growth Tracker", left, top + 4f, textPaint)
        canvas.drawLine(left, bottom, right, bottom, axisPaint)
        canvas.drawLine(left, top + 22f, left, bottom, axisPaint)

        var previousX = left
        var previousY = bottom
        for (year in 0..years) {
            val progress = year / years.toFloat()
            val estimatedGirth = (girthCm * progress).coerceAtLeast(2f)
            val x = left + (right - left) * progress
            val y = bottom - ((bottom - top - 28f) * (estimatedGirth / maxGirth))
            if (year > 0) {
                canvas.drawLine(previousX, previousY, x, y, linePaint)
            }
            previousX = x
            previousY = y
        }

        canvas.drawText("${ageYears}y", right - 58f, bottom + 34f, textPaint)
        canvas.drawText("${girthCm.toInt()}cm", left + 10f, top + 44f, textPaint)
    }
}
