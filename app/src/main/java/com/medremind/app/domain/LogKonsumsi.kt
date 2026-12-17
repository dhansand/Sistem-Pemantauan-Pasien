package com.medremind.app.domain

data class LogKonsumsi(
    val id: String,
    val obatId: String,
    val status: StatusDosis,
    val waktuKonfirmasi: Long,
    val fotoBuktiUri: String?
)
