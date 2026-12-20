package com.medremind.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.medremind.app.data.local.dao.MedRemindDao
import com.medremind.app.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DokterEntity::class,
        PasienEntity::class,
        ResepEntity::class,
        ObatEntity::class,
        LogKonsumsiEntity::class,
        JadwalKontrolEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MedRemindDatabase : RoomDatabase() {
    abstract fun medRemindDao(): MedRemindDao

    companion object {
        @Volatile
        private var INSTANCE: MedRemindDatabase? = null

        fun getDatabase(context: Context): MedRemindDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedRemindDatabase::class.java,
                    "medremind_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(MedRemindDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class MedRemindDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.medRemindDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: MedRemindDao) {
                val dokter1 = DokterEntity(
                    id = "d1",
                    nama = "Dr. dr. H. Hendra Sp.PD",
                    spesialisasi = "Spesialis Penyakit Dalam",
                    rumahSakit = "RS Hermina Yogyakarta | RSUP Dr. Sardjito | RS PKU Muhammadiyah"
                )
                dao.insertDokter(dokter1)

                val pasien1 = PasienEntity(
                    id = "p1",
                    nama = "Budi Santoso",
                    tanggalLahir = "12 Mei 1968",
                    riwayatPenyakit = "Diabetes Tipe 2 · Hipertensi ringan",
                    kepatuhanMingguan = 88,
                    dokterId = "d1"
                )
                val pasien2 = PasienEntity(
                    id = "p2",
                    nama = "Siti Aminah",
                    tanggalLahir = "24 Agustus 1975",
                    riwayatPenyakit = "Hipertensi · Kolesterol Tinggi",
                    kepatuhanMingguan = 92,
                    dokterId = "d1"
                )
                val pasien3 = PasienEntity(
                    id = "p3",
                    nama = "Ahmad Hidayat",
                    tanggalLahir = "05 Januari 1982",
                    riwayatPenyakit = "Asma Bronkial",
                    kepatuhanMingguan = 65,
                    dokterId = "d1"
                )

                dao.insertPasien(pasien1)
                dao.insertPasien(pasien2)
                dao.insertPasien(pasien3)

                val resep1 = ResepEntity(
                    id = "r1",
                    pasienId = "p1",
                    namaDokter = "Dr. dr. H. Hendra Sp.PD",
                    tanggalResep = System.currentTimeMillis() - 86400000 * 2,
                    fotoResepUri = ""
                )
                dao.insertResep(resep1)

                val obat1 = ObatEntity(
                    id = "o1",
                    resepId = "r1",
                    pasienId = "p1",
                    namaObat = "Metformin 500mg",
                    dosis = "1 Tablet",
                    frekuensi = "2x Sehari",
                    jamMinum = "08:00, 19:00",
                    aturanKhusus = "Sesudah makan",
                    stok = 14
                )
                val obat2 = ObatEntity(
                    id = "o2",
                    resepId = "r1",
                    pasienId = "p1",
                    namaObat = "Amlodipine 5mg",
                    dosis = "1 Tablet",
                    frekuensi = "1x Sehari",
                    jamMinum = "08:00",
                    aturanKhusus = "Pagi hari",
                    stok = 3
                )
                dao.insertObat(obat1)
                dao.insertObat(obat2)

                val now = System.currentTimeMillis()
                dao.insertLogKonsumsi(
                    LogKonsumsiEntity(
                        id = "l1",
                        obatId = "o1",
                        pasienId = "p1",
                        waktuTerjadwal = now - 3600000 * 4,
                        waktuAktual = now - 3600000 * 3,
                        status = "DIMINUM",
                        fotoBuktiUri = null
                    )
                )
                dao.insertLogKonsumsi(
                    LogKonsumsiEntity(
                        id = "l2",
                        obatId = "o2",
                        pasienId = "p1",
                        waktuTerjadwal = now - 3600000 * 12,
                        waktuAktual = 0,
                        status = "TERLEWAT",
                        fotoBuktiUri = null
                    )
                )

                dao.insertJadwalKontrol(
                    JadwalKontrolEntity(
                        id = "jk1",
                        pasienId = "p1",
                        dokterId = "d1",
                        tanggalKontrol = now + 86400000 * 3,
                        lokasi = "RS Hermina Yogyakarta",
                        sesi = "13:00 - 14:00",
                        catatan = "Bawa hasil lab terakhir dan cek tekanan darah",
                        status = "AKAN_DATANG"
                    )
                )
            }
        }
    }
}
