package com.medremind.app.domain

data class JadwalKontrol(
    val id: String,
    val pasienId: String,
    val tanggalKontrol: Long,
    val lokasi: String,
    val status: String
)
