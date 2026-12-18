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
import com.medremind.app.ui.dokter.*
import com.medremind.app.ui.pasien.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MedRemindNavGraph(app: MedRemindApp) {
    val navController = rememberNavController()
    val repository = app.repository

    val pasienList by repository.getAllPasien().collectAsState(initial = emptyList())
    val obatList by repository.getObatByPasien("p1").collectAsState(initial = emptyList())
    val resepList by repository.getResepByPasien("p1").collectAsState(initial = emptyList())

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
                onNavigateActionPlan = { pasienId -> navController.navigate("dokter_action_plan/$pasienId") }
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
                resepList = resepList,
                onNavigateInputObat = { pId -> navController.navigate("dokter_input_obat/$pId") },
                onNavigateKirimPengingat = { pId -> navController.navigate("dokter_kirim_pengingat/$pId") },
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
            route = "dokter_kirim_pengingat/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            DokterKirimPengingatScreen(
                pasienId = pasienId,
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
                onNavigateActionPlan = { navController.navigate("pasien_action_plan/$pasienId") },
                onNavigateDetailResep = { navController.navigate("pasien_detail_resep/$pasienId") },
                onNavigateKonfirmasiDosis = { obatId -> navController.navigate("pasien_konfirmasi_dosis/$obatId") }
            )
        }
        composable(
            route = "pasien_action_plan/{pasienId}",
            arguments = listOf(navArgument("pasienId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pasienId = backStackEntry.arguments?.getString("pasienId") ?: "p1"
            PasienActionPlanScreen(
                pasienId = pasienId,
                obatList = obatList,
                onBack = { navController.popBackStack() },
                onNavigateKonfirmasiDosis = { obatId -> navController.navigate("pasien_konfirmasi_dosis/$obatId") }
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
    }
}
