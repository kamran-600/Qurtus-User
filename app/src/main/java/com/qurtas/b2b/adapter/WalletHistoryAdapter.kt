package com.qurtas.b2b.adapter

import android.os.Build
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.R
import com.qurtas.b2b.databinding.WalletHistoryItemBinding
import com.qurtas.b2b.dataclass.WalletTransactionResponse
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

class WalletHistoryAdapter(private val transactionsList: List<WalletTransactionResponse.Data.AllTransaction>) :
    RecyclerView.Adapter<WalletHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: WalletHistoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            WalletHistoryItemBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return transactionsList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transactionItem = transactionsList[position]
        holder.binding.apply {
            if (transactionItem.credit != "0") {
                tvDebit.text = "CREDIT"
                tvAmount.text = transactionItem.credit + " د.ع"
                tvDebit.setTextColor(android.graphics.Color.parseColor("#11A709"))
                tvDebit.setCompoundDrawablesWithIntrinsicBounds(R.drawable.credit_ic, 0, 0, 0)
            } else if ((transactionItem.debit != "0")) {
                tvDebit.text = "DEBIT"
                tvAmount.text = transactionItem.debit + " د.ع"
                tvDebit.setTextColor(android.graphics.Color.parseColor("#F93B29"))
                tvDebit.setCompoundDrawablesWithIntrinsicBounds(R.drawable.debit_ic, 0, 0, 0)
            }



            tvTransactionId.text = rand(11111111, 99999999).toString()
            tvOrderId.text = "Order ID: " + transactionItem.transactionid

            tvDateTime.text = formatDate(transactionItem.created_at)
        }
    }


    private fun formatDate(dateStr: String): String {
        val dateTime = OffsetDateTime.parse(dateStr)
        val localDateTime = dateTime.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm a", Locale.ENGLISH)
        return localDateTime.format(formatter)
    }


    fun rand(from: Int, to: Int): Int {
        return Random.nextInt(to - from) + from
    }


}
