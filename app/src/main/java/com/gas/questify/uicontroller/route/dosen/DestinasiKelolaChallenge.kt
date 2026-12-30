package com.gas.questify.uicontroller.route.dosen

import com.gas.questify.viewmodel.dosen.KelolaChallengeViewModel

object DestinasiKelolaChallenge {
    const val route = "kelola_challenge"
    const val modulIdArg = KelolaChallengeViewModel.ARG_MODUL_ID
    const val routeWithArgs = "$route?$modulIdArg={$modulIdArg}"

    fun createRoute(modulId: Int? = null): String {
        return if (modulId != null && modulId > 0) {
            "$route?$modulIdArg=$modulId"
        } else {
            route
        }
    }
}