package com.jesus.ud08cp00.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.jesus.ud08cp00.Libro
import com.jesus.ud08cp00.R
import com.jesus.ud08cp00.databinding.ItemLibroBinding

class LibroViewHolder(private val binding: ItemLibroBinding) : ViewHolder(binding.root) {

    fun render(
        libro: Libro,
        onClickListener: (Libro) -> Unit,
        onLongClickListener: (Libro, View) -> Unit
    ) {
        binding.tvLibroTitulo.text = libro.titulo
        Glide.with(binding.ivLibro.context)
            .load(libro.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_libro_placeholder)
            .error(R.drawable.ic_libro_error)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.ivLibro)
        binding.root.setOnClickListener {
            onClickListener(libro)
        }
        binding.root.setOnLongClickListener { vista ->
            onLongClickListener(libro, vista)
            true
        }
    }
}
