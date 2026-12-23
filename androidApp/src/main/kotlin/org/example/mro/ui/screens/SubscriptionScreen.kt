package org.example.mro.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.mro.sharedLogic.feature.subscription.domain.model.SubscriptionPlan
import org.example.mro.sharedLogic.feature.subscription.presentation.SubscriptionUiEffect
import org.example.mro.sharedLogic.feature.subscription.presentation.SubscriptionUiIntent
import org.example.mro.sharedLogic.feature.subscription.presentation.SubscriptionUiState
import org.example.mro.sharedLogic.feature.subscription.presentation.SubscriptionViewModel
import org.example.mro.sharedLogic.resources.Res
import org.example.mro.sharedLogic.resources.*
import org.example.mro.ui.components.MRPrimaryButton
import org.example.mro.ui.components.MRScaffold
import org.example.mro.ui.components.MRSnackbarHost
import org.example.mro.ui.components.shimmerEffect
import org.example.mro.ui.theme.LightGrey
import org.example.mro.ui.theme.TextColor
import org.example.mro.ui.theme.ThemeBlueColor
import org.example.mro.ui.theme.ThemeBlueOpacityColor
import org.example.mro.ui.utils.koinViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun SubscriptionScreen(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: SubscriptionViewModel = koinViewModel()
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

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is SubscriptionUiEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(message = effect.message)
                }
                SubscriptionUiEffect.SubscriptionSuccess -> {}
            }
        }
    }

    SubscriptionScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateBack = handleBackClick
    )
}

@Composable
fun SubscriptionScreenContent(
    uiState: SubscriptionUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (SubscriptionUiIntent) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    MRScaffold(
        title = stringResource(Res.string.subscription_plans_title),
        onBackClick = onNavigateBack,
        containerColor = Color.White,
        snackbarHost = { MRSnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!uiState.isLoading && uiState.plans.isNotEmpty()) {
                Surface(
                    color = Color.White,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        MRPrimaryButton(
                            text = stringResource(Res.string.subscribe_now),
                            onClick = { onIntent(SubscriptionUiIntent.SubmitSubscription) },
                            isLoading = uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth()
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
            if (uiState.isLoading) {
                SubscriptionScreenShimmer()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Active Subscription Card
                    item {
                        val active = uiState.activeSubscription
                        if (active != null && active.validUntilDate.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ThemeBlueOpacityColor.copy(alpha = 0.4f)),
                                border = BorderStroke(1.5.dp, ThemeBlueColor)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Active Plan",
                                            tint = ThemeBlueColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(Res.string.active_subscription),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${stringResource(Res.string.paid_prefix)}${active.currency} ${active.amountPaid}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "${stringResource(Res.string.valid_till_prefix)}${active.validUntilDate}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeBlueColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Subscription Plans List
                    itemsIndexed(
                        items = uiState.plans,
                        key = { index, plan -> "${plan.planId}_$index" }
                    ) { index, plan ->
                        val isSelected = index == uiState.selectedPlanIndex
                        SubscriptionPlanCard(
                            plan = plan,
                            isSelected = isSelected,
                            onSelect = { onIntent(SubscriptionUiIntent.SelectPlan(index)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionPlanCard(
    plan: SubscriptionPlan,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) ThemeBlueColor else LightGrey
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(selectedColor = ThemeBlueColor)
                )
                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${plan.planValidity} Days",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${plan.currency} ${plan.planAmount}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThemeBlueColor
                )
            }

            // Discount Badge
            if (plan.discountPercentage > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ThemeBlueOpacityColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${plan.discountPercentage}% OFF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Feature Details
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Feature",
                    tint = ThemeBlueColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MEMBERSHIP FOR ${plan.planValidity} DAYS PLAN",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray
                )
            }

            if (plan.planDetail.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Detail",
                        tint = ThemeBlueColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = plan.planDetail,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionScreenShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .shimmerEffect()
            )
        }
    }
}
