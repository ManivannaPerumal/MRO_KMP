package org.example.mro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.mro.sharedLogic.feature.auth.domain.model.CountryCode
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiEffect
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.ui.utils.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OTPScreen(
    mobileNumber: String,
    countryCode: String,
    onNavigateToHome: () -> Unit,
    onNavigateToUserDetail: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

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
        topBar = { TopAppBar(title = { Text("OTP Verification") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Verification Code", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Enter the 4-digit code sent to +$activeCountryCode $mobileNumber", fontSize = 14.sp)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = uiState.otpCode,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnOtpCodeChanged(it)) },
                label = { Text("OTP Code") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            uiState.error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.onIntent(AuthUiIntent.SubmitOtp) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !uiState.isLoading && uiState.otpCode.length >= 4
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Verify & Continue", fontSize = 16.sp)
                }
            }
        }
    }
}
