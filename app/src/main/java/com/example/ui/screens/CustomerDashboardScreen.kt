package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Complaint
import com.example.data.model.InfoPage
import com.example.data.model.NotificationItem
import com.example.data.model.OrderRecord
import com.example.data.model.Product
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.StatusPill
import java.util.Locale

@Composable
fun CustomerDashboardScreen(
    user: UserAccount,
    orders: List<OrderRecord>,
    products: List<Product>,
    notifications: List<NotificationItem>,
    complaints: List<Complaint>,
    infoPages: List<InfoPage>,
    isDarkMode: Boolean,
    isAdminUser: Boolean,
    onToggleDarkMode: () -> Unit,
    onUpdateProfile: (name: String, mobile: String, address: String) -> Unit,
    onAddSavedAddress: (String) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSubmitComplaint: (orderId: String, subject: String, msg: String) -> Unit,
    onOpenPortal: (UserRole) -> Unit,
    onOpenInfoPage: (InfoPage) -> Unit,
    onSignOut: () -> Unit
) {
    var showEditProfile by remember { mutableStateOf(false) }
    var showAddAddress by remember { mutableStateOf(false) }
    var showComplaintDialog by remember { mutableStateOf(false) }
    val wishlistProducts = remember(products, user.wishlistProductIds) {
        products.filter { user.wishlistProductIds.contains(it.id) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("customer_dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("${user.customId} • ${user.parsedRole.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(user.email, style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_btn")) {
                            Text("Edit")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Mobile: ${user.mobile.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Active Address: ${user.activeAddress.ifBlank { "Not set" }}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Role-based Portal Shortcuts (strictly gated: Shopkeeper portal only for Shopkeepers/Admin, Admin only for Admin)
        if (isAdminUser || user.parsedRole != UserRole.CUSTOMER) {
            item {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Authorized Workspace Portals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (user.parsedRole == UserRole.SHOPKEEPER || isAdminUser) {
                                Button(onClick = { onOpenPortal(UserRole.SHOPKEEPER) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Seller")
                                }
                            }
                            if (user.parsedRole == UserRole.DELIVERY_PARTNER || isAdminUser) {
                                Button(onClick = { onOpenPortal(UserRole.DELIVERY_PARTNER) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.DeliveryDining, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Delivery")
                                }
                            }
                            if (isAdminUser) {
                                Button(onClick = { onOpenPortal(UserRole.SUPER_ADMIN) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Admin")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Addresses
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Saved Addresses (${user.savedAddresses.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { showAddAddress = true }) { Text("+ Add") }
                    }
                    user.savedAddresses.forEach { addr ->
                        Text("• $addr", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Wishlist
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(6.dp))
                        Text("My Wishlist (${wishlistProducts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    if (wishlistProducts.isEmpty()) {
                        Text("Tap the heart icon on any product to save it here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        wishlistProducts.forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenProduct(p) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(p.name, style = MaterialTheme.typography.bodyMedium)
                                Text("Rs.${p.sellingPrice.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Payment History
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("Payment History (${orders.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    orders.take(5).forEach { ord ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ord.orderNumber} (${ord.parsedPaymentMethod.name})", style = MaterialTheme.typography.bodySmall)
                            Text("Rs.${String.format(Locale.US, "%.2f", ord.finalPayableAmount)} • ${ord.parsedPaymentStatus.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(6.dp))
                        Text("Notifications (${notifications.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    if (notifications.isEmpty()) {
                        Text("No notifications yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        notifications.take(6).forEach { notif ->
                            Surface(
                                color = if (notif.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMarkNotificationRead(notif.id) }
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(notif.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(notif.message, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Customer Support & Tickets + Info Pages
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Customer Support (${complaints.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { showComplaintDialog = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                            Text("Raise Ticket")
                        }
                    }
                    complaints.forEach { c ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.subject, style = MaterialTheme.typography.bodySmall)
                            StatusPill(c.status, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        if (c.adminReply.isNotBlank()) {
                            Text("Admin: ${c.adminReply}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Account Settings & Logout
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark Mode Theme", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() })
                    }
                    Button(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().testTag("customer_logout_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Logout Safely")
                    }
                }
            }
        }

        items(infoPages.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { page ->
                    OutlinedButton(
                        onClick = { onOpenInfoPage(page) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(page.title, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(user.fullName) }
        var mob by remember { mutableStateOf(user.mobile) }
        var addr by remember { mutableStateOf(user.activeAddress) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Update Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = mob, onValueChange = { mob = it }, label = { Text("Mobile") })
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Active Address") })
                }
            },
            confirmButton = {
                Button(onClick = { onUpdateProfile(name, mob, addr); showEditProfile = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }

    if (showAddAddress) {
        var newAddr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAddress = false },
            title = { Text("Add Delivery Address") },
            text = {
                OutlinedTextField(value = newAddr, onValueChange = { newAddr = it }, label = { Text("Full Address & Pin Code") })
            },
            confirmButton = {
                Button(onClick = { if (newAddr.isNotBlank()) onAddSavedAddress(newAddr); showAddAddress = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAddress = false }) { Text("Cancel") } }
        )
    }

    if (showComplaintDialog) {
        var subj by remember { mutableStateOf("") }
        var ordId by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showComplaintDialog = false },
            title = { Text("Customer Support Ticket") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ordId, onValueChange = { ordId = it }, label = { Text("Order Number (Optional)") })
                    OutlinedTextField(value = subj, onValueChange = { subj = it }, label = { Text("Subject") })
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Describe your issue") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subj.isNotBlank() && msg.isNotBlank()) {
                        onSubmitComplaint(ordId, subj, msg)
                        showComplaintDialog = false
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showComplaintDialog = false }) { Text("Cancel") } }
        )
    }
}
