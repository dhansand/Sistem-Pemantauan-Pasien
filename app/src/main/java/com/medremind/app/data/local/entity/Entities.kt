package com.medremind.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dokter")
data class DokterEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val spesialisasi: String,
    val rumahSakit: String
)

@Entity(tableName = "pasien")
data class PasienEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val tanggalLahir: String,
    val riwayatPenyakit: String,
    val kepatuhanMingguan: Int,
    val dokterId: String = "d1",
    val usia: Int = 55,
    val jenisKelamin: String = "Laki-laki",
    val nik: String = "3404011205680001",
    val nomorTelepon: String = "081234567890"
)

@Entity(tableName = "resep")
data class ResepEntity(
    @PrimaryKey val id: String,
    val pasienId: String,
    val namaDokter: String,
    val tanggalResep: Long,
    val fotoResepUri: String
)

@Entity(tableName = "obat")
data class ObatEntity(
    @PrimaryKey val id: String,
    val resepId: String,
    val pasienId: String,
    val namaObat: String,
    val dosis: String,
    val frekuensi: String,
    val jamMinum: String,
    val aturanKhusus: String,
    val stok: Int
)

@Entity(tableName = "log_konsumsi")
data class LogKonsumsiEntity(
    @PrimaryKey val id: String,
    val obatId: String,
    val pasienId: String,
    val waktuTerjadwal: Long,
    val waktuAktual: Long,
    val status: String,
    val fotoBuktiUri: String?
)

@Entity(tableName = "jadwal_kontrol")
data class JadwalKontrolEntity(
    @PrimaryKey val id: String,
    val pasienId: String,
    val tanggalKontrol: Long,
    val lokasi: String,
    val status: String,
    val dokterId: String = "",
    val sesi: String = "",
    val catatan: String = ""
)
