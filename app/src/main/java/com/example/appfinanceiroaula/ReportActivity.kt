package com.example.appfinanceiroaula

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfinanceiroaula.databinding.ActivityReportBinding

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BankRepository.init(this)

        binding.backBtn.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        setupDashboard()
        setupRecyclerView()
        animateProgressBar()
    }

    private fun setupDashboard() {
        val totalIncome = BankRepository.getTotalIncome()
        val totalExpense = BankRepository.getTotalExpense()

        binding.textView11.text = BankRepository.formatCurrency(totalExpense)
        binding.tvIncome.text = "+ ${BankRepository.formatCurrency(totalIncome)}"
        binding.tvSavings.text = BankRepository.formatCurrency(BankRepository.balance)
    }

    private fun setupRecyclerView() {
        val adapter = TransactionAdapter(BankRepository.transactions)
        binding.viewRecent.layoutManager = LinearLayoutManager(this)
        binding.viewRecent.adapter = adapter
    }

    private fun animateProgressBar() {
        val percent = BankRepository.getSpendingPercent()
        binding.circularProgressBar.progress = 0f
        binding.circularProgressBar.setProgressWithAnimation(percent, 1200)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
