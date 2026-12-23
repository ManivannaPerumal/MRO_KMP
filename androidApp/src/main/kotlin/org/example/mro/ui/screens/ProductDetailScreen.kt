package org.example.mro.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailUiEffect
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailUiIntent
import org.example.mro.sharedLogic.feature.product.presentation.ProductDetailViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRToolbar
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    viewModel: ProductDetailViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        viewModel.onIntent(ProductDetailUiIntent.LoadProductDetail(productId))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ProductDetailUiEffect.CallSeller -> {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${effect.mobileNumber}"))
                    context.startActivity(intent)
                }
                is ProductDetailUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            MRToolbar(
                title = stringResource(Res.string.product_details_title),
                onBackClick = onBack
            )
        }
    ) { padding ->
        val detail = uiState.productDetail
        if (uiState.isLoading || detail == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ThemeBlueColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = detail.images.firstOrNull() ?: "",
                    contentDescription = detail.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(detail.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Text("${detail.currency} ${detail.price}", fontSize = 20.sp, color = ThemeBlueColor, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))

                Text(stringResource(Res.string.seller_information), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(detail.sellerName, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(stringResource(Res.string.description), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(detail.description, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(32.dp))

                MRPrimaryButton(
                    text = stringResource(Res.string.contact_seller),
                    onClick = { viewModel.onIntent(ProductDetailUiIntent.ContactSeller) }
                )
            }
        }
    }
}
