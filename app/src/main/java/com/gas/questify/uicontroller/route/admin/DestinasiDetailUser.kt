package com.gas.questify.uicontroller.route.admin

import com.gas.questify.R
import com.gas.questify.uicontroller.route.DestinasiNavigasi

object DestinasiDetailUser : DestinasiNavigasi {
    override val route = "detail_user"
    override val titleRes = R.string.title_detail_user
    const val idAkunArg = "idAkun"
    val routeWithArgs = "$route/{$idAkunArg}"

    fun createRoute(idAkun: Int): String = "$route/$idAkun"
}