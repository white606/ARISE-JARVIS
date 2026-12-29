package com.arise.jarvis.ai

object AIManager {
    fun localFallback(prompt: String): String =
        "I can handle basic phone commands right now. An AI provider needs to be configured for this question. You said: \"$prompt\""
}
