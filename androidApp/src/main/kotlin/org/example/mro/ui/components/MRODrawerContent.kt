package org.example.mro.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.mro.sharedLogic.core.NetworkResult
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.feature.subscription.domain.model.ActiveSubscriptionDetail
import org.example.mro.sharedLogic.feature.subscription.domain.usecase.GetActiveSubscriptionUseCase
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun MRODrawerContent(
    onCloseDrawer: () -> Unit,
    onNavigateToItem: (String) -> Unit = {},
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel(),
    authLocalDataSource: AuthLocalDataSource = koinInject(),
    getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase = koinInject()
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    val name = authLocalDataSource.userName.ifBlank { "User" }
    val mobile = authLocalDataSource.mobileNumber
    val countryCode = authLocalDataSource.countryCode.ifBlank { "91" }
    val partyId = authLocalDataSource.partyId
    val authToken = authLocalDataSource.authToken
    val isLoggedIn = authLocalDataSource.isLoggedIn

    var activeSubscription by remember { mutableStateOf<ActiveSubscriptionDetail?>(null) }

    LaunchedEffect(isLoggedIn, partyId) {
        if (isLoggedIn && partyId.isNotBlank()) {
            when (val result = getActiveSubscriptionUseCase(partyId, authToken)) {
                is NetworkResult.Success -> {
                    activeSubscription = result.data
                }
                else -> {
                    activeSubscription = null
                }
            }
        } else {
            activeSubscription = null
        }
    }

    val subTitle = stringResource(Res.string.subscription)
    val addProductTitle = stringResource(Res.string.add_product)
    val addServiceTitle = stringResource(Res.string.add_service)
    val allProductsTitle = stringResource(Res.string.all_products)
    val servicesTitle = stringResource(Res.string.services)
    val chatTitle = stringResource(Res.string.chat_messages)
    val profileTitle = stringResource(Res.string.my_profile)
    val enquiryTitle = stringResource(Res.string.enquiry)
    val aboutTitle = stringResource(Res.string.about_mro)
    val termsTitle = stringResource(Res.string.terms_and_conditions)
    val logoutTitle = stringResource(Res.string.logout)

    if (showLogoutDialog) {
        MRAlertDialog(
            title = stringResource(Res.string.logout_dialog_title),
            message = stringResource(Res.string.logout_dialog_message),
            confirmText = stringResource(Res.string.logout),
            dismissText = stringResource(Res.string.cancel),
            onConfirm = {
                showLogoutDialog = false
                authViewModel.onIntent(AuthUiIntent.Logout)
                onCloseDrawer()
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ThemeBlueColor)
                    .clickable {
                        onCloseDrawer()
                        onNavigateToItem("profile")
                    }
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Avatar",
                            modifier = Modifier.size(52.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isLoggedIn) name else stringResource(Res.string.guest_user),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (isLoggedIn && mobile.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "+$countryCode $mobile",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    val sub = activeSubscription
                    if (isLoggedIn && sub != null && sub.validUntilDate.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Subscribed",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SUBSCRIBED",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${sub.currency} ${sub.amountPaid}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "Valid Till : ${sub.validUntilDate}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Menu Items
            DrawerMenuItem(title = subTitle, icon = Icons.Default.LocalOffer) {
                onCloseDrawer()
                onNavigateToItem("subscription")
            }

            DrawerMenuItem(title = addProductTitle, icon = Icons.Default.Add) {
                onCloseDrawer()
                Toast.makeText(context, addProductTitle, Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = addServiceTitle, icon = Icons.Default.HomeRepairService) {
                onCloseDrawer()
                Toast.makeText(context, addServiceTitle, Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = allProductsTitle, icon = Icons.Default.Inventory2) {
                onCloseDrawer()
                Toast.makeText(context, allProductsTitle, Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = servicesTitle, icon = Icons.Default.Work) {
                onCloseDrawer()
                Toast.makeText(context, servicesTitle, Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = chatTitle, icon = Icons.AutoMirrored.Filled.Chat) {
                onCloseDrawer()
                Toast.makeText(context, chatTitle, Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = profileTitle, icon = Icons.Default.AccountCircle) {
                onCloseDrawer()
                onNavigateToItem("profile")
            }

            DrawerMenuItem(title = enquiryTitle, icon = Icons.Default.Mail) {
                onCloseDrawer()
                onNavigateToItem("enquiry")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LightGrey)

            DrawerMenuItem(title = aboutTitle, icon = Icons.Default.Info) {
                onCloseDrawer()
                onNavigateToItem("about")
            }

            DrawerMenuItem(title = termsTitle, icon = Icons.Default.Description) {
                onCloseDrawer()
                onNavigateToItem("terms")
            }

            if (isLoggedIn) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LightGrey)

                DrawerMenuItem(
                    title = logoutTitle,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    tint = Color.Red
                ) {
                    showLogoutDialog = true
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DrawerMenuItem(
    title: String,
    icon: ImageVector,
    tint: Color = TextColor,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = tint
        )
    }
}
