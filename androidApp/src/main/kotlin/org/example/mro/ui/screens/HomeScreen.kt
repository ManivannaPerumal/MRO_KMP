package org.example.mro.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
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
import org.example.mro.sharedLogic.feature.auth.presentation.AuthViewModel
import org.example.mro.sharedLogic.feature.home.domain.model.*
import org.example.mro.sharedLogic.feature.home.presentation.HomeUiIntent
import org.example.mro.sharedLogic.feature.home.presentation.HomeUiState
import org.example.mro.sharedLogic.feature.home.presentation.HomeViewModel
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.MROTheme
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onOpenDrawer: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCountryDialog by remember { mutableStateOf(false) }

    HomeScreenContent(
        uiState = uiState,
        showCountryDialog = showCountryDialog,
        onShowCountryDialogChange = { showCountryDialog = it },
        onIntent = viewModel::onIntent,
        onNavigateToProductDetail = onNavigateToProductDetail,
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
    showCountryDialog: Boolean,
    onShowCountryDialogChange: (Boolean) -> Unit,
    onIntent: (HomeUiIntent) -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    if (showCountryDialog) {
        AlertDialog(
            onDismissRequest = { onShowCountryDialogChange(false) },
            title = { Text("Select Country & Currency", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Choose location preference:")
                    Spacer(modifier = Modifier.height(12.dp))
                    listOf(
                        Triple("Global", "IN", "USD"),
                        Triple("India", "91", "INR"),
                        Triple("Singapore", "65", "SGD"),
                        Triple("Malaysia", "60", "MYR"),
                        Triple("United States", "1", "USD"),
                        Triple("United Arab Emirates", "971", "AED")
                    ).forEach { (name, code, curr) ->
                        Text(
                            text = "$name (+$code)",
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onIntent(HomeUiIntent.SelectCountry(name, code, curr))
                                    onShowCountryDialogChange(false)
                                }
                                .padding(vertical = 10.dp)
                        )
                        HorizontalDivider(color = LightGrey)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onShowCountryDialogChange(false) }) {
                    Text("Close")
                }
            }
        )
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
                            contentDescription = "Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MRO",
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
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onNavigateToSearch("") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White
                                )
                            }

                            IconButton(
                                onClick = { onShowCountryDialogChange(true) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location",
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
                                        Toast.makeText(context, "Notifications", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notifications",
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
                                        Toast.makeText(context, "Messages", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Chat,
                                        contentDescription = "Chat",
                                        tint = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    val appLink = uiState.homePageData.appLink.ifBlank { "https://play.google.com/store/apps/details?id=org.example.mro" }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, "Check out MRO Marketplace: $appLink")
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Share MRO App")
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ThemeBlueColor),
                windowInsets = WindowInsets(0)
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            HomeScreenShimmer(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF8F9FA)),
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
                            onSelectCategory = { onNavigateToSearch(it.name) }
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // Section 3: New Products Horizontal List
                if (uiState.homePageData.newProducts.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "New Products",
                            onSeeAll = { onNavigateToSearch("New Products") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.homePageData.newProducts) { product ->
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
                items(uiState.homePageData.categorySections) { section ->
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
                            title = "Services",
                            onSeeAll = { onNavigateToSearch("Services") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.homePageData.services) { service ->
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
                contentDescription = "Banner",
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

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Top Categories",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4-Column Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.heightIn(max = if (isExpanded) 500.dp else 220.dp),
            userScrollEnabled = false
        ) {
            itemsIndexed(displayCategories) { _, category ->
                CategoryGridItem(category = category) {
                    onSelectCategory(category)
                }
            }

            // Expand/Collapse Toggle Button Item
            if (categories.size > 7) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleExpand() }
                            .padding(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = LightGrey
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                    contentDescription = if (isExpanded) "Less" else "More",
                                    tint = TextColor,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isExpanded) "Less" else "More",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextColor
                        )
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
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = RoundedCornerShape(12.dp),
            color = LightGrey
        ) {
            AsyncImage(
                model = category.imageUrl,
                contentDescription = category.name,
                modifier = Modifier.fillMaxSize().padding(6.dp),
                contentScale = ContentScale.Fit,
                onError = { println("[CoilImageError] Category image failed: ${category.imageUrl}, cause: ${it.result.throwable}") }
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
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
                text = "See all",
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
                        contentDescription = "See All",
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

    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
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
                        contentDescription = "Favorite",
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
            items(section.products) { product ->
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
    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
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
            showCountryDialog = false,
            onShowCountryDialogChange = {},
            onIntent = {},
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
