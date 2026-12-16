package com.jesus.ud08cp00.dao

import android.content.ContentValues
import android.content.Context
import com.jesus.ud08cp00.Libro
import com.jesus.ud08cp00.dao.LibroContract.Entrada

class LibroDAO {

    fun cargarLista(context: Context): MutableList<Libro> {
        val db = DBOpenHelper.getInstance(context).readableDatabase
        val columnas = arrayOf(
            Entrada.ID, Entrada.IMAGEN, Entrada.TITULO, Entrada.AUTOR,
            Entrada.ANIO, Entrada.GENERO, Entrada.ISBN, Entrada.SINOPSIS
        )
        val res = mutableListOf<Libro>()
        db.query(
            Entrada.TABLA, columnas,
            null, null,
            null, null, Entrada.ID + " ASC"
        ).use { c ->
            while (c.moveToNext()) {
                res.add(
                    Libro(
                        id = c.getLong(0),
                        imagen = c.getInt(1),
                        titulo = c.getString(2),
                        autor = c.getString(3),
                        anio = c.getInt(4),
                        genero = c.getString(5),
                        isbn = c.getString(6),
                        sinopsis = c.getString(7)
                    )
                )
            }
        }
        return res
    }

    companion object {
        fun toContentValues(libro: Libro): ContentValues = ContentValues().apply {
            put(Entrada.ID, libro.id)
            put(Entrada.IMAGEN, libro.imagen)
            put(Entrada.TITULO, libro.titulo)
            put(Entrada.AUTOR, libro.autor)
            put(Entrada.ANIO, libro.anio)
            put(Entrada.GENERO, libro.genero)
            put(Entrada.ISBN, libro.isbn)
            put(Entrada.SINOPSIS, libro.sinopsis)
        }
    }
}
