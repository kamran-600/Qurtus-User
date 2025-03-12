package com.qurtas.b2b.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.SaveAddressItemBinding
import com.qurtas.b2b.dataclass.GetAllAddressResponse

class SaveAddressAdapter(
    private val addressList: List<GetAllAddressResponse.Data>,
    private var selectedPosition: Int = -1,
    val onAddressClick: (addressID:Int,addressType: String, address: String) -> Unit
) :
    RecyclerView.Adapter<SaveAddressAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: SaveAddressItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            SaveAddressItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return addressList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = addressList[position]
        holder.binding.apply {

            tvLocationType.text = item.save_as_address.replaceFirstChar { it.uppercase() }
            tvAddress.text =
                "${item.address + " " + item.city + " " + item.locality_town + " " + item.state}"

            tvDefaultAddress.isVisible = item.default_address == "1"

            root.isSelected = selectedPosition == position

            root.setOnClickListener {
                val prevSelectedPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(prevSelectedPosition)
                notifyItemChanged(selectedPosition)
                onAddressClick(item.id,tvLocationType.text.toString(), tvAddress.text.toString())
            }


        }
    }
}
