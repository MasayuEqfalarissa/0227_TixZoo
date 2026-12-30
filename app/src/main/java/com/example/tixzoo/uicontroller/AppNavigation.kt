package com.example.tixzoo.uicontroller

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.Krem
import com.example.tixzoo.view.BarNavigasiBawah
import com.example.tixzoo.view.ItemNavigasi
import com.example.tixzoo.view.LoginScreen
import com.example.tixzoo.view.ProfileScreen
import com.example.tixzoo.view.RegisterScreen
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.admin.FormTiketScreen
import com.example.tixzoo.view.admin.FormZonaScreen
import com.example.tixzoo.view.admin.HomeAdminScreen
import com.example.tixzoo.view.admin.KelolaTiketScreen
import com.example.tixzoo.view.admin.KelolaZonaScreen
import com.example.tixzoo.view.admin.TransaksiScreen
import com.example.tixzoo.view.admin.UlasanScreen
import com.example.tixzoo.view.pengunjung.DetailPesananScreen
import com.example.tixzoo.view.pengunjung.HomePengunjungScreen
import com.example.tixzoo.view.pengunjung.KontakScreen
import com.example.tixzoo.view.pengunjung.PanduanScreen
import com.example.tixzoo.view.pengunjung.PembayaranScreen
import com.example.tixzoo.view.pengunjung.PemesananScreen
import com.example.tixzoo.view.pengunjung.RiwayatScreen
import com.example.tixzoo.view.pengunjung.TiketScreen
import com.example.tixzoo.view.pengunjung.ZonaDetailScreen
import com.example.tixzoo.view.pengunjung.ZonaListScreen
import com.example.tixzoo.viewmodel.AuthViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel

private data class TabNavigasi(val rute: Any, val item: ItemNavigasi)

// Tab navigasi bawah pengunjung
private val TAB_PENGUNJUNG = listOf(
    TabNavigasi(RuteBeranda, ItemNavigasi(R.string.nav_beranda, Icons.Filled.Home)),
    TabNavigasi(RuteZona, ItemNavigasi(R.string.nav_zona, Icons.Filled.Pets)),
    TabNavigasi(RuteTiket, ItemNavigasi(R.string.nav_tiket, Icons.Filled.ConfirmationNumber)),
    TabNavigasi(RuteRiwayat, ItemNavigasi(R.string.nav_riwayat, Icons.Filled.History)),
    TabNavigasi(RuteProfil, ItemNavigasi(R.string.nav_profil, Icons.Filled.Person))
)

// Tab navigasi bawah admin
private val TAB_ADMIN = listOf(
    TabNavigasi(RuteDashboardAdmin, ItemNavigasi(R.string.nav_dashboard, Icons.Filled.Dashboard)),
    TabNavigasi(RuteKelolaZona, ItemNavigasi(R.string.nav_zona, Icons.Filled.Pets)),
    TabNavigasi(RuteKelolaTiket, ItemNavigasi(R.string.nav_tiket, Icons.Filled.ConfirmationNumber)),
    TabNavigasi(RuteTransaksi, ItemNavigasi(R.string.nav_transaksi, Icons.AutoMirrored.Filled.ReceiptLong)),
    TabNavigasi(RuteUlasanAdmin, ItemNavigasi(R.string.nav_ulasan, Icons.Filled.RateReview))
)


private fun List<TabNavigasi>.indeksTab(tujuan: NavDestination?): Int =
    if (tujuan == null) -1 else indexOfFirst { tujuan.hasRoute(it.rute::class) }


@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by authViewModel.statusSesi.collectAsState()

    if (!statusSesi.sudahDimuat) {
        TampilanLoading(modifier = Modifier.background(Krem))
        return
    }

    // Halaman awal
    val ruteAwal: Any = remember {
        when {
            !statusSesi.panduanDilihat -> RutePanduan
            statusSesi.role == AuthViewModel.ROLE_ADMIN -> RuteDashboardAdmin
            statusSesi.role == AuthViewModel.ROLE_PENGUNJUNG -> RuteBeranda
            else -> RuteLogin
        }
    }
    val kembali: () -> Unit = { navController.popBackStack() }

    // Ke halaman login (semua riwayat halaman dihapus)
    val keLogin: () -> Unit = {
        if (navController.currentDestination?.hasRoute<RuteLogin>() != true) {
            navController.navigate(RuteLogin) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // Ke beranda sesuai role setelah login (halaman login dihapus dari riwayat)
    val keBerandaSesuaiRole: (String) -> Unit = { role ->
        val tujuan: Any = if (role == AuthViewModel.ROLE_ADMIN) RuteDashboardAdmin else RuteBeranda
        navController.navigate(tujuan) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    val keTab: (Any, Any) -> Unit = { rute, ruteUtama ->
        navController.navigate(rute) {
            popUpTo(ruteUtama) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val entriSekarang by navController.currentBackStackEntryAsState()
    val tujuanSekarang = entriSekarang?.destination
    val indeksPengunjung = TAB_PENGUNJUNG.indeksTab(tujuanSekarang)
    val indeksAdmin = TAB_ADMIN.indeksTab(tujuanSekarang)

    Scaffold(
        bottomBar = {
            when {
                indeksPengunjung >= 0 -> BarNavigasiBawah(
                    daftarItem = TAB_PENGUNJUNG.map { it.item },
                    indeksAktif = indeksPengunjung,
                    onPilih = { keTab(TAB_PENGUNJUNG[it].rute, RuteBeranda) }
                )
                indeksAdmin >= 0 -> BarNavigasiBawah(
                    daftarItem = TAB_ADMIN.map { it.item },
                    indeksAktif = indeksAdmin,
                    onPilih = { keTab(TAB_ADMIN[it].rute, RuteDashboardAdmin) }
                )
            }
        },
        containerColor = Krem
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ruteAwal,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Halaman awal & akun
            composable<RutePanduan> {
                PanduanScreen(
                    onSelesai = {
                        navController.navigate(RuteLogin) {
                            popUpTo<RutePanduan> { inclusive = true }
                        }
                    }
                )
            }

            composable<RuteLogin> {
                LoginScreen(
                    onLoginBerhasil = keBerandaSesuaiRole,
                    onKeRegister = { navController.navigate(RuteRegister) }
                )
            }

            composable<RuteRegister> {
                RegisterScreen(onKeLogin = kembali)
            }

            // Menu bawah pengunjung
            composable<RuteBeranda> {
                HomePengunjungScreen(
                    onKeZona = { keTab(RuteZona, RuteBeranda) },
                    onKeJenisTiket = { keTab(RuteTiket, RuteBeranda) },
                    onKePesanTiket = { navController.navigate(RutePesanTiket) },
                    onKeRiwayat = { keTab(RuteRiwayat, RuteBeranda) },
                    onKeKontak = { navController.navigate(RuteKontak) },
                    onKeDetailZona = { navController.navigate(RuteDetailZona(it)) }
                )
            }

            composable<RuteZona> {
                ZonaListScreen(onKeDetailZona = { navController.navigate(RuteDetailZona(it)) })
            }

            composable<RuteTiket> {
                TiketScreen(onKePesanTiket = { navController.navigate(RutePesanTiket) })
            }

            composable<RuteRiwayat> {
                RiwayatScreen(onKeDetail = { navController.navigate(RuteDetailPesanan(it)) })
            }

            composable<RuteProfil> {
                ProfileScreen(onLogoutBerhasil = keLogin)
            }

            // Halaman lanjutan pengunjung
            composable<RuteDetailZona> { entri ->
                val rute = entri.toRoute<RuteDetailZona>()
                ZonaDetailScreen(zoneId = rute.zoneId, onKembali = kembali)
            }

            composable<RutePesanTiket> {
                PemesananScreen(
                    onKembali = kembali,
                    onPesananDibuat = { bookingId ->
                        navController.navigate(RutePembayaran(bookingId)) {
                            popUpTo<RutePesanTiket> { inclusive = true }
                        }
                    }
                )
            }

            composable<RutePembayaran> { entri ->
                val rute = entri.toRoute<RutePembayaran>()
                PembayaranScreen(
                    bookingId = rute.bookingId,
                    onKembali = kembali,
                    onPembayaranBerhasil = { bookingId ->
                        navController.navigate(RuteDetailPesanan(bookingId, baruDibayar = true)) {
                            popUpTo<RutePembayaran> { inclusive = true }
                        }
                    }
                )
            }

            composable<RuteDetailPesanan> { entri ->
                val rute = entri.toRoute<RuteDetailPesanan>()
                DetailPesananScreen(
                    bookingId = rute.bookingId,
                    baruDibayar = rute.baruDibayar,
                    onKembali = kembali,
                    // Ke pembayaran: detail lama dihapus agar tidak dobel setelah bayar
                    onKeBayar = { bookingId ->
                        navController.navigate(RutePembayaran(bookingId)) {
                            popUpTo<RuteDetailPesanan> { inclusive = true }
                        }
                    }
                )
            }

            composable<RuteKontak> {
                KontakScreen(onKembali = kembali)
            }

            // Menu bawah admin

            composable<RuteDashboardAdmin> {
                HomeAdminScreen(
                    onKeKelolaZona = { keTab(RuteKelolaZona, RuteDashboardAdmin) },
                    onKeKelolaTiket = { keTab(RuteKelolaTiket, RuteDashboardAdmin) },
                    onKeTransaksi = { keTab(RuteTransaksi, RuteDashboardAdmin) },
                    onKeUlasan = { keTab(RuteUlasanAdmin, RuteDashboardAdmin) },
                    onKeProfil = { navController.navigate(RuteProfilAdmin) }
                )
            }

            composable<RuteKelolaZona> {
                KelolaZonaScreen(
                    onTambahZona = { navController.navigate(RuteTambahZona) },
                    onUbahZona = { navController.navigate(RuteUbahZona(it)) },
                    onLihatZona = { navController.navigate(RuteDetailZonaAdmin(it)) }
                )
            }

            composable<RuteKelolaTiket> {
                KelolaTiketScreen(
                    onTambahTiket = { navController.navigate(RuteTambahTiket) },
                    onUbahTiket = { navController.navigate(RuteUbahTiket(it)) }
                )
            }

            composable<RuteTransaksi> {
                TransaksiScreen()
            }

            composable<RuteUlasanAdmin> {
                UlasanScreen()
            }

            // Halaman lanjutan admin
            composable<RuteDetailZonaAdmin> { entri ->
                val rute = entri.toRoute<RuteDetailZonaAdmin>()
                ZonaDetailScreen(
                    zoneId = rute.zoneId,
                    onKembali = kembali,
                    tampilkanFormUlasan = false
                )
            }

            composable<RuteTambahZona> {
                FormZonaScreen(zoneId = null, onKembali = kembali, onTersimpan = kembali)
            }

            composable<RuteUbahZona> { entri ->
                val rute = entri.toRoute<RuteUbahZona>()
                FormZonaScreen(zoneId = rute.zoneId, onKembali = kembali, onTersimpan = kembali)
            }

            composable<RuteTambahTiket> {
                FormTiketScreen(ticketId = null, onKembali = kembali, onTersimpan = kembali)
            }

            composable<RuteUbahTiket> { entri ->
                val rute = entri.toRoute<RuteUbahTiket>()
                FormTiketScreen(ticketId = rute.ticketId, onKembali = kembali, onTersimpan = kembali)
            }

            composable<RuteProfilAdmin> {
                ProfileScreen(onLogoutBerhasil = keLogin, onKembali = kembali)
            }
        }
    }

    // Sesi berakhir (logout / refresh token habis): kembali ke login
    LaunchedEffect(statusSesi.role) {
        if (statusSesi.role == null) {
            val tujuan = navController.currentDestination
            val diHalamanAkun = tujuan == null ||
                    tujuan.hasRoute<RuteLogin>() ||
                    tujuan.hasRoute<RuteRegister>() ||
                    tujuan.hasRoute<RutePanduan>()
            if (!diHalamanAkun) keLogin()
        }
    }
}