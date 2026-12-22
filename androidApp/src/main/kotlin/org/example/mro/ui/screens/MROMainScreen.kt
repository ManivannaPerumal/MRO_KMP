package org.example.mro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.example.mro.ui.components.MRODrawerContent
import org.example.mro.ui.theme.ThemeBlueColor

enum class HomeBottomTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    BUYER("Buyer", Icons.Default.Favorite),
    POST_PRODUCT("Post Product", Icons.Default.Add),
    SELLER("Seller", Icons.Default.Store),
    PROFILE("Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MROMainScreen(
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(HomeBottomTab.HOME) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // BackHandler: If drawer is open, close drawer first; if not on Home tab, switch to Home tab
    BackHandler(enabled = drawerState.isOpen || selectedTab != HomeBottomTab.HOME) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            selectedTab = HomeBottomTab.HOME
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            MRODrawerContent(
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                },
                onLogout = onLogout
            )
        }
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    HomeBottomTab.entries.forEach { tab ->
                        if (tab == HomeBottomTab.POST_PRODUCT) {
                            // Center Elevated Floating Add Button
                            NavigationBarItem(
                                selected = false,
                                onClick = { selectedTab = HomeBottomTab.POST_PRODUCT },
                                icon = {
                                    FloatingActionButton(
                                        onClick = { selectedTab = HomeBottomTab.POST_PRODUCT },
                                        shape = CircleShape,
                                        containerColor = ThemeBlueColor,
                                        contentColor = Color.White,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Post Product",
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                },
                                label = { Text("Post Product", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        } else {
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ThemeBlueColor,
                                    selectedTextColor = ThemeBlueColor,
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Gray,
                                    indicatorColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    HomeBottomTab.HOME -> {
                        HomeScreen(
                            onNavigateToProductDetail = onNavigateToProductDetail,
                            onNavigateToSearch = onNavigateToSearch,
                            onOpenDrawer = {
                                coroutineScope.launch { drawerState.open() }
                            },
                            onLogout = onLogout
                        )
                    }
                    HomeBottomTab.BUYER -> {
                        PlaceholderTabContent(title = "Buyer Dashboard", icon = Icons.Default.Favorite)
                    }
                    HomeBottomTab.POST_PRODUCT -> {
                        PlaceholderTabContent(title = "Post New Product", icon = Icons.Default.Add)
                    }
                    HomeBottomTab.SELLER -> {
                        PlaceholderTabContent(title = "Seller Dashboard", icon = Icons.Default.Store)
                    }
                    HomeBottomTab.PROFILE -> {
                        PlaceholderTabContent(title = "My Profile & Services", icon = Icons.Default.Person, onLogout = onLogout)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderTabContent(
    title: String,
    icon: ImageVector,
    onLogout: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(64.dp),
            tint = ThemeBlueColor
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Feature module coming soon in KMP",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (onLogout != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = ThemeBlueColor)
            ) {
                Text("Logout")
            }
        }
    }
}
