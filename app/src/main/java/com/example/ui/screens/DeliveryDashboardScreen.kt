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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DeliveryJob
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.UserAccount
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.Emerald700
import com.example.ui.theme.SaffronOrange600
import java.util.Locale

@Composable
fun DeliveryDashboardScreen(
    partner: UserAccount,
    availableJobs: List<DeliveryJob>,
    assignedOrders: List<OrderRecord>,
    isBusy: Boolean,
    onClaimJob: (DeliveryJob) -> Unit,
    onCompleteDelivery: (OrderRecord) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val openJobs = remember(availableJobs) {
        availableJobs.filter { it.deliveryStatus == "READY_FOR_PICKUP" && it.assignedPartnerUid.isBlank() }
    }
    val activeDeliveries = remember(assignedOrders) {
        assignedOrders.filter { it.parsedOrderStatus == OrderStatus.OUT_FOR_DELIVERY }
    }
    val completedDeliveries = remember(assignedOrders) {
        assignedOrders.filter { it.parsedOrderStatus == OrderStatus.DELIVERED }
    }
    val totalEarnings = remember(completedDeliveries) {
        completedDeliveries.sumOf { if (it.deliveryCharge > 0) it.deliveryCharge else 25.0 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("delivery_dashboard_root")
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeliveryDining, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Delivery Partner Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${partner.fullName} • ${partner.customId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("delivery_logout_btn")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Logout")
                    }
                }
                Text(
                    text = "Completed: ${completedDeliveries.size} • Active: ${activeDeliveries.size} • Earnings: Rs.${String.format(Locale.US, "%.2f", totalEarnings)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Emerald700,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Open Pickups (${openJobs.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Active (${activeDeliveries.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("History (${completedDeliveries.size})") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (openJobs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.DeliveryDining,
                                title = "No Open Pickup Requests",
                                subtitle = "When a shopkeeper marks an order Ready for Dispatch, it appears here immediately."
                            )
                        }
                    } else {
                        items(openJobs, key = { it.id }) { job ->
                            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(job.orderNumber, fontWeight = FontWeight.Bold)
                                        StatusPill("Earn Rs.${job.deliveryCharge.toInt()}", Color(0xFFD1FAE5), Emerald700)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Pickup: ${job.pickupArea.ifBlank { job.shopName }}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = SaffronOrange600)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Drop: ${job.dropArea}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = { onClaimJob(job) },
                                        enabled = !isBusy,
                                        modifier = Modifier.fillMaxWidth().testTag("claim_job_${job.id}")
                                    ) {
                                        Text("Accept & Pick Up Order")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeDeliveries.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.DeliveryDining,
                                title = "No Active Deliveries",
                                subtitle = "Accept an open pickup job to unlock customer address & phone details."
                            )
                        }
                    } else {
                        items(activeDeliveries, key = { it.id }) { order ->
                            Card(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                        StatusPill("OUT FOR DELIVERY", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Text("Shop: ${order.shopName}", style = MaterialTheme.typography.bodySmall)
                                    Text("Customer: ${order.customerName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = Emerald700)
                                        Spacer(Modifier.width(6.dp))
                                        Text(order.customerMobile, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = SaffronOrange600)
                                        Spacer(Modifier.width(6.dp))
                                        Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (order.parsedPaymentMethod == PaymentMethod.COD) {
                                        Text(
                                            text = "Collect Cash on Delivery: Rs.${String.format(Locale.US, "%.2f", order.finalPayableAmount)}",
                                            color = SaffronOrange600,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    } else {
                                        Text("Payment Status: Pre-Paid (${order.parsedPaymentMethod.label})", color = Emerald700, fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(
                                        onClick = { onCompleteDelivery(order) },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald700),
                                        modifier = Modifier.fillMaxWidth().testTag("complete_delivery_${order.id}")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (order.parsedPaymentMethod == PaymentMethod.COD) "Confirm COD & Mark Delivered" else "Mark Delivered")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (completedDeliveries.isEmpty()) {
                        item {
                            EmptyStateCard(Icons.Default.CheckCircle, "No Completed Deliveries Yet", "Your fulfilled deliveries and payouts will appear here.")
                        }
                    } else {
                        items(completedDeliveries, key = { it.id }) { order ->
                            Card(shape = RoundedCornerShape(14.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${order.orderNumber} • ${order.shopName}", fontWeight = FontWeight.Bold)
                                        StatusPill("DELIVERED", Color(0xFFD1FAE5), Emerald700)
                                    }
                                    Text("Customer: ${order.customerName} • Drop: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
