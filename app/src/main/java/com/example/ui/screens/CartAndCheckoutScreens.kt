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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BillingSummary
import com.example.data.model.Coupon
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductMediaImage
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsAppUrl
import com.example.ui.theme.Emerald700
import com.example.ui.theme.SaffronOrange600
import java.util.Locale

@Composable
fun CartAndCheckoutScreen(
    user: UserAccount,
    billingSummary: BillingSummary,
    coupons: List<Coupon>,
    appliedCouponCode: String,
    selectedLocation: String,
    lastPlacedOrders: List<OrderRecord>,
    isBusy: Boolean,
    onAddProduct: (Product) -> Unit,
    onDecrementProduct: (String) -> Unit,
    onRemoveProduct: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onPlaceOrder: (address: String, mobile: String, instructions: String, method: PaymentMethod) -> Unit,
    onDismissReceipt: () -> Unit,
    onBrowseCatalog: () -> Unit
) {
    val context = LocalContext.current
    var couponInput by remember(appliedCouponCode) { mutableStateOf(appliedCouponCode) }
    var deliveryAddress by remember(user.activeAddress, selectedLocation) {
        mutableStateOf(user.activeAddress.ifBlank { selectedLocation })
    }
    var contactMobile by remember(user.mobile) { mutableStateOf(user.mobile.ifBlank { "9876543210" }) }
    var instructions by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.UPI) }

    if (lastPlacedOrders.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = onDismissReceipt,
            icon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald700, modifier = Modifier.size(36.dp))
            },
            title = { Text("Order Placed & Receipt Generated!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${lastPlacedOrders.size} seller-wise order(s) created so each shop fulfills independently:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    lastPlacedOrders.forEach { order ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${order.orderNumber} • ${order.shopName}", fontWeight = FontWeight.Bold)
                                Text(
                                    "Total: Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)} (${order.parsedPaymentMethod.label})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Ref: ${order.paymentRef} • WhatsApp Seller Alert Dispatched",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald700
                                )
                                Spacer(Modifier.height(4.dp))
                                TextButton(
                                    onClick = {
                                        openWhatsAppUrl(context, order.shopWhatsapp, order.whatsappNotificationText)
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Open Seller WhatsApp Message")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissReceipt, modifier = Modifier.testTag("receipt_done_btn")) {
                    Text("Track My Orders")
                }
            }
        )
    }

    if (billingSummary.sellerGroups.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Default.ShoppingCart,
            title = "Your Marketplace Cart is Empty",
            subtitle = "Add staples, fresh vegetables, or outlet specials. Items are automatically grouped by shopkeeper!",
            actionLabel = "Browse Marketplace",
            onAction = onBrowseCatalog
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("cart_checkout_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Outlet-Wise Shopping Cart", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "${billingSummary.sellerGroups.size} independent outlet order group(s) — sellers and bills are never mixed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Seller-Separated Cart Groups
        items(billingSummary.sellerGroups, key = { it.shopId }) { group ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.shopName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Seller: ${group.shopkeeperName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(
                            label = "${group.entries.sumOf { it.quantity }} items",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    HorizontalDivider()

                    group.entries.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductMediaImage(
                                imageKey = entry.product.mainImageKey,
                                contentDescription = entry.product.name,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Rs.${entry.product.sellingPrice.toInt()} x ${entry.quantity} = Rs.${(entry.product.sellingPrice * entry.quantity).toInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onDecrementProduct(entry.product.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                }
                                Text(entry.quantity.toString(), fontWeight = FontWeight.Bold)
                                IconButton(onClick = { onAddProduct(entry.product) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onRemoveProduct(entry.product.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    BillLine("Outlet Subtotal", group.subtotal)
                    if (group.productDiscount > 0) BillLine("Product Savings", -group.productDiscount, highlight = true)
                    if (group.couponDiscount > 0) BillLine("Coupon Discount", -group.couponDiscount, highlight = true)
                    BillLine("Delivery Charge", group.deliveryCharge)
                    BillLine("Applicable GST (5%)", group.taxAmount)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Outlet Payable", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Rs.${String.format(Locale.US, "%.2f", group.finalAmount)}",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Coupon Application
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalOffer, contentDescription = null, tint = SaffronOrange600)
                        Spacer(Modifier.width(8.dp))
                        Text("Apply Promotional Coupon", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = couponInput,
                            onValueChange = { couponInput = it.uppercase() },
                            label = { Text("Coupon Code (e.g. MAJHUWA10)") },
                            modifier = Modifier.weight(1f).testTag("coupon_input"),
                            singleLine = true
                        )
                        Button(
                            onClick = { onApplyCoupon(couponInput) },
                            modifier = Modifier.testTag("apply_coupon_btn")
                        ) {
                            Text("Apply")
                        }
                    }
                    Text(
                        text = "Available: ${coupons.filter { it.active }.joinToString { "${it.code} (${it.discountPercent}% off)" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Delivery & Payment Details
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Delivery & Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("Delivery Address") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )
                    OutlinedTextField(
                        value = contactMobile,
                        onValueChange = { contactMobile = it },
                        label = { Text("Customer Mobile Number") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_mobile_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Delivery / Packing Instructions (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Payment Method", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    PaymentMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { paymentMethod = method }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = paymentMethod == method, onClick = { paymentMethod = method })
                            Text(method.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Complete Automatic Billing Summary & Place Order CTA
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Complete Automatic Bill", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    BillLine("Items Subtotal", billingSummary.grandSubtotal)
                    BillLine("Product Discounts Saved", -billingSummary.grandProductDiscount, highlight = true)
                    if (billingSummary.grandCouponDiscount > 0) {
                        BillLine("Coupon Savings", -billingSummary.grandCouponDiscount, highlight = true)
                    }
                    BillLine("Total Delivery Charges", billingSummary.grandDeliveryCharge)
                    BillLine("Taxes (5% GST)", billingSummary.grandTax)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Final Payable Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Rs.${String.format(Locale.US, "%.2f", billingSummary.grandPayable)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onPlaceOrder(deliveryAddress, contactMobile, instructions, paymentMethod) },
                        enabled = !isBusy && deliveryAddress.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Confirm & Place ${billingSummary.sellerGroups.size} Seller Order(s)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BillLine(label: String, amount: Double, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = if (amount < 0) "-Rs.${String.format(Locale.US, "%.2f", -amount)}"
            else "Rs.${String.format(Locale.US, "%.2f", amount)}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) Emerald700 else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CustomerOrdersAndTrackingScreen(
    orders: List<OrderRecord>,
    onCancelOrder: (OrderRecord) -> Unit,
    onRequestRefund: (OrderRecord) -> Unit
) {
    val context = LocalContext.current
    var receiptOrder by remember { mutableStateOf<OrderRecord?>(null) }

    if (orders.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Default.ShoppingBag,
            title = "No Orders Placed Yet",
            subtitle = "Your outlet-separated orders, digital receipts, and live delivery status will appear here."
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("customer_orders_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            val status = order.parsedOrderStatus
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${order.shopName} • ${order.items.size} item(s)", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusPill(
                            label = status.label,
                            containerColor = when (status) {
                                OrderStatus.DELIVERED -> Color(0xFFD1FAE5)
                                OrderStatus.ORDER_CANCELLED, OrderStatus.ORDER_REJECTED -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Order Lifecycle Stepper
                    if (status.stepIndex >= 0) {
                        val steps = listOf("Placed", "Notified", "Accepted", "Packed", "Dispatch", "On Way", "Delivered")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            steps.forEachIndexed { idx, label ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (idx <= status.stepIndex) Emerald700 else MaterialTheme.colorScheme.outline)
                                    )
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Payable: Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)} • ${order.parsedPaymentMethod.label} (${order.parsedPaymentStatus.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (order.deliveryPartnerName.isNotBlank()) {
                        Text(
                            text = "Delivery Partner: ${order.deliveryPartnerName} • ETA: ${order.estimatedDelivery}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { receiptOrder = order }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Receipt")
                        }
                        if (status.stepIndex in 0..3) {
                            OutlinedButton(
                                onClick = { onCancelOrder(order) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                        } else if (status == OrderStatus.DELIVERED) {
                            OutlinedButton(
                                onClick = { onRequestRefund(order) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Refund")
                            }
                        }
                    }
                }
            }
        }
    }

    receiptOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { receiptOrder = null },
            title = { Text("Digital Receipt • ${order.orderNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Outlet: ${order.shopName}", fontWeight = FontWeight.Bold)
                    Text("Seller: ${order.shopkeeperName}")
                    Text("Payment Ref: ${order.paymentRef}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    order.items.forEach { item ->
                        Text("${item.productName} x${item.quantity} = Rs.${item.lineTotal.toInt()}", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Total Paid: Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { openWhatsAppUrl(context, order.shopWhatsapp, order.whatsappNotificationText) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Message Seller on WhatsApp")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { receiptOrder = null }) { Text("Close") }
            }
        )
    }
}
