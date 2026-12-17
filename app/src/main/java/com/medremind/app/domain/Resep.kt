package com.medremind.app.domain

data class Resep(
    val id: String,
    val pasienId: String,
    val fotoResepUri: String,
    val daftarObat: List<Obat>
)
