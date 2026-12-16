package com.jesus.ud08cp00

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.jesus.ud08cp00.databinding.ActivityEditarBinding

class EditarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditarBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val libro = intent.getSerializableExtra("libro", Libro::class.java)
        if (libro == null) {
            finish()
            return
        }

        Glide.with(this)
            .load(libro.imagen)
            .fitCenter()
            .placeholder(R.drawable.ic_libro_placeholder)
            .error(R.drawable.ic_libro_error)
            .into(binding.ivPortada)

        binding.etTitulo.hint = libro.titulo

        binding.btnCambiar.setOnClickListener {
            val nuevoTitulo = binding.etTitulo.text.toString().trim()
            if (nuevoTitulo.isEmpty()) {
                binding.etTitulo.error = getString(R.string.error_titulo_vacio)
                return@setOnClickListener
            }
            setResult(
                RESULT_OK,
                Intent().putExtra("libro", libro.copy(titulo = nuevoTitulo))
            )
            finish()
        }

        binding.btnCancelar.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
