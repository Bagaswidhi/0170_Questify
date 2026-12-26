package com.gas.questify.uicontroller.route

import com.gas.questify.R
import com.gas.questify.viewmodel.DetailModulViewModel

object DestinasiDetailModul : DestinasiNavigasi {
    override val route = "detail_modul"
    override val titleRes = R.string.title_detail_modul
    const val modulIdArg = DetailModulViewModel.ARG_MODUL_ID
    val routeWithArgs = "$route/{$modulIdArg}"

    fun createRoute(modulId: Int): String = "$route/$modulId"
}