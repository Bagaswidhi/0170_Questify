package com.gas.questify.uicontroller.route.mahasiswa

import com.gas.questify.viewmodel.mahasiswa.HasilChallengeViewModel

object DestinasiHasilChallenge {
    const val route = "hasil_challenge"
    const val challengeIdArg = HasilChallengeViewModel.ARG_CHALLENGE_ID
    const val routeWithArgs = "$route?$challengeIdArg={$challengeIdArg}"

    fun createRoute(challengeId: Int? = null): String {
        return if (challengeId != null && challengeId > 0) {
            "$route?$challengeIdArg=$challengeId"
        } else {
            route
        }
    }
}