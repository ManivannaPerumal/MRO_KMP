package org.example.mro.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.example.mro.sharedLogic.feature.product.domain.model.ProductDetail
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailUiEffect
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailUiIntent
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.theme.ThemeBlueOpacityColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    viewModel: ProductDetailViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(productId) {
        viewModel.onIntent(ProductDetailUiIntent.LoadProductDetail(productId))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ProductDetailUiEffect.CallSeller -> {
                    if (effect.mobileNumber.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${effect.mobileNumber}"))
                        context.startActivity(intent)
                    } else {
                        snackbarHostState.showSnackbar("Seller contact unavailable")
                    }
                }
                is ProductDetailUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                else -> {}
            }
        }
    }

    val detail = uiState.productDetail

    MRScaffold(
        title = stringResource(Res.string.detail_product_title),
        onBackClick = onBack,
        actions = {
            if (detail != null) {
                IconButton(
                    onClick = { viewModel.onIntent(ProductDetailUiIntent.ToggleFavourite) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorite",
                        tint = if (detail.isFavourite) Color.Red else Color.Gray
                    )
                }
            }
        },
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading || detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ThemeBlueColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp)
            ) {
                // 1. Image Slider Carousel
                val images = detail.images.ifEmpty { listOf("") }
                val pagerState = rememberPagerState(pageCount = { images.size })

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(LightGrey)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        AsyncImage(
                            model = images[page],
                            contentDescription = detail.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Indicator Dots
                    if (images.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(images.size) { iteration ->
                                val color = if (pagerState.currentPage == iteration) ThemeBlueColor else Color.White.copy(alpha = 0.6f)
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // 2. Product Name, Sold Out Badge, Phone Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = detail.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextColor,
                            modifier = Modifier.weight(1f)
                        )

                        if (detail.isSoldOut) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Red)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.sold_out),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Call Seller Icon Button
                        Surface(
                            shape = CircleShape,
                            color = ThemeBlueOpacityColor,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { viewModel.onIntent(ProductDetailUiIntent.ContactSeller) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Call Seller",
                                    tint = ThemeBlueColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Price Row / "Show Price" Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.isShowPriceClicked) {
                            Text(
                                text = "${detail.currency} ${detail.price}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeBlueColor
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ThemeBlueColor,
                                modifier = Modifier.clickable {
                                    viewModel.onIntent(ProductDetailUiIntent.ToggleShowPrice)
                                }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.show_price),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = LightGrey)
                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Detailed Specification Table
                    SpecRow(label = stringResource(Res.string.product_condition), value = detail.productType)
                    SpecRow(label = stringResource(Res.string.category_label), value = detail.categoryName)
                    SpecRow(label = stringResource(Res.string.min_qty_label), value = detail.minQty)
                    SpecRow(label = stringResource(Res.string.seller_label), value = detail.sellerName)
                    SpecRow(label = stringResource(Res.string.serial_model_number), value = detail.serialModelNumber.ifBlank { "-" })
                    SpecRow(label = stringResource(Res.string.delivery_in), value = detail.deliveryLabel.ifBlank { "-" })
                    SpecRow(label = stringResource(Res.string.address_label), value = detail.address.ifBlank { "-" })
                    SpecRow(label = stringResource(Res.string.city_label), value = detail.city.ifBlank { "-" })
                    SpecRow(label = stringResource(Res.string.pincode), value = detail.pincode.ifBlank { "-" })
                    SpecRow(label = stringResource(Res.string.country), value = detail.country.ifBlank { "-" })

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = LightGrey)
                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Description Section
                    Text(
                        text = stringResource(Res.string.description),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = detail.description,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // 6. Action Buttons: Follow Seller & Contact Seller
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.onIntent(ProductDetailUiIntent.FollowSeller) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, ThemeBlueColor)
                        ) {
                            Text(
                                text = if (detail.isFollowing) stringResource(Res.string.following) else stringResource(Res.string.follow_seller),
                                color = ThemeBlueColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        MRPrimaryButton(
                            text = stringResource(Res.string.contact_seller),
                            onClick = { viewModel.onIntent(ProductDetailUiIntent.ContactSeller) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.width(160.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
    }
}
