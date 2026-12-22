package com.gas.questify.uicontroller.route

import androidx.annotation.StringRes

interface DestinasiNavigasi {
    val route: String

    @get:StringRes
    val titleRes: Int
}