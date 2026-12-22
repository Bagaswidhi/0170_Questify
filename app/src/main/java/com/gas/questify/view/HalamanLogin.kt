package com.gas.questify.view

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.viewmodel.LoginViewModel
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.StatusUiLogin

@Composable
fun HalamanLogin(
    modifier: Modifier = Modifier,
    loginViewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val formState by loginViewModel.formState.collectAsStateWithLifecycle()
    val statusUiLogin by loginViewModel.statusUiLogin.collectAsStateWithLifecycle()
    val isLoading = statusUiLogin is StatusUiLogin.Loading

    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    QuestifyGradientBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.spacing_lg)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Identitas Aplikasi
            Surface(
                modifier = Modifier.size(dimensionResource(R.dimen.logo_container_size)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                color = colorResource(R.color.questify_glass_surface),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = stringResource(R.string.cd_app_logo),
                        tint = colorResource(R.color.questify_text_primary),
                        modifier = Modifier.size(dimensionResource(R.dimen.logo_icon_size))
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary)
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_text_secondary),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xl)))

            // Kartu Login Translucent
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                color = colorResource(R.color.questify_glass_surface),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                ),
                tonalElevation = dimensionResource(R.dimen.card_elevation)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.spacing_lg))
                ) {
                    Text(
                        text = stringResource(R.string.login_card_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

                    Text(
                        text = stringResource(R.string.login_card_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary)
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))

                    // Pesan Error Server
                    if (statusUiLogin is StatusUiLogin.Error) {
                        val errorMsg = (statusUiLogin as StatusUiLogin.Error).message
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            color = colorResource(R.color.questify_error_bg),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_error_border)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = stringResource(R.string.cd_error_icon),
                                    tint = colorResource(R.color.questify_error_text),
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = errorMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.questify_error_text)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
                    }

                    // Input Email
                    OutlinedTextField(
                        value = formState.uiStateLogin.detailLogin.email,
                        onValueChange = loginViewModel::updateEmail,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        singleLine = true,
                        label = { Text(stringResource(R.string.label_email)) },
                        placeholder = { Text(stringResource(R.string.placeholder_email)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = stringResource(R.string.cd_email_icon)
                            )
                        },
                        isError = formState.emailErrorRes != null,
                        supportingText = {
                            formState.emailErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    color = colorResource(R.color.questify_error_text)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = questifyInputColors()
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

                    // Input Password
                    OutlinedTextField(
                        value = formState.uiStateLogin.detailLogin.password,
                        onValueChange = loginViewModel::updatePassword,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        singleLine = true,
                        label = { Text(stringResource(R.string.label_password)) },
                        placeholder = { Text(stringResource(R.string.placeholder_password)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.cd_password_icon)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = stringResource(R.string.cd_toggle_password)
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        isError = formState.passwordErrorRes != null,
                        supportingText = {
                            formState.passwordErrorRes?.let { resId ->
                                Text(
                                    text = stringResource(resId),
                                    color = colorResource(R.color.questify_error_text)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                loginViewModel.login()
                            }
                        ),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = questifyInputColors()
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))

                    // Tombol Masuk
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            loginViewModel.login()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height)),
                        enabled = formState.uiStateLogin.isEntryValid && !isLoading,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_primary),
                            contentColor = colorResource(R.color.questify_text_primary),
                            disabledContainerColor = colorResource(R.color.questify_primary_disabled),
                            disabledContentColor = colorResource(R.color.questify_text_secondary)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_text_primary)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(text = stringResource(R.string.login_loading))
                        } else {
                            Text(
                                text = stringResource(R.string.action_login),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))

            Text(
                text = stringResource(R.string.login_admin_notice),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_muted),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QuestifyGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgTop = colorResource(R.color.questify_bg_top)
    val bgBottom = colorResource(R.color.questify_bg_bottom)
    val glowPrimary = colorResource(R.color.questify_glow_primary)
    val glowSecondary = colorResource(R.color.questify_glow_secondary)
    val orbSize = dimensionResource(R.dimen.glow_orb_size)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
    ) {
        Box(
            modifier = Modifier
                .size(orbSize)
                .align(Alignment.TopStart)
                .offset(
                    x = -dimensionResource(R.dimen.spacing_xl),
                    y = -dimensionResource(R.dimen.spacing_xl)
                )
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(glowPrimary, Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .size(orbSize)
                .align(Alignment.BottomEnd)
                .offset(
                    x = dimensionResource(R.dimen.spacing_xl),
                    y = dimensionResource(R.dimen.spacing_xl)
                )
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(glowSecondary, Color.Transparent)))
        )
        content()
    }
}

@Composable
private fun questifyInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colorResource(R.color.questify_text_primary),
    unfocusedTextColor = colorResource(R.color.questify_text_primary),
    disabledTextColor = colorResource(R.color.questify_text_muted),
    focusedContainerColor = colorResource(R.color.questify_input_bg),
    unfocusedContainerColor = colorResource(R.color.questify_input_bg),
    focusedBorderColor = colorResource(R.color.questify_primary),
    unfocusedBorderColor = colorResource(R.color.questify_glass_border),
    errorBorderColor = colorResource(R.color.questify_error_border),
    focusedLabelColor = colorResource(R.color.questify_text_primary),
    unfocusedLabelColor = colorResource(R.color.questify_text_secondary),
    focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    focusedLeadingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
    focusedTrailingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
    cursorColor = colorResource(R.color.questify_text_primary)
)