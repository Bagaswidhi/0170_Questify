package com.gas.questify.view.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.gas.questify.R
import com.gas.questify.view.QuestifyGradientBackground

@Composable
fun HalamanHomeAdmin(
    nomorInduk: String,
    onNavigateToKelolaUser: () -> Unit,
    onNavigateToAnalitikAdmin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    namaPengguna: String = ""
) {
    var tampilkanDialogLogout by remember { mutableStateOf(false) }

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = dimensionResource(R.dimen.spacing_md),
                        vertical = dimensionResource(R.dimen.spacing_sm)
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                HomeAdminTopBar(
                    onLogoutClick = { tampilkanDialogLogout = true }
                )

                HeroProfilAdminCard(
                    namaPengguna = namaPengguna,
                    nomorInduk = nomorInduk
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.spacing_xs)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_admin_menu_section),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )
                }

                KartuMenuAdmin(
                    judul = stringResource(R.string.home_admin_menu_user_title),
                    deskripsi = stringResource(R.string.home_admin_menu_user_desc),
                    tag = stringResource(R.string.home_admin_menu_user_tag),
                    ikon = Icons.Rounded.People,
                    aksen = colorResource(R.color.questify_badge_admin),
                    onClick = onNavigateToKelolaUser
                )

                KartuMenuAdmin(
                    judul = stringResource(R.string.home_admin_menu_analitik_title),
                    deskripsi = stringResource(R.string.home_admin_menu_analitik_desc),
                    tag = stringResource(R.string.home_admin_menu_analitik_tag),
                    ikon = Icons.Rounded.BarChart,
                    aksen = colorResource(R.color.questify_info_text),
                    onClick = onNavigateToAnalitikAdmin
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = colorResource(R.color.questify_info_bg),
                    border = BorderStroke(
                        width = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_info_border)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.cd_info_icon),
                            tint = colorResource(R.color.questify_info_text),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                            Text(
                                text = stringResource(R.string.home_admin_note_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.questify_info_text)
                            )
                            Text(
                                text = stringResource(R.string.home_admin_note_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.questify_text_secondary)
                            )
                        }
                    }
                }
            }
        }
    }

    if (tampilkanDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogLogout = false },
            containerColor = colorResource(R.color.questify_dialog_surface),
            titleContentColor = colorResource(R.color.questify_text_primary),
            textContentColor = colorResource(R.color.questify_text_secondary),
            title = {
                Text(
                    text = stringResource(R.string.home_admin_logout_title),
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(text = stringResource(R.string.home_admin_logout_message))
            },
            confirmButton = {
                Button(
                    onClick = {
                        tampilkanDialogLogout = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.questify_error_bg),
                        contentColor = colorResource(R.color.questify_error_text)
                    ),
                    border = BorderStroke(
                        width = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_error_border)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_logout),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogLogout = false }) {
                    Text(
                        text = stringResource(R.string.common_cancel),
                        color = colorResource(R.color.questify_text_secondary)
                    )
                }
            }
        )
    }
}

@Composable
private fun HomeAdminTopBar(
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_xs)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_admin_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.home_admin_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Surface(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
            color = colorResource(R.color.questify_error_bg),
            border = BorderStroke(
                width = dimensionResource(R.dimen.stroke_thin),
                color = colorResource(R.color.questify_error_border)
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_sm),
                    vertical = dimensionResource(R.dimen.badge_pad_v) + dimensionResource(R.dimen.spacing_xxs)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = stringResource(R.string.cd_logout),
                    tint = colorResource(R.color.questify_error_text),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                )
                Text(
                    text = stringResource(R.string.action_logout),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_error_text)
                )
            }
        }
    }
}

@Composable
private fun HeroProfilAdminCard(
    namaPengguna: String,
    nomorInduk: String
) {
    val badgeAdmin = colorResource(R.color.questify_badge_admin)
    val dash = stringResource(R.string.common_empty_dash)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            width = dimensionResource(R.dimen.stroke_thin),
            color = colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.home_avatar_size))
                        .clip(CircleShape)
                        .background(badgeAdmin.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = badgeAdmin,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_md) + dimensionResource(R.dimen.spacing_xs))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (namaPengguna.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.home_admin_greeting),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                        Text(
                            text = namaPengguna,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.home_admin_fallback_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary)
                        )
                    }
                }
            }

            HorizontalDivider(color = colorResource(R.color.questify_glass_border).copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = colorResource(R.color.questify_text_secondary),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                    )
                    Text(
                        text = "${stringResource(R.string.home_admin_nip_label)}: ${nomorInduk.ifBlank { dash }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.questify_text_secondary)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.home_status_dot))
                                .clip(CircleShape)
                                .background(colorResource(R.color.questify_success_text))
                        )
                        Text(
                            text = stringResource(R.string.home_admin_status_active),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorResource(R.color.questify_success_text)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
                        color = badgeAdmin.copy(alpha = 0.22f),
                        border = BorderStroke(
                            width = dimensionResource(R.dimen.stroke_thin),
                            color = badgeAdmin.copy(alpha = 0.55f)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.home_admin_role_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.badge_pad_h),
                                vertical = dimensionResource(R.dimen.badge_pad_v)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuMenuAdmin(
    judul: String,
    deskripsi: String,
    tag: String,
    ikon: ImageVector,
    aksen: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            width = dimensionResource(R.dimen.stroke_thin),
            color = colorResource(R.color.questify_glass_border)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.home_menu_icon_box))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_md)))
                    .background(aksen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = aksen,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_md))
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    Text(
                        text = judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
                        color = aksen.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = aksen,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.badge_pad_h),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
            }

            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.home_arrow_box))
                    .clip(CircleShape)
                    .background(colorResource(R.color.questify_input_bg)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colorResource(R.color.questify_text_secondary),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                )
            }
        }
    }
}