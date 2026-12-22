package com.gas.questify.view

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.gas.questify.R
import com.gas.questify.repositori.UserSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHomePlaceholder(
    @StringRes titleRes: Int,
    @StringRes roleLabelRes: Int,
    @StringRes descriptionRes: Int,
    @ColorRes badgeColorRes: Int,
    session: UserSession,
    isLoggingOut: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                QuestifyTopAppBar(
                    title = stringResource(titleRes),
                    canNavigateBack = false,
                    actions = {
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            enabled = !isLoggingOut
                        ) {
                            if (isLoggingOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                    strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                    color = colorResource(R.color.questify_text_primary)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = stringResource(R.string.cd_logout)
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(dimensionResource(R.dimen.spacing_lg)),
                verticalArrangement = Arrangement.Top
            ) {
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
                            .padding(dimensionResource(R.dimen.spacing_lg))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                            color = colorResource(badgeColorRes)
                        ) {
                            Text(
                                text = stringResource(roleLabelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.questify_text_primary),
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.spacing_sm),
                                    vertical = dimensionResource(R.dimen.spacing_xs)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

                        Text(
                            text = stringResource(R.string.welcome_greeting),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.questify_text_secondary)
                        )

                        Text(
                            text = session.namaLengkap.ifBlank { session.email },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary)
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

                        Text(
                            text = session.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_muted)
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

                        Text(
                            text = stringResource(descriptionRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.dialog_logout_title)) },
            text = { Text(stringResource(R.string.dialog_logout_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(stringResource(R.string.action_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}