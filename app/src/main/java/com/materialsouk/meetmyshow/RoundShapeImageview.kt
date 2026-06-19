package com.materialsouk.meetmyshow

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

class RoundShapeImageview : AppCompatImageView {
    private var path: Path? = null
    private var radius = 18.0f
    private var rect = RectF()

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attributeSet: AttributeSet?) : super(context, attributeSet) {
        init()
    }

    constructor(context: Context, attributeSet: AttributeSet?, i: Int) : super(
        context,
        attributeSet,
        i
    ) {
        init()
    }

    private fun init() {
        path = Path()
    }

    override fun onDraw(canvas: Canvas) {
        rect.set(0.0f, 0.0f, width.toFloat(), height.toFloat())
        val path2 = path
        val f = radius
        path2?.let {
            it.reset()
            it.addRoundRect(rect, f, f, Path.Direction.CW)
            canvas.clipPath(it)
        }
        super.onDraw(canvas)
    }
}
