package com.gas.questify.uicontroller.route.mahasiswa

import com.gas.questify.viewmodel.mahasiswa.ChallengeMahasiswaViewModel

object DestinasiChallengeMahasiswa {
    const val route = "challenge_mahasiswa"
    const val modulIdArg = ChallengeMahasiswaViewModel.ARG_MODUL_ID
    const val challengeIdArg = ChallengeMahasiswaViewModel.ARG_CHALLENGE_ID
    const val routeWithArgs = "$route?$modulIdArg={$modulIdArg}&$challengeIdArg={$challengeIdArg}"

    fun createRoute(modulId: Int? = null, challengeId: Int? = null): String {
        val params = buildList {
            if (modulId != null && modulId > 0) add("$modulIdArg=$modulId")
            if (challengeId != null && challengeId > 0) add("$challengeIdArg=$challengeId")
        }
        return if (params.isEmpty()) route else "$route?${params.joinToString("&")}"
    }
}