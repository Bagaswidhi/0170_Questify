package com.gas.questify.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gas.questify.repositori.UserSession
import com.gas.questify.uicontroller.route.DestinasiDetailModul
import com.gas.questify.uicontroller.route.DestinasiLogin
import com.gas.questify.uicontroller.route.admin.DestinasiAnalitikAdmin
import com.gas.questify.uicontroller.route.admin.DestinasiDetailUser
import com.gas.questify.uicontroller.route.admin.DestinasiEditUser
import com.gas.questify.uicontroller.route.admin.DestinasiEntryUser
import com.gas.questify.uicontroller.route.admin.DestinasiHomeAdmin
import com.gas.questify.uicontroller.route.admin.DestinasiKelolaUser
import com.gas.questify.uicontroller.route.dosen.DestinasiAnalitikDosen
import com.gas.questify.uicontroller.route.dosen.DestinasiEditModul
import com.gas.questify.uicontroller.route.dosen.DestinasiEntryModul
import com.gas.questify.uicontroller.route.dosen.DestinasiHomeDosen
import com.gas.questify.uicontroller.route.dosen.DestinasiKelolaChallenge
import com.gas.questify.uicontroller.route.dosen.DestinasiKelolaModul
import com.gas.questify.uicontroller.route.mahasiswa.DestinasiChallengeMahasiswa
import com.gas.questify.uicontroller.route.mahasiswa.DestinasiHasilChallenge
import com.gas.questify.uicontroller.route.mahasiswa.DestinasiHomeMahasiswa
import com.gas.questify.uicontroller.route.mahasiswa.DestinasiModulMahasiswa
import com.gas.questify.view.HalamanDetailModul
import com.gas.questify.view.HalamanLogin
import com.gas.questify.view.admin.HalamanAnalitikAdmin
import com.gas.questify.view.admin.HalamanDetailUser
import com.gas.questify.view.admin.HalamanEditUser
import com.gas.questify.view.admin.HalamanEntryUser
import com.gas.questify.view.admin.HalamanHomeAdmin
import com.gas.questify.view.admin.HalamanKelolaUser
import com.gas.questify.view.dosen.HalamanAnalitikDosen
import com.gas.questify.view.dosen.HalamanEditModul
import com.gas.questify.view.dosen.HalamanEntryModul
import com.gas.questify.view.dosen.HalamanHomeDosen
import com.gas.questify.view.dosen.HalamanKelolaChallenge
import com.gas.questify.view.dosen.HalamanKelolaModul
import com.gas.questify.view.mahasiswa.HalamanChallengeMahasiswa
import com.gas.questify.view.mahasiswa.HalamanHasilChallenge
import com.gas.questify.view.mahasiswa.HalamanHomeMahasiswa
import com.gas.questify.view.mahasiswa.HalamanModulMahasiswa
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.SessionViewModel
import com.gas.questify.viewmodel.StatusSesi

@Composable
fun QuestifyApp(
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sessionViewModel.statusSesi.collectAsStateWithLifecycle()

    val (session, isCheckingSession) = when (val status = statusSesi) {
        is StatusSesi.Loading -> null to true
        is StatusSesi.LoggedOut -> null to false
        is StatusSesi.LoggedIn -> status.session to false
    }

    QuestifyApp(
        session = session,
        isCheckingSession = isCheckingSession,
        onLogout = { sessionViewModel.logout() },
        modifier = modifier
    )
}

@Composable
fun QuestifyApp(
    session: UserSession?,
    isCheckingSession: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    if (isCheckingSession) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Mengamankan kasus sessionFlow memancarkan UserSession() kosong saat logout
    val activeSession = session?.takeIf { it.isLoggedIn }

    val startDestination = remember {
        if (activeSession == null) {
            DestinasiLogin.route
        } else {
            routeHomeUntukRole(activeSession.role)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sinkronisasi otomatis antara state sesi dan back stack navigasi
    LaunchedEffect(activeSession?.isLoggedIn, activeSession?.role, currentRoute) {
        if (currentRoute == null) return@LaunchedEffect

        if (activeSession == null && currentRoute != DestinasiLogin.route) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (activeSession != null && currentRoute == DestinasiLogin.route) {
            val targetHome = routeHomeUntukRole(activeSession.role)
            if (targetHome != DestinasiLogin.route) {
                navController.navigate(targetHome) {
                    popUpTo(DestinasiLogin.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // ================= AUTH =================
        composable(route = DestinasiLogin.route) {
            HalamanLogin()
        }

        // ================= HOME =================
        composable(route = DestinasiHomeMahasiswa.route) {
            val currentSession = activeSession ?: return@composable
            HalamanHomeMahasiswa(
                nomorInduk = currentSession.nomorInduk,
                namaPengguna = currentSession.namaLengkap,
                kelas = currentSession.kelas.takeIf { it.isNotBlank() },
                onNavigateToModul = {
                    navController.navigate(DestinasiModulMahasiswa.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToChallenge = {
                    navController.navigate(DestinasiChallengeMahasiswa.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onNavigateToHasil = {
                    navController.navigate(DestinasiHasilChallenge.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onLogout = onLogout
            )
        }

        composable(route = DestinasiHomeDosen.route) {
            val currentSession = activeSession ?: return@composable
            HalamanHomeDosen(
                nomorInduk = currentSession.nomorInduk,
                namaPengguna = currentSession.namaLengkap,
                onNavigateToKelolaModul = {
                    navController.navigate(DestinasiKelolaModul.route) {
                        launchSingleTop = true
                    }
                },

                onNavigateToKelolaChallenge = {
                    navController.navigate(DestinasiKelolaChallenge.createRoute()) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAnalitikDosen = {
                    navController.navigate(DestinasiAnalitikDosen.route) {
                        launchSingleTop = true
                    }
                },
                onLogout = onLogout
            )
        }

        composable(route = DestinasiHomeAdmin.route) {
            val currentSession = activeSession ?: return@composable
            HalamanHomeAdmin(
                nomorInduk = currentSession.nomorInduk,
                namaPengguna = currentSession.namaLengkap,
                onNavigateToKelolaUser = {
                    navController.navigate(DestinasiKelolaUser.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAnalitikAdmin = {
                    navController.navigate(DestinasiAnalitikAdmin.route) {
                        launchSingleTop = true
                    }
                },
                onLogout = onLogout
            )
        }

        // ================= ADMIN =================
        composable(route = DestinasiKelolaUser.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("ADMIN", ignoreCase = true)) return@composable

            HalamanKelolaUser(
                idAkunAktif = currentSession.idAkun,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToEntry = {
                    navController.navigate(DestinasiEntryUser.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToDetail = { idAkun ->
                    navController.navigate(DestinasiDetailUser.createRoute(idAkun))
                },
                onNavigateToEdit = { idAkun ->
                    navController.navigate(DestinasiEditUser.createRoute(idAkun))
                }
            )
        }

        composable(route = DestinasiEntryUser.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("ADMIN", ignoreCase = true)) return@composable

            HalamanEntryUser(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(
            route = DestinasiDetailUser.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailUser.idAkunArg) { type = NavType.IntType }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("ADMIN", ignoreCase = true)) return@composable

            HalamanDetailUser(
                idAkunAktif = currentSession.idAkun,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToEdit = { idAkun ->
                    navController.navigate(DestinasiEditUser.createRoute(idAkun))
                }
            )
        }

        composable(
            route = DestinasiEditUser.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditUser.idAkunArg) { type = NavType.IntType }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("ADMIN", ignoreCase = true)) return@composable

            HalamanEditUser(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(route = DestinasiAnalitikAdmin.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("ADMIN", ignoreCase = true)) return@composable

            HalamanAnalitikAdmin(
                onNavigateBack = { navController.navigateUp() },
                onUserClick = { idAkun ->
                    navController.navigate(DestinasiDetailUser.createRoute(idAkun))
                }
            )
        }

        // ================= MODUL (MAHASISWA) =================
        composable(route = DestinasiModulMahasiswa.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("MAHASISWA", ignoreCase = true)) return@composable

            HalamanModulMahasiswa(
                onNavigateBack = { navController.navigateUp() },
                onModulClick = { modulId ->
                    navController.navigate(DestinasiDetailModul.createRoute(modulId))
                }
            )
        }
        // ================= CHALLENGE & HASIL (MAHASISWA) =================
        composable(
            route = DestinasiChallengeMahasiswa.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiChallengeMahasiswa.modulIdArg) {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument(DestinasiChallengeMahasiswa.challengeIdArg) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("MAHASISWA", ignoreCase = true)) return@composable

            HalamanChallengeMahasiswa(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToHasilChallenge = {
                    navController.navigate(DestinasiHasilChallenge.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = DestinasiHasilChallenge.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("MAHASISWA", ignoreCase = true)) return@composable

            HalamanHasilChallenge(
                onNavigateBack = { navController.navigateUp() },
                onChallengeClick = { challengeId ->
                    navController.navigate(
                        DestinasiChallengeMahasiswa.createRoute(challengeId = challengeId)
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // ================= MODUL (DOSEN) =================
        composable(route = DestinasiKelolaModul.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("DOSEN", ignoreCase = true)) return@composable

            HalamanKelolaModul(
                nidnDosenAktif = currentSession.nomorInduk,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToEntry = {
                    navController.navigate(DestinasiEntryModul.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToEdit = { modulId ->
                    navController.navigate(DestinasiEditModul.createRoute(modulId))
                },
                onModulClick = { modulId ->
                    navController.navigate(DestinasiDetailModul.createRoute(modulId))
                }
            )
        }

        composable(route = DestinasiEntryModul.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("DOSEN", ignoreCase = true)) return@composable

            HalamanEntryModul(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(
            route = DestinasiEditModul.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditModul.modulIdArg) { type = NavType.IntType }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("DOSEN", ignoreCase = true)) return@composable

            HalamanEditModul(
                nidnDosenAktif = currentSession.nomorInduk,
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // ================= CHALLENGE & ANALITIK (DOSEN) =================
        composable(
            route = DestinasiKelolaChallenge.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiKelolaChallenge.modulIdArg) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("DOSEN", ignoreCase = true)) return@composable

            HalamanKelolaChallenge(
                nidnDosenAktif = currentSession.nomorInduk,
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(route = DestinasiAnalitikDosen.route) {
            val currentSession = activeSession ?: return@composable
            if (!currentSession.role.equals("DOSEN", ignoreCase = true)) return@composable

            HalamanAnalitikDosen(
                nidnDosenAktif = currentSession.nomorInduk,
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // ================= MODUL (SHARED DETAIL) =================
        composable(
            route = DestinasiDetailModul.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailModul.modulIdArg) { type = NavType.IntType }
            )
        ) {
            val currentSession = activeSession ?: return@composable
            HalamanDetailModul(
                userRole = currentSession.role,
                nidnDosenAktif = currentSession.nomorInduk,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToEdit = { modulId ->
                    navController.navigate(DestinasiEditModul.createRoute(modulId))
                }
            )
        }
    }
}

private fun routeHomeUntukRole(role: String): String {
    return when (role.uppercase()) {
        "ADMIN" -> DestinasiHomeAdmin.route
        "DOSEN" -> DestinasiHomeDosen.route
        "MAHASISWA" -> DestinasiHomeMahasiswa.route
        else -> DestinasiLogin.route
    }
}