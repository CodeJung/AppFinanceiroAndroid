package com.example.appfinanceiroaula

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.appfinanceiroaula.databinding.ActivityTransferBinding

class TransferActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransferBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransferBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BankRepository.init(this)
        updateBalanceDisplay()

        binding.backBtn.setOnClickListener { finishWithAnimation() }

        binding.btnConfirm.setOnClickListener {
            val recipient = binding.etRecipient.text.toString().trim()
            if (recipient.isEmpty()) {
                binding.etRecipient.error = "Informe o destinatário"
                return@setOnClickListener
            }
            val amountStr = binding.etAmount.text.toString().replace(",", ".")
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Informe um valor válido"
                return@setOnClickListener
            }
            if (amount > BankRepository.balance) {
                Toast.makeText(this, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showConfirmationDialog(recipient, amount)
        }
    }

    private fun showConfirmationDialog(recipient: String, amount: Double) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Pix")
            .setMessage("Enviar ${BankRepository.formatCurrency(amount)} para $recipient?")
            .setPositiveButton("Confirmar") { _, _ ->
                val success = BankRepository.transfer(recipient, amount)
                if (success) {
                    Toast.makeText(this, "Pix enviado com sucesso!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finishWithAnimation()
                } else {
                    Toast.makeText(this, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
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
