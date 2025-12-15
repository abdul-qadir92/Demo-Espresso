package com.example.espressoa11y

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.espressoa11y.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViews()
    }

    private fun setupViews() {
        binding.loginButton.setOnClickListener { handleLogin() }
    }

    private fun handleLogin() {
        val username = binding.usernameField.text?.toString()?.trim().orEmpty()
        val password = binding.passwordField.text?.toString().orEmpty()

        if (username == DEMO_USERNAME && password == DEMO_PASSWORD) {
            binding.errorText.text = ""
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            binding.errorText.text = getString(R.string.error_invalid_credentials, DEMO_USERNAME)
        }
    }

    companion object {
        const val DEMO_USERNAME = "demo@browserstack.com"
        const val DEMO_PASSWORD = "Password123"
    }
}


