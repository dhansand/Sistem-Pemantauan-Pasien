package com.medremind.app.domain

sealed class Pengguna(open val id: String, open val nama: String)

data class Dokter(
    override val id: String,
    override val nama: String,
    val spesialisasi: String
) : Pengguna(id, nama)

data class Pasien(
    override val id: String,
    override val nama: String,
    val riwayatPenyakit: List<String>
) : Pengguna(id, nama)
