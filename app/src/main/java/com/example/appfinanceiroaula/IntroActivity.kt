package com.example.appfinanceiroaula

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.appfinanceiroaula.databinding.ActivityIntroBinding

class IntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntroBinding

    private val registerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            binding.etUsername.setText(AuthRepository.getUsername())
            binding.etPassword.text = null
            binding.tvError.visibility = View.INVISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BankRepository.init(this)
        AuthRepository.init(this)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.imageView.startAnimation(fadeIn)
        binding.textView.startAnimation(fadeIn)
        binding.startBtn.startAnimation(fadeIn)

        binding.startBtn.setOnClickListener {
            attemptLogin()
        }

        binding.tvCreateAccount.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            registerLauncher.launch(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun attemptLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()

        val errorMessage = when {
            username.isEmpty() || password.isEmpty() -> "Preencha usuário e senha"
            !AuthRepository.hasAccount() -> "Nenhuma conta cadastrada. Crie uma conta."
            !AuthRepository.login(username, password) -> "Usuário ou senha inválidos"
            else -> null
        }

        if (errorMessage != null) {
            binding.tvError.text = errorMessage
            binding.tvError.visibility = View.VISIBLE
            return
        }

        binding.tvError.visibility = View.INVISIBLE
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
