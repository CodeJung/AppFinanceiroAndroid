package com.example.appfinanceiroaula

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appfinanceiroaula.databinding.ViewholderCurrencyBinding
import java.util.Locale

class CurrencyAdapter(private var items: List<CurrencyRate>) :
    RecyclerView.Adapter<CurrencyAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ViewholderCurrencyBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCurrencyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val rate = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            txtCode.text = rate.code
            txtName.text = rate.name
            txtValue.text = BankRepository.formatCurrency(rate.bid)

            val sign = if (rate.pctChange >= 0) "+" else ""
            txtChange.text = "$sign${String.format(Locale("pt", "BR"), "%.2f", rate.pctChange)}%"
            val color = if (rate.pctChange >= 0) R.color.green else R.color.red
            txtChange.setTextColor(ContextCompat.getColor(ctx, color))
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<CurrencyRate>) {
        items = newItems
        notifyDataSetChanged()
    }
}
