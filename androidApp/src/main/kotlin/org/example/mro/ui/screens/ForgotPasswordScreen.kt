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
import androidx.compose.material.icons.filled.ArrowBack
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
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiEffect
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onNavigateToOtp: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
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
                    text = "Select Country",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = uiState.countrySearchQuery,
                    onValueChange = { viewModel.onIntent(AuthUiIntent.OnCountrySearchQueryChanged(it)) },
                    placeholder = { Text("Search country or dial code...") },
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
                        Text("No countries found", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {

                Text(
                    text = "Forgot Password",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (uiState.forgotPasswordStep) {
                        1 -> "Enter your registered details to reset password"
                        2 -> "Enter verification code sent to +${uiState.countryCode} ${uiState.mobileNumber}"
                        3 -> "Create a new password for your account"
                        else -> "Enter details to reset password"
                    },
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
                            Text("Select Country", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.selectedCountry?.countryName ?: "Select Country",
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (uiState.countryCodes.isEmpty()) {
                                            viewModel.onIntent(AuthUiIntent.LoadCountryCodes)
                                        }
                                        isCountryPickerOpen = true
                                    },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Mobile Number", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.mobileNumber,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnMobileChanged(it)) },
                                leadingIcon = {
                                    Text(
                                        text = if (uiState.selectedCountry != null) "+${uiState.countryCode}" else "+",
                                        fontWeight = FontWeight.Bold,
                                        color = ThemeBlueColor,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                },
                                placeholder = { Text("Enter mobile number") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Email Address (Optional)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnEmailChanged(it)) },
                                placeholder = { Text("Enter email address") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true
                            )
                        }

                        // Step 2: OTP Verification
                        2 -> {
                            Text("Enter 6-Digit OTP", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = uiState.otpCode,
                                onValueChange = { if (it.length <= 6) viewModel.onIntent(AuthUiIntent.OnOtpCodeChanged(it)) },
                                placeholder = { Text("Enter OTP") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true
                            )
                        }

                        // Step 3: Password & Confirm Password
                        3 -> {
                            Text("New Password", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.password,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnPasswordChanged(it)) },
                                placeholder = { Text("Enter new password") },
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Confirm Password", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.confirmPassword,
                                onValueChange = { viewModel.onIntent(AuthUiIntent.OnConfirmPasswordChanged(it)) },
                                placeholder = { Text("Re-enter new password") },
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle confirm password visibility"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true
                            )
                        }
                    }

                    uiState.error?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            when (uiState.forgotPasswordStep) {
                                1 -> viewModel.onIntent(AuthUiIntent.SendForgotPasswordOtp)
                                2 -> viewModel.onIntent(AuthUiIntent.VerifyForgotPasswordOtp)
                                3 -> viewModel.onIntent(AuthUiIntent.SubmitChangePassword)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeBlueColor)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = when (uiState.forgotPasswordStep) {
                                    1 -> "Send OTP"
                                    2 -> "Confirm"
                                    3 -> "Confirm"
                                    else -> "Submit"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
