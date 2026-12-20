package com.medremind.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.medremind.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedRemindDao {
    @Query("SELECT * FROM dokter")
    fun getAllDokter(): Flow<List<DokterEntity>>

    @Query("SELECT * FROM dokter WHERE id = :id")
    suspend fun getDokterById(id: String): DokterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDokter(dokter: DokterEntity)

    @Query("SELECT * FROM pasien")
    fun getAllPasien(): Flow<List<PasienEntity>>

    @Query("SELECT COUNT(*) FROM pasien")
    suspend fun getPasienCount(): Int

    @Query("SELECT * FROM pasien WHERE id = :id")
    suspend fun getPasienById(id: String): PasienEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPasien(pasien: PasienEntity)

    @Query("SELECT * FROM resep WHERE pasienId = :pasienId")
    fun getResepByPasien(pasienId: String): Flow<List<ResepEntity>>

    @Query("SELECT * FROM resep")
    fun getAllResep(): Flow<List<ResepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResep(resep: ResepEntity)

    @Query("SELECT * FROM obat WHERE pasienId = :pasienId")
    fun getObatByPasien(pasienId: String): Flow<List<ObatEntity>>

    @Query("SELECT * FROM obat")
    fun getAllObat(): Flow<List<ObatEntity>>

    @Query("SELECT * FROM obat WHERE id = :id")
    suspend fun getObatById(id: String): ObatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObat(obat: ObatEntity)

    @Update
    suspend fun updateObat(obat: ObatEntity)

    @Query("SELECT * FROM log_konsumsi WHERE pasienId = :pasienId")
    fun getLogKonsumsiByPasien(pasienId: String): Flow<List<LogKonsumsiEntity>>

    @Query("SELECT * FROM log_konsumsi")
    fun getAllLogKonsumsi(): Flow<List<LogKonsumsiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogKonsumsi(log: LogKonsumsiEntity)

    @Update
    suspend fun updateLogKonsumsi(log: LogKonsumsiEntity)

    @Query("SELECT * FROM jadwal_kontrol WHERE pasienId = :pasienId")
    fun getJadwalKontrolByPasien(pasienId: String): Flow<List<JadwalKontrolEntity>>

    @Query("SELECT * FROM jadwal_kontrol")
    fun getAllJadwalKontrol(): Flow<List<JadwalKontrolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJadwalKontrol(jadwal: JadwalKontrolEntity)

    @Query("SELECT COUNT(*) FROM jadwal_kontrol WHERE dokterId = :dokterId AND sesi = :sesi AND tanggalKontrol >= :startOfDay AND tanggalKontrol <= :endOfDay AND status != 'DIBATALKAN'")
    suspend fun checkConflictJadwal(dokterId: String, sesi: String, startOfDay: Long, endOfDay: Long): Int
}
