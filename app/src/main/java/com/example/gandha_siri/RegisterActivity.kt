package com.example.gandha_siri

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gandha_siri.auth.AuthManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val nameInput = findViewById<TextInputEditText>(R.id.nameInput)
        val phoneInput = findViewById<TextInputEditText>(R.id.phoneInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)
        val registerButton = findViewById<MaterialButton>(R.id.registerButton)
        val loginButton = findViewById<MaterialButton>(R.id.openLoginButton)

        registerButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val phone = phoneInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()

            if (name.isBlank() || phone.isBlank() || password.length < 6) {
                Toast.makeText(this, R.string.auth_register_validation, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AuthManager.register(this, name, phone, password)
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }

        loginButton.setOnClickListener {
            finish()
        }
    }
}
