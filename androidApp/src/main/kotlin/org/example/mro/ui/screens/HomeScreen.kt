package org.example.mro.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.example.mro.R
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiIntent
import org.example.mro.sharedLogic.feature.auth.presentation.AuthUiState
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.feature.home.domain.model.*
import org.example.mro.sharedLogic.feature.home.presentation.HomeUiIntent
import org.example.mro.sharedLogic.feature.home.presentation.HomeUiState
import org.example.mro.sharedLogic.feature.home.presentation.HomeViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.mro.ui.components.MRCard
import org.jetbrains.compose.resources.stringResource
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.MROTheme
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToCategorySearch: (String, String, String) -> Unit = { _, _, _ -> },
    onNavigateToSearch: (String) -> Unit,
    onOpenDrawer: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    var showCountryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showCountryDialog) {
        if (showCountryDialog) {
            authViewModel.onIntent(AuthUiIntent.LoadCountryCodes)
        }
    }

    HomeScreenContent(
        uiState = uiState,
        authUiState = authUiState,
        showCountryDialog = showCountryDialog,
        onShowCountryDialogChange = { showCountryDialog = it },
        onIntent = viewModel::onIntent,
        onAuthIntent = authViewModel::onIntent,
        onNavigateToProductDetail = onNavigateToProductDetail,
        onNavigateToCategorySearch = onNavigateToCategorySearch,
        onNavigateToSearch = onNavigateToSearch,
        onOpenDrawer = onOpenDrawer,
        onLogout = {
            authViewModel.onIntent(AuthUiIntent.Logout)
            onLogout()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    authUiState: AuthUiState,
    showCountryDialog: Boolean,
    onShowCountryDialogChange: (Boolean) -> Unit,
    onIntent: (HomeUiIntent) -> Unit,
    onAuthIntent: (AuthUiIntent) -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToCategorySearch: (String, String, String) -> Unit = { _, _, _ -> },
    onNavigateToSearch: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    if (showCountryDialog) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                onShowCountryDialogChange(false)
                onAuthIntent(AuthUiIntent.OnCountrySearchQueryChanged(""))
            },
            sheetState = sheetState,
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White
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
                    value = authUiState.countrySearchQuery,
                    onValueChange = { onAuthIntent(AuthUiIntent.OnCountrySearchQueryChanged(it)) },
                    placeholder = { Text("Search country or dial code...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeBlueColor,
                        unfocusedBorderColor = LightGrey
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                val countries = authUiState.filteredCountryCodes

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
                        items(
                            items = countries,
                            key = { country -> "${country.countryCode}_${country.countryName}" }
                        ) { country ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onIntent(HomeUiIntent.SelectCountry(country.countryName, country.countryCode, country.currencyCode))
                                        onShowCountryDialogChange(false)
                                        onAuthIntent(AuthUiIntent.OnCountrySearchQueryChanged(""))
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = stringResource(Res.string.app_name),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.app_name),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(Res.string.cd_menu),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    val notifToastText = stringResource(Res.string.toast_notifications)
                    val msgToastText = stringResource(Res.string.toast_messages)
                    val shareMsgPrefix = stringResource(Res.string.share_message_prefix)
                    val shareTitle = stringResource(Res.string.share_chooser_title)

                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onNavigateToCategorySearch("", "", "") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = stringResource(Res.string.cd_search),
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = { onShowCountryDialogChange(true) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = stringResource(Res.string.cd_location),
                                    tint = Color.White
                                )
                            }

                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationsCount > 0) {
                                        Badge { Text("${uiState.unreadNotificationsCount}") }
                                    }
                                }
                            ) {
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, notifToastText, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = stringResource(Res.string.cd_notifications),
                                        tint = Color.White
                                    )
                                }
                            }

                            BadgedBox(
                                badge = {
                                    if (uiState.unreadChatsCount > 0) {
                                        Badge { Text("${uiState.unreadChatsCount}") }
                                    }
                                }
                            ) {
                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, msgToastText, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = stringResource(Res.string.cd_chat),
                                        tint = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    val appLink = uiState.homePageData.appLink.ifBlank { "https://play.google.com/store/apps/details?id=org.example.mro" }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, "$shareMsgPrefix$appLink")
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, shareTitle)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(Res.string.cd_share),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ThemeBlueColor),
                windowInsets = TopAppBarDefaults.windowInsets
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            // Pinned Offline Indicator Banner with Animated Visibility
            AnimatedVisibility(
                visible = uiState.isOfflineMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFF3CD),
                    border = BorderStroke(1.dp, Color(0xFFFFEEBA))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = stringResource(Res.string.cd_offline),
                                tint = Color(0xFF856404),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.network_offline),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF856404)
                            )
                        }

                        TextButton(
                            onClick = { onIntent(HomeUiIntent.RefreshHomeData) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(Res.string.retry),
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(Res.string.retry),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeBlueColor
                            )
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { onIntent(HomeUiIntent.RefreshHomeData) },
                modifier = Modifier.fillMaxSize()
            ) {
                if (uiState.isLoading) {
                    HomeScreenShimmer(modifier = Modifier.fillMaxSize())
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // Section 1: Banner Slider
                        if (uiState.homePageData.banners.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(5.dp))
                                BannerSliderSection(banners = uiState.homePageData.banners)
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        // Section 2: Top Categories Grid (4-Column)
                        if (uiState.homePageData.categories.isNotEmpty()) {
                            item {
                                CategoriesGridSection(
                                    categories = uiState.homePageData.categories,
                                    isExpanded = uiState.isCategoriesExpanded,
                                    onToggleExpand = { onIntent(HomeUiIntent.ToggleCategoriesExpand) },
                                    onSelectCategory = { onNavigateToCategorySearch(it.id, it.name, "") }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }

                        // Section 3: New Products Horizontal List
                        if (uiState.homePageData.newProducts.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = stringResource(Res.string.new_products),
                                    onSeeAll = { onNavigateToSearch("New Products") }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = uiState.homePageData.newProducts,
                                        key = { product -> product.id }
                                    ) { product ->
                                        ProductCardItem(
                                            product = product,
                                            onClick = { onNavigateToProductDetail(product.id) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }

                        // Section 4: Category-wise Product Sections
                        items(
                            items = uiState.homePageData.categorySections,
                            key = { section -> section.categoryName }
                        ) { section ->
                            CategoryProductSection(
                                section = section,
                                onSeeAll = { onNavigateToSearch(section.categoryName) },
                                onProductClick = { onNavigateToProductDetail(it) }
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Section 5: Services Section
                        if (uiState.homePageData.services.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = stringResource(Res.string.services),
                                    onSeeAll = { onNavigateToSearch("Services") }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = uiState.homePageData.services,
                                        key = { service -> service.id }
                                    ) { service ->
                                        ServiceCardItem(service = service)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BannerSliderSection(banners: List<org.example.mro.sharedLogic.feature.home.domain.model.Banner>) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = banners[page].imageUrl,
                contentDescription = stringResource(Res.string.cd_banner),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { println("[CoilImageError] Banner image failed: ${banners[page].imageUrl}, cause: ${it.result.throwable}") }
            )
        }

        // Dot Indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(banners.size) { index ->
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == index) ThemeBlueColor else Color.White.copy(alpha = 0.7f))
                )
            }
        }
    }
}

@Composable
fun CategoriesGridSection(
    categories: List<Category>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectCategory: (Category) -> Unit
) {
    val displayCategories = if (!isExpanded && categories.size > 7) {
        categories.take(7)
    } else {
        categories
    }

    val showToggle = categories.size > 7
    val allGridItemsCount = displayCategories.size + if (showToggle) 1 else 0
    val rows = (allGridItemsCount + 3) / 4

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = stringResource(Res.string.top_categories),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4-Column Grid Rows with Smooth Animated Content Expansion
        Column(
            modifier = Modifier.animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (rowIndex in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (colIndex in 0 until 4) {
                        val itemIndex = rowIndex * 4 + colIndex
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (itemIndex < displayCategories.size) {
                                val category = displayCategories[itemIndex]
                                CategoryGridItem(category = category) {
                                    onSelectCategory(category)
                                }
                            } else if (showToggle && itemIndex == displayCategories.size) {
                                // Expand / Collapse Toggle Item
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleExpand() }
                                        .padding(2.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(64.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = LightGrey,
                                        shadowElevation = 2.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                                contentDescription = if (isExpanded) "Less" else "More",
                                                tint = TextColor,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isExpanded) stringResource(Res.string.see_less) else stringResource(Res.string.see_more),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryGridItem(category: Category, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(2.dp)
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(12.dp),
            color = LightGrey,
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = category.imageUrl,
                    contentDescription = category.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentScale = ContentScale.Crop,
                    onError = { println("[CoilImageError] Category image failed: ${category.imageUrl}, cause: ${it.result.throwable}") }
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onSeeAll() }
        ) {
            Text(
                text = stringResource(Res.string.see_all),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                modifier = Modifier.size(24.dp),
                shape = CircleShape,
                color = ThemeBlueColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(Res.string.cd_see_all),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCardItem(product: ProductSummary, onClick: () -> Unit) {
    var isFav by remember { mutableStateOf(product.favourite == 1) }

    MRCard(
        modifier = Modifier.width(160.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { println("[CoilImageError] Product image failed: ${product.imageUrl}, cause: ${it.result.throwable}") }
                )

                IconButton(
                    onClick = { isFav = !isFav },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(Res.string.cd_favorite),
                        tint = if (isFav) Color.Red else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${product.currency} ${product.price}",
                fontSize = 13.sp,
                color = ThemeBlueColor,
                fontWeight = FontWeight.Bold
            )

            if (product.sellerName.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.sellerName,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
    }
}

@Composable
fun CategoryProductSection(
    section: CategorySection,
    onSeeAll: () -> Unit,
    onProductClick: (String) -> Unit
) {
    Column {
        SectionHeader(title = section.categoryName, onSeeAll = onSeeAll)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = section.products,
                key = { product -> product.id }
            ) { product ->
                ProductCardItem(
                    product = product,
                    onClick = { onProductClick(product.id) }
                )
            }
        }
    }
}

@Composable
fun ServiceCardItem(service: ServiceSummary) {
    MRCard(
        modifier = Modifier.width(160.dp)
    ) {
        AsyncImage(
            model = service.imageUrl,
            contentDescription = service.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = service.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${service.currency} ${service.price}",
            fontSize = 13.sp,
            color = ThemeBlueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun Modifier.shimmerEffect(): Modifier {
    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )

    return this.background(brush)
}

@Composable
fun HomeScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Banner Slider Shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )

        // 2. Categories Section Shimmer
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmerEffect()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(4) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .shimmerEffect()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(12.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmerEffect()
                        )
                    }
                }
            }
        }

        // 3. New Products Section Shimmer
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shimmerEffect()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) {
                    Card(
                        modifier = Modifier.width(160.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmerEffect()
                            )
                        }
                    }
                }
            }
        }

        // 4. Category Products Section Shimmer
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shimmerEffect()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) {
                    Card(
                        modifier = Modifier.width(160.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmerEffect()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MROTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                homePageData = HomePageData(
                    banners = listOf(
                        Banner("1", ""),
                        Banner("2", "")
                    ),
                    categories = listOf(
                        Category("1", "Adhesive & Sealants", ""),
                        Category("2", "Automation", ""),
                        Category("3", "Electrical", ""),
                        Category("4", "Electronics", ""),
                        Category("5", "CNC Machine", ""),
                        Category("6", "AHU", ""),
                        Category("7", "Automobile", "")
                    ),
                    newProducts = listOf(
                        ProductSummary("1", "Industrial Bearing", "1250", "INR", "", "MRO Supplier"),
                        ProductSummary("2", "Digital Multimeter", "850", "INR", "", "Tech Solutions")
                    )
                )
            ),
            authUiState = AuthUiState(),
            showCountryDialog = false,
            onShowCountryDialogChange = {},
            onIntent = {},
            onAuthIntent = {},
            onNavigateToProductDetail = {},
            onNavigateToSearch = {},
            onOpenDrawer = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenShimmerPreview() {
    MROTheme {
        HomeScreenShimmer()
    }
}
