package com.medremind.app.domain

class Obat(
    val id: String,
    val nama: String,
    val dosis: String,
    val aturanMinum: String,
    private var stok: Int
) {
    fun kurangiStok() {
        if (stok > 0) {
            stok--
        }
    }

    fun apakahStokMenipis(): Boolean {
        return stok <= 3
    }

    fun getStok(): Int {
        return stok
    }
}
