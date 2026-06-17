package com.example.appfinanceiroaula

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.appfinanceiroaula.databinding.ActivityDepositBinding

class DepositActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDepositBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepositBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BankRepository.init(this)
        updateBalanceDisplay()

        binding.backBtn.setOnClickListener { finishWithAnimation() }
        binding.btn50.setOnClickListener { setAmount(50.0) }
        binding.btn100.setOnClickListener { setAmount(100.0) }
        binding.btn500.setOnClickListener { setAmount(500.0) }

        binding.btnConfirm.setOnClickListener {
            val amountStr = binding.etAmount.text.toString().replace(",", ".")
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Informe um valor válido"
                return@setOnClickListener
            }
            val description = binding.etDescription.text.toString()
                .ifBlank { "Depósito" }
            BankRepository.deposit(amount, description)
            Toast.makeText(this, "Depósito de ${BankRepository.formatCurrency(amount)} realizado!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finishWithAnimation()
        }
    }

    private fun setAmount(value: Double) {
        binding.etAmount.setText(value.toString())
    }

    private fun updateBalanceDisplay() {
        binding.tvCurrentBalance.text = BankRepository.formatCurrency(BankRepository.balance)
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
