package com.medremind.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.medremind.app.MedRemindApp
import com.medremind.app.ui.RoleSelectionScreen
import com.medremind.app.ui.MasukScreen
import com.medremind.app.ui.PengaturanScreen
import com.medremind.app.ui.dokter.*
import com.medremind.app.ui.pasien.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MedRemindNavGraph(app: MedRemindApp) {
    val navController = rememberNavController()
    val repository = app.repository

    val dokterList by repository.getAllDokter().collectAsState(initial = emptyList())
    val pasienList by repository.getAllPasien().collectAsState(initial = emptyList())
    val obatList by repository.getAllObat().collectAsState(initial = emptyList())
    val resepList by repository.getAllResep().collectAsState(initial = emptyList())
    val logList by repository.getAllLogKonsumsi().collectAsState(initial = emptyList())
    val jadwalList by repository.getAllJadwalKontrol().collectAsState(initial = emptyList())

    NavHost(navController = navController, startDestination = "masuk") {
        composable("masuk") {
            MasukScreen(
                pasienList = pasienList,
                onLoginDokter = { _ -> navController.navigate("dokter_dashboard") },
                onLoginPasien = { pasienId -> navController.navigate("pasien_dashboard/$pasienId") }
            )
        }
        composable("role_selection") {
            RoleSelectionScreen(
                onSelectDokter = { navController.navigate("dokter_dashboard") },
                onSelectPasien = { navController.navigate("pasien_dashboard/p1") }
            )
        }

        // Dokter Flow
        composable("dokter_dashboard") {
            DokterDashboardScreen(
                pasienList = pasienList,
                onNavigateDaftarPasien = { navController.navigate("dokter_daftar_pasien") },
                onNavigateActionPlan = { pasienId -> navController.navigate("dokter_action_plan/$pasienId") },
                onNavigatePengaturan = { navController.navigate("pengaturan/Dokter/Dr. Hendra/dr.hendra@medremind.com") }
            )
        }
        composable("dokter_daftar_pasien") {
            DokterDaftarPasienScreen(
                pasienList = pasienList,
                onBack = { navController.popBackStack() },
                onNavigateActionPlan = { pasienId -> navController.navigate("dokter_action_plan/$pasienId") }
            )
        }
        composable(
            route = "dokter_action_plan/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterActionPlanScreen(
                pasienId = pasienId,
                pasienList = pasienList,
                obatList = obatList,
                onNavigateInputObat = { pId -> navController.navigate("dokter_input_obat/$pId") },
                onNavigateKirimPengingat = { pId -> navController.navigate("dokter_kirim_pengingat/$pId") },
                onNavigateInputJadwal = { pId -> navController.navigate("dokter_input_jadwal_kontrol/$pId") },
                onNavigateRiwayat = { pId -> navController.navigate("dokter_riwayat/$pId") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "dokter_input_obat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterInputObatScreen(
                pasienId = pasienId,
                onSaveObat = { obat, resep ->
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.insertObat(obat)
                        if (resep != null) {
                            repository.insertResep(resep)
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "dokter_input_jadwal_kontrol/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterInputJadwalKontrolScreen(
                pasienId = pasienId,
                onSaveJadwal = { jadwal ->
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.insertJadwalKontrol(jadwal)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "dokter_kirim_pengingat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterKirimPengingatScreen(
                pasienId = pasienId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "dokter_riwayat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterRiwayatKesehatanScreen(
                pasienId = pasienId,
                pasienList = pasienList,
                logList = logList,
                jadwalList = jadwalList,
                onBack = { navController.popBackStack() }
            )
        }

        // Pasien Flow
        composable(
            route = "pasien_dashboard/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienDashboardScreen(
                pasienId = pasienId,
                pasienList = pasienList,
                obatList = obatList,
                onNavigateDaftarObat = { navController.navigate("pasien_daftar_obat/$pasienId") },
                onNavigateDetailResep = { navController.navigate("pasien_detail_resep/$pasienId") },
                onNavigateJadwalKontrol = { pId -> navController.navigate("pasien_jadwal_kontrol/$pId") },
                onNavigateRiwayat = { pId -> navController.navigate("pasien_riwayat/$pId") },
                onNavigatePengaturan = { pId, name -> navController.navigate("pengaturan/Pasien/$name/$pId@medremind.com") }
            )
        }
        composable(
            route = "pasien_daftar_obat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienDaftarObatScreen(
                pasienId = pasienId,
                obatList = obatList,
                onBack = { navController.popBackStack() },
                onNavigateDetailObat = { obatId -> navController.navigate("pasien_detail_obat/$obatId") }
            )
        }
        composable(
            route = "pasien_detail_obat/{obatId}",
            arguments = listOf(navArgument("obatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val obatId = backStackEntry.arguments?.getString("obatId") ?: "o1"
            PasienDetailObatScreen(
                obatId = obatId,
                obatList = obatList,
                resepList = resepList,
                onNavigateKonfirmasiDosis = { oId -> navController.navigate("pasien_konfirmasi_dosis/$oId") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "pasien_jadwal_kontrol/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienJadwalKontrolScreen(
                pasienId = pasienId,
                pasienList = pasienList,
                dokterList = dokterList,
                jadwalList = jadwalList,
                onSaveJadwal = { jadwal ->
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.insertJadwalKontrol(jadwal)
                    }
                },
                onCheckConflict = { dId, sesi, start, end ->
                    repository.checkConflictJadwal(dId, sesi, start, end)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "pasien_detail_resep/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienDetailResepScreen(
                pasienId = pasienId,
                resepList = resepList,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "pasien_konfirmasi_dosis/{obatId}",
            arguments = listOf(navArgument("obatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val obatId = backStackEntry.arguments?.getString("obatId") ?: "o1"
            PasienKonfirmasiDosisScreen(
                obatId = obatId,
                obatList = obatList,
                onKonfirmasi = { log, obat ->
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.insertLogKonsumsi(log)
                        repository.updateObat(obat)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "pasien_riwayat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienRiwayatKesehatanScreen(
                pasienId = pasienId,
                pasienList = pasienList,
                obatList = obatList,
                logList = logList,
                onBack = { navController.popBackStack() }
            )
        }

        // Pengaturan Screen Route
        composable(
            route = "pengaturan/{role}/{name}/{email}",
            arguments = listOf(
                navArgument("role") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType },
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Pengguna"
            val name = backStackEntry.arguments?.getString("name") ?: "User"
            val email = backStackEntry.arguments?.getString("email") ?: "user@medremind.com"
            PengaturanScreen(
                roleTitle = role,
                initialName = name,
                initialIdOrEmail = email,
                onLogout = {
                    navController.navigate("masuk") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
