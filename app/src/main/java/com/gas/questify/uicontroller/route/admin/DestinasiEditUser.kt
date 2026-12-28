package com.gas.questify.uicontroller.route.admin

import com.gas.questify.R
import com.gas.questify.uicontroller.route.DestinasiNavigasi
import com.gas.questify.viewmodel.admin.EditUserViewModel

object DestinasiEditUser : DestinasiNavigasi {
    override val route = "edit_user"
    override val titleRes = R.string.title_edit_user
    const val idAkunArg = EditUserViewModel.ARG_USER_ID
    val routeWithArgs = "$route/{$idAkunArg}"

    fun createRoute(idAkun: Int): String = "$route/$idAkun"
}