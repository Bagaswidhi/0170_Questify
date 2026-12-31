package com.gas.questify.view.mahasiswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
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
fun HalamanHomeMahasiswa(
    nomorInduk: String,
    onNavigateToModul: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    namaPengguna: String = "",
    kelas: String? = null,
    onNavigateToChallenge: (() -> Unit)? = null,
    onNavigateToHasil: (() -> Unit)? = null
) {
    var tampilkanDialogLogout by remember { mutableStateOf(false) }

    val jumlahMenuAktif = 1 +
            (if (onNavigateToChallenge != null) 1 else 0) +
            (if (onNavigateToHasil != null) 1 else 0)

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
                HomeMahasiswaTopBar(
                    onLogoutClick = { tampilkanDialogLogout = true }
                )

                HeroProfilMahasiswaCard(
                    namaPengguna = namaPengguna,
                    nomorInduk = nomorInduk,
                    kelas = kelas
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.spacing_xs)),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_mhs_menu_section),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )
                    HomeMhsBadgePill(
                        text = stringResource(
                            R.string.home_mhs_menu_active_count,
                            jumlahMenuAktif
                        ),
                        bgColor = colorResource(R.color.questify_chip_bg),
                        borderColor = colorResource(R.color.questify_glass_border),
                        textColor = colorResource(R.color.questify_text_secondary)
                    )
                }

                KartuMenuMahasiswa(
                    judul = stringResource(R.string.home_mhs_menu_modul_title),
                    deskripsi = stringResource(R.string.home_mhs_menu_modul_desc),
                    tag = stringResource(R.string.home_mhs_menu_modul_tag),
                    ikon = Icons.Rounded.MenuBook,
                    accentBg = colorResource(R.color.questify_info_bg),
                    accentBorder = colorResource(R.color.questify_info_border),
                    accentColor = colorResource(R.color.questify_info_text),
                    aktif = true,
                    onClick = onNavigateToModul
                )

                KartuMenuMahasiswa(
                    judul = stringResource(R.string.home_mhs_menu_challenge_title),
                    deskripsi = stringResource(
                        if (onNavigateToChallenge != null) {
                            R.string.home_mhs_menu_challenge_desc
                        } else {
                            R.string.home_mhs_menu_challenge_disabled
                        }
                    ),
                    tag = stringResource(
                        if (onNavigateToChallenge != null) {
                            R.string.home_mhs_menu_challenge_tag
                        } else {
                            R.string.home_mhs_badge_disabled
                        }
                    ),
                    ikon = Icons.Rounded.Quiz,
                    accentBg = colorResource(R.color.questify_warning_bg),
                    accentBorder = colorResource(R.color.questify_warning_border),
                    accentColor = colorResource(R.color.questify_warning_text),
                    aktif = onNavigateToChallenge != null,
                    onClick = { onNavigateToChallenge?.invoke() }
                )

                KartuMenuMahasiswa(
                    judul = stringResource(R.string.home_mhs_menu_hasil_title),
                    deskripsi = stringResource(
                        if (onNavigateToHasil != null) {
                            R.string.home_mhs_menu_hasil_desc
                        } else {
                            R.string.home_mhs_menu_hasil_disabled
                        }
                    ),
                    tag = stringResource(
                        if (onNavigateToHasil != null) {
                            R.string.home_mhs_menu_hasil_tag
                        } else {
                            R.string.home_mhs_badge_disabled
                        }
                    ),
                    ikon = Icons.Rounded.BarChart,
                    accentBg = colorResource(R.color.questify_success_bg),
                    accentBorder = colorResource(R.color.questify_success_border),
                    accentColor = colorResource(R.color.questify_success_text),
                    aktif = onNavigateToHasil != null,
                    onClick = { onNavigateToHasil?.invoke() }
                )

                AlurBelajarCard()

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
            }
        }

        if (tampilkanDialogLogout) {
            DialogKonfirmasiLogoutMahasiswa(
                onDismiss = { tampilkanDialogLogout = false },
                onConfirm = {
                    tampilkanDialogLogout = false
                    onLogout()
                }
            )
        }
    }
}

@Composable
private fun HomeMahasiswaTopBar(onLogoutClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_xs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_mhs_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.home_mhs_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

        Surface(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
            color = colorResource(R.color.questify_error_bg),
            border = BorderStroke(
                dimensionResource(R.dimen.stroke_thin),
                colorResource(R.color.questify_error_border)
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_sm),
                    vertical = dimensionResource(R.dimen.spacing_xs)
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
                    text = stringResource(R.string.home_mhs_logout),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_error_text)
                )
            }
        }
    }
}

@Composable
private fun HeroProfilMahasiswaCard(
    namaPengguna: String,
    nomorInduk: String,
    kelas: String?
) {
    val inisial = remember(namaPengguna) { ambilInisialNamaMhs(namaPengguna) }
    val hasNama = namaPengguna.isNotBlank()
    val namaTampil = namaPengguna.trim().ifBlank {
        stringResource(R.string.home_mhs_fallback_name)
    }
    val kelasBersih = kelas?.trim().orEmpty()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(dimensionResource(R.dimen.home_avatar_size)),
                    shape = CircleShape,
                    color = colorResource(R.color.questify_chip_selected_bg),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_primary)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (inisial.isNotEmpty()) {
                            Text(
                                text = inisial,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.questify_text_primary)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = colorResource(R.color.questify_text_primary),
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_md))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.spacing_sm)
                        )
                    ) {
                        HomeMhsBadgePill(
                            text = stringResource(R.string.home_mhs_role_badge),
                            bgColor = colorResource(R.color.questify_chip_selected_bg),
                            borderColor = colorResource(R.color.questify_primary),
                            textColor = colorResource(R.color.questify_text_primary)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.spacing_xs)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.home_status_dot))
                                    .clip(CircleShape)
                                    .background(colorResource(R.color.questify_success_text))
                            )
                            Text(
                                text = stringResource(R.string.home_mhs_status_active),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorResource(R.color.questify_success_text)
                            )
                        }
                    }

                    if (hasNama) {
                        Text(
                            text = stringResource(R.string.home_mhs_greeting),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                    Text(
                        text = namaTampil,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                thickness = dimensionResource(R.dimen.stroke_thin),
                color = colorResource(R.color.questify_glass_border)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                color = colorResource(R.color.questify_input_bg),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                if (kelasBersih.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(
                                horizontal = dimensionResource(R.dimen.spacing_md),
                                vertical = dimensionResource(R.dimen.spacing_sm)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfilInfoColumn(
                            modifier = Modifier.weight(1f),
                            ikon = Icons.Rounded.Badge,
                            ikonTint = colorResource(R.color.questify_info_text),
                            label = stringResource(R.string.home_mhs_nim_label),
                            value = nomorInduk.ifBlank { stringResource(R.string.common_empty_dash) }
                        )

                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

                        Box(
                            modifier = Modifier
                                .width(dimensionResource(R.dimen.stroke_thin))
                                .fillMaxHeight()
                                .background(colorResource(R.color.questify_glass_border))
                        )

                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

                        ProfilInfoColumn(
                            modifier = Modifier.weight(1f),
                            ikon = Icons.Rounded.Groups,
                            ikonTint = colorResource(R.color.questify_warning_text),
                            label = stringResource(R.string.home_mhs_kelas_label),
                            value = kelasBersih
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = dimensionResource(R.dimen.spacing_md),
                                vertical = dimensionResource(R.dimen.spacing_sm)
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.spacing_xs)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = colorResource(R.color.questify_info_text),
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                            Text(
                                text = stringResource(R.string.home_mhs_nim_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorResource(R.color.questify_text_secondary)
                            )
                        }

                        Text(
                            text = nomorInduk.ifBlank { stringResource(R.string.common_empty_dash) },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_text_primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilInfoColumn(
    ikon: ImageVector,
    ikonTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = ikonTint,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.questify_text_secondary)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.questify_text_primary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun KartuMenuMahasiswa(
    judul: String,
    deskripsi: String,
    tag: String,
    ikon: ImageVector,
    accentBg: Color,
    accentBorder: Color,
    accentColor: Color,
    aktif: Boolean,
    onClick: () -> Unit
) {
    val iconContainerBg = if (aktif) accentBg else colorResource(R.color.questify_chip_bg)
    val iconContainerBorder = if (aktif) {
        accentBorder
    } else {
        colorResource(R.color.questify_glass_border)
    }
    val iconTint = if (aktif) accentColor else colorResource(R.color.questify_text_muted)

    Surface(
        onClick = onClick,
        enabled = aktif,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(
            if (aktif) R.color.questify_glass_surface else R.color.questify_input_bg
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(dimensionResource(R.dimen.home_menu_icon_box)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                color = iconContainerBg,
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    iconContainerBorder
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = ikon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_md))
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    Text(
                        text = judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(
                            if (aktif) R.color.questify_text_primary
                            else R.color.questify_text_muted
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    HomeMhsBadgePill(
                        text = tag,
                        bgColor = iconContainerBg,
                        borderColor = iconContainerBorder,
                        textColor = iconTint
                    )
                }

                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(
                        if (aktif) R.color.questify_text_secondary
                        else R.color.questify_text_muted
                    )
                )
            }

            if (aktif) {
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                Surface(
                    modifier = Modifier.size(dimensionResource(R.dimen.home_arrow_box)),
                    shape = CircleShape,
                    color = colorResource(R.color.questify_chip_bg),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_glass_border)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlurBelajarCard() {
    val langkah = listOf(
        stringResource(R.string.home_mhs_workflow_step_1),
        stringResource(R.string.home_mhs_workflow_step_2),
        stringResource(R.string.home_mhs_workflow_step_3)
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.cd_info_icon),
                    tint = colorResource(R.color.questify_info_text),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                )
                Text(
                    text = stringResource(R.string.home_mhs_workflow_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
            }

            langkah.forEachIndexed { index, teks ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    Surface(
                        modifier = Modifier.size(dimensionResource(R.dimen.home_step_badge)),
                        shape = CircleShape,
                        color = colorResource(R.color.questify_chip_selected_bg),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_primary)
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (index + 1).toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.questify_text_primary)
                            )
                        }
                    }
                    Text(
                        text = teks,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeMhsBadgePill(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
        color = bgColor,
        border = BorderStroke(dimensionResource(R.dimen.stroke_thin), borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.badge_pad_h),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            )
        )
    }
}

@Composable
private fun DialogKonfirmasiLogoutMahasiswa(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.home_mhs_logout_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(text = stringResource(R.string.home_mhs_logout_message))
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_cancel),
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.questify_error_border),
                    contentColor = colorResource(R.color.questify_text_primary)
                )
            ) {
                Text(
                    text = stringResource(R.string.home_mhs_logout),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

private fun ambilInisialNamaMhs(nama: String): String {
    val bagian = nama.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        bagian.isEmpty() -> ""
        bagian.size == 1 -> bagian.first().take(2).uppercase()
        else -> (bagian.first().first().toString() + bagian[1].first().toString()).uppercase()
    }
}