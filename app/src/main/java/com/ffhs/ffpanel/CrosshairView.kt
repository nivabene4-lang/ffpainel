package com.ffhs.ffpanel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class CrosshairView(context: Context) : View(context) {

    private val paint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }

    private val dotPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val gap = 22f
        val len = 34f

        // Linhas da mira (4 direções com vão no meio)
        canvas.drawLine(cx, cy - gap - len, cx, cy - gap, paint)
        canvas.drawLine(cx, cy + gap, cx, cy + gap + len, paint)
        canvas.drawLine(cx - gap - len, cy, cx - gap, cy, paint)
        canvas.drawLine(cx + gap, cy, cx + gap + len, cy, paint)

        // Ponto central
        canvas.drawCircle(cx, cy, 3f, dotPaint)

        // Círculo externo
        canvas.drawCircle(cx, cy, 60f, paint)
    }
}
