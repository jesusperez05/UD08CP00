package com.jesus.ud08cp00

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.Menu
import android.view.View
import android.widget.PopupMenu
import android.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.jesus.ud08cp00.adapter.LibroAdapter
import com.jesus.ud08cp00.dao.LibroDAO
import com.jesus.ud08cp00.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val todosLosLibros: MutableList<Libro> = mutableListOf()

    private val listaLibros: MutableList<Libro> = mutableListOf()

    private lateinit var adapter: LibroAdapter
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var miDAO: LibroDAO

    private val detalleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val mensaje = result.data?.getStringExtra("mensaje")
            if (!mensaje.isNullOrEmpty()) display(mensaje)
        }
    }

    private val editarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val libroEditado = result.data?.getSerializableExtra("libro", Libro::class.java)
                ?: return@registerForActivityResult
            val indice = todosLosLibros.indexOfFirst { it.id == libroEditado.id }
            if (indice != -1) {
                todosLosLibros[indice] = libroEditado
                aplicarFiltro(avisarSiVacio = false)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        miDAO = LibroDAO()

        layoutManager = LinearLayoutManager(this)
        binding.rvLibros.layoutManager = layoutManager
        binding.rvLibros.setHasFixedSize(true)
        binding.rvLibros.itemAnimator = DefaultItemAnimator()
        adapter = LibroAdapter(
            onClickListener = { libro -> onItemSelected(libro) },
            onLongClickListener = { libro, vista -> mostrarMenuLibro(libro, vista) }
        )
        binding.rvLibros.adapter = adapter

        cargarDesdeBD()

        setupSwipeRefresh()
        setupSearchView()
    }

    private fun cargarDesdeBD() {
        todosLosLibros.clear()
        todosLosLibros.addAll(miDAO.cargarLista(this))
        aplicarFiltro(avisarSiVacio = false)
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                aplicarFiltro(avisarSiVacio = true)
                return true
            }
        })
    }

    private fun aplicarFiltro(avisarSiVacio: Boolean) {
        val busqueda = binding.searchView.query.toString().trim().lowercase(Locale.getDefault())

        val filtrados = if (busqueda.isEmpty()) {
            todosLosLibros.toList()
        } else {
            todosLosLibros.filter {
                it.titulo.lowercase(Locale.getDefault()).contains(busqueda) ||
                    it.autor.lowercase(Locale.getDefault()).contains(busqueda)
            }
        }

        if (avisarSiVacio && filtrados.isEmpty() && busqueda.isNotEmpty()) {
            Toast.makeText(this, getString(R.string.no_existe_libro), Toast.LENGTH_SHORT).show()
        }

        listaLibros.clear()
        listaLibros.addAll(filtrados)
        adapter.submitList(filtrados)
    }

    private fun mostrarMenuLibro(libro: Libro, anclaje: View) {
        PopupMenu(this, anclaje, Gravity.END).apply {
            val tituloGris = SpannableString(libro.titulo).apply {
                setSpan(
                    ForegroundColorSpan(getColor(R.color.gris)),
                    0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            menu.add(Menu.NONE, Menu.NONE, 0, tituloGris).isEnabled = false
            menuInflater.inflate(R.menu.menu_ej01, menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> {
                        editarLibro(libro)
                        true
                    }
                    R.id.action_delete -> {
                        confirmarEliminarLibro(libro)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }

    private fun onItemSelected(libro: Libro) {
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra("libro", libro)
        detalleLauncher.launch(intent)
    }

    private fun display(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun confirmarEliminarLibro(libro: Libro) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_libro, libro.titulo))
            .setMessage(getString(R.string.confirmar_eliminar_libro, libro.titulo))
            .setPositiveButton(getString(R.string.aceptar)) { _, _ -> eliminarLibro(libro) }
            .setNegativeButton(getString(R.string.cancelar), null)
            .create()
            .show()
    }

    private fun eliminarLibro(libro: Libro) {
        val indice = todosLosLibros.indexOfFirst { it.id == libro.id }
        if (indice == -1) return
        todosLosLibros.removeAt(indice)
        aplicarFiltro(avisarSiVacio = false)

        Snackbar.make(
            binding.root,
            getString(R.string.libro_eliminado, libro.titulo),
            Snackbar.LENGTH_LONG
        ).setAction(getString(R.string.deshacer)) {
            if (todosLosLibros.none { it.id == libro.id }) {
                todosLosLibros.add(indice.coerceAtMost(todosLosLibros.size), libro)
                aplicarFiltro(avisarSiVacio = false)
            }
        }.show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_red_dark,
            android.R.color.holo_green_dark,
            android.R.color.holo_blue_dark
        )
        binding.swipeRefresh.setProgressBackgroundColorSchemeResource(android.R.color.white)
        binding.swipeRefresh.setOnRefreshListener {
            cargarDesdeBD()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun editarLibro(libro: Libro) {
        val intent = Intent(this, EditarActivity::class.java)
        intent.putExtra("libro", libro)
        editarLauncher.launch(intent)
    }
}
