package org.example.mro.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.example.mro.sharedLogic.feature.product.domain.model.SellerProductItem
import org.example.mro.sharedLogic.feature.product.domain.model.SellerServiceItem
import org.example.mro.sharedLogic.feature.product.presentation.SellerProductUiEffect
import org.example.mro.sharedLogic.feature.product.presentation.SellerProductUiIntent
import org.example.mro.sharedLogic.feature.product.presentation.SellerProductUiState
import org.example.mro.sharedLogic.feature.product.presentation.SellerProductViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRAlertDialog
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun SellerProductsScreen(
    isProduct: Boolean = true,
    onNavigateToProductDetail: (String) -> Unit = {},
    onNavigateToEditProduct: (String) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    viewModel: SellerProductViewModel = koinViewModel()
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

    LaunchedEffect(isProduct) {
        viewModel.onIntent(SellerProductUiIntent.InitMode(isProduct))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is SellerProductUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
            }
        }
    }

    SellerProductsScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateToProductDetail = onNavigateToProductDetail,
        onNavigateToEditProduct = onNavigateToEditProduct,
        onNavigateBack = handleBackClick
    )
}

@Composable
fun SellerProductsScreenContent(
    uiState: SellerProductUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (SellerProductUiIntent) -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    onNavigateToEditProduct: (String) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    var productToDelete by remember { mutableStateOf<SellerProductItem?>(null) }
    var serviceToDelete by remember { mutableStateOf<SellerServiceItem?>(null) }
    var productToToggleSoldOut by remember { mutableStateOf<Pair<SellerProductItem, Boolean>?>(null) }

    if (productToDelete != null) {
        val item = productToDelete!!
        MRAlertDialog(
            title = stringResource(Res.string.delete),
            message = stringResource(Res.string.delete_product_confirm),
            confirmText = stringResource(Res.string.delete),
            dismissText = stringResource(Res.string.cancel),
            onConfirm = {
                onIntent(SellerProductUiIntent.DeleteProduct(item.productId))
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }

    if (serviceToDelete != null) {
        val item = serviceToDelete!!
        MRAlertDialog(
            title = stringResource(Res.string.delete),
            message = stringResource(Res.string.delete_service_confirm),
            confirmText = stringResource(Res.string.delete),
            dismissText = stringResource(Res.string.cancel),
            onConfirm = {
                onIntent(SellerProductUiIntent.DeleteService(item.serviceId))
                serviceToDelete = null
            },
            onDismiss = { serviceToDelete = null }
        )
    }

    if (productToToggleSoldOut != null) {
        val (item, newSoldOutState) = productToToggleSoldOut!!
        val titleMsg = if (newSoldOutState) stringResource(Res.string.sold_out) else stringResource(Res.string.repost)
        val bodyMsg = if (newSoldOutState) stringResource(Res.string.sold_out_confirm) else stringResource(Res.string.repost_confirm)
        MRAlertDialog(
            title = titleMsg,
            message = bodyMsg,
            confirmText = stringResource(Res.string.submit),
            dismissText = stringResource(Res.string.cancel),
            onConfirm = {
                onIntent(SellerProductUiIntent.ToggleSoldOut(item.productId, newSoldOutState))
                productToToggleSoldOut = null
            },
            onDismiss = { productToToggleSoldOut = null }
        )
    }

    val pageTitle = if (uiState.isProductMode) {
        stringResource(Res.string.my_products)
    } else {
        stringResource(Res.string.my_services)
    }

    val searchPlaceholder = if (uiState.isProductMode) {
        stringResource(Res.string.search_my_products)
    } else {
        stringResource(Res.string.search_my_services)
    }

    MRScaffold(
        title = pageTitle,
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                MRTextField(
                    value = uiState.searchQuery,
                    onValueChange = { onIntent(SellerProductUiIntent.OnSearchQueryChanged(it)) },
                    placeholder = searchPlaceholder,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ThemeBlueColor) }
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ThemeBlueColor)
                }
            } else if (uiState.isProductMode && uiState.products.isEmpty()) {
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
            } else if (!uiState.isProductMode && uiState.services.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_services_found),
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (uiState.isProductMode) {
                        items(
                            items = uiState.products,
                            key = { item -> item.productId }
                        ) { item ->
                            SellerProductCardItem(
                                item = item,
                                onViewDetail = { onNavigateToProductDetail(item.productId) },
                                onEdit = { onNavigateToEditProduct(item.productId) },
                                onDelete = { productToDelete = item },
                                onToggleSoldOut = { newSoldOut ->
                                    productToToggleSoldOut = Pair(item, newSoldOut)
                                }
                            )
                        }
                    } else {
                        items(
                            items = uiState.services,
                            key = { item -> item.serviceId }
                        ) { item ->
                            SellerServiceCardItem(
                                item = item,
                                onViewDetail = { onNavigateToProductDetail(item.serviceId) },
                                onEdit = { onNavigateToEditProduct(item.serviceId) },
                                onDelete = { serviceToDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SellerProductCardItem(
    item: SellerProductItem,
    onViewDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleSoldOut: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, LightGrey)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewDetail() }
            ) {
                AsyncImage(
                    model = item.productImage,
                    contentDescription = item.productName,
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightGrey),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.productName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextColor,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.currency} ${item.price}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeBlueColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Product Type: ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                        Text(
                            text = item.productType,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            shadowElevation = 3.dp,
                            color = Color.White,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onViewDetail() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.RemoveRedEye,
                                    contentDescription = "View",
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            shadowElevation = 3.dp,
                            color = Color.White,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onEdit() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = ThemeBlueColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            shadowElevation = 3.dp,
                            color = Color.White,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onDelete() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.Red,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = LightGrey)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (item.isSoldOut) Color(0xFF2E7D32) else LightGrey,
                    shadowElevation = if (item.isSoldOut) 2.dp else 0.dp,
                    modifier = Modifier
                        .clickable(enabled = item.isSoldOut) { onToggleSoldOut(false) }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.repost),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isSoldOut) Color.White else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (!item.isSoldOut) Color.Red else LightGrey,
                    shadowElevation = if (!item.isSoldOut) 2.dp else 0.dp,
                    modifier = Modifier
                        .clickable(enabled = !item.isSoldOut) { onToggleSoldOut(true) }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.sold_out),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!item.isSoldOut) Color.White else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, LightGrey)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Interested Buyers",
                            tint = Color.Red,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.favouriteCount} Buyers",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SellerServiceCardItem(
    item: SellerServiceItem,
    onViewDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, LightGrey)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onViewDetail() }
                .padding(12.dp)
        ) {
            AsyncImage(
                model = item.serviceImageUrl,
                contentDescription = item.serviceTitle,
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LightGrey),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Company: ", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Text(item.companyName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor, maxLines = 1)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Service: ", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Text(item.serviceTypeName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeBlueColor, maxLines = 1)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Title: ", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Text(item.serviceTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black, maxLines = 1)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        shadowElevation = 3.dp,
                        color = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onViewDetail() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.RemoveRedEye, contentDescription = "View", tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        shadowElevation = 3.dp,
                        color = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onEdit() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ThemeBlueColor, modifier = Modifier.size(18.dp))
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        shadowElevation = 3.dp,
                        color = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onDelete() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
