package com.gas.questify.uicontroller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gas.questify.R
import com.gas.questify.repositori.UserSession
import com.gas.questify.uicontroller.route.admin.DestinasiHomeAdmin
import com.gas.questify.uicontroller.route.dosen.DestinasiHomeDosen
import com.gas.questify.uicontroller.route.mahasiswa.DestinasiHomeMahasiswa
import com.gas.questify.view.HalamanHomePlaceholder
import com.gas.questify.view.HalamanLogin
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.SessionViewModel
import com.gas.questify.viewmodel.StatusSesi

@Composable
fun QuestifyApp(
    modifier: Modifier = Modifier,
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sessionViewModel.statusSesi.collectAsStateWithLifecycle()
    val isLoggingOut by sessionViewModel.isLoggingOut.collectAsStateWithLifecycle()

    when (val sesi = statusSesi) {
        StatusSesi.Loading -> {
            QuestifySessionLoading(modifier = modifier)
        }

        StatusSesi.LoggedOut -> {
            HalamanLogin(modifier = modifier)
        }

        is StatusSesi.LoggedIn -> {
            QuestifyAuthenticatedHost(
                session = sesi.session,
                isLoggingOut = isLoggingOut,
                onLogout = sessionViewModel::logout,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun QuestifySessionLoading(modifier: Modifier = Modifier) {
    QuestifyGradientBackground(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = colorResource(R.color.questify_text_primary))
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
            Text(
                text = stringResource(R.string.session_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_text_secondary)
            )
        }
    }
}

@Composable
private fun QuestifyAuthenticatedHost(
    session: UserSession,
    isLoggingOut: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val startDestination = when (session.role.uppercase()) {
        "ADMIN" -> DestinasiHomeAdmin.route
        "DOSEN" -> DestinasiHomeDosen.route
        "MAHASISWA" -> DestinasiHomeMahasiswa.route
        else -> null
    }

    if (startDestination == null) {
        LaunchedEffect(session.role) {
            onLogout()
        }
        QuestifySessionLoading(modifier = modifier)
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiHomeAdmin.route) {
            HalamanHomePlaceholder(
                titleRes = DestinasiHomeAdmin.titleRes,
                roleLabelRes = R.string.role_admin,
                descriptionRes = R.string.placeholder_home_admin_desc,
                badgeColorRes = R.color.questify_badge_admin,
                session = session,
                isLoggingOut = isLoggingOut,
                onLogout = onLogout
            )
        }

        composable(DestinasiHomeDosen.route) {
            HalamanHomePlaceholder(
                titleRes = DestinasiHomeDosen.titleRes,
                roleLabelRes = R.string.role_dosen,
                descriptionRes = R.string.placeholder_home_dosen_desc,
                badgeColorRes = R.color.questify_badge_dosen,
                session = session,
                isLoggingOut = isLoggingOut,
                onLogout = onLogout
            )
        }

        composable(DestinasiHomeMahasiswa.route) {
            HalamanHomePlaceholder(
                titleRes = DestinasiHomeMahasiswa.titleRes,
                roleLabelRes = R.string.role_mahasiswa,
                descriptionRes = R.string.placeholder_home_mahasiswa_desc,
                badgeColorRes = R.color.questify_badge_mhs,
                session = session,
                isLoggingOut = isLoggingOut,
                onLogout = onLogout
            )
        }
    }
}