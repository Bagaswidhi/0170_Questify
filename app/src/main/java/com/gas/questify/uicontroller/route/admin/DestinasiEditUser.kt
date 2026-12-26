package com.gas.questify.uicontroller.route.admin

import com.gas.questify.R
import com.gas.questify.uicontroller.route.DestinasiNavigasi

object DestinasiEditUser : DestinasiNavigasi {
    override val route = "edit_user"
    override val titleRes = R.string.title_edit_user
    // Pastikan nilainya sama persis dengan key SavedStateHandle di EditUserViewModel
    const val idAkunArg = "idAkun"
    val routeWithArgs = "$route/{$idAkunArg}"

    fun createRoute(idAkun: Int): String = "$route/$idAkun"
}