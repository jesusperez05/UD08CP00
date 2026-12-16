package com.jesus.ud08cp00

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jesus.ud08cp00.databinding.ActivityDetalleBinding

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private var libro: Libro? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val libroActual = intent.getSerializableExtra("libro", Libro::class.java) ?: return
        libro = libroActual

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = libroActual.titulo

        binding.tvDetalle.text = libroActual.titulo
        binding.ivLibroElegido.setImageResource(libroActual.imagen)
        binding.tvAutor.text = getString(R.string.detalle_autor, libroActual.autor)
        binding.tvAnio.text = getString(R.string.detalle_anio, libroActual.anio)
        binding.tvGenero.text = libroActual.genero
        binding.tvSinopsis.text =
            getString(R.string.detalle_sinopsis, libroActual.sinopsis)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                devolverResultado(libroActual)
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            devolverResultado(libro)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun devolverResultado(libro: Libro?) {
        if (libro == null) {
            finish()
            return
        }
        setResult(
            RESULT_OK,
            Intent().putExtra("mensaje", getString(R.string.detalle_visto, libro.titulo))
        )
        finish()
    }
}
