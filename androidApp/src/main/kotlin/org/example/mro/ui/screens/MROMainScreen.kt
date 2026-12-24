package org.example.mro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.example.mro.sharedLogic.core.datastore.AuthLocalDataSource
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRAlertDialog
import org.example.mro.ui.components.MRODrawerContent
import org.example.mro.ui.theme.ThemeBlueColor
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

enum class HomeBottomTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    BUYER("Buyer", Icons.Default.Favorite),
    POST_PRODUCT("Post Product", Icons.Default.Add),
    SELLER("Seller", Icons.Default.Store),
    SERVICE_PROVIDER("Service Provider", Icons.Default.Work)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MROMainScreen(
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToCategorySearch: (String, String, String) -> Unit = { _, _, _ -> },
    onNavigateToSearch: (String) -> Unit,
    onLogout: () -> Unit,
    authLocalDataSource: AuthLocalDataSource = koinInject()
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeBottomTab.HOME) }
    var showProfileScreen by rememberSaveable { mutableStateOf(false) }
    var showEnquiryScreen by rememberSaveable { mutableStateOf(false) }
    var showSubscriptionScreen by rememberSaveable { mutableStateOf(false) }
    var showSellerProductsScreen by rememberSaveable { mutableStateOf(false) }
    var isSellerProductMode by rememberSaveable { mutableStateOf(true) }
    var activeWebViewTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Login check helper for protected tabs matching Flutter behavior
    fun handleTabSelection(tab: HomeBottomTab) {
        if (tab == HomeBottomTab.HOME || authLocalDataSource.isLoggedIn) {
            selectedTab = tab
        } else {
            showLoginDialog = true
        }
    }

    // BackHandler: If WebView, Profile, Enquiry, Subscription, or SellerProducts visible, hide them; if drawer open, close drawer; else switch to Home
    BackHandler(enabled = activeWebViewTarget != null || showProfileScreen || showEnquiryScreen || showSubscriptionScreen || showSellerProductsScreen || drawerState.isOpen || selectedTab != HomeBottomTab.HOME) {
        if (activeWebViewTarget != null) {
            activeWebViewTarget = null
        } else if (showProfileScreen) {
            showProfileScreen = false
        } else if (showEnquiryScreen) {
            showEnquiryScreen = false
        } else if (showSubscriptionScreen) {
            showSubscriptionScreen = false
        } else if (showSellerProductsScreen) {
            showSellerProductsScreen = false
        } else if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            selectedTab = HomeBottomTab.HOME
        }
    }

    if (showLoginDialog) {
        MRAlertDialog(
            title = stringResource(Res.string.login_required_title),
            message = stringResource(Res.string.login_required_message),
            confirmText = stringResource(Res.string.login),
            dismissText = stringResource(Res.string.cancel),
            onConfirm = {
                showLoginDialog = false
                onLogout()
            },
            onDismiss = { showLoginDialog = false }
        )
    }

    val aboutTitleString = stringResource(Res.string.about_mro)
    val termsTitleString = stringResource(Res.string.terms_and_conditions)

    if (activeWebViewTarget != null) {
        val target = activeWebViewTarget!!
        WebViewScreen(
            title = target.first,
            url = target.second,
            onNavigateBack = { activeWebViewTarget = null }
        )
    } else if (showProfileScreen) {
        ProfileScreen(
            onNavigateBack = { showProfileScreen = false }
        )
    } else if (showEnquiryScreen) {
        EnquiryScreen(
            onNavigateBack = { showEnquiryScreen = false }
        )
    } else if (showSubscriptionScreen) {
        SubscriptionScreen(
            onNavigateBack = { showSubscriptionScreen = false }
        )
    } else if (showSellerProductsScreen) {
        SellerProductsScreen(
            isProduct = isSellerProductMode,
            onNavigateToProductDetail = onNavigateToProductDetail,
            onNavigateBack = { showSellerProductsScreen = false }
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = true,
            drawerContent = {
                MRODrawerContent(
                    onCloseDrawer = {
                        coroutineScope.launch { drawerState.close() }
                    },
                    onNavigateToItem = { route ->
                        when (route) {
                            "profile" -> showProfileScreen = true
                            "enquiry" -> showEnquiryScreen = true
                            "subscription" -> showSubscriptionScreen = true
                            "my_products" -> {
                                if (authLocalDataSource.isLoggedIn) {
                                    isSellerProductMode = true
                                    showSellerProductsScreen = true
                                } else {
                                    showLoginDialog = true
                                }
                            }
                            "my_services" -> {
                                if (authLocalDataSource.isLoggedIn) {
                                    isSellerProductMode = false
                                    showSellerProductsScreen = true
                                } else {
                                    showLoginDialog = true
                                }
                            }
                            "post_product" -> handleTabSelection(HomeBottomTab.POST_PRODUCT)
                            "service_provider" -> handleTabSelection(HomeBottomTab.SERVICE_PROVIDER)
                            "buyer" -> handleTabSelection(HomeBottomTab.BUYER)
                            "about" -> activeWebViewTarget = Pair(aboutTitleString, "https://fnrtechnologies.com/about-us/")
                            "terms" -> activeWebViewTarget = Pair(termsTitleString, "https://fnrtechnologies.com/terms-conditions/")
                        }
                    },
                    onLogout = onLogout
                )
            }
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets(0),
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
                                    onClick = { handleTabSelection(HomeBottomTab.POST_PRODUCT) },
                                    icon = {
                                        FloatingActionButton(
                                            onClick = { handleTabSelection(HomeBottomTab.POST_PRODUCT) },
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
                                    label = {
                                        Text(
                                            text = "Post Product",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            } else {
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { handleTabSelection(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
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
                                onNavigateToCategorySearch = onNavigateToCategorySearch,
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
                            AddProductScreen(
                                isProduct = true,
                                onNavigateToSubscription = { showSubscriptionScreen = true }
                            )
                        }
                        HomeBottomTab.SELLER -> {
                            PlaceholderTabContent(title = "Seller Dashboard", icon = Icons.Default.Store)
                        }
                        HomeBottomTab.SERVICE_PROVIDER -> {
                            AddProductScreen(
                                isProduct = false,
                                onNavigateToSubscription = { showSubscriptionScreen = true }
                            )
                        }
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
