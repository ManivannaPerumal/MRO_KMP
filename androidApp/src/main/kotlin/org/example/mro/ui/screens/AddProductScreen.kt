package org.example.mro.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.example.mro.sharedLogic.feature.product.presentation.AddProductUiEffect
import org.example.mro.sharedLogic.feature.product.presentation.AddProductUiIntent
import org.example.mro.sharedLogic.feature.product.presentation.AddProductUiState
import org.example.mro.sharedLogic.feature.product.presentation.AddProductViewModel
import org.example.mro.sharedLogic.feature.product.presentation.ImageSlot
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.MRTextField
import org.example.mro.ui.components.shimmerEffect
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.theme.ThemeBlueOpacityColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    isProduct: Boolean = true,
    onNavigateToSubscription: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    viewModel: AddProductViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    val handleBackClick: () -> Unit = remember(onNavigateBack, backDispatcher) {
        {
            viewModel.onIntent(AddProductUiIntent.ResetForm)
            if (onNavigateBack != null) {
                onNavigateBack()
            } else {
                backDispatcher?.onBackPressed()
            }
        }
    }

    LaunchedEffect(isProduct) {
        viewModel.onIntent(AddProductUiIntent.InitMode(isProduct))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is AddProductUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
                AddProductUiEffect.FormSubmitSuccess -> {
                    viewModel.onIntent(AddProductUiIntent.ResetForm)
                    scrollState.animateScrollTo(0)
                }
            }
        }
    }

    AddProductScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        scrollState = scrollState,
        onIntent = viewModel::onIntent,
        onNavigateToSubscription = onNavigateToSubscription,
        onNavigateBack = handleBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreenContent(
    uiState: AddProductUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
    onIntent: (AddProductUiIntent) -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isBusinessTypeDropdownExpanded by remember { mutableStateOf(false) }
    var isProductTypeDropdownExpanded by remember { mutableStateOf(false) }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isDeliveryDropdownExpanded by remember { mutableStateOf(false) }
    var isServiceCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var showCountryBottomSheet by remember { mutableStateOf(false) }

    var targetImageSlot by remember { mutableStateOf<ImageSlot?>(null) }
    var showImageSourceBottomSheet by remember { mutableStateOf(false) }

    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var previewImageSlot by remember { mutableStateOf<ImageSlot?>(null) }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val slot = targetImageSlot ?: return@rememberLauncherForActivityResult
        if (bitmap != null) {
            try {
                val cacheFile = java.io.File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
                val bytes = stream.toByteArray()
                cacheFile.writeBytes(bytes)
                val localUriStr = Uri.fromFile(cacheFile).toString()
                onIntent(AddProductUiIntent.UploadImage(bytes, cacheFile.name, slot, localUriStr))
            } catch (_: Exception) {}
        }
    }

    // Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val slot = targetImageSlot ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null && bytes.isNotEmpty()) {
                    val fileName = "img_${System.currentTimeMillis()}.jpg"
                    onIntent(AddProductUiIntent.UploadImage(bytes, fileName, slot, uri.toString()))
                }
            } catch (_: Exception) {}
        }
    }

    fun openImageSourceSheet(slot: ImageSlot) {
        targetImageSlot = slot
        showImageSourceBottomSheet = true
    }

    fun handleImageClick(slot: ImageSlot, currentUrl: String) {
        if (currentUrl.isNotBlank()) {
            previewImageUrl = currentUrl
            previewImageSlot = slot
        } else {
            openImageSourceSheet(slot)
        }
    }

    val pageTitle = if (uiState.isProductMode) {
        stringResource(Res.string.add_new_product_title)
    } else {
        stringResource(Res.string.add_new_service_title)
    }

    MRScaffold(
        title = pageTitle,
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                AddProductScreenShimmer()
            } else if (!uiState.isSubscribed) {
                // Subscription Required Guard Card
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ThemeBlueOpacityColor.copy(alpha = 0.4f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, ThemeBlueColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Subscription Required",
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(Res.string.subscription_required_title),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextColor
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.subscription_required_message),
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            MRPrimaryButton(
                                text = stringResource(Res.string.subscribe_now),
                                onClick = onNavigateToSubscription,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 0. Business Type Dropdown Selector
                    Text(text = "Select Business Type", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = isBusinessTypeDropdownExpanded,
                        onExpandedChange = { isBusinessTypeDropdownExpanded = !isBusinessTypeDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Business, contentDescription = "Business Type", tint = ThemeBlueColor, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (uiState.isProductMode) "Sell Product" else "Service Provider",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.Black
                                    )
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = ThemeBlueColor)
                            }
                        }

                        ExposedDropdownMenu(
                            expanded = isBusinessTypeDropdownExpanded,
                            onDismissRequest = { isBusinessTypeDropdownExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sell Product", fontSize = 15.sp, color = TextColor) },
                                onClick = {
                                    onIntent(AddProductUiIntent.InitMode(true))
                                    isBusinessTypeDropdownExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Service Provider", fontSize = 15.sp, color = TextColor) },
                                onClick = {
                                    onIntent(AddProductUiIntent.InitMode(false))
                                    isBusinessTypeDropdownExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (uiState.isProductMode) {
                        // PRODUCT FORM
                        // 1. Product Name
                        MRTextField(
                            value = uiState.productName,
                            onValueChange = { onIntent(AddProductUiIntent.OnProductNameChanged(it)) },
                            label = stringResource(Res.string.product_name_label),
                            placeholder = stringResource(Res.string.enter_product_name),
                            leadingIcon = { Icon(Icons.Default.Title, contentDescription = "Name", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 2. Serial / Model Number
                        MRTextField(
                            value = uiState.serialModelNumber,
                            onValueChange = { onIntent(AddProductUiIntent.OnSerialModelNumberChanged(it)) },
                            label = stringResource(Res.string.serial_model_number),
                            placeholder = "Enter serial or model number",
                            leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = "Serial", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3. Delivery In Selector
                        Text(text = stringResource(Res.string.delivery_in), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(
                            expanded = isDeliveryDropdownExpanded,
                            onExpandedChange = { isDeliveryDropdownExpanded = !isDeliveryDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalShipping, contentDescription = "Delivery In", tint = ThemeBlueColor, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = uiState.selectedDeliveryOption?.deliveryLabel ?: stringResource(Res.string.select_delivery),
                                            fontSize = 15.sp,
                                            color = if (uiState.selectedDeliveryOption != null) Color.Black else Color.Gray
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = ThemeBlueColor)
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = isDeliveryDropdownExpanded,
                                onDismissRequest = { isDeliveryDropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                uiState.deliveryOptions.forEach { del ->
                                    DropdownMenuItem(
                                        text = { Text(text = del.deliveryLabel, fontSize = 15.sp, color = TextColor) },
                                        onClick = {
                                            onIntent(AddProductUiIntent.OnDeliverySelected(del))
                                            isDeliveryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 4. Category Selector
                        Text(text = stringResource(Res.string.category_label), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(
                            expanded = isCategoryDropdownExpanded,
                            onExpandedChange = { isCategoryDropdownExpanded = !isCategoryDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Category, contentDescription = "Category", tint = ThemeBlueColor, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = uiState.selectedCategory?.name ?: stringResource(Res.string.select_category),
                                            fontSize = 15.sp,
                                            color = if (uiState.selectedCategory != null) Color.Black else Color.Gray
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = ThemeBlueColor)
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = isCategoryDropdownExpanded,
                                onDismissRequest = { isCategoryDropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                uiState.categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(text = cat.name, fontSize = 15.sp, color = TextColor) },
                                        onClick = {
                                            onIntent(AddProductUiIntent.OnCategorySelected(cat))
                                            isCategoryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 5. Price / Cost
                        MRTextField(
                            value = uiState.productPrice,
                            onValueChange = { onIntent(AddProductUiIntent.OnProductPriceChanged(it)) },
                            label = stringResource(Res.string.price_label),
                            placeholder = stringResource(Res.string.enter_price),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = "Price", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 6. Minimum Quantity
                        MRTextField(
                            value = uiState.minQty,
                            onValueChange = { onIntent(AddProductUiIntent.OnMinQtyChanged(it)) },
                            label = stringResource(Res.string.min_qty_label),
                            placeholder = stringResource(Res.string.enter_min_qty),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = "Min Qty", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 7. Product Type / Condition ("New", "Used")
                        Text(text = stringResource(Res.string.product_condition), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(
                            expanded = isProductTypeDropdownExpanded,
                            onExpandedChange = { isProductTypeDropdownExpanded = !isProductTypeDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = uiState.selectedProductType,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = ThemeBlueColor)
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = isProductTypeDropdownExpanded,
                                onDismissRequest = { isProductTypeDropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                uiState.productTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(text = type, fontSize = 15.sp, color = TextColor) },
                                        onClick = {
                                            onIntent(AddProductUiIntent.OnProductTypeSelected(type))
                                            isProductTypeDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 8. Main Product Image Upload Box
                        Text(text = "Product Image", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LightGrey)
                                .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                .clickable { handleImageClick(ImageSlot.MAIN_PRODUCT, uiState.productImagePath) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isUploadingImage && uiState.activeUploadingSlot == ImageSlot.MAIN_PRODUCT) {
                                CircularProgressIndicator(color = ThemeBlueColor)
                            } else if (uiState.productImagePath.isNotBlank()) {
                                AsyncImage(
                                    model = uiState.productImagePath,
                                    contentDescription = "Main Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Upload, contentDescription = "Upload", tint = Color.Gray, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Tap to select image (Camera or Gallery)", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 9. Sub Images Upload Containers
                        Text(text = "Sub Images (Optional)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val sub1 = uiState.productSubImagePaths.getOrNull(0).orEmpty()
                            val sub2 = uiState.productSubImagePaths.getOrNull(1).orEmpty()

                            // Sub Image 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LightGrey)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(10.dp))
                                    .clickable { handleImageClick(ImageSlot.SUB_PRODUCT_1, sub1) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isUploadingImage && uiState.activeUploadingSlot == ImageSlot.SUB_PRODUCT_1) {
                                    CircularProgressIndicator(color = ThemeBlueColor, modifier = Modifier.size(24.dp))
                                } else if (sub1.isNotBlank()) {
                                    AsyncImage(model = sub1, contentDescription = "Sub Image 1", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                } else {
                                    Icon(Icons.Default.Upload, contentDescription = "Upload Sub 1", tint = Color.Gray, modifier = Modifier.size(24.dp))
                                }
                            }

                            // Sub Image 2
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LightGrey)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(10.dp))
                                    .clickable { handleImageClick(ImageSlot.SUB_PRODUCT_2, sub2) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isUploadingImage && uiState.activeUploadingSlot == ImageSlot.SUB_PRODUCT_2) {
                                    CircularProgressIndicator(color = ThemeBlueColor, modifier = Modifier.size(24.dp))
                                } else if (sub2.isNotBlank()) {
                                    AsyncImage(model = sub2, contentDescription = "Sub Image 2", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                } else {
                                    Icon(Icons.Default.Upload, contentDescription = "Upload Sub 2", tint = Color.Gray, modifier = Modifier.size(24.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 10. Description
                        Text(text = stringResource(Res.string.description), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = uiState.productDescription,
                            onValueChange = { onIntent(AddProductUiIntent.OnProductDescriptionChanged(it)) },
                            placeholder = { Text("Enter detailed product description...") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Description", tint = ThemeBlueColor) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ThemeBlueColor, unfocusedBorderColor = LightGrey)
                        )
                    } else {
                        // SERVICE FORM
                        // 1. Service Title
                        MRTextField(
                            value = uiState.serviceTitle,
                            onValueChange = { onIntent(AddProductUiIntent.OnServiceTitleChanged(it)) },
                            label = stringResource(Res.string.service_title_label),
                            placeholder = stringResource(Res.string.enter_service_title),
                            leadingIcon = { Icon(Icons.Default.Title, contentDescription = "Service Title", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 2. Company Name
                        MRTextField(
                            value = uiState.companyName,
                            onValueChange = { onIntent(AddProductUiIntent.OnCompanyNameChanged(it)) },
                            label = stringResource(Res.string.company_name_label),
                            placeholder = stringResource(Res.string.enter_company_name),
                            leadingIcon = { Icon(Icons.Default.Business, contentDescription = "Company", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3. Contact Person Name
                        MRTextField(
                            value = uiState.contactName,
                            onValueChange = { onIntent(AddProductUiIntent.OnContactNameChanged(it)) },
                            label = stringResource(Res.string.contact_name_label),
                            placeholder = stringResource(Res.string.enter_contact_name),
                            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "Contact Name", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 4. Contact Phone Number
                        MRTextField(
                            value = uiState.contactNumber,
                            onValueChange = { onIntent(AddProductUiIntent.OnContactNumberChanged(it)) },
                            label = stringResource(Res.string.contact_phone_label),
                            placeholder = stringResource(Res.string.enter_contact_phone),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone Number", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 5. Email
                        MRTextField(
                            value = uiState.serviceEmail,
                            onValueChange = { onIntent(AddProductUiIntent.OnServiceEmailChanged(it)) },
                            label = stringResource(Res.string.email_address_label),
                            placeholder = stringResource(Res.string.enter_email_placeholder),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 6. Price
                        MRTextField(
                            value = uiState.servicePrice,
                            onValueChange = { onIntent(AddProductUiIntent.OnServicePriceChanged(it)) },
                            label = stringResource(Res.string.price_label),
                            placeholder = stringResource(Res.string.enter_price),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = "Price", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 7. Service Category
                        Text(text = stringResource(Res.string.category_label), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        ExposedDropdownMenuBox(
                            expanded = isServiceCategoryDropdownExpanded,
                            onExpandedChange = { isServiceCategoryDropdownExpanded = !isServiceCategoryDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Category, contentDescription = "Service Category", tint = ThemeBlueColor, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = uiState.selectedServiceCategory?.serviceName ?: stringResource(Res.string.select_category),
                                            fontSize = 15.sp,
                                            color = if (uiState.selectedServiceCategory != null) Color.Black else Color.Gray
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown", tint = ThemeBlueColor)
                                }
                            }

                            ExposedDropdownMenu(
                                expanded = isServiceCategoryDropdownExpanded,
                                onDismissRequest = { isServiceCategoryDropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                uiState.serviceCategories.forEach { srv ->
                                    DropdownMenuItem(
                                        text = { Text(text = srv.serviceName, fontSize = 15.sp, color = TextColor) },
                                        onClick = {
                                            onIntent(AddProductUiIntent.OnServiceCategorySelected(srv))
                                            isServiceCategoryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 8. Service Image Upload Box
                        Text(text = "Service Image", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LightGrey)
                                .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                .clickable { handleImageClick(ImageSlot.SERVICE_IMAGE, uiState.serviceImagePath) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isUploadingImage && uiState.activeUploadingSlot == ImageSlot.SERVICE_IMAGE) {
                                CircularProgressIndicator(color = ThemeBlueColor)
                            } else if (uiState.serviceImagePath.isNotBlank()) {
                                AsyncImage(
                                    model = uiState.serviceImagePath,
                                    contentDescription = "Service Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Upload, contentDescription = "Upload", tint = Color.Gray, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Tap to select image (Camera or Gallery)", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 9. Address
                        MRTextField(
                            value = uiState.address,
                            onValueChange = { onIntent(AddProductUiIntent.OnAddressChanged(it)) },
                            label = stringResource(Res.string.address_label),
                            placeholder = stringResource(Res.string.enter_address_placeholder),
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Address", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 10. City
                        MRTextField(
                            value = uiState.city,
                            onValueChange = { onIntent(AddProductUiIntent.OnCityChanged(it)) },
                            label = stringResource(Res.string.city_label),
                            placeholder = stringResource(Res.string.enter_city_placeholder),
                            leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = "City", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 11. PinCode
                        MRTextField(
                            value = uiState.pincode,
                            onValueChange = { onIntent(AddProductUiIntent.OnPincodeChanged(it)) },
                            label = stringResource(Res.string.pincode),
                            placeholder = stringResource(Res.string.enter_pincode_placeholder),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Pin, contentDescription = "PinCode", tint = ThemeBlueColor) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 12. Country Selector
                        Text(text = stringResource(Res.string.country), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.5.dp, LightGrey, RoundedCornerShape(12.dp))
                                .clickable { showCountryBottomSheet = true }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Public, contentDescription = "Country", tint = ThemeBlueColor, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = uiState.selectedCountry?.countryName ?: stringResource(Res.string.select_country),
                                        fontSize = 15.sp,
                                        color = if (uiState.selectedCountry != null) Color.Black else Color.Gray
                                    )
                                }
                                Text(text = stringResource(Res.string.change), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ThemeBlueColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 13. Description
                        Text(text = stringResource(Res.string.description), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = uiState.serviceDescription,
                            onValueChange = { onIntent(AddProductUiIntent.OnServiceDescriptionChanged(it)) },
                            placeholder = { Text("Enter detailed service description...") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Description", tint = ThemeBlueColor) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ThemeBlueColor, unfocusedBorderColor = LightGrey)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Submit Button
                    MRPrimaryButton(
                        text = stringResource(Res.string.submit),
                        onClick = { onIntent(AddProductUiIntent.Submit) },
                        isLoading = uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Full Image Preview Dialog (Tapping an existing uploaded image)
    if (previewImageUrl != null) {
        Dialog(
            onDismissRequest = {
                // Only close via cross icon
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = previewImageUrl,
                    contentDescription = "Full Image Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )

                // Top Control Bar: Change Image & Close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val slot = previewImageSlot
                    if (slot != null) {
                        TextButton(
                            onClick = {
                                val targetSlot = slot
                                previewImageUrl = null
                                previewImageSlot = null
                                openImageSourceSheet(targetSlot)
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Change Image",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Change Image", color = Color.White, fontSize = 14.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    IconButton(
                        onClick = {
                            previewImageUrl = null
                            previewImageSlot = null
                        },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Preview",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    // Image Source Selection Modal Bottom Sheet (Camera vs Gallery)
    if (showImageSourceBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showImageSourceBottomSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Image Source",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Camera Option
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showImageSourceBottomSheet = false
                                cameraLauncher.launch(null)
                            }
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ThemeBlueOpacityColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Camera",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }

                    // Gallery Option
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showImageSourceBottomSheet = false
                                galleryLauncher.launch("image/*")
                            }
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ThemeBlueOpacityColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Gallery",
                                tint = ThemeBlueColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Gallery",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Country Search Modal Bottom Sheet
    if (showCountryBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                showCountryBottomSheet = false
            },
            sheetState = sheetState,
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.select_country),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.countryCodes,
                        key = { country -> "${country.countryCode}_${country.countryName}" }
                    ) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onIntent(AddProductUiIntent.SelectCountry(country))
                                    showCountryBottomSheet = false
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

@Composable
fun AddProductScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmerEffect()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .shimmerEffect()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shimmerEffect()
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shimmerEffect()
            )
        }
    }
}
