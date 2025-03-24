package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.CancelOrderReasonItemBinding
import com.qurtas.b2b.dataclass.CancelOrReturnOrderReasonListResponse
import com.qurtas.b2b.utils.SharedPreference

class ReturnOderReasonAdapter(
    private val cancelOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>,
    private val returnOderReasonList: List<CancelOrReturnOrderReasonListResponse.Data>,
    private val onReasonSelection: (reasonId: Int, reasonName: String) -> Unit
) : RecyclerView.Adapter<ReturnOderReasonAdapter.ViewHolder>() {

    private var selectedPosition = -1
    val reasonList = cancelOderReasonList.ifEmpty { returnOderReasonList }

    inner class ViewHolder(val binding: CancelOrderReasonItemBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CancelOrderReasonItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }


    override fun getItemCount(): Int = reasonList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = reasonList[position]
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
