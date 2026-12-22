package org.example.mro.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MRODrawerContent(
    onCloseDrawer: () -> Unit,
    onNavigateToItem: (String) -> Unit = {},
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = koinViewModel(),
    authLocalDataSource: AuthLocalDataSource = koinInject()
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    val name = authLocalDataSource.userName.ifBlank { "User" }
    val mobile = authLocalDataSource.mobileNumber
    val countryCode = authLocalDataSource.countryCode.ifBlank { "91" }
    val isLoggedIn = authLocalDataSource.isLoggedIn

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout from MRO?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.onIntent(AuthUiIntent.Logout)
                        onCloseDrawer()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeBlueColor)
                ) {
                    Text("Logout", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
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
                                text = if (isLoggedIn) name else "Guest User",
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

                    if (isLoggedIn) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Subscribed",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MRO MEMBER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Menu Items
            DrawerMenuItem(title = "Subscription", icon = Icons.Default.LocalOffer) {
                onCloseDrawer()
                Toast.makeText(context, "Subscription Plans", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Add Product", icon = Icons.Default.Add) {
                onCloseDrawer()
                Toast.makeText(context, "Add Product", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Add Service", icon = Icons.Default.HomeRepairService) {
                onCloseDrawer()
                Toast.makeText(context, "Add Service", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "All Products", icon = Icons.Default.Inventory2) {
                onCloseDrawer()
                Toast.makeText(context, "All Products", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Services", icon = Icons.Default.Work) {
                onCloseDrawer()
                Toast.makeText(context, "Services", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Chat Messages", icon = Icons.AutoMirrored.Filled.Chat) {
                onCloseDrawer()
                Toast.makeText(context, "Chat Messages", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "My Profile", icon = Icons.Default.AccountCircle) {
                onCloseDrawer()
                Toast.makeText(context, "My Profile", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Enquiry", icon = Icons.Default.Mail) {
                onCloseDrawer()
                Toast.makeText(context, "Enquiry", Toast.LENGTH_SHORT).show()
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LightGrey)

            DrawerMenuItem(title = "About MRO On Hand", icon = Icons.Default.Info) {
                onCloseDrawer()
                Toast.makeText(context, "About MRO On Hand", Toast.LENGTH_SHORT).show()
            }

            DrawerMenuItem(title = "Terms & Conditions", icon = Icons.Default.Description) {
                onCloseDrawer()
                Toast.makeText(context, "Terms & Conditions", Toast.LENGTH_SHORT).show()
            }

            if (isLoggedIn) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = LightGrey)

                DrawerMenuItem(
                    title = "Logout",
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
