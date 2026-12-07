package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Category
import com.example.data.model.InfoPage
import com.example.data.model.Product
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.SiteConfig
import com.example.data.model.UserAccount
import com.example.ui.components.MajhuwaLogoBadge
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShopOutletCard
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald900
import com.example.ui.theme.SaffronOrange500
import com.example.ui.theme.SaffronOrange600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceHomeScreen(
    user: UserAccount,
    siteConfig: SiteConfig,
    categories: List<Category>,
    shops: List<ShopOutlet>,
    products: List<Product>,
    infoPages: List<InfoPage>,
    selectedLocation: String,
    cartQuantities: Map<String, Int>,
    totalCartCount: Int,
    unreadNotificationCount: Int,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onSelectLocation: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCart: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onShopClick: (ShopOutlet) -> Unit,
    onAddToCart: (Product) -> Unit,
    onDecrementCart: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenAllOutlets: () -> Unit,
    onOpenInfoPage: (InfoPage) -> Unit
) {
    var showLocationDialog by remember { mutableStateOf(false) }
    val approvedShops = remember(shops) {
        shops.filter { it.parsedStatus == ShopApprovalStatus.APPROVED }
    }
    val visibleSections = remember(siteConfig) {
        siteConfig.sections.filter { it.visible }.sortedBy { it.sortOrder }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("marketplace_home_list"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Dynamic Top Header (Logo, Location Selector, Profile, Notifications, Cart)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MajhuwaLogoBadge()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleDarkMode,
                                modifier = Modifier.testTag("theme_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle light or dark mode"
                                )
                            }
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("notifications_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotificationCount > 0) {
                                            Badge { Text(unreadNotificationCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                                }
                            }
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("header_profile_btn")
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Customer profile")
                            }
                            IconButton(
                                onClick = onOpenCart,
                                modifier = Modifier.testTag("header_cart_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (totalCartCount > 0) {
                                            Badge(containerColor = SaffronOrange600) {
                                                Text(totalCartCount.toString(), color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = "Shopping cart")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // 2. Delivery Location Selector
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_selector_btn")
                            .clickable { showLocationDialog = true },
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Deliver to: $selectedLocation",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Change delivery location")
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // 3. Search Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_search_bar")
                            .clickable(onClick = onOpenSearch),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Search rice, fresh vegetables, oils, or local outlets...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Admin-Configured Homepage Sections
        visibleSections.forEach { section ->
            when (section.type) {
                "HERO_SLIDER" -> {
                    item(key = section.id) {
                        HeroPromotionalSlider(
                            bannerHeadline = siteConfig.featuredBannerText,
                            tagline = siteConfig.tagline,
                            onShopNow = onOpenSearch
                        )
                    }
                }
                "FEATURED_CATEGORIES" -> {
                    item(key = section.id) {
                        SectionHeader(
                            title = section.title,
                            subtitle = section.subtitle,
                            actionLabel = "All 19",
                            onActionClick = onOpenSearch
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(categories.filter { it.active }, key = { it.id }) { cat ->
                                Card(
                                    modifier = Modifier
                                        .width(108.dp)
                                        .testTag("category_chip_${cat.id}")
                                        .clickable { onCategoryClick(cat.name) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIconForKey(cat.iconKey),
                                                    contentDescription = cat.name,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
                "POPULAR_OUTLETS", "NEARBY_SHOPS" -> {
                    item(key = section.id) {
                        SectionHeader(
                            title = section.title,
                            subtitle = section.subtitle,
                            actionLabel = "View All",
                            onActionClick = onOpenAllOutlets
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val list = if (section.type == "NEARBY_SHOPS") approvedShops.reversed() else approvedShops
                            items(list, key = { "${section.id}_${it.id}" }) { shop ->
                                ShopOutletCard(shop = shop, onClick = { onShopClick(shop) })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
                "PROMO_CAMPAIGNS" -> {
                    item(key = section.id) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(listOf(SaffronOrange600, SaffronOrange500))
                                    )
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = section.title.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Use code MAJHUWA10 or FRESH20 at checkout!",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = section.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Button(
                                        onClick = onOpenSearch,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = SaffronOrange600
                                        )
                                    ) {
                                        Text("Explore", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Product shelves: FRESH_VEGETABLES, TOP_OFFERS, BEST_SELLING, TRENDING, HOT_DEALS, SEASONAL_DEALS, ONE_WEEK_OFFERS, RECENTLY_ADDED, RECOMMENDED
                    val sectionProducts = products.filter {
                        it.active && (it.featuredSection == section.type ||
                            (section.type == "TOP_OFFERS" && it.discountPercent >= 18) ||
                            (section.type == "RECENTLY_ADDED"))
                    }.take(8)
                    if (sectionProducts.isNotEmpty()) {
                        item(key = section.id) {
                            SectionHeader(
                                title = section.title,
                                subtitle = section.subtitle,
                                actionLabel = "See All",
                                onActionClick = onOpenSearch
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(sectionProducts, key = { "${section.id}_${it.id}" }) { product ->
                                    val shop = approvedShops.firstOrNull { it.id == product.shopId }
                                    ProductCard(
                                        product = product,
                                        cartQuantity = cartQuantities[product.id] ?: 0,
                                        isWishlisted = user.wishlistProductIds.contains(product.id),
                                        onProductClick = { onProductClick(product) },
                                        onShopClick = { if (shop != null) onShopClick(shop) },
                                        onAddClick = { onAddToCart(product) },
                                        onDecrementClick = { onDecrementCart(product.id) },
                                        onToggleWishlist = { onToggleWishlist(product.id) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // 21. Complete Dynamic Footer
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                color = Emerald900
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = siteConfig.brandName.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = siteConfig.footerText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1FAE5)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Helpline: ${siteConfig.supportPhone}  •  ${siteConfig.supportEmail}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SaffronOrange500
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(infoPages, key = { it.id }) { page ->
                            OutlinedButton(
                                onClick = { onOpenInfoPage(page) },
                                border = BorderStroke(1.dp, Color(0xFF34D399)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(page.title, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        var customLoc by remember { mutableStateOf(selectedLocation) }
        val presets = listOf(
            "Majhuwa Bazaar, Gorakhpur (273001)",
            "Civil Lines, Gorakhpur (273009)",
            "Station Road, Majhuwa (273002)",
            "Mandi Crossing, Gorakhpur (273004)"
        )
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text("Select Delivery Location") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = customLoc == preset,
                            onClick = { customLoc = preset },
                            label = { Text(preset) }
                        )
                    }
                    OutlinedTextField(
                        value = customLoc,
                        onValueChange = { customLoc = it },
                        label = { Text("Or enter street / pin code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (customLoc.isNotBlank()) onSelectLocation(customLoc)
                    showLocationDialog = false
                }) {
                    Text("Confirm Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HeroPromotionalSlider(
    bannerHeadline: String,
    tagline: String,
    onShopNow: () -> Unit
) {
    val slides = listOf(
        Triple(R.drawable.img_hero_groceries_1796640380977, "Fresh Farm & Daily Staples", bannerHeadline),
        Triple(R.drawable.img_hero_deals_1796640380799, "Festive & Combo Mega Offers", tagline)
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })
    Column(modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val (resId, badge, headline) = slides[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clickable(onClick = onShopNow),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = headline,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xD9064E3B),
                                        Color(0x77064E3B),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.74f)
                    ) {
                        Surface(
                            color = SaffronOrange600,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = badge,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Shop Local Outlets ->",
                                style = MaterialTheme.typography.labelMedium,
                                color = Emerald700,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(slides.size) { idx ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (pagerState.currentPage == idx) 18.dp else 7.dp, 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (pagerState.currentPage == idx) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }
    }
}
