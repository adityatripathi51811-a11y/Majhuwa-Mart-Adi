package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.MajhuwaLogoBadge
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald900
import com.example.ui.theme.SaffronOrange600

@Composable
fun AuthScreen(
    selectedPortalHint: UserRole,
    onPortalHintChange: (UserRole) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        GoogleAuthHelper.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MajhuwaLogoBadge()
                Spacer(Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_marketplace_welcome_1796640379537),
                            contentDescription = "Majhuwa Mart community marketplace illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Your Local Marketplace in Your Hand.",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Shop independent local outlets, manage your online store, or track live doorstep deliveries.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Choose Your Portal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortalChoiceChip(
                        role = UserRole.CUSTOMER,
                        icon = Icons.Default.ShoppingBag,
                        selected = selectedPortalHint == UserRole.CUSTOMER,
                        onClick = { onPortalHintChange(UserRole.CUSTOMER) },
                        modifier = Modifier.weight(1f)
                    )
                    PortalChoiceChip(
                        role = UserRole.SHOPKEEPER,
                        icon = Icons.Default.Storefront,
                        selected = selectedPortalHint == UserRole.SHOPKEEPER,
                        onClick = { onPortalHintChange(UserRole.SHOPKEEPER) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortalChoiceChip(
                        role = UserRole.DELIVERY_PARTNER,
                        icon = Icons.Default.DeliveryDining,
                        selected = selectedPortalHint == UserRole.DELIVERY_PARTNER,
                        onClick = { onPortalHintChange(UserRole.DELIVERY_PARTNER) },
                        modifier = Modifier.weight(1f)
                    )
                    PortalChoiceChip(
                        role = UserRole.SUPER_ADMIN,
                        icon = Icons.Default.AdminPanelSettings,
                        selected = selectedPortalHint == UserRole.SUPER_ADMIN,
                        onClick = { onPortalHintChange(UserRole.SUPER_ADMIN) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMessage = null
                        GoogleAuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald700)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Google (${selectedPortalHint.label})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Protected by Google Identity & Role-Isolated Cloud Security",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PortalChoiceChip(
    role: UserRole,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(58.dp)
            .testTag("portal_${role.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = role.label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = role.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun RoleOnboardingScreen(
    email: String,
    initialName: String,
    defaultRole: UserRole,
    isBusy: Boolean,
    onSignOut: () -> Unit,
    onCompleteCustomerOrDelivery: (fullName: String, mobile: String, address: String, role: UserRole) -> Unit,
    onCompleteShopkeeper: (
        ownerName: String,
        mobile: String,
        whatsapp: String,
        shopName: String,
        shopCategory: String,
        description: String,
        address: String,
        city: String,
        docType: String,
        docRef: String,
        logoUri: String,
        coverUri: String
    ) -> Unit
) {
    val isAdminEligible = email.equals(MarketplaceRepository.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
    var selectedRole by remember {
        mutableStateOf(
            if (defaultRole == UserRole.SUPER_ADMIN && !isAdminEligible) UserRole.CUSTOMER else defaultRole
        )
    }
    var fullName by remember { mutableStateOf(initialName.ifBlank { "Majhuwa Member" }) }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Shopkeeper fields
    var shopName by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var shopCategory by remember { mutableStateOf("Grocery and Staples") }
    var shopDescription by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Gorakhpur") }
    var docType by remember { mutableStateOf("GST / Udyam Registration") }
    var docRef by remember { mutableStateOf("") }
    var logoUri by remember { mutableStateOf("") }
    var coverUri by remember { mutableStateOf("") }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let { logoUri = it.toString() }
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let { coverUri = it.toString() }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 580.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MajhuwaLogoBadge()
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("onboarding_signout_btn")) {
                        Text("Switch Account")
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Complete Your Marketplace Registration",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Verified Gmail: $email",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PortalChoiceChip(
                        role = UserRole.CUSTOMER,
                        icon = Icons.Default.ShoppingBag,
                        selected = selectedRole == UserRole.CUSTOMER,
                        onClick = { selectedRole = UserRole.CUSTOMER },
                        modifier = Modifier.weight(1f)
                    )
                    PortalChoiceChip(
                        role = UserRole.SHOPKEEPER,
                        icon = Icons.Default.Storefront,
                        selected = selectedRole == UserRole.SHOPKEEPER,
                        onClick = { selectedRole = UserRole.SHOPKEEPER },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PortalChoiceChip(
                        role = UserRole.DELIVERY_PARTNER,
                        icon = Icons.Default.DeliveryDining,
                        selected = selectedRole == UserRole.DELIVERY_PARTNER,
                        onClick = { selectedRole = UserRole.DELIVERY_PARTNER },
                        modifier = Modifier.weight(1f)
                    )
                    if (isAdminEligible) {
                        PortalChoiceChip(
                            role = UserRole.SUPER_ADMIN,
                            icon = Icons.Default.AdminPanelSettings,
                            selected = selectedRole == UserRole.SUPER_ADMIN,
                            onClick = { selectedRole = UserRole.SUPER_ADMIN },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(if (selectedRole == UserRole.SHOPKEEPER) "Owner Full Name" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_full_name"),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_mobile"),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(if (selectedRole == UserRole.SHOPKEEPER) "Complete Shop Address" else "Delivery Address / Zone") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_address")
                )

                if (selectedRole == UserRole.SHOPKEEPER) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Shopkeeper KYC & Independent Outlet Setup (Generates MM-SHP ID & majhuwamart.in/shop/<slug>)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text("Shop / Outlet Name") },
                        modifier = Modifier.fillMaxWidth().testTag("reg_shop_name"),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp Business Number (for Order Alerts)") },
                        modifier = Modifier.fillMaxWidth().testTag("reg_shop_whatsapp"),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = shopCategory,
                            onValueChange = { shopCategory = it },
                            label = { Text("Shop Category") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.weight(0.7f),
                            singleLine = true
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = shopDescription,
                        onValueChange = { shopDescription = it },
                        label = { Text("Shop Introduction / Specialties") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = docRef,
                        onValueChange = { docRef = it },
                        label = { Text("Verification Document Number (GST / Shop Act / Aadhaar)") },
                        modifier = Modifier.fillMaxWidth().testTag("reg_shop_doc"),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (logoUri.isBlank()) "Pick Logo" else "Logo Selected")
                        }
                        OutlinedButton(
                            onClick = {
                                coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (coverUri.isBlank()) "Pick Cover" else "Cover Selected")
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        if (selectedRole == UserRole.SHOPKEEPER) {
                            onCompleteShopkeeper(
                                fullName.ifBlank { "Shop Owner" },
                                mobile.ifBlank { "9876500000" },
                                whatsapp.ifBlank { mobile.ifBlank { "9876500000" } },
                                shopName.ifBlank { "My Local Outlet" },
                                shopCategory,
                                shopDescription,
                                address.ifBlank { "Main Bazaar, Majhuwa" },
                                city,
                                docType,
                                docRef.ifBlank { "VER-PENDING-DOC" },
                                logoUri,
                                coverUri
                            )
                        } else {
                            onCompleteCustomerOrDelivery(
                                fullName.ifBlank { "Majhuwa User" },
                                mobile.ifBlank { "9876500000" },
                                address.ifBlank { "Majhuwa Bazaar, Gorakhpur" },
                                selectedRole
                            )
                        }
                    },
                    enabled = !isBusy && fullName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("complete_registration_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = when (selectedRole) {
                                UserRole.SHOPKEEPER -> "Submit Seller Registration & Proceed to OTP"
                                UserRole.DELIVERY_PARTNER -> "Activate Delivery Partner Account"
                                UserRole.SUPER_ADMIN -> "Enter Super Admin Control Panel"
                                UserRole.CUSTOMER -> "Create Customer Account (MM-CUS)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
