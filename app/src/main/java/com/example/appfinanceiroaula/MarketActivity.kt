package com.example.appfinanceiroaula

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfinanceiroaula.databinding.ActivityMarketBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MarketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMarketBinding
    private lateinit var adapter: CurrencyAdapter

    companion object {
        private const val API_URL =
            "https://economia.awesomeapi.com.br/json/last/USD-BRL,EUR-BRL,BTC-BRL,GBP-BRL"

        private val CURRENCY_NAMES = mapOf(
            "USD" to "Dólar Americano",
            "EUR" to "Euro",
            "BTC" to "Bitcoin",
            "GBP" to "Libra Esterlina"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener { finishWithAnimation() }

        adapter = CurrencyAdapter(emptyList())
        binding.viewMarket.layoutManager = LinearLayoutManager(this)
        binding.viewMarket.adapter = adapter

        binding.tvMarketError.setOnClickListener { loadRates() }

        loadRates()
    }

    private fun loadRates() {
        binding.progressMarket.visibility = View.VISIBLE
        binding.tvMarketError.visibility = View.GONE
        binding.viewMarket.visibility = View.GONE

        Thread {
            try {
                val rates = fetchRates()
                runOnUiThread {
                    binding.progressMarket.visibility = View.GONE
                    binding.viewMarket.visibility = View.VISIBLE
                    adapter.updateList(rates)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    binding.progressMarket.visibility = View.GONE
                    binding.tvMarketError.visibility = View.VISIBLE
                }
            }
        }.start()
    }

    private fun fetchRates(): List<CurrencyRate> {
        val connection = URL(API_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        try {
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val obj = JSONObject(json)
            return obj.keys().asSequence().map { key ->
                val item = obj.getJSONObject(key)
                val code = item.getString("code")
                CurrencyRate(
                    code = code,
                    name = CURRENCY_NAMES[code] ?: item.getString("name"),
                    bid = item.getString("bid").toDouble(),
                    pctChange = item.getString("pctChange").toDouble()
                )
            }.toList()
        } finally {
            connection.disconnect()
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
