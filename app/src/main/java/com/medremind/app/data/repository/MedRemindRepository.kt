package com.medremind.app.data.repository

import com.medremind.app.data.local.dao.MedRemindDao
import com.medremind.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

interface MedRemindRepository {
    fun getAllDokter(): Flow<List<DokterEntity>>
    suspend fun getDokterById(id: String): DokterEntity?
    suspend fun insertDokter(dokter: DokterEntity)

    fun getAllPasien(): Flow<List<PasienEntity>>
    suspend fun getPasienById(id: String): PasienEntity?
    suspend fun insertPasien(pasien: PasienEntity)

    fun getResepByPasien(pasienId: String): Flow<List<ResepEntity>>
    fun getAllResep(): Flow<List<ResepEntity>>
    suspend fun insertResep(resep: ResepEntity)

    fun getObatByPasien(pasienId: String): Flow<List<ObatEntity>>
    fun getAllObat(): Flow<List<ObatEntity>>
    suspend fun getObatById(id: String): ObatEntity?
    suspend fun insertObat(obat: ObatEntity)
    suspend fun updateObat(obat: ObatEntity)

    fun getLogKonsumsiByPasien(pasienId: String): Flow<List<LogKonsumsiEntity>>
    fun getAllLogKonsumsi(): Flow<List<LogKonsumsiEntity>>
    suspend fun insertLogKonsumsi(log: LogKonsumsiEntity)
    suspend fun updateLogKonsumsi(log: LogKonsumsiEntity)

    fun getJadwalKontrolByPasien(pasienId: String): Flow<List<JadwalKontrolEntity>>
    fun getAllJadwalKontrol(): Flow<List<JadwalKontrolEntity>>
    suspend fun insertJadwalKontrol(jadwal: JadwalKontrolEntity)

    suspend fun checkConflictJadwal(dokterId: String, sesi: String, startOfDay: Long, endOfDay: Long): Boolean
}

class LocalMedRemindRepository(private val dao: MedRemindDao) : MedRemindRepository {
    override fun getAllDokter(): Flow<List<DokterEntity>> = dao.getAllDokter()
    override suspend fun getDokterById(id: String): DokterEntity? = dao.getDokterById(id)
    override suspend fun insertDokter(dokter: DokterEntity) = dao.insertDokter(dokter)

    override fun getAllPasien(): Flow<List<PasienEntity>> = dao.getAllPasien()
    override suspend fun getPasienById(id: String): PasienEntity? = dao.getPasienById(id)
    override suspend fun insertPasien(pasien: PasienEntity) = dao.insertPasien(pasien)

    override fun getResepByPasien(pasienId: String): Flow<List<ResepEntity>> = dao.getResepByPasien(pasienId)
    override fun getAllResep(): Flow<List<ResepEntity>> = dao.getAllResep()
    override suspend fun insertResep(resep: ResepEntity) = dao.insertResep(resep)

    override fun getObatByPasien(pasienId: String): Flow<List<ObatEntity>> = dao.getObatByPasien(pasienId)
    override fun getAllObat(): Flow<List<ObatEntity>> = dao.getAllObat()
    override suspend fun getObatById(id: String): ObatEntity? = dao.getObatById(id)
    override suspend fun insertObat(obat: ObatEntity) = dao.insertObat(obat)
    override suspend fun updateObat(obat: ObatEntity) = dao.updateObat(obat)

    override fun getLogKonsumsiByPasien(pasienId: String): Flow<List<LogKonsumsiEntity>> = dao.getLogKonsumsiByPasien(pasienId)
    override fun getAllLogKonsumsi(): Flow<List<LogKonsumsiEntity>> = dao.getAllLogKonsumsi()
    override suspend fun insertLogKonsumsi(log: LogKonsumsiEntity) = dao.insertLogKonsumsi(log)
    override suspend fun updateLogKonsumsi(log: LogKonsumsiEntity) = dao.updateLogKonsumsi(log)

    override fun getJadwalKontrolByPasien(pasienId: String): Flow<List<JadwalKontrolEntity>> = dao.getJadwalKontrolByPasien(pasienId)
    override fun getAllJadwalKontrol(): Flow<List<JadwalKontrolEntity>> = dao.getAllJadwalKontrol()
    override suspend fun insertJadwalKontrol(jadwal: JadwalKontrolEntity) = dao.insertJadwalKontrol(jadwal)

    override suspend fun checkConflictJadwal(dokterId: String, sesi: String, startOfDay: Long, endOfDay: Long): Boolean {
        return dao.checkConflictJadwal(dokterId, sesi, startOfDay, endOfDay) > 0
    }
}
