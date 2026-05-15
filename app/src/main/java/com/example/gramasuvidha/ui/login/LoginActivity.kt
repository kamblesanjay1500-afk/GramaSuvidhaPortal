package com.example.gramasuvidha.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.gramasuvidha.MainActivity
import com.example.gramasuvidha.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase removed. Automatically skip to MainActivity if needed or handle locally.
        
        binding.sendOtpButton.setOnClickListener { 
            binding.otpLayout.visibility = View.VISIBLE
            binding.verifyButton.visibility = View.VISIBLE
            binding.sendOtpButton.visibility = View.GONE
        }
        
        binding.verifyButton.setOnClickListener { 
            startMainActivity()
        }
    }

    private fun startMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
