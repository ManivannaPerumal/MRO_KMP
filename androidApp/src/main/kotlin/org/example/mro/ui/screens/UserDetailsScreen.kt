package org.example.mro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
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
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserDetailsScreen(
    onNavigateToHome: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                AuthUiEffect.NavigateToHomeScreen -> onNavigateToHome()
                is AuthUiEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = { MRToolbar(title = stringResource(Res.string.complete_registration_title)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text(stringResource(Res.string.create_account_header), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(stringResource(Res.string.enter_details_subtitle), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(20.dp))

            // Name
            MRTextField(
                value = uiState.name,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnNameChanged(it)) },
                label = stringResource(Res.string.full_name_label),
                placeholder = stringResource(Res.string.enter_full_name_placeholder)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Mobile Number (Read only)
            MRTextField(
                value = "+${uiState.countryCode} ${uiState.mobileNumber}",
                onValueChange = {},
                label = stringResource(Res.string.mobile_number_label),
                enabled = false
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Email
            MRTextField(
                value = uiState.email,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnEmailChanged(it)) },
                label = stringResource(Res.string.email_address_label),
                placeholder = stringResource(Res.string.enter_email_placeholder),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Address
            MRTextField(
                value = uiState.address,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnAddressChanged(it)) },
                label = stringResource(Res.string.address_label),
                placeholder = stringResource(Res.string.enter_address_placeholder)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // City
            MRTextField(
                value = uiState.city,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnCityChanged(it)) },
                label = stringResource(Res.string.city_label),
                placeholder = stringResource(Res.string.enter_city_placeholder)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // PinCode
            MRTextField(
                value = uiState.pincode,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnPincodeChanged(it)) },
                label = stringResource(Res.string.pincode_label),
                placeholder = stringResource(Res.string.enter_pincode_placeholder),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password
            MRTextField(
                value = uiState.password,
                onValueChange = { viewModel.onIntent(AuthUiIntent.OnPasswordChanged(it)) },
                label = stringResource(Res.string.password_label),
                placeholder = stringResource(Res.string.min_password_length_hint),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Terms & Conditions Checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = uiState.isTermsAccepted,
                    onCheckedChange = { viewModel.onIntent(AuthUiIntent.ToggleTermsAccepted(it)) }
                )
                Text(
                    text = stringResource(Res.string.i_agree_with),
                    fontSize = 13.sp
                )
                Text(
                    text = stringResource(Res.string.terms_and_conditions),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "Opening Terms & Conditions", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            uiState.error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            MRPrimaryButton(
                text = stringResource(Res.string.register_and_proceed),
                onClick = { viewModel.onIntent(AuthUiIntent.RegisterUser) },
                isLoading = uiState.isLoading
            )
        }
    }
}
