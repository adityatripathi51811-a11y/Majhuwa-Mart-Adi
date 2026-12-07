package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.Complaint
import com.example.data.model.Coupon
import com.example.data.model.HomepageSection
import com.example.data.model.InfoPage
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.SiteConfig
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.Emerald700
import com.example.ui.theme.SaffronOrange600
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    adminUser: UserAccount,
    allUsers: List<UserAccount>,
    shops: List<ShopOutlet>,
    products: List<Product>,
    allOrders: List<OrderRecord>,
    categories: List<Category>,
    coupons: List<Coupon>,
    siteConfig: SiteConfig,
    infoPages: List<InfoPage>,
    complaints: List<Complaint>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onApproveShop: (ShopOutlet, ShopApprovalStatus, String) -> Unit,
    onSaveSiteConfig: (SiteConfig, String, String) -> Unit,
    onSaveCategory: (String?, Category) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onAdvanceOrder: (OrderRecord, OrderStatus) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onSaveInfoPage: (InfoPage) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Approvals", "Site Builder", "Categories", "Coupons", "Orders & Pages")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("admin_dashboard_root")
    ) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(
                adminUser = adminUser,
                totalUsers = allUsers.size,
                shops = shops,
                products = products,
                orders = allOrders,
                complaints = complaints,
                isBusy = isBusy,
                onSeedCatalog = onSeedCatalog,
                onSignOut = onSignOut
            )
            1 -> AdminApprovalsTab(
                shops = shops,
                onApproveShop = onApproveShop
            )
            2 -> AdminSiteBuilderTab(
                siteConfig = siteConfig,
                onSaveSiteConfig = onSaveSiteConfig
            )
            3 -> AdminCategoriesTab(
                categories = categories,
                onSaveCategory = onSaveCategory,
                onDeleteCategory = onDeleteCategory
            )
            4 -> AdminCouponsTab(
                coupons = coupons,
                onSaveCoupon = onSaveCoupon,
                onDeleteCoupon = onDeleteCoupon
            )
            5 -> AdminOrdersSupportAndPagesTab(
                orders = allOrders,
                complaints = complaints,
                infoPages = infoPages,
                onAdvanceOrder = onAdvanceOrder,
                onResolveComplaint = onResolveComplaint,
                onSaveInfoPage = onSaveInfoPage
            )
        }
    }
}

@Composable
private fun AdminOverviewTab(
    adminUser: UserAccount,
    totalUsers: Int,
    shops: List<ShopOutlet>,
    products: List<Product>,
    orders: List<OrderRecord>,
    complaints: List<Complaint>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onSignOut: () -> Unit
) {
    val totalRevenue = orders.filter { it.parsedOrderStatus != OrderStatus.ORDER_CANCELLED && it.parsedOrderStatus != OrderStatus.ORDER_REJECTED }
        .sumOf { it.finalPayableAmount }
    val pendingShops = shops.count {
        it.parsedStatus in listOf(
            ShopApprovalStatus.UNDER_ADMIN_REVIEW,
            ShopApprovalStatus.OTP_PENDING,
            ShopApprovalStatus.REGISTRATION_PENDING
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Super Admin Control Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("${adminUser.fullName} • ${adminUser.customId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("admin_logout_btn")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Logout")
                        }
                    }
                    Button(
                        onClick = onSeedCatalog,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().testTag("admin_seed_catalog_btn")
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Initialize / Sync Marketplace Catalog to Firestore")
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("Approved Outlets", shops.count { it.parsedStatus == ShopApprovalStatus.APPROVED }.toString(), Modifier.weight(1f))
                AdminMetricCard("Pending Approvals", pendingShops.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("Active Products", products.size.toString(), Modifier.weight(1f))
                AdminMetricCard("Registered Users", totalUsers.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminMetricCard("Total Orders", orders.size.toString(), Modifier.weight(1f))
                AdminMetricCard("Open Tickets", complaints.count { it.status != "RESOLVED" }.toString(), Modifier.weight(1f))
            }
        }
        item {
            AdminMetricCard(
                "Gross Marketplace Volume",
                "Rs.${String.format(Locale.US, "%.2f", totalRevenue)}",
                Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AdminApprovalsTab(
    shops: List<ShopOutlet>,
    onApproveShop: (ShopOutlet, ShopApprovalStatus, String) -> Unit
) {
    var remarkShop by remember { mutableStateOf<ShopOutlet?>(null) }
    var targetStatus by remember { mutableStateOf(ShopApprovalStatus.APPROVED) }
    var remarks by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (shops.isEmpty()) {
            item {
                EmptyStateCard(Icons.Default.Storefront, "No Outlets Registered", "Seller applications will appear here for KYC review.")
            }
        } else {
            items(shops, key = { it.id }) { shop ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(shop.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Owner: ${shop.ownerName} • ${shop.shopkeeperCustomId}", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusPill(
                                label = shop.parsedStatus.label,
                                containerColor = when (shop.parsedStatus) {
                                    ShopApprovalStatus.APPROVED -> Color(0xFFD1FAE5)
                                    ShopApprovalStatus.REJECTED, ShopApprovalStatus.SUSPENDED -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text("${shop.shopCategory} • ${shop.address}", style = MaterialTheme.typography.bodySmall)
                        Text("URL: ${shop.outletUrl} • OTP Verified: ${if (shop.otpVerified) "Yes" else "Pending"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    remarkShop = shop
                                    targetStatus = ShopApprovalStatus.APPROVED
                                    remarks = "Verified & approved to publish storefront."
                                },
                                modifier = Modifier.weight(1f).testTag("approve_shop_${shop.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = {
                                    remarkShop = shop
                                    targetStatus = ShopApprovalStatus.REJECTED
                                    remarks = "Incomplete KYC documentation."
                                },
                                modifier = Modifier.weight(0.8f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject")
                            }
                            OutlinedButton(
                                onClick = {
                                    remarkShop = shop
                                    targetStatus = ShopApprovalStatus.SUSPENDED
                                    remarks = "Temporarily suspended by Admin."
                                },
                                modifier = Modifier.weight(0.8f)
                            ) {
                                Text("Suspend")
                            }
                        }
                    }
                }
            }
        }
    }

    remarkShop?.let { shop ->
        AlertDialog(
            onDismissRequest = { remarkShop = null },
            title = { Text("${targetStatus.label}: ${shop.shopName}") },
            text = {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Admin Remarks (sent to seller)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onApproveShop(shop, targetStatus, remarks)
                    remarkShop = null
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { remarkShop = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminSiteBuilderTab(
    siteConfig: SiteConfig,
    onSaveSiteConfig: (SiteConfig, String, String) -> Unit
) {
    var brandName by remember(siteConfig) { mutableStateOf(siteConfig.brandName) }
    var tagline by remember(siteConfig) { mutableStateOf(siteConfig.tagline) }
    var bannerText by remember(siteConfig) { mutableStateOf(siteConfig.featuredBannerText) }
    var footerText by remember(siteConfig) { mutableStateOf(siteConfig.footerText) }
    var supportPhone by remember(siteConfig) { mutableStateOf(siteConfig.supportPhone) }
    var supportEmail by remember(siteConfig) { mutableStateOf(siteConfig.supportEmail) }
    var sections by remember(siteConfig) { mutableStateOf(siteConfig.sections.sortedBy { it.sortOrder }) }
    var showAddSection by remember { mutableStateOf(false) }

    fun buildUpdated(published: Boolean, label: String): SiteConfig = siteConfig.copy(
        brandName = brandName,
        tagline = tagline,
        featuredBannerText = bannerText,
        footerText = footerText,
        supportPhone = supportPhone,
        supportEmail = supportEmail,
        sections = sections.mapIndexed { i, sec -> sec.copy(sortOrder = i.toLong()) },
        versionLabel = label,
        published = published
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Visual Homepage & Theme Builder", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Add, delete, toggle, or reorder homepage sections live. Current: ${siteConfig.versionLabel}", style = MaterialTheme.typography.bodySmall)
        }
        item {
            OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Marketplace Brand Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = bannerText, onValueChange = { bannerText = it }, label = { Text("Hero Promotional Headline") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = footerText, onValueChange = { footerText = it }, label = { Text("Footer Description") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Helpline") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Email") }, modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Homepage Sections (${sections.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { showAddSection = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Section")
                }
            }
        }

        items(sections.indices.toList(), key = { idx -> sections[idx].id }) { idx ->
            val sec = sections[idx]
            Card(shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${idx + 1}. ${sec.title}", fontWeight = FontWeight.Bold)
                        Text("${sec.type} • ${sec.subtitle}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(
                        onClick = {
                            if (idx > 0) {
                                val mutable = sections.toMutableList()
                                val item = mutable.removeAt(idx)
                                mutable.add(idx - 1, item)
                                sections = mutable
                            }
                        },
                        enabled = idx > 0
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
                    }
                    IconButton(
                        onClick = {
                            if (idx < sections.lastIndex) {
                                val mutable = sections.toMutableList()
                                val item = mutable.removeAt(idx)
                                mutable.add(idx + 1, item)
                                sections = mutable
                            }
                        },
                        enabled = idx < sections.lastIndex
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
                    }
                    Switch(
                        checked = sec.visible,
                        onCheckedChange = { checked ->
                            sections = sections.mapIndexed { i, s -> if (i == idx) s.copy(visible = checked) else s }
                        }
                    )
                    IconButton(onClick = {
                        sections = sections.filterIndexed { i, _ -> i != idx }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete section", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        onSaveSiteConfig(buildUpdated(false, "Draft Snapshot"), "draft", "Draft saved (not yet live)")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save Draft")
                }
                Button(
                    onClick = {
                        onSaveSiteConfig(buildUpdated(true, "vLive-${System.currentTimeMillis().toString().takeLast(3)}"), "main", "Homepage layout published live!")
                    },
                    modifier = Modifier.weight(1f).testTag("admin_publish_site_btn")
                ) {
                    Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Publish Live")
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    onSaveSiteConfig(buildUpdated(true, "Restored Default"), "main", "Restored live snapshot")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Push & Sync Version Snapshot")
            }
        }
    }

    if (showAddSection) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("TOP_OFFERS") }
        AlertDialog(
            onDismissRequest = { showAddSection = false },
            title = { Text("Add Homepage Section") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Section Title") })
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") })
                    OutlinedTextField(value = type, onValueChange = { type = it.uppercase() }, label = { Text("Type (e.g. HOT_DEALS, PROMO_CAMPAIGNS)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        sections = sections + HomepageSection(
                            id = "sec_${System.currentTimeMillis()}",
                            type = type,
                            title = title,
                            subtitle = subtitle,
                            visible = true,
                            sortOrder = sections.size.toLong(),
                            layoutStyle = "CAROUSEL"
                        )
                    }
                    showAddSection = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddSection = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    onSaveCategory: (String?, Category) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var editingCat by remember { mutableStateOf<Category?>(null) }
    var showCatDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Button(
                onClick = { editingCat = null; showCatDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("admin_add_category_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add New Category (${categories.size} Active)")
            }
        }
        items(categories.sortedBy { it.sortOrder }, key = { it.id }) { cat ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cat.sortOrder}. ${cat.name}", fontWeight = FontWeight.Bold)
                        Text("Subcategories: ${cat.subcategories.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { editingCat = cat; showCatDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit category")
                    }
                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete category", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showCatDialog) {
        var name by remember { mutableStateOf(editingCat?.name ?: "") }
        var iconKey by remember { mutableStateOf(editingCat?.iconKey ?: "shopping_basket") }
        var orderStr by remember { mutableStateOf((editingCat?.sortOrder ?: (categories.size + 1L)).toString()) }
        var subsStr by remember { mutableStateOf(editingCat?.subcategories?.joinToString(", ") ?: "") }
        AlertDialog(
            onDismissRequest = { showCatDialog = false },
            title = { Text(if (editingCat == null) "New Category" else "Edit Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") })
                    OutlinedTextField(value = iconKey, onValueChange = { iconKey = it }, label = { Text("Icon Key") })
                    OutlinedTextField(value = orderStr, onValueChange = { orderStr = it }, label = { Text("Sort Position") })
                    OutlinedTextField(value = subsStr, onValueChange = { subsStr = it }, label = { Text("Subcategories (comma separated)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveCategory(
                            editingCat?.id,
                            Category(
                                id = editingCat?.id ?: "",
                                name = name.trim(),
                                iconKey = iconKey.ifBlank { "shopping_basket" },
                                sortOrder = orderStr.toLongOrNull() ?: 1L,
                                active = true,
                                subcategories = subsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            )
                        )
                    }
                    showCatDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCatDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminCouponsTab(
    coupons: List<Coupon>,
    onSaveCoupon: (Coupon) -> Unit,
    onDeleteCoupon: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("admin_add_coupon_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Create Promotional Coupon")
            }
        }
        items(coupons, key = { it.id }) { c ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = SaffronOrange600)
                        Text("${c.title} • ${c.discountPercent}% OFF (Max Rs.${c.maxDiscount.toInt()}, Min Rs.${c.minOrderAmount.toInt()})", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = c.active,
                        onCheckedChange = { onSaveCoupon(c.copy(active = it)) }
                    )
                    IconButton(onClick = { onDeleteCoupon(c.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete coupon", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showDialog) {
        var code by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var pct by remember { mutableStateOf("15") }
        var maxDisc by remember { mutableStateOf("150") }
        var minOrd by remember { mutableStateOf("299") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Create Promo Coupon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Code (e.g. SAVE15)") })
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Campaign Title") })
                    OutlinedTextField(value = pct, onValueChange = { pct = it }, label = { Text("Discount %") })
                    OutlinedTextField(value = maxDisc, onValueChange = { maxDisc = it }, label = { Text("Max Discount (Rs)") })
                    OutlinedTextField(value = minOrd, onValueChange = { minOrd = it }, label = { Text("Min Order Amount (Rs)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (code.length >= 2 && title.isNotBlank()) {
                        onSaveCoupon(
                            Coupon(
                                id = code,
                                code = code,
                                title = title,
                                discountPercent = (pct.toLongOrNull() ?: 10L).coerceIn(1L, 90L),
                                maxDiscount = maxDisc.toDoubleOrNull() ?: 100.0,
                                minOrderAmount = minOrd.toDoubleOrNull() ?: 199.0,
                                active = true
                            )
                        )
                    }
                    showDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminOrdersSupportAndPagesTab(
    orders: List<OrderRecord>,
    complaints: List<Complaint>,
    infoPages: List<InfoPage>,
    onAdvanceOrder: (OrderRecord, OrderStatus) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onSaveInfoPage: (InfoPage) -> Unit
) {
    var editingPage by remember { mutableStateOf<InfoPage?>(null) }
    var replyTarget by remember { mutableStateOf<Complaint?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Platform Orders (${orders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(orders.take(10), key = { it.id }) { order ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${order.orderNumber} • ${order.shopName}", fontWeight = FontWeight.Bold)
                        StatusPill(order.parsedOrderStatus.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Text("Customer: ${order.customerName} • Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)}", style = MaterialTheme.typography.bodySmall)
                    if (order.parsedOrderStatus == OrderStatus.REFUND_REQUESTED) {
                        Button(onClick = { onAdvanceOrder(order, OrderStatus.REFUND_PROCESSED) }) {
                            Text("Approve & Process Refund")
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider()
            Text("Customer Support Tickets (${complaints.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (complaints.isEmpty()) {
            item {
                EmptyStateCard(Icons.Default.SupportAgent, "No Customer Complaints", "Support tickets raised by customers will appear here.")
            }
        } else {
            items(complaints, key = { it.id }) { c ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.subject, fontWeight = FontWeight.Bold)
                            StatusPill(c.status, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text("From: ${c.customerName} • Order: ${c.orderId.ifBlank { "General" }}", style = MaterialTheme.typography.labelSmall)
                        Text(c.message, style = MaterialTheme.typography.bodySmall)
                        if (c.status != "RESOLVED") {
                            OutlinedButton(onClick = { replyTarget = c }) { Text("Reply & Resolve") }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider()
            Text("Info & Policy Pages (${infoPages.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(infoPages, key = { it.id }) { page ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(page.title, fontWeight = FontWeight.Bold)
                        Text(page.body, maxLines = 2, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { editingPage = page }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit ${page.title}")
                    }
                }
            }
        }
    }

    replyTarget?.let { c ->
        var replyText by remember { mutableStateOf(c.adminReply.ifBlank { "Issue reviewed and resolved by Majhuwa Mart Support." }) }
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Resolve Ticket: ${c.subject}") },
            text = {
                OutlinedTextField(value = replyText, onValueChange = { replyText = it }, label = { Text("Admin Resolution Reply") })
            },
            confirmButton = {
                Button(onClick = {
                    onResolveComplaint(c.id, "RESOLVED", replyText)
                    replyTarget = null
                }) { Text("Mark Resolved") }
            },
            dismissButton = { TextButton(onClick = { replyTarget = null }) { Text("Cancel") } }
        )
    }

    editingPage?.let { page ->
        var title by remember { mutableStateOf(page.title) }
        var body by remember { mutableStateOf(page.body) }
        AlertDialog(
            onDismissRequest = { editingPage = null },
            title = { Text("Edit ${page.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Page Title") })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Content") }, minLines = 4)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveInfoPage(page.copy(title = title, body = body))
                    editingPage = null
                }) { Text("Save Page") }
            },
            dismissButton = { TextButton(onClick = { editingPage = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
