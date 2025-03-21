package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.CancelOrderReasonItemBinding
import com.qurtas.b2b.dataclass.ReturnOrderReasonListResponse
import com.qurtas.b2b.utils.SharedPreference

class ReturnOderReasonAdapter(
    private val returnOderReasonList: List<ReturnOrderReasonListResponse.Data>,
    private val onReasonSelection: (reasonId: Int, reasonName: String) -> Unit
) : RecyclerView.Adapter<ReturnOderReasonAdapter.ViewHolder>() {

    private var selectedPosition = -1

    inner class ViewHolder(val binding: CancelOrderReasonItemBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CancelOrderReasonItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }


    override fun getItemCount(): Int = returnOderReasonList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = returnOderReasonList[position]
        val context = holder.binding.root.context

        holder.binding.apply {
            reasonName.text =
                if (SharedPreference.get(context).selectedLanguage == "ar") item.ename_ar else item.name_en

            reasonName.isChecked = (selectedPosition == position)

            reasonName.setOnClickListener {
                val prevPosition = selectedPosition
                selectedPosition = position
                if (prevPosition != selectedPosition) {
                    notifyItemChanged(prevPosition)
                }
                notifyItemChanged(selectedPosition)
                onReasonSelection(item.id, reasonName.text.toString())
            }

        }

    }


}
