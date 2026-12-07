package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.NotificationItem
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsAppUrl
import com.example.ui.theme.Emerald700
import com.example.ui.theme.SaffronOrange600
import java.util.Locale

@Composable
fun SellerDashboardScreen(
    user: UserAccount,
    myShop: ShopOutlet?,
    myProducts: List<Product>,
    sellerOrders: List<OrderRecord>,
    notifications: List<NotificationItem>,
    categories: List<Category>,
    onRegisterNewShop: (
        shopName: String, ownerName: String, category: String, desc: String,
        address: String, city: String, mobile: String, wa: String, docType: String, docRef: String
    ) -> Unit,
    onVerifyOtp: (shopId: String) -> Unit,
    onSaveProduct: (existingId: String?, Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onAdvanceOrder: (OrderRecord, OrderStatus) -> Unit,
    onUpdateShopBuilder: (shopId: String, updates: Map<String, Any>, msg: String) -> Unit,
    onSendTestWhatsApp: (ShopOutlet) -> Unit,
    onPreviewOutlet: (ShopOutlet) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current

    // Gate 1: No shop registered yet
    if (myShop == null) {
        var shopName by remember { mutableStateOf("") }
        var shopCat by remember { mutableStateOf("Grocery and Staples") }
        var desc by remember { mutableStateOf("") }
        var addr by remember { mutableStateOf(user.activeAddress) }
        var wa by remember { mutableStateOf(user.mobile) }
        var docRef by remember { mutableStateOf("") }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Register Your Independent Outlet", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Your Seller ID: ${user.customId}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shopCat, onValueChange = { shopCat = it }, label = { Text("Primary Category") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("WhatsApp Business Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Shop Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Shop Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = docRef, onValueChange = { docRef = it }, label = { Text("KYC Document Ref (GST/Udyam)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRegisterNewShop(shopName, user.fullName, shopCat, desc, addr, "Gorakhpur", user.mobile, wa, "GST / Udyam", docRef)
                    },
                    enabled = shopName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Create Outlet & Proceed to OTP Verification")
                }
            }
        }
        return
    }

    // Gate 2: Mandatory Shopkeeper Verification Lifecycle
    val approval = myShop.parsedStatus
    if (approval != ShopApprovalStatus.APPROVED) {
        var otpCode by remember { mutableStateOf("") }
        val demoOtp = remember(myShop.id) { "482910" }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Text("Mandatory Shopkeeper Verification", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        StatusPill(approval.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("Outlet: ${myShop.shopName} (${myShop.shopkeeperCustomId})")
                        Text("Outlet URL reserved: ${myShop.outletUrl}", color = MaterialTheme.colorScheme.primary)
                        HorizontalDivider()
                        Text("1. Email Verification: Verified (${user.email})", color = Emerald700, fontWeight = FontWeight.SemiBold)
                        if (!myShop.otpVerified || approval == ShopApprovalStatus.OTP_PENDING || approval == ShopApprovalStatus.REGISTRATION_PENDING) {
                            Text("2. Mobile OTP Verification: Enter verification code $demoOtp sent to ${myShop.contactNumber}")
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it },
                                label = { Text("6-Digit Mobile OTP") },
                                modifier = Modifier.fillMaxWidth().testTag("seller_otp_input")
                            )
                            Button(
                                onClick = { onVerifyOtp(myShop.id) },
                                enabled = otpCode == demoOtp || otpCode.length == 6,
                                modifier = Modifier.fillMaxWidth().testTag("seller_verify_otp_btn")
                            ) {
                                Text("Verify Mobile OTP & Submit for Admin Review")
                            }
                        } else {
                            Text("2. Mobile OTP Verification: Completed", color = Emerald700, fontWeight = FontWeight.SemiBold)
                            Text("3. Admin Review: Your application is ${approval.label}. Once the Super Admin approves your outlet, your full Store Dashboard & Builder will unlock automatically.")
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }
        return
    }

    // Approved Seller Management Dashboard
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Products", "Orders", "Store Builder", "WhatsApp")
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val pendingCount = sellerOrders.count { it.parsedOrderStatus.stepIndex in 0..4 }
                val completedCount = sellerOrders.count { it.parsedOrderStatus == OrderStatus.DELIVERED }
                val cancelledCount = sellerOrders.count { it.parsedOrderStatus == OrderStatus.ORDER_CANCELLED || it.parsedOrderStatus == OrderStatus.ORDER_REJECTED }
                val totalRevenue = sellerOrders.filter { it.parsedOrderStatus == OrderStatus.DELIVERED || it.paymentStatus == "PAID" }.sumOf { it.finalPayableAmount }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(myShop.shopName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    StatusPill("LIVE", Color(0xFFD1FAE5), Emerald700)
                                }
                                Text("${myShop.shopkeeperCustomId} • ${myShop.outletUrl}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onPreviewOutlet(myShop) }, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Preview, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("View My Outlet")
                                    }
                                    OutlinedButton(onClick = onSignOut) { Text("Logout") }
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnalyticsMetricCard("Total Products", myProducts.size.toString(), Modifier.weight(1f))
                            AnalyticsMetricCard("Pending Orders", pendingCount.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnalyticsMetricCard("Completed", completedCount.toString(), Modifier.weight(1f))
                            AnalyticsMetricCard("Cancelled", cancelledCount.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        AnalyticsMetricCard(
                            "Total Sales & Revenue",
                            "Rs.${String.format(Locale.US, "%.2f", totalRevenue)}",
                            Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { editingProduct = null; showProductDialog = true },
                            modifier = Modifier.fillMaxWidth().testTag("seller_add_product_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add New Product to ${myShop.shopName}")
                        }
                    }
                    items(myProducts, key = { it.id }) { prod ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, fontWeight = FontWeight.Bold)
                                    Text("SKU: ${prod.sku} • ${prod.category} • ${prod.weight}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "Rs.${prod.sellingPrice.toInt()} (MRP Rs.${prod.mrp.toInt()}, ${prod.discountPercent}% off) • Stock: ${prod.stockCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { editingProduct = prod; showProductDialog = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit product")
                                }
                                IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                var orderFilter by remember { mutableStateOf("ALL") }
                val filteredOrders = remember(sellerOrders, orderFilter) {
                    when (orderFilter) {
                        "NEW" -> sellerOrders.filter { it.parsedOrderStatus == OrderStatus.ORDER_PLACED || it.parsedOrderStatus == OrderStatus.SELLER_NOTIFIED }
                        "ACCEPTED" -> sellerOrders.filter { it.parsedOrderStatus in listOf(OrderStatus.SELLER_ACCEPTED, OrderStatus.PROCESSING, OrderStatus.READY_FOR_DISPATCH, OrderStatus.OUT_FOR_DELIVERY) }
                        "COMPLETED" -> sellerOrders.filter { it.parsedOrderStatus == OrderStatus.DELIVERED }
                        "CANCELLED" -> sellerOrders.filter { it.parsedOrderStatus in listOf(OrderStatus.ORDER_CANCELLED, OrderStatus.ORDER_REJECTED, OrderStatus.REFUND_REQUESTED, OrderStatus.REFUND_PROCESSED) }
                        else -> sellerOrders
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("ALL", "NEW", "ACCEPTED", "COMPLETED", "CANCELLED")) { filter ->
                                FilterChip(
                                    selected = orderFilter == filter,
                                    onClick = { orderFilter = filter },
                                    label = { Text(filter) }
                                )
                            }
                        }
                    }
                    if (filteredOrders.isEmpty()) {
                        item {
                            EmptyStateCard(Icons.Default.Storefront, "No $orderFilter orders", "Orders placed by customers for ${myShop.shopName} appear here.")
                        }
                    } else {
                        items(filteredOrders, key = { it.id }) { order ->
                            val st = order.parsedOrderStatus
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                        StatusPill(st.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Text("Customer: ${order.customerName} (${order.customerMobile})", style = MaterialTheme.typography.bodySmall)
                                    Text("Address: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                                    Text("Items: ${order.items.joinToString { "${it.productName} x${it.quantity}" }}", style = MaterialTheme.typography.bodySmall)
                                    Text("Bill: Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)} • ${order.parsedPaymentMethod.label}", fontWeight = FontWeight.Bold, color = Emerald700)

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        when (st) {
                                            OrderStatus.ORDER_PLACED, OrderStatus.SELLER_NOTIFIED -> {
                                                Button(onClick = { onAdvanceOrder(order, OrderStatus.SELLER_ACCEPTED) }, modifier = Modifier.weight(1f)) {
                                                    Text("Accept Order")
                                                }
                                                OutlinedButton(onClick = { onAdvanceOrder(order, OrderStatus.ORDER_REJECTED) }, modifier = Modifier.weight(0.7f)) {
                                                    Text("Reject")
                                                }
                                            }
                                            OrderStatus.SELLER_ACCEPTED -> {
                                                Button(onClick = { onAdvanceOrder(order, OrderStatus.PROCESSING) }, modifier = Modifier.weight(1f)) {
                                                    Text("Start Packing")
                                                }
                                            }
                                            OrderStatus.PROCESSING -> {
                                                Button(onClick = { onAdvanceOrder(order, OrderStatus.READY_FOR_DISPATCH) }, modifier = Modifier.weight(1f)) {
                                                    Text("Ready for Dispatch")
                                                }
                                            }
                                            OrderStatus.REFUND_REQUESTED -> {
                                                Button(onClick = { onAdvanceOrder(order, OrderStatus.REFUND_PROCESSED) }, modifier = Modifier.weight(1f)) {
                                                    Text("Process Refund")
                                                }
                                            }
                                            else -> {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                // Independent Store Builder & Profile Customization
                var shopName by remember(myShop) { mutableStateOf(myShop.shopName) }
                var intro by remember(myShop) { mutableStateOf(myShop.businessIntro) }
                var promo by remember(myShop) { mutableStateOf(myShop.promoBannerText) }
                var hours by remember(myShop) { mutableStateOf(myShop.openingHours) }
                var themePreset by remember(myShop) { mutableStateOf(myShop.themePreset) }
                var layoutMode by remember(myShop) { mutableStateOf(myShop.layoutMode) }
                var shopOpen by remember(myShop) { mutableStateOf(myShop.shopOpen) }
                var logoUri by remember(myShop) { mutableStateOf(myShop.logoUri) }
                var coverUri by remember(myShop) { mutableStateOf(myShop.coverImageUri) }

                val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
                    uri?.let { logoUri = it.toString() }
                }
                val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
                    uri?.let { coverUri = it.toString() }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Independent Storefront Builder", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Customize theme, photos, and layout for ${myShop.outletUrl}", style = MaterialTheme.typography.bodySmall)
                    }
                    item {
                        OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Outlet Display Name") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = intro, onValueChange = { intro = it }, label = { Text("Business Introduction") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = promo, onValueChange = { promo = it }, label = { Text("Promotional Banner Text") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Opening Hours") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Text("Store Theme Template", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("EMERALD_CLASSIC", "WARM_SAFFRON", "ROYAL_IVORY", "MIDNIGHT_MART")) { preset ->
                                FilterChip(selected = themePreset == preset, onClick = { themePreset = preset }, label = { Text(preset) })
                            }
                        }
                    }
                    item {
                        Text("Product Layout Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("GRID", "LIST", "COMPACT").forEach { mode ->
                                FilterChip(selected = layoutMode == mode, onClick = { layoutMode = mode }, label = { Text(mode) })
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upload Logo")
                            }
                            OutlinedButton(
                                onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upload Cover")
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Store Currently Open for Orders", fontWeight = FontWeight.SemiBold)
                            Switch(checked = shopOpen, onCheckedChange = { shopOpen = it })
                        }
                    }
                    item {
                        val versionTag = "v${myShop.versionHistory.size + 1} - $themePreset"
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onPreviewOutlet(myShop.copy(shopName = shopName, businessIntro = intro, promoBannerText = promo, themePreset = themePreset, layoutMode = layoutMode)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Live Preview")
                            }
                            Button(
                                onClick = {
                                    onUpdateShopBuilder(
                                        myShop.id,
                                        mapOf(
                                            "shopName" to shopName,
                                            "businessIntro" to intro,
                                            "promoBannerText" to promo,
                                            "openingHours" to hours,
                                            "themePreset" to themePreset,
                                            "layoutMode" to layoutMode,
                                            "shopOpen" to shopOpen,
                                            "logoUri" to logoUri,
                                            "coverImageUri" to coverUri,
                                            "versionHistory" to (myShop.versionHistory + versionTag).takeLast(10)
                                        ),
                                        "Storefront changes published ($versionTag)"
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("publish_storefront_btn")
                            ) {
                                Text("Publish Changes")
                            }
                        }
                    }
                    if (myShop.versionHistory.isNotEmpty()) {
                        item {
                            Text("Version History (Tap to Restore)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            myShop.versionHistory.reversed().forEach { ver ->
                                OutlinedButton(
                                    onClick = {
                                        val restoredTheme = ver.substringAfter(" - ").ifBlank { "EMERALD_CLASSIC" }
                                        onUpdateShopBuilder(myShop.id, mapOf("themePreset" to restoredTheme), "Restored version $ver")
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Text("Restore: $ver")
                                }
                            }
                        }
                    }
                }
            }
            4 -> {
                // WhatsApp Business & Group Notification Configuration
                var waNum by remember(myShop) { mutableStateOf(myShop.whatsappNumber) }
                var waGroup by remember(myShop) { mutableStateOf(myShop.whatsappGroupLink) }
                var autoNotify by remember(myShop) { mutableStateOf(myShop.whatsappAutoNotify) }
                val waNotifs = notifications.filter { it.type.startsWith("WHATSAPP") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("WhatsApp Order & Group Integration", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Every order from ${myShop.shopName} triggers an isolated notification to your registered WhatsApp Business contact.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    item {
                        OutlinedTextField(value = waNum, onValueChange = { waNum = it }, label = { Text("Registered WhatsApp Business Number") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = waGroup, onValueChange = { waGroup = it }, label = { Text("WhatsApp Group Share / Alert Link (Optional)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Auto-Notify on New Orders")
                            Switch(checked = autoNotify, onCheckedChange = { autoNotify = it })
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onUpdateShopBuilder(
                                        myShop.id,
                                        mapOf("whatsappNumber" to waNum, "whatsappGroupLink" to waGroup, "whatsappAutoNotify" to autoNotify),
                                        "WhatsApp settings saved"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Config")
                            }
                            OutlinedButton(
                                onClick = { onSendTestWhatsApp(myShop.copy(whatsappNumber = waNum)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Test Alert")
                            }
                        }
                    }
                    items(waNotifs, key = { it.id }) { item ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, fontWeight = FontWeight.Bold)
                                Text(item.whatsappPreview.ifBlank { item.message }, style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = { openWhatsAppUrl(context, waNum, item.whatsappPreview.ifBlank { item.message }) }) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Forward to WhatsApp")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        val initial = editingProduct
        var name by remember { mutableStateOf(initial?.name ?: "") }
        var sku by remember { mutableStateOf(initial?.sku ?: "MM-${System.currentTimeMillis().toString().takeLast(4)}") }
        var brand by remember { mutableStateOf(initial?.brand ?: "") }
        var category by remember { mutableStateOf(initial?.category ?: categories.firstOrNull()?.name ?: "Grocery and Staples") }
        var weight by remember { mutableStateOf(initial?.weight ?: "1 kg") }
        var mrpStr by remember { mutableStateOf(initial?.mrp?.toInt()?.toString() ?: "100") }
        var priceStr by remember { mutableStateOf(initial?.sellingPrice?.toInt()?.toString() ?: "85") }
        var stockStr by remember { mutableStateOf(initial?.stockCount?.toString() ?: "25") }
        var desc by remember { mutableStateOf(initial?.description ?: "") }
        var imageUri by remember { mutableStateOf(initial?.mainImageKey ?: "hero_groceries") }

        val mrpVal = mrpStr.toDoubleOrNull() ?: 0.0
        val sellVal = priceStr.toDoubleOrNull()?.coerceAtMost(mrpVal) ?: 0.0
        val autoDisc = Product.calculateDiscountPercent(mrpVal, sellVal)

        val prodImgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            uri?.let { imageUri = it.toString() }
        }

        AlertDialog(
            onDismissRequest = { showProductDialog = false },
            title = { Text(if (initial == null) "Add Product" else "Edit Product") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") })
                        OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU / Product ID") })
                        OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") })
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight / Pack") })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = mrpStr, onValueChange = { mrpStr = it }, label = { Text("MRP (Rs)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Selling (Rs)") }, modifier = Modifier.weight(1f))
                        }
                        Text("Auto-Calculated Discount: $autoDisc% OFF", style = MaterialTheme.typography.labelMedium, color = SaffronOrange600)
                        OutlinedTextField(value = stockStr, onValueChange = { stockStr = it }, label = { Text("Available Stock") })
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                        OutlinedButton(
                            onClick = { prodImgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pick Product Image")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val product = Product(
                            shopId = myShop.id,
                            ownerUid = user.userId,
                            shopName = myShop.shopName,
                            sku = sku.ifBlank { "MM-SKU-1" },
                            name = name.ifBlank { "New Product" },
                            description = desc,
                            brand = brand,
                            category = category,
                            weight = weight,
                            mrp = mrpVal,
                            sellingPrice = sellVal,
                            discountPercent = autoDisc.toLong(),
                            stockCount = stockStr.toLongOrNull() ?: 10L,
                            mainImageKey = imageUri,
                            featuredSection = "RECENTLY_ADDED",
                            active = true
                        )
                        onSaveProduct(initial?.id, product)
                        showProductDialog = false
                    },
                    enabled = name.isNotBlank() && mrpVal >= sellVal && mrpVal > 0
                ) {
                    Text("Save Product")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProductDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AnalyticsMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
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
