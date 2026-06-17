package com.example.appfinanceiroaula

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appfinanceiroaula.databinding.ViewholderTransactionBinding

class TransactionAdapter(private var items: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ViewholderTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tx = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            txtTitle.text = tx.title
            txtDate.text = tx.date
            if (tx.type == TransactionType.INCOME) {
                txtAmount.text = "+ ${BankRepository.formatCurrency(tx.amount)}"
                txtAmount.setTextColor(ContextCompat.getColor(ctx, R.color.green))
            } else {
                txtAmount.text = "- ${BankRepository.formatCurrency(tx.amount)}"
                txtAmount.setTextColor(ContextCompat.getColor(ctx, R.color.red))
            }
            imgIcon.setImageResource(getCategoryIcon(tx.category))
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Transaction>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun getCategoryIcon(category: TransactionCategory): Int = when (category) {
        TransactionCategory.SALARY -> R.drawable.renda
        TransactionCategory.INVESTMENT -> R.drawable.renda
        TransactionCategory.BILL -> R.drawable.despesas
        TransactionCategory.SHOPPING -> R.drawable.shopping_cart
        TransactionCategory.FOOD -> R.drawable.shopping_cart
        TransactionCategory.TRANSFER -> R.drawable.shopping_cart
        TransactionCategory.OTHER -> R.drawable.shopping_cart
    }
}
