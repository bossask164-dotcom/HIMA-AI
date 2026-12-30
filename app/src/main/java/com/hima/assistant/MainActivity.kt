package com.hima.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private fun makeText(
        value: String,
        size: Float,
        color: Int
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cyan = Color.rgb(0, 230, 255)
        val white = Color.WHITE
        val background = Color.rgb(5, 12, 30)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(24, 30, 24, 30)
        layout.setBackgroundColor(background)

        val heading = makeText("H I M A   A I", 30f, cyan)
        heading.typeface = Typeface.DEFAULT_BOLD

        val subtitle = makeText(
            "YOUR PERSONAL AI ASSISTANT",
            12f,
            white
        )

        val status = makeText(
            "SYSTEM READY",
            14f,
            cyan
        )

        val orb = makeText("◉", 125f, cyan)
        orb.setPadding(0, 35, 0, 35)

        val assistantName = makeText(
            "HIMA",
            28f,
            white
        )
        assistantName.typeface = Typeface.DEFAULT_BOLD

        val message = makeText(
            "Hello! I am HIMA AI.\nYour assistant is ready.",
            16f,
            white
        )

        val startButton = Button(this)
        startButton.text = "START HIMA"
        startButton.setTextColor(Color.BLACK)
        startButton.background = GradientDrawable().apply {
            setColor(cyan)
            cornerRadius = 30f
        }

        startButton.setOnClickListener {
            status.text = "INTERFACE ACTIVE"
            message.text = "Hello! HIMA is ready.\nVoice features coming soon."
            startButton.text = "HIMA ACTIVE"
        }

        val footer = makeText(
            "AI ASSISTANT  •  VERSION 1.0",
            11f,
            cyan
        )

        layout.addView(heading)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(orb)
        layout.addView(assistantName)
        layout.addView(message)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            65
        )
        params.setMargins(10, 25, 10, 20)
        layout.addView(startButton, params)

        layout.addView(footer)

        setContentView(layout)
    }
}
