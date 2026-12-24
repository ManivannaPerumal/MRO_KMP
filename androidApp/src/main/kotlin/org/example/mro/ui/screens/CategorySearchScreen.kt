package org.example.mro.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.domain.model.ProductSortType
import org.example.mro.sharedLogic.feature.product.presentation.CategorySearchUiEffect
import org.example.mro.sharedLogic.feature.product.presentation.CategorySearchUiIntent
import org.example.mro.sharedLogic.feature.product.presentation.CategorySearchUiState
import org.example.mro.sharedLogic.feature.product.presentation.CategorySearchViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.theme.ThemeBlueOpacityColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategorySearchScreen(
    categoryId: String = "",
    categoryName: String = "",
    initialQuery: String = "",
    onNavigateToProductDetail: (String) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    viewModel: CategorySearchViewModel = koinViewModel()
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

    LaunchedEffect(categoryId, categoryName, initialQuery) {
        viewModel.onIntent(CategorySearchUiIntent.InitSearch(categoryId, categoryName, initialQuery))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is CategorySearchUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
            }
        }
    }

    CategorySearchScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateToProductDetail = onNavigateToProductDetail,
        onNavigateBack = handleBackClick
    )
}

@Composable
fun CategorySearchScreenContent(
    uiState: CategorySearchUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (CategorySearchUiIntent) -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    val pageTitle = if (uiState.categoryName.isNotBlank()) {
        uiState.categoryName
    } else {
        stringResource(Res.string.search_products)
    }

    MRScaffold(
        title = pageTitle,
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        actions = {
            Box {
                IconButton(onClick = { isSortMenuExpanded = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = stringResource(Res.string.sort_by),
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = isSortMenuExpanded,
                    onDismissRequest = { isSortMenuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    ProductSortType.entries.forEach { sort ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = sort.label,
                                    fontSize = 14.sp,
                                    fontWeight = if (uiState.sortType == sort) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.sortType == sort) ThemeBlueColor else TextColor
                                )
                            },
                            onClick = {
                                onIntent(CategorySearchUiIntent.SelectSortType(sort))
                                isSortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        },
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                MRTextField(
                    value = uiState.searchQuery,
                    onValueChange = { onIntent(CategorySearchUiIntent.OnSearchQueryChanged(it)) },
                    placeholder = stringResource(Res.string.search_products_placeholder),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ThemeBlueColor) }
                )
            }

            // Category Filter Chips Row
            if (uiState.categories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "All Categories" Chip
                    item {
                        val isAllSelected = uiState.selectedCategoryId.isBlank()
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isAllSelected) ThemeBlueColor else LightGrey,
                            modifier = Modifier.clickable {
                                onIntent(CategorySearchUiIntent.SelectCategory("", ""))
                            }
                        ) {
                            Text(
                                text = stringResource(Res.string.all_categories),
                                fontSize = 13.sp,
                                fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isAllSelected) Color.White else TextColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    // Master Categories Chips
                    items(
                        items = uiState.categories,
                        key = { cat -> cat.id }
                    ) { cat ->
                        val isSelected = uiState.selectedCategoryId == cat.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) ThemeBlueColor else LightGrey,
                            modifier = Modifier.clickable {
                                onIntent(CategorySearchUiIntent.SelectCategory(cat.id, cat.name))
                            }
                        ) {
                            Text(
                                text = cat.name,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Product Grid or Empty State
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ThemeBlueColor)
                }
            } else if (uiState.products.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_products_found),
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.products,
                        key = { item -> item.id }
                    ) { item ->
                        CategoryProductCardItem(
                            item = item,
                            onClick = { onNavigateToProductDetail(item.id) },
                            onToggleFav = { onIntent(CategorySearchUiIntent.ToggleFavourite(item.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryProductCardItem(
    item: ProductDetail,
    onClick: () -> Unit,
    onToggleFav: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, LightGrey)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LightGrey)
            ) {
                AsyncImage(
                    model = item.images.firstOrNull() ?: "",
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Favorite Heart Overlay
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(30.dp)
                        .clickable { onToggleFav() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorite",
                            tint = if (item.isFavourite) Color.Red else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${item.currency} ${item.price}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeBlueColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ThemeBlueOpacityColor)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.productType,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextColor
                    )
                }

                if (item.sellerName.isNotBlank()) {
                    Text(
                        text = item.sellerName,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
