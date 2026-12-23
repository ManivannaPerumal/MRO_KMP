package org.example.mro.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.mro.sharedLogic.feature.profile.presentation.ProfileUiEffect
import org.example.mro.sharedLogic.feature.profile.presentation.ProfileUiIntent
import org.example.mro.sharedLogic.feature.profile.presentation.ProfileUiState
import org.example.mro.sharedLogic.feature.profile.presentation.ProfileViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.components.shimmerEffect
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    val handleBackClick: () -> Unit = remember(onNavigateBack, backDispatcher) {
        {
            if (onNavigateBack != null) {
                onNavigateBack()
            } else {
                backDispatcher?.onBackPressed()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ProfileUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
                ProfileUiEffect.ProfileUpdatedSuccess -> {}
            }
        }
    }

    ProfileScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateBack = handleBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (ProfileUiIntent) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    var showCountryBottomSheet by remember { mutableStateOf(false) }

    MRScaffold(
        title = stringResource(Res.string.profile_title),
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                ProfileScreenShimmer()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Avatar
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(LightGrey)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Avatar",
                            modifier = Modifier.size(90.dp),
                            tint = ThemeBlueColor
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subscription Badge Row
                    if (uiState.subscriptionStatus.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(ThemeBlueColor.copy(alpha = 0.1f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Subscription",
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(Res.string.subscription_status_prefix),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Text(
                                text = uiState.subscriptionStatus,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeBlueColor
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Biometrics Card Tile
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, LightGrey)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = stringResource(Res.string.biometrics_lock),
                                    tint = ThemeBlueColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(Res.string.biometrics_lock),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Switch(
                                checked = uiState.isBiometricEnabled,
                                onCheckedChange = { enabled ->
                                    onIntent(ProfileUiIntent.ToggleBiometric(enabled))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ThemeBlueColor
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Form Inputs
                    // 1. Mobile Number (Disabled / Read-only)
                    Text(
                        text = stringResource(Res.string.mobile_number_label),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LightGrey)
                            .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "+${uiState.countryCode}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(24.dp)
                                    .background(Color.Gray.copy(alpha = 0.4f))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.mobileNumber.ifBlank { "N/A" },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Name
                    MRTextField(
                        value = uiState.name,
                        onValueChange = { onIntent(ProfileUiIntent.OnNameChanged(it)) },
                        label = stringResource(Res.string.name),
                        placeholder = stringResource(Res.string.enter_your_name),
                        leadingIcon = {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Name", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Email
                    MRTextField(
                        value = uiState.email,
                        onValueChange = { onIntent(ProfileUiIntent.OnEmailChanged(it)) },
                        label = stringResource(Res.string.email_address_label),
                        placeholder = stringResource(Res.string.enter_email_placeholder),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = "Email", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Address
                    MRTextField(
                        value = uiState.address,
                        onValueChange = { onIntent(ProfileUiIntent.OnAddressChanged(it)) },
                        label = stringResource(Res.string.address_label),
                        placeholder = stringResource(Res.string.enter_address_placeholder),
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = "Address", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. City
                    MRTextField(
                        value = uiState.city,
                        onValueChange = { onIntent(ProfileUiIntent.OnCityChanged(it)) },
                        label = stringResource(Res.string.city_label),
                        placeholder = stringResource(Res.string.enter_city_placeholder),
                        leadingIcon = {
                            Icon(Icons.Default.LocationCity, contentDescription = "City", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 6. PinCode
                    MRTextField(
                        value = uiState.pincode,
                        onValueChange = { onIntent(ProfileUiIntent.OnPincodeChanged(it)) },
                        label = stringResource(Res.string.pincode),
                        placeholder = stringResource(Res.string.enter_pincode_placeholder),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(Icons.Default.Pin, contentDescription = "PinCode", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 7. Referred By
                    MRTextField(
                        value = uiState.referredBy,
                        onValueChange = { if (it.length <= 6) onIntent(ProfileUiIntent.OnReferredByChanged(it)) },
                        label = stringResource(Res.string.referred_by),
                        placeholder = stringResource(Res.string.enter_referral_code),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Referred By", tint = ThemeBlueColor)
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 8. Country Selector
                    Text(
                        text = stringResource(Res.string.country),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                            .clickable { showCountryBottomSheet = true }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = "Country",
                                    tint = ThemeBlueColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = uiState.selectedCountry?.countryName ?: stringResource(Res.string.select_country),
                                    fontSize = 15.sp,
                                    color = if (uiState.selectedCountry != null) Color.Black else Color.Gray
                                )
                            }
                            Text(
                                text = stringResource(Res.string.change),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ThemeBlueColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Submit Button
                    MRPrimaryButton(
                        text = stringResource(Res.string.update_profile),
                        onClick = { onIntent(ProfileUiIntent.SubmitProfileUpdate) },
                        isLoading = uiState.isUpdating,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Country Search Modal Bottom Sheet
    if (showCountryBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                showCountryBottomSheet = false
                onIntent(ProfileUiIntent.OnCountrySearchQueryChanged(""))
            },
            sheetState = sheetState,
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Select Country",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = uiState.countrySearchQuery,
                    onValueChange = { onIntent(ProfileUiIntent.OnCountrySearchQueryChanged(it)) },
                    placeholder = { Text("Search country...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeBlueColor,
                        unfocusedBorderColor = LightGrey
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    items(
                        items = uiState.filteredCountryCodes,
                        key = { it.countryCode + it.countryName }
                    ) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onIntent(ProfileUiIntent.SelectCountry(country))
                                    showCountryBottomSheet = false
                                    onIntent(ProfileUiIntent.OnCountrySearchQueryChanged(""))
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = country.countryName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black
                            )
                            Text(
                                text = "+${country.countryCode}",
                                fontSize = 14.sp,
                                color = ThemeBlueColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = LightGrey)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar Shimmer
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Subscription Badge Shimmer
        Box(
            modifier = Modifier
                .width(180.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .shimmerEffect()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Biometrics Card Shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Form Field Shimmers
        repeat(8) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shimmerEffect()
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Submit Button Shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}
