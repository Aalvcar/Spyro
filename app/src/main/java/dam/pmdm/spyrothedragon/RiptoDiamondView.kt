package dam.pmdm.spyrothedragon

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class RiptoDiamondView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.CYAN
    }

    private var alphaValue = 0.5f
    private var scaleValue = 1f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1500
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        addUpdateListener {
            alphaValue = it.animatedValue as Float
            scaleValue = 1f + 0.2f * alphaValue
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = 50f * scaleValue

        paint.color = Color.CYAN
        paint.alpha = (alphaValue * 255).toInt()
        canvas.drawCircle(cx, cy, radius, paint)
    }

    fun startAnimation() = animator.start()
    fun stopAnimation() = animator.cancel()
}