package org.example.mro.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
import org.example.mro.sharedLogic.feature.enquiry.presentation.EnquiryUiEffect
import org.example.mro.sharedLogic.feature.enquiry.presentation.EnquiryUiIntent
import org.example.mro.sharedLogic.feature.enquiry.presentation.EnquiryUiState
import org.example.mro.sharedLogic.feature.enquiry.presentation.EnquiryViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnquiryScreen(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: EnquiryViewModel = koinViewModel()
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
                is EnquiryUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
                EnquiryUiEffect.EnquirySubmittedSuccess -> {}
            }
        }
    }

    EnquiryScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateBack = handleBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnquiryScreenContent(
    uiState: EnquiryUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (EnquiryUiIntent) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    var isUserTypeDropdownExpanded by remember { mutableStateOf(false) }

    MRScaffold(
        title = stringResource(Res.string.enquiry_title),
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Name
            MRTextField(
                value = uiState.name,
                onValueChange = { onIntent(EnquiryUiIntent.OnNameChanged(it)) },
                label = stringResource(Res.string.name),
                placeholder = stringResource(Res.string.enter_your_name),
                leadingIcon = {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Name", tint = ThemeBlueColor)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Phone Number
            MRTextField(
                value = uiState.phoneNumber,
                onValueChange = { onIntent(EnquiryUiIntent.OnPhoneChanged(it)) },
                label = stringResource(Res.string.phone_number),
                placeholder = stringResource(Res.string.enter_phone_number),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = "Phone Number", tint = ThemeBlueColor)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Email
            MRTextField(
                value = uiState.email,
                onValueChange = { onIntent(EnquiryUiIntent.OnEmailChanged(it)) },
                label = stringResource(Res.string.email_address_label),
                placeholder = stringResource(Res.string.enter_email_placeholder),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = "Email", tint = ThemeBlueColor)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4. User Type Selector
            Text(
                text = stringResource(Res.string.user_type),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            ExposedDropdownMenuBox(
                expanded = isUserTypeDropdownExpanded,
                onExpandedChange = { isUserTypeDropdownExpanded = !isUserTypeDropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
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
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Type",
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.selectedUserType ?: stringResource(Res.string.select_user_type),
                                fontSize = 15.sp,
                                color = if (uiState.selectedUserType != null) Color.Black else Color.Gray
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown",
                            tint = ThemeBlueColor
                        )
                    }
                }

                ExposedDropdownMenu(
                    expanded = isUserTypeDropdownExpanded,
                    onDismissRequest = { isUserTypeDropdownExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    uiState.userTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(text = type, fontSize = 15.sp, color = TextColor) },
                            onClick = {
                                onIntent(EnquiryUiIntent.OnUserTypeSelected(type))
                                isUserTypeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Comments
            Text(
                text = stringResource(Res.string.comments),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = uiState.comments,
                onValueChange = { onIntent(EnquiryUiIntent.OnCommentsChanged(it)) },
                placeholder = { Text(stringResource(Res.string.enter_comments)) },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments", tint = ThemeBlueColor)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeBlueColor,
                    unfocusedBorderColor = LightGrey
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 6. Submit Button
            MRPrimaryButton(
                text = stringResource(Res.string.submit),
                onClick = { onIntent(EnquiryUiIntent.SubmitEnquiry) },
                isLoading = uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
