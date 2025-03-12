package com.qurtas.b2b.adapter

import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.qurtas.b2b.databinding.SaveAddressItemOnProfileBinding
import com.qurtas.b2b.dataclass.GetAllAddressResponse

class SaveAddressOnProfileAdapter(
    private val addressList: List<GetAllAddressResponse.Data>,
    private val onEditAddressClick: (addressID: Int) -> Unit,
    private val onDeleteAddressClick: (addressID: Int) -> Unit
) : RecyclerView.Adapter<SaveAddressOnProfileAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: SaveAddressItemOnProfileBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            SaveAddressItemOnProfileBinding.inflate(
                android.view.LayoutInflater.from(parent.context),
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

            ivEditAddress.setOnClickListener {
                onEditAddressClick(item.id)
            }
            ivDeleteAddress.setOnClickListener {
                onDeleteAddressClick(item.id)
            }

        }
    }
}
