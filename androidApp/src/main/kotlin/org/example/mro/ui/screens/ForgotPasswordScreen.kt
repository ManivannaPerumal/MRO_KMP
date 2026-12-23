package org.example.mro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiEffect
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.components.MRToolbar
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onNavigateToOtp: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isCountryPickerOpen by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.onIntent(AuthUiIntent.LoadCountryCodes)
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                AuthUiEffect.PasswordChangedSuccess -> {
                    onBack()
                }
                is AuthUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    if (isCountryPickerOpen) {
        ModalBottomSheet(
            onDismissRequest = {
                isCountryPickerOpen = false
                viewModel.onIntent(AuthUiIntent.OnCountrySearchQueryChanged(""))
            },
            sheetState = sheetState,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.select_country_code),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = uiState.countrySearchQuery,
                    onValueChange = { viewModel.onIntent(AuthUiIntent.OnCountrySearchQueryChanged(it)) },
                    placeholder = { Text(stringResource(Res.string.search_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                val countries = uiState.filteredCountryCodes

                if (countries.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.loading), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = countries,
                            key = { index, country -> "${country.countryCode}_${country.countryName}_${country.shortCode}_$index" }
                        ) { _, country ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.onIntent(AuthUiIntent.SelectCountry(country))
                                        isCountryPickerOpen = false
                                        viewModel.onIntent(AuthUiIntent.OnCountrySearchQueryChanged(""))
                                    }
                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = country.countryName,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextColor
                                )
                                Text(
                                    text = "+${country.countryCode}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeBlueColor
                                )
                            }
                            HorizontalDivider(color = LightGrey)
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            MRToolbar(
                title = stringResource(Res.string.reset_password_title),
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.reset_password_title),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(Res.string.reset_password_subtitle),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // White Curved Container
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                shadowElevation = 10.dp,
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    when (uiState.forgotPasswordStep) {
                        // Step 1: Mobile & Country & Email
                        1 -> {
                            MRTextField(
                                value = uiState.selectedCountry?.countryName ?: stringResource(Res.string.select_country_code),
                                onValueChange = {},
                                label = stringResource(Res.string.select_country_code),
                                enabled = false,
                                modifier = Modifier.clickable {
                                    if (uiState.countryCodes.isEmpty()) {
                                        viewModel.onIntent(AuthUiIntent.LoadCountryCodes)
                                    }
                                    isCountryPickerOpen = true
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            MRTextField(
                                value = uiState.mobileNumber,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnMobileChanged(it)) },
                                label = stringResource(Res.string.mobile_number_label),
                                placeholder = stringResource(Res.string.enter_mobile_number),
                                leadingIcon = {
                                    Text(
                                        text = if (uiState.selectedCountry != null) "+${uiState.countryCode}" else "+",
                                        fontWeight = FontWeight.Bold,
                                        color = ThemeBlueColor,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            MRTextField(
                                value = uiState.email,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnEmailChanged(it)) },
                                label = stringResource(Res.string.email_address_label),
                                placeholder = stringResource(Res.string.enter_email_placeholder),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )
                        }

                        // Step 2: OTP Verification
                        2 -> {
                            MRTextField(
                                value = uiState.otpCode,
                                onValueChange = { if (it.length <= 6) viewModel.onIntent(AuthUiIntent.OnOtpCodeChanged(it)) },
                                label = stringResource(Res.string.otp_code_label),
                                placeholder = stringResource(Res.string.enter_otp_placeholder),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                            )
                        }

                        // Step 3: Password & Confirm Password
                        3 -> {
                            MRTextField(
                                value = uiState.password,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnPasswordChanged(it)) },
                                label = stringResource(Res.string.new_password_label),
                                placeholder = stringResource(Res.string.min_password_length_hint),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            MRTextField(
                                value = uiState.confirmPassword,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnConfirmPasswordChanged(it)) },
                                label = stringResource(Res.string.confirm_password_label),
                                placeholder = stringResource(Res.string.min_password_length_hint),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle confirm password visibility"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                        }
                    }

                    uiState.error?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    MRPrimaryButton(
                        text = when (uiState.forgotPasswordStep) {
                            1 -> stringResource(Res.string.proceed)
                            2 -> stringResource(Res.string.proceed)
                            3 -> stringResource(Res.string.save)
                            else -> stringResource(Res.string.proceed)
                        },
                        onClick = {
                            when (uiState.forgotPasswordStep) {
                                1 -> viewModel.onIntent(AuthUiIntent.SendForgotPasswordOtp)
                                2 -> viewModel.onIntent(AuthUiIntent.VerifyForgotPasswordOtp)
                                3 -> viewModel.onIntent(AuthUiIntent.SubmitChangePassword)
                            }
                        },
                        isLoading = uiState.isLoading
                    )
                }
            }
        }
    }
}
