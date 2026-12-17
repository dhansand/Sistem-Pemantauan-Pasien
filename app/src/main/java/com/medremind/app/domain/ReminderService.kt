package com.medremind.app.domain

interface ReminderService {
    fun jadwalkan(obatId: String, namaObat: String, waktu: Long)
    fun batalkan(obatId: String)
}
