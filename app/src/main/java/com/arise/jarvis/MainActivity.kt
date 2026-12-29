package com.arise.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var responseText: TextView
    private lateinit var statusText: TextView
    private lateinit var commandInput: EditText
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private val audioRequest = 401
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        responseText = findViewById(R.id.responseText)
        statusText = findViewById(R.id.statusText)
        commandInput = findViewById(R.id.commandInput)
        tts = TextToSpeech(this, this)
        findViewById<Button>(R.id.voiceButton).setOnClickListener { startVoiceInput() }
        findViewById<Button>(R.id.sendButton).setOnClickListener {
            val command = commandInput.text.toString().trim()
            if (command.isNotEmpty()) handleCommand(command)
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) statusText.text = "VOICE SERVICE UNAVAILABLE — TYPED COMMANDS READY"
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) tts.language = Locale.getDefault()
    }

    private fun startVoiceInput() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), audioRequest)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("Speech recognition is unavailable. You can type commands instead.")
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { speech ->
            speech.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { statusText.text = "LISTENING..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { statusText.text = "PROCESSING..." }
                override fun onError(error: Int) { statusText.text = "VOICE READY"; reply("I couldn't catch that. Please try again.") }
                override fun onResults(results: Bundle?) {
                    statusText.text = "COMMAND RECEIVED"
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) { commandInput.setText(spoken); handleCommand(spoken) }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS")
        }
        recognizer?.startListening(intent)
    }

    private fun handleCommand(raw: String) {
        val command = raw.trim()
        val lower = command.lowercase(Locale.getDefault())
        responseText.text = "YOU: $command\n\nJARVIS: Analysing request..."
        when {
            listOf("pay ", "send money", "transfer money", "delete ", "send message", "send email").any { lower.contains(it) } ->
                reply("For your security, I won't automate payments, transfers, sending messages or deleting files in this starter. Please complete and verify those actions yourself.")
            lower.startsWith("open ") -> openApp(lower.removePrefix("open ").trim())
            lower.startsWith("search ") || lower.startsWith("google ") -> {
                val query = command.substringAfter(' ').trim()
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(query))))
                reply("Opening a web search for $query.")
            }
            lower.contains("what time") || lower == "time" ->
                reply("The time is " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date()))
            lower == "help" || lower.contains("what can you do") ->
                reply("I can open selected apps, search the web, tell the time, and respond to voice or typed commands.")
            else -> reply(AIManager.localFallback(command))
        }
    }

    private fun openApp(name: String) {
        val pkg = when {
            name.contains("youtube") -> "com.google.android.youtube"
            name.contains("chrome") -> "com.android.chrome"
            name.contains("settings") -> "com.android.settings"
            name.contains("whatsapp") -> "com.whatsapp"
            name.contains("camera") -> "com.android.camera"
            name.contains("phone") || name.contains("dialer") -> "com.google.android.dialer"
            else -> null
        }
        val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
        if (launch != null) { startActivity(launch); reply("Opening $name.") }
        else reply("I couldn't find $name. It may not be installed or supported yet.")
    }

    private fun reply(message: String) {
        responseText.text = "JARVIS: $message"
        if (ttsReady) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "arise_reply")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == audioRequest && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startVoiceInput()
        else if (requestCode == audioRequest) Toast.makeText(this, "Microphone permission is needed for voice input.", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        recognizer?.destroy()
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
