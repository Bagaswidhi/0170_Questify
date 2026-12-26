package com.gas.questify.uicontroller.route.dosen

import com.gas.questify.R
import com.gas.questify.uicontroller.route.DestinasiNavigasi
import com.gas.questify.viewmodel.dosen.EditModulViewModel

object DestinasiEditModul : DestinasiNavigasi {
    override val route = "edit_modul"
    override val titleRes = R.string.title_edit_modul
    const val modulIdArg = EditModulViewModel.ARG_MODUL_ID
    val routeWithArgs = "$route/{$modulIdArg}"

    fun createRoute(modulId: Int): String = "$route/$modulId"
}