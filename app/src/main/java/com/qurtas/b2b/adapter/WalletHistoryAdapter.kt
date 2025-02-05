package com.qurtas.b2b.adapter

import android.os.Build
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.WalletHistoryItemBinding
import com.qurtas.b2b.dataclass.WalletTransactionResponse
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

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

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transactionItem = transactionsList[position]
        holder.binding.apply {
            tvTransactionId.text = transactionItem.transactionid
            tvOrderId.text = transactionItem.online_transactionid
            tvAmount.text = transactionItem.credit
            tvDateTime.text = formatDate(transactionItem.created_at)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDate(dateStr: String): String {
        val dateTime = OffsetDateTime.parse(dateStr).toLocalDateTime()
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm a")
        return dateTime.format(formatter)
    }

}
