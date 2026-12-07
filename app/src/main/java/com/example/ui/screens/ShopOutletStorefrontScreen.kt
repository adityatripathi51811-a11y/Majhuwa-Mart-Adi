package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.ShopOutlet
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductMediaImage
import com.example.ui.components.openWhatsAppUrl
import com.example.ui.theme.SaffronOrange500
import java.util.Locale

private fun parseColorOrDefault(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopOutletStorefrontScreen(
    shop: ShopOutlet,
    products: List<Product>,
    reviews: List<ProductReview>,
    user: UserAccount,
    cartQuantities: Map<String, Int>,
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onDecrementCart: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    val context = LocalContext.current
    val outletAccent = remember(shop.primaryColorHex, shop.themePreset) {
        when (shop.themePreset) {
            "WARM_SAFFRON" -> Color(0xFFEA580C)
            "ROYAL_IVORY" -> Color(0xFF065F46)
            "MIDNIGHT_MART" -> Color(0xFF10B981)
            else -> parseColorOrDefault(shop.primaryColorHex, Color(0xFF047857))
        }
    }
    val outletBg = remember(shop.backgroundColorHex, shop.themePreset) {
        when (shop.themePreset) {
            "WARM_SAFFRON" -> Color(0xFFFFF7ED)
            "ROYAL_IVORY" -> Color(0xFFF8F5EE)
            "MIDNIGHT_MART" -> Color(0xFF121F19)
            else -> parseColorOrDefault(shop.backgroundColorHex, Color(0xFFFFFDF7))
        }
    }
    val outletText = remember(shop.textColorHex, shop.themePreset) {
        when (shop.themePreset) {
            "MIDNIGHT_MART" -> Color(0xFFECFDF5)
            else -> parseColorOrDefault(shop.textColorHex, Color(0xFF111827))
        }
    }

    val shopProducts = remember(products, shop.id) {
        products.filter { it.shopId == shop.id && it.active }
    }
    val shopCategories = remember(shopProducts) {
        shopProducts.map { it.category }.distinct()
    }
    var selectedOutletCat by remember { mutableStateOf<String?>(null) }
    val visibleProducts = remember(shopProducts, selectedOutletCat) {
        if (selectedOutletCat == null) shopProducts
        else shopProducts.filter { it.category == selectedOutletCat }
    }
    val outletCartCount = remember(cartQuantities, shopProducts) {
        shopProducts.sumOf { cartQuantities[it.id] ?: 0 }
    }
    val outletCartTotal = remember(cartQuantities, shopProducts) {
        shopProducts.sumOf { (cartQuantities[it.id] ?: 0) * it.sellingPrice }
    }

    Scaffold(
        containerColor = outletBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(shop.shopName, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White)
                        Text(shop.outletUrl, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("outlet_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to marketplace", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = outletAccent),
                actions = {
                    IconButton(onClick = onOpenCart, modifier = Modifier.testTag("outlet_cart_btn")) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Open cart", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            if (outletCartCount > 0) {
                Surface(
                    color = outletAccent,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$outletCartCount item(s) from ${shop.shopName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Est. Subtotal: Rs.${outletCartTotal.toInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Button(
                            onClick = onOpenCart,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = outletAccent)
                        ) {
                            Text("Checkout Outlet ->", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("outlet_storefront_list"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Independent Storefront Cover & Identity
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    ProductMediaImage(
                        imageKey = shop.coverImageUri.ifBlank { "store_cover" },
                        contentDescription = "${shop.shopName} cover banner",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = outletAccent,
                            border = BorderStroke(2.dp, Color.White),
                            modifier = Modifier.size(56.dp)
                        ) {
                            if (shop.logoUri.isNotBlank()) {
                                ProductMediaImage(
                                    imageKey = shop.logoUri,
                                    contentDescription = "${shop.shopName} logo",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = shop.shopName.take(2).uppercase(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = shop.shopName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "${shop.shopCategory} • ${shop.city}",
                                color = Color.White.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = SaffronOrange500, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", shop.rating)} (${shop.reviewCount})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF111827),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Promo Banner & Seller Details Card
            item {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (shop.promoBannerText.isNotBlank()) {
                        Surface(
                            color = outletAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, outletAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "SPECIAL OFFER: ${shop.promoBannerText}",
                                color = outletAccent,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (shop.themePreset == "MIDNIGHT_MART") Color(0xFF1A2B23) else Color.White
                        ),
                        border = BorderStroke(1.dp, outletAccent.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = shop.businessIntro.ifBlank { shop.description },
                                style = MaterialTheme.typography.bodyMedium,
                                color = outletText
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = outletAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Owner: ${shop.ownerName} (${shop.shopkeeperCustomId})", style = MaterialTheme.typography.bodySmall, color = outletText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = outletAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(shop.address, style = MaterialTheme.typography.bodySmall, color = outletText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = outletAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Hours: ${shop.openingHours}", style = MaterialTheme.typography.bodySmall, color = outletText)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        openWhatsAppUrl(
                                            context,
                                            shop.whatsappNumber.ifBlank { shop.contactNumber },
                                            "Hello ${shop.shopName}, I am browsing your outlet on Majhuwa Mart!"
                                        )
                                    },
                                    modifier = Modifier.weight(1f).testTag("outlet_whatsapp_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("WhatsApp Shop")
                                }
                                OutlinedButton(
                                    onClick = {
                                        openWhatsAppUrl(context, shop.contactNumber, "Hi ${shop.ownerName}")
                                    },
                                    modifier = Modifier.weight(0.8f)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Contact")
                                }
                            }
                        }
                    }

                    // Store Interior / Exterior Gallery
                    val photos = shop.interiorPhotos + shop.exteriorPhotos
                    if (photos.isNotEmpty()) {
                        Text("Store Gallery", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = outletText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(photos) { uri ->
                                ProductMediaImage(
                                    imageKey = uri,
                                    contentDescription = "Store photo",
                                    modifier = Modifier
                                        .size(110.dp, 80.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Outlet Categories
            if (shopCategories.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedOutletCat == null,
                                onClick = { selectedOutletCat = null },
                                label = { Text("All Items (${shopProducts.size})") }
                            )
                        }
                        items(shopCategories) { cat ->
                            FilterChip(
                                selected = selectedOutletCat == cat,
                                onClick = { selectedOutletCat = if (selectedOutletCat == cat) null else cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Outlet Catalogue
            if (visibleProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.ShoppingCart,
                        title = "No products listed in this category yet",
                        subtitle = "Check back soon or browse other aisles."
                    )
                }
            } else {
                items(visibleProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                cartQuantity = cartQuantities[product.id] ?: 0,
                                isWishlisted = user.wishlistProductIds.contains(product.id),
                                onProductClick = { onProductClick(product) },
                                onShopClick = {},
                                onAddClick = { onAddToCart(product) },
                                onDecrementClick = { onDecrementCart(product.id) },
                                onToggleWishlist = { onToggleWishlist(product.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Customer Reviews for this Shop
            val shopReviews = reviews.filter { it.shopId == shop.id }
            if (shopReviews.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Outlet Customer Reviews (${shopReviews.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = outletText
                        )
                        Spacer(Modifier.height(8.dp))
                        shopReviews.forEach { rev ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${rev.customerName} • ${rev.rating}/5 ★", fontWeight = FontWeight.Bold)
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
