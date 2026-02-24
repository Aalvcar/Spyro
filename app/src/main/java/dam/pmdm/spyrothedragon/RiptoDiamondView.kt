package dam.pmdm.spyrothedragon

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class RiptoDiamondView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.RED
    }

    private var progress = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 400          // velocidad de expansión
        repeatCount = 5         // veces que se repite
        repeatMode = ValueAnimator.RESTART

        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f

        val maxRadius = width.coerceAtMost(height) / 2f
        val radius = maxRadius * progress

        paint.alpha = ((1f - progress) * 255).toInt()

        canvas.drawCircle(cx, cy, radius, paint)
    }

    fun startAnimation() {
        animator.start()
    }

    fun stopAnimation() {
        animator.cancel()
    }
}