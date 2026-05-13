package com.example.vidyavahini.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class RouteProgressView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        strokeWidth = 4f
    }

    private val activeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D9488")
        strokeWidth = 4f
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
    }

    private val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D9488")
    }

    private val currentDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F766E")
    }

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#220D9488")
    }

    private val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 36f
        textAlign = Paint.Align.LEFT
    }

    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        textSize = 28f
        textAlign = Paint.Align.LEFT
    }

    private val currentNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F766E")
        textSize = 36f
        textAlign = Paint.Align.LEFT
        isFakeBoldText = true
    }

    private var stops: List<String> = emptyList()
    private var currentStopIndex: Int = -1

    fun setRouteData(stops: List<String>, currentStopIndex: Int) {
        this.stops = stops
        this.currentStopIndex = currentStopIndex
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val rowHeight = 120
        val totalHeight = if (stops.isNotEmpty()) stops.size * rowHeight else 200
        setMeasuredDimension(width, totalHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (stops.isEmpty()) return

        val leftMargin = 60f
        val textLeft = leftMargin + 50f
        val rowHeight = height.toFloat() / stops.size

        for (i in stops.indices) {
            val cy = rowHeight * i + rowHeight / 2f

            // Draw line to next stop
            if (i < stops.size - 1) {
                val nextCy = rowHeight * (i + 1) + rowHeight / 2f
                val paint = if (i < currentStopIndex) activeLinePaint else linePaint
                canvas.drawLine(leftMargin, cy, leftMargin, nextCy, paint)
            }

            // Draw dot
            when {
                i == currentStopIndex -> {
                    canvas.drawCircle(leftMargin, cy, 20f, haloPaint)
                    canvas.drawCircle(leftMargin, cy, 12f, currentDotPaint)
                    canvas.drawText(stops[i], textLeft, cy + 5f, currentNamePaint)
                    canvas.drawText("Bus is here", textLeft, cy + 35f, subPaint)
                }
                i < currentStopIndex -> {
                    canvas.drawCircle(leftMargin, cy, 8f, activeDotPaint)
                    canvas.drawText(stops[i], textLeft, cy + 5f, namePaint)
                    canvas.drawText("Passed", textLeft, cy + 35f, subPaint)
                }
                else -> {
                    canvas.drawCircle(leftMargin, cy, 6f, dotPaint)
                    canvas.drawText(stops[i], textLeft, cy + 5f, namePaint)
                    canvas.drawText("Upcoming", textLeft, cy + 35f, subPaint)
                }
            }
        }
    }
}
