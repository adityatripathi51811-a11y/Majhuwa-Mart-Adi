package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.AvailabilityStatus
import com.example.data.model.Category
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductMediaImage
import com.example.ui.components.ShopOutletCard
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.SaffronOrange500
import com.example.ui.theme.SaffronOrange600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesAndSearchScreen(
    categories: List<Category>,
    products: List<Product>,
    shops: List<ShopOutlet>,
    user: UserAccount,
    searchQuery: String,
    selectedCategory: String?,
    cartQuantities: Map<String, Int>,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onProductClick: (Product) -> Unit,
    onShopClick: (ShopOutlet) -> Unit,
    onAddToCart: (Product) -> Unit,
    onDecrementCart: (String) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    val activeCategories = remember(categories) { categories.filter { it.active } }
    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { p ->
            p.active &&
                (selectedCategory == null || p.category.equals(selectedCategory, ignoreCase = true)) &&
                (searchQuery.isBlank() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.brand.contains(searchQuery, ignoreCase = true) ||
                    p.category.contains(searchQuery, ignoreCase = true) ||
                    p.shopName.contains(searchQuery, ignoreCase = true))
        }
    }
    val matchingShops = remember(shops, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else shops.filter {
            it.parsedStatus == ShopApprovalStatus.APPROVED &&
                (it.shopName.contains(searchQuery, ignoreCase = true) ||
                    it.shopCategory.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search products, brands, SKUs, or outlets...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("catalog_search_input"),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text("All (${products.size})") },
                    modifier = Modifier.testTag("filter_all_categories")
                )
            }
            items(activeCategories, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategory.equals(cat.name, ignoreCase = true),
                    onClick = {
                        onCategorySelect(if (selectedCategory == cat.name) null else cat.name)
                    },
                    leadingIcon = {
                        Icon(
                            categoryIconForKey(cat.iconKey),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(cat.name) },
                    modifier = Modifier.testTag("filter_cat_${cat.id}")
                )
            }
        }

        if (matchingShops.isNotEmpty()) {
            Text(
                text = "Matching Online Outlets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(matchingShops, key = { it.id }) { shop ->
                    ShopOutletCard(shop = shop, onClick = { onShopClick(shop) })
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filteredProducts.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Search,
                title = "No matching products found",
                subtitle = "Try clearing your category filter or searching another staple.",
                actionLabel = "Reset Filters",
                onAction = {
                    onSearchChange("")
                    onCategorySelect(null)
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 166.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    val shop = shops.firstOrNull { it.id == product.shopId }
                    ProductCard(
                        product = product,
                        cartQuantity = cartQuantities[product.id] ?: 0,
                        isWishlisted = user.wishlistProductIds.contains(product.id),
                        onProductClick = { onProductClick(product) },
                        onShopClick = { if (shop != null) onShopClick(shop) },
                        onAddClick = { onAddToCart(product) },
                        onDecrementClick = { onDecrementCart(product.id) },
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun OutletsDirectoryScreen(
    shops: List<ShopOutlet>,
    onShopClick: (ShopOutlet) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val approvedShops = remember(shops, query) {
        shops.filter {
            it.parsedStatus == ShopApprovalStatus.APPROVED &&
                (query.isBlank() ||
                    it.shopName.contains(query, ignoreCase = true) ||
                    it.shopCategory.contains(query, ignoreCase = true) ||
                    it.city.contains(query, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Verified Online Outlets",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Each outlet operates an independent storefront with direct WhatsApp order fulfillment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search neighborhood outlets...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("outlets_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        if (approvedShops.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Default.Storefront,
                title = "No outlets match \"$query\"",
                subtitle = "Try another shop name or category."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(approvedShops, key = { it.id }) { shop ->
                    ShopOutletCard(
                        shop = shop,
                        onClick = { onShopClick(shop) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    shop: ShopOutlet?,
    reviews: List<ProductReview>,
    cartQuantity: Int,
    isWishlisted: Boolean,
    onBack: () -> Unit,
    onVisitShop: (ShopOutlet) -> Unit,
    onAddToCart: (Product) -> Unit,
    onDecrementCart: (String) -> Unit,
    onToggleWishlist: () -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit
) {
    var selectedVariant by remember { mutableStateOf(product.variants.firstOrNull() ?: product.weight) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    val productReviews = remember(reviews, product.id) {
        reviews.filter { it.productId == product.id }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("product_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleWishlist) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) SaffronOrange600 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                ProductMediaImage(
                    imageKey = product.mainImageKey,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )
                if (product.discountPercent > 0) {
                    Surface(
                        color = SaffronOrange600,
                        shape = RoundedCornerShape(bottomEnd = 14.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${product.brand.ifBlank { "Local Brand" }} • SKU: ${product.sku}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusPill(
                    label = product.parsedAvailability.label,
                    containerColor = if (product.parsedAvailability == AvailabilityStatus.OUT_OF_STOCK) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Rs.${product.sellingPrice.toInt()}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (product.mrp > product.sellingPrice) {
                    Text(
                        text = "MRP Rs.${product.mrp.toInt()}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
                Text(
                    text = "• ${product.stockCount} left",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (product.variants.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Pack / Variant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.variants.forEach { variant ->
                        FilterChip(
                            selected = selectedVariant == variant,
                            onClick = { selectedVariant = variant },
                            label = { Text(variant) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = product.description.ifBlank { "Quality neighborhood product supplied directly by ${product.shopName}." },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            if (cartQuantity <= 0) {
                Button(
                    onClick = { onAddToCart(product) },
                    enabled = product.stockCount > 0L,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_add_to_cart"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add to Outlet Cart • Rs.${product.sellingPrice.toInt()}", fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { onDecrementCart(product.id) }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        text = "$cartQuantity in ${product.shopName} Cart",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(onClick = { onAddToCart(product) }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }

            if (shop != null) {
                Spacer(Modifier.height(18.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVisitShop(shop) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sold by ${shop.shopName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(shop.outletUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Visit Outlet ->", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Customer Reviews (${productReviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { star ->
                    IconButton(onClick = { reviewRating = star }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "$star stars",
                            tint = if (star <= reviewRating) SaffronOrange500 else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            OutlinedTextField(
                value = reviewComment,
                onValueChange = { reviewComment = it },
                label = { Text("Write a product review...") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (reviewComment.isNotBlank()) {
                        onSubmitReview(reviewRating, reviewComment)
                        reviewComment = ""
                    }
                },
                enabled = reviewComment.isNotBlank()
            ) {
                Text("Submit Review")
            }

            Spacer(Modifier.height(12.dp))
            productReviews.forEach { review ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(review.customerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text("${review.rating} / 5 ★", color = SaffronOrange600, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
