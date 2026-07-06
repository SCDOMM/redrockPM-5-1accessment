package com.example.xiwangnotepad.utils

import android.animation.Animator
import android.animation.ObjectAnimator
import android.animation.TypeEvaluator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator

/**   
 * 包名称： com.example.xiwangnotepad.utils
 * 类名称：AnimUtil
 * 类描述：TODO
 * 创建人：韦西波
 * 创建时间：2026-07-04 22:20
 *
 */

data class ObjectPoint(
    var x: Float = 0f,
    var y: Float = 0f
)
class PointEvaluator(private val vx: Float, private val gravity: Float,private val duration:Long) : TypeEvaluator<ObjectPoint> {
    private val tempObjectPoint = ObjectPoint()
    override fun evaluate(
        fraction: Float,
        startValue: ObjectPoint,
        endValue: ObjectPoint
    ): ObjectPoint {
        val t = fraction * duration / 1000f
        tempObjectPoint.x = startValue.x + vx * t
        tempObjectPoint.y = startValue.y + 0.5f * gravity * t * t
        return tempObjectPoint
    }
}
fun acquireAnimator1(view: View): Animator{
    val animator1 = ValueAnimator.ofObject(
        PointEvaluator(40f, 10f, 10000L),
        ObjectPoint(0f, 0f),
        ObjectPoint(0f, 0f)
    ).apply {
        duration = 1000
        addUpdateListener { animation ->
            val currentPoint = animation.animatedValue as ObjectPoint
            view.translationX = currentPoint.x
            view.translationY = currentPoint.y
        }
    }
    return animator1
}
fun acquireAnimator2(view: View): Animator{
    val curRotationX =view.rotationX
    val animator2 = ObjectAnimator.ofFloat(
        view,
        "rotationX",
        curRotationX,
        0f,
        360f
    ).apply {
        duration = 1000
        interpolator= AccelerateInterpolator()
    }
    return animator2
}


