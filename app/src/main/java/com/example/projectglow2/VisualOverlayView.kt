package com.example.projectglow2

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.annotation.ColorInt
import kotlin.math.max
import kotlin.math.min

class VisualOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val tintPaint = Paint().apply {
        style = Paint.Style.FILL
    }

    private val rulerPaint = Paint().apply {
        style = Paint.Style.FILL
    }

    private var tintEnabled: Boolean = false

    @ColorInt
    private var tintColor: Int = 0x00000000
    private var tintAlpha: Int = 0 // 0..255

    private var rulerEnabled: Boolean = false
    private var rulerCenterY: Float = 0f
    private var rulerHeightPx: Float = 160f // adjust if you want

    fun setTint(@ColorInt color: Int, intensity01: Float) {
        tintEnabled = (intensity01 > 0f)
        tintColor = color
        tintAlpha = (255f * intensity01).toInt().coerceIn(0, 255)
        invalidate()
    }

    fun setRulerEnabled(enabled: Boolean) {
        rulerEnabled = enabled
        if (rulerCenterY == 0f) rulerCenterY = height / 2f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 1) Tint overlay
        if (tintEnabled) {
            // Apply alpha onto tint color
            val c = (tintAlpha shl 24) or (tintColor and 0x00FFFFFF)
            tintPaint.color = c
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), tintPaint)
        }

        // 2) Reading ruler (darken everything except a band)
        if (rulerEnabled) {
            val top = (rulerCenterY - rulerHeightPx / 2f).coerceIn(0f, height.toFloat())
            val bottom = (rulerCenterY + rulerHeightPx / 2f).coerceIn(0f, height.toFloat())

            // dark area above
            rulerPaint.color = 0x99000000.toInt()
            canvas.drawRect(0f, 0f, width.toFloat(), top, rulerPaint)
            // dark area below
            canvas.drawRect(0f, bottom, width.toFloat(), height.toFloat(), rulerPaint)

            // optional: add a subtle border on the band
            rulerPaint.color = 0x55FFFFFF
            canvas.drawRect(0f, top, width.toFloat(), top + 2f, rulerPaint)
            canvas.drawRect(0f, bottom - 2f, width.toFloat(), bottom, rulerPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!rulerEnabled) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE -> {
                rulerCenterY = event.y.coerceIn(0f, height.toFloat())
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}