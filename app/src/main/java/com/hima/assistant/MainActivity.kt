package com.hima.assistant

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : Activity() {


private lateinit var status: TextView
private lateinit var message: TextView
private var tts: TextToSpeech? = null


private val wakeReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        status.text = "HEY JARVIS DETECTED"
        listen()
    }
}
    private val activityScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-4-hydrogen")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

val filter = android.content.IntentFilter(
    "com.hima.assistant.WAKE_DETECTED"
)

if (Build.VERSION.SDK_INT >= 33) {
    registerReceiver(wakeReceiver, filter, RECEIVER_NOT_EXPORTED)
} else {
    registerReceiver(wakeReceiver, filter)

}
        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())

         val cyan = Color.rgb(0, 230, 255)
        val white = Color.WHITE

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(24, 30, 24, 30)
        layout.setBackgroundColor(Color.rgb(5, 12, 30))

        fun makeText(value: String, size: Float, color: Int): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
            }
        }

        val heading = makeText("H I M A   A I", 30f, cyan)
        heading.typeface = Typeface.DEFAULT_BOLD

        status = makeText("SYSTEM READY", 14f, cyan)
        val orb = makeText("◉", 110f, cyan)

        message = makeText(
            "Hello! Main HIMA AI hoon.\nMujhse baat karne ke liye button dabao.",
            16f,
            white
        )

        val button = Button(this)
        button.text = "TALK TO HIMA"
        button.setTextColor(Color.BLACK)
        button.background = GradientDrawable().apply {
            setColor(cyan)
            cornerRadius = 30f
        }

        button.setOnClickListener {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(Manifest.permission.RECORD_AUDIO), 101
                )
            } else {
                val wakeIntent = Intent(this, HimaWakeService::class.java)
                startForegroundService(wakeIntent)
                listen()
            }
        }

        layout.addView(heading)
        layout.addView(status)
        layout.addView(orb)
        layout.addView(message)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 65
        )
        params.setMargins(10, 25, 10, 20)
        layout.addView(button, params)

        setContentView(layout)
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "HIMA ko kuch bolo")

        try {
            status.text = "LISTENING..."
            startActivityForResult(intent, 102)
        } catch (e: Exception) {
            status.text = "VOICE SERVICE NOT AVAILABLE"
            message.text = "Voice recognition service nahi mil rahi."
        }
    }

    private fun askGemini(userText: String) {
        status.text = "GEMINI SOCH RAHA HAI..."

        activityScope.launch {
            try {
                val prompt = """
                    You are HIMA AI, a helpful voice assistant.
                    Reply naturally and briefly in the same language
                    the user speaks. Support Hindi, English and Odia.
                    User says: $userText
                """.trimIndent()

                val response = model.generateContent(prompt)
                val answer = response.text
                    ?: "Mujhe abhi jawab nahi mila."

                message.text = answer
                status.text = "HIMA AI READY"

                tts?.speak(
                    answer,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "hima_reply"
                )

            } catch (e: Exception) {
                status.text = "GEMINI CONNECTION ERROR"
                message.text =
                    "Gemini se connect nahi ho paya.\n${e.localizedMessage}"
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            val wakeIntent = Intent(this, HimaWakeService::class.java)
            startForegroundService(wakeIntent)

        } else {
            status.text = "MICROPHONE PERMISSION REQUIRED"
        }
    }

override fun onActivityResult(
    requestCode: Int,
    resultCode: Int,
    data: Intent?
) {
    super.onActivityResult(requestCode, resultCode, data)

    if (requestCode == 102 && resultCode == RESULT_OK) {
        val results = data?.getStringArrayListExtra(
            RecognizerIntent.EXTRA_RESULTS
        )
        val spokenText = results?.firstOrNull()

        if (spokenText != null) {
            message.text = "Tumne kaha:\n$spokenText"
            askGemini(spokenText)
        } else {
            status.text = "VOICE NOT RECEIVED"
        }
    }

       if (requestCode == 102) {
        startForegroundService(
            Intent(this, HimaWakeService::class.java)
        )
    }
}

override fun onDestroy() {
    unregisterReceiver(wakeReceiver)
    activityScope.cancel()
    tts?.shutdown()
    super.onDestroy()
}
    }
