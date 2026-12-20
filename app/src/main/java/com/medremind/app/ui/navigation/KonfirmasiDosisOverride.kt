package com.medremind.app.ui.navigation

import androidx.compose.runtime.Composable
import com.medremind.app.data.local.entity.LogKonsumsiEntity
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.ui.pasien.PasienKonfirmasiDosisKameraScreen

/**
 * SEMENTARA: mengarahkan NavGraph.kt ke layar kamera baru tanpa mengubah NavGraph.kt.
 *
 * Di Kotlin, fungsi dari package yang sama diprioritaskan di atas import bintang
 * (`import com.medremind.app.ui.pasien.*`), jadi NavGraph memanggil fungsi ini, bukan
 * PasienKonfirmasiDosisScreen yang lama.
 *
 * Cara merapikan nanti: panggil PasienKonfirmasiDosisKameraScreen langsung di NavGraph.kt,
 * lalu hapus file ini dan PasienKonfirmasiDosisScreen.kt.
 */
@Composable
internal fun PasienKonfirmasiDosisScreen(
    obatId: String,
    obatList: List<ObatEntity>,
    onKonfirmasi: (LogKonsumsiEntity, ObatEntity) -> Unit,
    onBack: () -> Unit
) = PasienKonfirmasiDosisKameraScreen(obatId, obatList, onKonfirmasi, onBack)
