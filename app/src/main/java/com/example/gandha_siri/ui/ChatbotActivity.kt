package com.example.gandha_siri.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.gandha_siri.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ChatbotActivity : AppCompatActivity() {

    private lateinit var chatLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbot)

        val queryInput = findViewById<TextInputEditText>(R.id.chatQueryInput)
        val sendButton = findViewById<MaterialButton>(R.id.chatSendButton)
        chatLog = findViewById(R.id.chatLog)

        chatLog.text = getString(R.string.chatbot_welcome)
        sendButton.setOnClickListener {
            val query = queryInput.text?.toString()?.trim().orEmpty()
            if (query.isBlank()) return@setOnClickListener
            appendMessage(getString(R.string.chat_user_prefix, query))
            appendMessage(getString(R.string.chat_bot_prefix, answerFor(query)))
            queryInput.setText("")
        }
    }

    private fun appendMessage(message: String) {
        chatLog.append("\n\n$message")
    }

    private fun answerFor(query: String): String {
        val lower = query.lowercase()
        return when {
            "legal" in lower || "harvest" in lower || "permission" in lower ->
                getString(R.string.chat_answer_legal)
            "theft" in lower || "security" in lower || "protect" in lower ->
                getString(R.string.chat_answer_security)
            "girth" in lower || "maturity" in lower || "heartwood" in lower ->
                getString(R.string.chat_answer_maturity)
            "water" in lower || "soil" in lower || "farm" in lower ->
                getString(R.string.chat_answer_farming)
            else -> getString(R.string.chat_answer_default)
        }
    }
}
