package com.ffhs.ffpanel

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout

class PanelView(context: Context) : LinearLayout(context) {

    private val macroEngine = MacroEngine(context)
    private var rapidFireOn = false
    private var crouchSpamOn = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onFinishInflate() {
        super.onFinishInflate()
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#CC1A1A2E"))
        val pad = (resources.displayMetrics.density * 8).toInt()
        setPadding(pad, pad, pad, pad)

        val title = android.widget.TextView(context).apply {
            text = "⚡ FF Panel"
            setTextColor(Color.parseColor("#FF4444"))
            textSize = 14f
        }
        addView(title)

        val btnRapid = makeButton("Rapid Fire: OFF")
        btnRapid.setOnClickListener {
            rapidFireOn = !rapidFireOn
            btnRapid.text = if (rapidFireOn) {
                macroEngine.startRapidFire(); "Rapid Fire: ON"
            } else {
                macroEngine.stopRapidFire(); "Rapid Fire: OFF"
            }
        }
        addView(btnRapid)

        val btnCrouch = makeButton("Crouch Spam: OFF")
        btnCrouch.setOnClickListener {
            crouchSpamOn = !crouchSpamOn
            btnCrouch.text = if (crouchSpamOn) {
                macroEngine.startCrouchSpam(); "Crouch Spam: ON"
            } else {
                macroEngine.stopCrouchSpam(); "Crouch Spam: OFF"
            }
        }
        addView(btnCrouch)

        val btnHide = makeButton("Fechar Painel")
        btnHide.setOnClickListener {
            visibility = GONE
        }
        addView(btnHide)

        // Arrastar o painel com o dedo
        setOnTouchListener { v, event ->
            var params = layoutParams as? WindowManager.LayoutParams
            if (params == null) {
                params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                }
                v.layoutParams = params
            }

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> true
                MotionEvent.ACTION_MOVE -> {
                    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                    params.x = event.rawX.toInt() - v.width / 2
                    params.y = event.rawY.toInt() - v.height / 2
                    wm.updateViewLayout(v, params)
                    true
                }
                else -> false
            }
        }
    }

    private fun makeButton(label: String): Button {
        return Button(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 12f
            setBackgroundColor(Color.parseColor("#FF4444"))
            val m = (resources.displayMetrics.density * 4).toInt()
            setPadding(m, m, m, m)
            layoutParams = MarginLayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, m, 0, 0)
            }
        }
    }
}
