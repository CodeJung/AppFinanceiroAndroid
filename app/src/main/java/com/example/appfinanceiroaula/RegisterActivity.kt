package com.example.appfinanceiroaula

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.appfinanceiroaula.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AuthRepository.init(this)

        binding.backBtn.setOnClickListener { finishWithAnimation() }

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            when {
                username.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(this, "Preencha usuário e senha", Toast.LENGTH_SHORT).show()
                }
                password.length < 4 -> {
                    Toast.makeText(this, "A senha deve ter no mínimo 4 caracteres", Toast.LENGTH_SHORT).show()
                }
                password != confirmPassword -> {
                    Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    AuthRepository.register(username, password)
                    Toast.makeText(this, "Conta criada com sucesso! Faça login.", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finishWithAnimation()
                }
            }
        }
    }

    private fun finishWithAnimation() {
        finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
