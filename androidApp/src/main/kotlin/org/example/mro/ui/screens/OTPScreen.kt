package org.example.mro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiEffect
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.components.MRToolbar
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun OTPScreen(
    mobileNumber: String,
    countryCode: String,
    onNavigateToHome: () -> Unit,
    onNavigateToUserDetail: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val activeCountryCode = remember(countryCode, uiState.countryCode) {
        if (countryCode.isNotBlank()) countryCode.replace("+", "").trim() else uiState.countryCode
    }

    LaunchedEffect(mobileNumber, countryCode) {
        viewModel.onIntent(AuthUiIntent.OnMobileChanged(mobileNumber))
        if (activeCountryCode.isNotBlank()) {
            viewModel.onIntent(
                AuthUiIntent.SelectCountry(
                    CountryCode(
                        countryName = "Selected",
                        countryCode = activeCountryCode,
                        currencyCode = "INR",
                        shortCode = "IN"
                    )
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                AuthUiEffect.NavigateToHomeScreen -> onNavigateToHome()
                AuthUiEffect.NavigateToUserDetailScreen -> onNavigateToUserDetail()
                is AuthUiEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = { MRToolbar(title = stringResource(Res.string.otp_title)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(Res.string.verification_code_header), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(Res.string.enter_otp_code_sent_to, "+$activeCountryCode $mobileNumber"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(28.dp))

            MRTextField(
                value = uiState.otpCode,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnOtpCodeChanged(it)) },
                label = stringResource(Res.string.otp_code_label),
                placeholder = stringResource(Res.string.enter_otp_placeholder),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = uiState.error != null,
                errorMessage = uiState.error
            )

            Spacer(modifier = Modifier.height(28.dp))

            MRPrimaryButton(
                text = stringResource(Res.string.verify_and_continue),
                onClick = { viewModel.onIntent(AuthUiIntent.SubmitOtp) },
                isLoading = uiState.isLoading,
                enabled = uiState.otpCode.length >= 4
            )
        }
    }
}
