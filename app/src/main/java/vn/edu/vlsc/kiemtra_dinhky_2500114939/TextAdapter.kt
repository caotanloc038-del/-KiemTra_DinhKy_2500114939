package vn.edu.vlsc.kiemtra_dinhky_2500114939

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import vn.edu.vlsc.kiemtra_dinhky_2500114939.databinding.ItemTextBinding

class TextAdapter : ListAdapter<TextItem, TextAdapter.TextViewHolder>(TextDiffCallback()) {

    class TextViewHolder(val binding: ItemTextBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextViewHolder {
        val binding = ItemTextBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TextViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TextViewHolder, position: Int) {
        holder.binding.tvTextContent.text = getItem(position).text
    }

    class TextDiffCallback : DiffUtil.ItemCallback<TextItem>() {
        override fun areItemsTheSame(oldItem: TextItem, newItem: TextItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TextItem, newItem: TextItem): Boolean {
            return oldItem == newItem
        }
    }
}
