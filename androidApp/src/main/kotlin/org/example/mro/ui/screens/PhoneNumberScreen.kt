package org.example.mro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import org.example.mro.R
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
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneNumberScreen(
    onNavigateToOtp: (String, String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isCountryPickerOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mobileFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    var shouldFocusMobile by remember { mutableStateOf(false) }

    LaunchedEffect(shouldFocusMobile) {
        if (shouldFocusMobile) {
            mobileFocusRequester.requestFocus()
            shouldFocusMobile = false
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    LaunchedEffect(uiState.userExists) {
        if (uiState.userExists) {
            passwordFocusRequester.requestFocus()
            scrollState.animateScrollTo(scrollState.maxValue)
        } else {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onIntent(AuthUiIntent.LoadCountryCodes)
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                AuthUiEffect.NavigateToOtpScreen -> {
                    val selectedCode = uiState.countryCode.ifBlank { uiState.selectedCountry?.countryCode ?: "91" }
                    onNavigateToOtp(uiState.mobileNumber, selectedCode)
                }
                AuthUiEffect.NavigateToHomeScreen -> {
                    onNavigateToHome()
                }
                AuthUiEffect.NavigateToForgotPasswordScreen -> {
                    onNavigateToForgotPassword()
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
                                        shouldFocusMobile = true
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

    MRScaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "MRO Logo",
                modifier = Modifier.size(165.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Welcome", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (uiState.userExists) "Welcome back! Enter password to login." else "Enter your details to proceed",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Country Selector Button
            Text("Select Country", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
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

            // Phone Number Input with Dial Code Prefix
            Text("Mobile Number", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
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
                placeholder = { Text(stringResource(Res.string.enter_mobile_number)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(mobileFocusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // If user DOES NOT exist -> Show Email input
            if (!uiState.userExists) {
                Text("Email Address (Optional)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = { viewModel.onIntent(AuthUiIntent.OnEmailChanged(it)) },
                    placeholder = { Text("Enter email address") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
            } else {
                // If user DOES exist -> Show Password input + Forgot Password option
                Text("Password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = { viewModel.onIntent(AuthUiIntent.OnPasswordChanged(it)) },
                    placeholder = { Text(stringResource(Res.string.enter_password_placeholder)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(passwordFocusRequester),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Forgot Password Clickable Text
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = stringResource(Res.string.forgot_password),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            viewModel.onIntent(AuthUiIntent.OnForgotPasswordClicked)
                        }
                    )
                }
            }

            uiState.error?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = { viewModel.onIntent(AuthUiIntent.SubmitPhoneOrCheckUser) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !uiState.isLoading && uiState.selectedCountry != null && uiState.mobileNumber.length >= 7
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (uiState.userExists) stringResource(Res.string.login) else stringResource(Res.string.proceed),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
