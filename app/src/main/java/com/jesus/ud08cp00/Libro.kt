package com.jesus.ud08cp00

import java.io.Serializable

data class Libro(
    val id: Long,
    val imagen: Int,
    val titulo: String,
    val autor: String,
    val anio: Int,
    val genero: String,
    val isbn: String,
    val sinopsis: String
) : Serializable
