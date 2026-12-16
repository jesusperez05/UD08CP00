package com.jesus.ud08cp00.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.jesus.ud08cp00.Libro
import com.jesus.ud08cp00.databinding.ItemLibroBinding

class LibroAdapter(
    private val onClickListener: (Libro) -> Unit,
    private val onLongClickListener: (Libro, View) -> Unit,
) : ListAdapter<Libro, LibroViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val binding = ItemLibroBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LibroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        holder.render(getItem(position), onClickListener, onLongClickListener)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Libro>() {
            override fun areItemsTheSame(oldItem: Libro, newItem: Libro): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Libro, newItem: Libro): Boolean =
                oldItem == newItem
        }
    }
}
