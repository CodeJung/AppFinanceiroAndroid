package com.example.appfinanceiroaula

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfinanceiroaula.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TransactionAdapter
    private var balanceVisible = true

    private val depositLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) refreshDashboard()
    }

    private val transferLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) refreshDashboard()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BankRepository.init(this)
        setupRecyclerView()
        refreshDashboard()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(BankRepository.transactions.take(5))
        binding.view1.layoutManager = LinearLayoutManager(this)
        binding.view1.adapter = adapter
    }

    private fun refreshDashboard() {
        val balance = BankRepository.balance
        if (balanceVisible) {
            binding.tvBalance.text = BankRepository.formatCurrency(balance)
        }
        adapter.updateList(BankRepository.transactions.take(5))
    }

    private fun setupClickListeners() {
        binding.cardBtn.setOnClickListener {
            startReportActivity()
        }

        binding.btnViewAll.setOnClickListener {
            startReportActivity()
        }

        binding.btnDeposit.setOnClickListener {
            val intent = Intent(this, DepositActivity::class.java)
            depositLauncher.launch(intent)
            overridePendingTransition(R.anim.slide_in_bottom, R.anim.fade_out)
        }

        binding.btnWithdraw.setOnClickListener {
            showWithdrawDialog()
        }

        binding.btnPix.setOnClickListener {
            val intent = Intent(this, TransferActivity::class.java)
            transferLauncher.launch(intent)
            overridePendingTransition(R.anim.slide_in_bottom, R.anim.fade_out)
        }

        binding.btnStatement.setOnClickListener {
            startReportActivity()
        }

        binding.btnToggleBalance.setOnClickListener {
            balanceVisible = !balanceVisible
            if (balanceVisible) {
                binding.tvBalance.text = BankRepository.formatCurrency(BankRepository.balance)
                binding.btnToggleBalance.setImageResource(android.R.drawable.ic_menu_view)
            } else {
                binding.tvBalance.text = "••••••"
                binding.btnToggleBalance.setImageResource(android.R.drawable.ic_secure)
            }
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_wallet -> true
                R.id.nav_market -> {
                    val intent = Intent(this, MarketActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    false
                }
                R.id.nav_trade, R.id.nav_futures -> {
                    Toast.makeText(this, "Em breve disponível", Toast.LENGTH_SHORT).show()
                    false
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, "Android Studios Name\nConta: 8555-4", Toast.LENGTH_SHORT).show()
                    false
                }
                else -> false
            }
        }
    }

    private fun startReportActivity() {
        val intent = Intent(this, ReportActivity::class.java)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    private fun showWithdrawDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 0)
        }
        val input = EditText(this).apply {
            hint = "Valor (ex: 100.00)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(input)

        AlertDialog.Builder(this)
            .setTitle("Retirar dinheiro")
            .setMessage("Saldo: ${BankRepository.formatCurrency(BankRepository.balance)}")
            .setView(layout)
            .setPositiveButton("Confirmar") { _, _ ->
                val amount = input.text.toString().toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show()
                } else {
                    val success = BankRepository.withdraw(amount)
                    if (success) {
                        Toast.makeText(this, "Retirada de ${BankRepository.formatCurrency(amount)} realizada!", Toast.LENGTH_SHORT).show()
                        refreshDashboard()
                    } else {
                        Toast.makeText(this, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
