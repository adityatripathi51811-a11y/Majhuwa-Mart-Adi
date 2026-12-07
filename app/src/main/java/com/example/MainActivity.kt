package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.GoogleAuthHelper
import com.example.data.model.InfoPage
import com.example.data.model.NotificationItem
import com.example.data.model.Product
import com.example.data.model.ShopOutlet
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.openWhatsAppUrl
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartAndCheckoutScreen
import com.example.ui.screens.CategoriesAndSearchScreen
import com.example.ui.screens.CustomerDashboardScreen
import com.example.ui.screens.CustomerOrdersAndTrackingScreen
import com.example.ui.screens.DeliveryDashboardScreen
import com.example.ui.screens.MarketplaceHomeScreen
import com.example.ui.screens.OutletsDirectoryScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.RoleOnboardingScreen
import com.example.ui.screens.SellerDashboardScreen
import com.example.ui.screens.ShopOutletStorefrontScreen
import com.example.ui.theme.MajhuwaMartTheme
import com.example.ui.theme.SaffronOrange600
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class MainDestination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    CATEGORIES("Browse", Icons.Default.Category),
    OUTLETS("Outlets", Icons.Default.Storefront),
    CART("Cart", Icons.Default.ShoppingCart),
    ORDERS("Orders", Icons.Default.LocalShipping),
    PROFILE("Account", Icons.Default.Person),
    SELLER_PORTAL("Seller", Icons.Default.Storefront),
    DELIVERY_PORTAL("Delivery", Icons.Default.DeliveryDining),
    ADMIN_PORTAL("Admin", Icons.Default.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MajhuwaAppRoot()
        }
    }
}

@Composable
private fun MajhuwaAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var selectedPortalHint by remember { mutableStateOf(UserRole.CUSTOMER) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val currentUser = firebaseUser
    if (currentUser == null) {
        MajhuwaMartTheme(darkTheme = isSystemInDarkTheme()) {
            AuthScreen(
                selectedPortalHint = selectedPortalHint,
                onPortalHintChange = { selectedPortalHint = it },
                onAuthSuccess = { firebaseUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(currentUser.uid) {
            AuthenticatedMarketplaceHost(
                uid = currentUser.uid,
                email = currentUser.email ?: "",
                displayName = currentUser.displayName ?: "",
                portalHint = selectedPortalHint,
                onSignOut = {
                    GoogleAuthHelper.signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { firebaseUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedMarketplaceHost(
    uid: String,
    email: String,
    displayName: String,
    portalHint: UserRole,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: MarketplaceViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                MarketplaceViewModel(
                    repository = MarketplaceRepository(application),
                    currentUserId = uid,
                    currentUserEmail = email,
                    currentUserDisplayName = displayName
                )
            }
        }
    )

    val darkModeOverride by viewModel.darkModeOverride.collectAsStateWithLifecycle()
    val isDarkMode = darkModeOverride ?: isSystemInDarkTheme()

    MajhuwaMartTheme(darkTheme = isDarkMode) {
        val userState by viewModel.userAccountState.collectAsStateWithLifecycle()
        val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
        val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(statusBanner) {
            statusBanner?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearStatusBanner()
            }
        }

        when (val state = userState) {
            UiState.Loading -> {
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Syncing your Majhuwa Mart workspace...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            is UiState.Error -> {
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateCard(
                            icon = Icons.Default.Person,
                            title = "Account Sync Issue",
                            subtitle = state.message,
                            actionLabel = "Sign Out",
                            onAction = onSignOut
                        )
                    }
                }
            }
            is UiState.Success -> {
                val userAccount = state.data
                if (userAccount == null) {
                    RoleOnboardingScreen(
                        email = email,
                        initialName = displayName,
                        defaultRole = portalHint,
                        isBusy = isBusy,
                        onSignOut = onSignOut,
                        onCompleteCustomerOrDelivery = { fullName, mobile, address, role ->
                            viewModel.registerAccount(fullName, mobile, address, role)
                        },
                        onCompleteShopkeeper = { ownerName, mobile, whatsapp, shopName, shopCategory, description, address, city, docType, docRef, logoUri, coverUri ->
                            viewModel.registerAccount(ownerName, mobile, address, UserRole.SHOPKEEPER)
                            viewModel.registerShopOutlet(
                                shopName = shopName,
                                ownerName = ownerName,
                                shopCategory = shopCategory,
                                description = description,
                                address = address,
                                city = city,
                                contactNumber = mobile,
                                whatsappNumber = whatsapp,
                                docType = docType,
                                docReference = docRef,
                                logoUri = logoUri,
                                coverImageUri = coverUri,
                                customId = ""
                            )
                        }
                    )
                } else {
                    MarketplaceWorkspaceShell(
                        user = userAccount,
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        isDarkMode = isDarkMode,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarketplaceWorkspaceShell(
    user: UserAccount,
    viewModel: MarketplaceViewModel,
    snackbarHostState: SnackbarHostState,
    isDarkMode: Boolean,
    onSignOut: () -> Unit
) {
    val shops by viewModel.shopsState.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesState.collectAsStateWithLifecycle()
    val products by viewModel.productsState.collectAsStateWithLifecycle()
    val coupons by viewModel.couponsState.collectAsStateWithLifecycle()
    val siteConfig by viewModel.siteConfigState.collectAsStateWithLifecycle()
    val infoPages by viewModel.infoPagesState.collectAsStateWithLifecycle()
    val reviews by viewModel.reviewsState.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrdersState.collectAsStateWithLifecycle()
    val sellerOrders by viewModel.sellerOrdersState.collectAsStateWithLifecycle()
    val deliveryOrders by viewModel.deliveryOrdersState.collectAsStateWithLifecycle()
    val deliveryJobs by viewModel.deliveryJobsState.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationsState.collectAsStateWithLifecycle()
    val complaints by viewModel.complaintsState.collectAsStateWithLifecycle()
    val allUsersAdmin by viewModel.allUsersAdminState.collectAsStateWithLifecycle()
    val allOrdersAdmin by viewModel.allOrdersAdminState.collectAsStateWithLifecycle()

    val selectedLocation by viewModel.selectedLocation.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val appliedCouponCode by viewModel.appliedCouponCode.collectAsStateWithLifecycle()
    val cartQuantities by viewModel.cartQuantities.collectAsStateWithLifecycle()
    val billingSummary by viewModel.billingSummaryState.collectAsStateWithLifecycle()
    val totalCartCount by viewModel.totalCartItemsCount.collectAsStateWithLifecycle()
    val lastPlacedOrders by viewModel.lastPlacedOrders.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val initialDestination = remember(user.userId, user.role) {
        when (user.parsedRole) {
            UserRole.SHOPKEEPER -> MainDestination.SELLER_PORTAL
            UserRole.DELIVERY_PARTNER -> MainDestination.DELIVERY_PORTAL
            UserRole.SUPER_ADMIN -> if (viewModel.isBootstrappedAdmin) MainDestination.ADMIN_PORTAL else MainDestination.HOME
            UserRole.CUSTOMER -> MainDestination.HOME
        }
    }

    var currentDestination by remember(user.userId) { mutableStateOf(initialDestination) }
    var activeShopOverlay by remember { mutableStateOf<ShopOutlet?>(null) }
    var activeProductOverlay by remember { mutableStateOf<Product?>(null) }
    var activeInfoPage by remember { mutableStateOf<InfoPage?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    // Back handling for secondary overlays and non-home destinations
    BackHandler(enabled = activeProductOverlay != null || activeShopOverlay != null || currentDestination != initialDestination) {
        when {
            activeProductOverlay != null -> activeProductOverlay = null
            activeShopOverlay != null -> activeShopOverlay = null
            currentDestination != initialDestination -> currentDestination = initialDestination
        }
    }

    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val myShop = remember(shops, user.userId) { shops.firstOrNull { it.ownerUid == user.userId } }
    val myShopProducts = remember(products, myShop?.id) {
        if (myShop == null) emptyList() else products.filter { it.shopId == myShop.id }
    }

    // Build role-appropriate navigation items (max 5 items in bottom bar for phone clarity)
    val navItems = remember(user.role, viewModel.isBootstrappedAdmin) {
        when {
            user.parsedRole == UserRole.SHOPKEEPER -> listOf(
                MainDestination.SELLER_PORTAL,
                MainDestination.HOME,
                MainDestination.CATEGORIES,
                MainDestination.CART,
                MainDestination.PROFILE
            )
            user.parsedRole == UserRole.DELIVERY_PARTNER -> listOf(
                MainDestination.DELIVERY_PORTAL,
                MainDestination.HOME,
                MainDestination.CART,
                MainDestination.ORDERS,
                MainDestination.PROFILE
            )
            viewModel.isBootstrappedAdmin -> listOf(
                MainDestination.ADMIN_PORTAL,
                MainDestination.HOME,
                MainDestination.OUTLETS,
                MainDestination.SELLER_PORTAL,
                MainDestination.PROFILE
            )
            else -> listOf(
                MainDestination.HOME,
                MainDestination.CATEGORIES,
                MainDestination.OUTLETS,
                MainDestination.CART,
                MainDestination.ORDERS
            )
        }
    }

    // Overlays: Product Detail or Independent Shop Storefront
    val currentProduct = activeProductOverlay
    if (currentProduct != null) {
        val productShop = shops.firstOrNull { it.id == currentProduct.shopId }
        ProductDetailScreen(
            product = currentProduct,
            shop = productShop,
            reviews = reviews,
            cartQuantity = cartQuantities[currentProduct.id] ?: 0,
            isWishlisted = user.wishlistProductIds.contains(currentProduct.id),
            onBack = { activeProductOverlay = null },
            onVisitShop = { shop ->
                activeProductOverlay = null
                activeShopOverlay = shop
            },
            onAddToCart = { viewModel.addToCart(it) },
            onDecrementCart = { viewModel.decrementCart(it) },
            onToggleWishlist = { viewModel.toggleWishlist(user.wishlistProductIds, currentProduct.id) },
            onSubmitReview = { rating, comment ->
                viewModel.submitReview(currentProduct.id, currentProduct.shopId, user.fullName, rating, comment)
            }
        )
        return
    }

    val currentShop = activeShopOverlay
    if (currentShop != null) {
        ShopOutletStorefrontScreen(
            shop = currentShop,
            products = products,
            reviews = reviews,
            user = user,
            cartQuantities = cartQuantities,
            onBack = { activeShopOverlay = null },
            onProductClick = { prod -> activeProductOverlay = prod },
            onAddToCart = { viewModel.addToCart(it) },
            onDecrementCart = { viewModel.decrementCart(it) },
            onToggleWishlist = { pid -> viewModel.toggleWishlist(user.wishlistProductIds, pid) },
            onOpenCart = {
                activeShopOverlay = null
                currentDestination = MainDestination.CART
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (currentDestination != MainDestination.HOME) {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentDestination) {
                                    MainDestination.CATEGORIES -> "Categories & Search"
                                    MainDestination.OUTLETS -> "Online Outlets"
                                    MainDestination.CART -> "Cart & Checkout"
                                    MainDestination.ORDERS -> "My Orders & Tracking"
                                    MainDestination.PROFILE -> "My Account (${user.customId})"
                                    MainDestination.SELLER_PORTAL -> "Seller Dashboard"
                                    MainDestination.DELIVERY_PORTAL -> "Delivery Partner"
                                    MainDestination.ADMIN_PORTAL -> "Super Admin Control"
                                    else -> siteConfig.brandName
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            if (currentDestination != MainDestination.PROFILE) {
                                IconButton(onClick = { currentDestination = MainDestination.PROFILE }) {
                                    Icon(Icons.Default.Person, contentDescription = "Open account")
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { dest ->
                            NavigationBarItem(
                                selected = currentDestination == dest,
                                onClick = { currentDestination = dest },
                                icon = {
                                    if (dest == MainDestination.CART && totalCartCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = SaffronOrange600) {
                                                    Text(totalCartCount.toString(), color = Color.White)
                                                }
                                            }
                                        ) {
                                            Icon(dest.icon, contentDescription = dest.label)
                                        }
                                    } else {
                                        Icon(dest.icon, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        Spacer(Modifier.height(12.dp))
                        navItems.forEach { dest ->
                            NavigationRailItem(
                                selected = currentDestination == dest,
                                onClick = { currentDestination = dest },
                                icon = {
                                    if (dest == MainDestination.CART && totalCartCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = SaffronOrange600) {
                                                    Text(totalCartCount.toString(), color = Color.White)
                                                }
                                            }
                                        ) {
                                            Icon(dest.icon, contentDescription = dest.label)
                                        }
                                    } else {
                                        Icon(dest.icon, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentDestination) {
                        MainDestination.HOME -> MarketplaceHomeScreen(
                            user = user,
                            siteConfig = siteConfig,
                            categories = categories,
                            shops = shops,
                            products = products,
                            infoPages = infoPages,
                            selectedLocation = selectedLocation,
                            cartQuantities = cartQuantities,
                            totalCartCount = totalCartCount,
                            unreadNotificationCount = unreadCount,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { viewModel.toggleDarkMode() },
                            onSelectLocation = { viewModel.updateLocation(it) },
                            onOpenSearch = { currentDestination = MainDestination.CATEGORIES },
                            onOpenProfile = { currentDestination = MainDestination.PROFILE },
                            onOpenNotifications = { showNotificationsDialog = true },
                            onOpenCart = { currentDestination = MainDestination.CART },
                            onCategoryClick = { catName ->
                                viewModel.selectCategory(catName)
                                currentDestination = MainDestination.CATEGORIES
                            },
                            onProductClick = { prod -> activeProductOverlay = prod },
                            onShopClick = { shop -> activeShopOverlay = shop },
                            onAddToCart = { viewModel.addToCart(it) },
                            onDecrementCart = { viewModel.decrementCart(it) },
                            onToggleWishlist = { pid -> viewModel.toggleWishlist(user.wishlistProductIds, pid) },
                            onOpenAllOutlets = { currentDestination = MainDestination.OUTLETS },
                            onOpenInfoPage = { page -> activeInfoPage = page }
                        )
                        MainDestination.CATEGORIES -> CategoriesAndSearchScreen(
                            categories = categories,
                            products = products,
                            shops = shops,
                            user = user,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            cartQuantities = cartQuantities,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onCategorySelect = { viewModel.selectCategory(it) },
                            onProductClick = { prod -> activeProductOverlay = prod },
                            onShopClick = { shop -> activeShopOverlay = shop },
                            onAddToCart = { viewModel.addToCart(it) },
                            onDecrementCart = { viewModel.decrementCart(it) },
                            onToggleWishlist = { pid -> viewModel.toggleWishlist(user.wishlistProductIds, pid) }
                        )
                        MainDestination.OUTLETS -> OutletsDirectoryScreen(
                            shops = shops,
                            onShopClick = { shop -> activeShopOverlay = shop }
                        )
                        MainDestination.CART -> CartAndCheckoutScreen(
                            user = user,
                            billingSummary = billingSummary,
                            coupons = coupons,
                            appliedCouponCode = appliedCouponCode,
                            selectedLocation = selectedLocation,
                            lastPlacedOrders = lastPlacedOrders,
                            isBusy = isBusy,
                            onAddProduct = { viewModel.addToCart(it) },
                            onDecrementProduct = { viewModel.decrementCart(it) },
                            onRemoveProduct = { viewModel.removeFromCart(it) },
                            onApplyCoupon = { viewModel.applyCoupon(it) },
                            onPlaceOrder = { address, mobile, instructions, method ->
                                viewModel.checkoutCart(
                                    customer = user,
                                    deliveryAddress = address,
                                    customerMobile = mobile,
                                    instructions = instructions,
                                    paymentMethod = method,
                                    onSuccess = { }
                                )
                            },
                            onDismissReceipt = {
                                viewModel.clearLastPlacedOrders()
                                currentDestination = MainDestination.ORDERS
                            },
                            onBrowseCatalog = { currentDestination = MainDestination.CATEGORIES }
                        )
                        MainDestination.ORDERS -> CustomerOrdersAndTrackingScreen(
                            orders = customerOrders,
                            onCancelOrder = { order -> viewModel.customerUpdateOrder(order, com.example.data.model.OrderStatus.ORDER_CANCELLED) },
                            onRequestRefund = { order -> viewModel.customerUpdateOrder(order, com.example.data.model.OrderStatus.REFUND_REQUESTED) }
                        )
                        MainDestination.PROFILE -> CustomerDashboardScreen(
                            user = user,
                            orders = customerOrders,
                            products = products,
                            notifications = notifications,
                            complaints = complaints,
                            infoPages = infoPages,
                            isDarkMode = isDarkMode,
                            isAdminUser = viewModel.isBootstrappedAdmin,
                            onToggleDarkMode = { viewModel.toggleDarkMode() },
                            onUpdateProfile = { name, mob, addr -> viewModel.updateProfile(name, mob, addr) },
                            onAddSavedAddress = { newAddr -> viewModel.addAddress(user.savedAddresses, newAddr) },
                            onOpenProduct = { prod -> activeProductOverlay = prod },
                            onMarkNotificationRead = { id -> viewModel.markNotificationRead(id) },
                            onSubmitComplaint = { orderId, subj, msg ->
                                viewModel.submitComplaint(user.fullName, orderId, subj, msg)
                            },
                            onOpenPortal = { role ->
                                currentDestination = when (role) {
                                    UserRole.SHOPKEEPER -> MainDestination.SELLER_PORTAL
                                    UserRole.DELIVERY_PARTNER -> MainDestination.DELIVERY_PORTAL
                                    UserRole.SUPER_ADMIN -> MainDestination.ADMIN_PORTAL
                                    UserRole.CUSTOMER -> MainDestination.HOME
                                }
                            },
                            onOpenInfoPage = { page -> activeInfoPage = page },
                            onSignOut = onSignOut
                        )
                        MainDestination.SELLER_PORTAL -> SellerDashboardScreen(
                            user = user,
                            myShop = myShop,
                            myProducts = myShopProducts,
                            sellerOrders = sellerOrders,
                            notifications = notifications,
                            categories = categories,
                            onRegisterNewShop = { shopName, ownerName, category, desc, address, city, mobile, wa, docType, docRef ->
                                viewModel.registerShopOutlet(
                                    shopName = shopName,
                                    ownerName = ownerName,
                                    shopCategory = category,
                                    description = desc,
                                    address = address,
                                    city = city,
                                    contactNumber = mobile,
                                    whatsappNumber = wa,
                                    docType = docType,
                                    docReference = docRef,
                                    logoUri = "",
                                    coverImageUri = "",
                                    customId = user.customId
                                )
                            },
                            onVerifyOtp = { shopId -> viewModel.verifyShopOtp(shopId) },
                            onSaveProduct = { existingId, product -> viewModel.saveProduct(existingId, product) },
                            onDeleteProduct = { id -> viewModel.deleteProduct(id) },
                            onAdvanceOrder = { order, status -> viewModel.sellerAdvanceOrder(order, status) },
                            onUpdateShopBuilder = { shopId, updates, msg -> viewModel.updateShopStoreBuilder(shopId, updates, msg) },
                            onSendTestWhatsApp = { shop -> viewModel.sendTestWhatsApp(shop) },
                            onPreviewOutlet = { shop -> activeShopOverlay = shop },
                            onSignOut = onSignOut
                        )
                        MainDestination.DELIVERY_PORTAL -> DeliveryDashboardScreen(
                            partner = user,
                            availableJobs = deliveryJobs,
                            assignedOrders = deliveryOrders,
                            isBusy = isBusy,
                            onClaimJob = { job -> viewModel.claimDeliveryJob(job, user.fullName) },
                            onCompleteDelivery = { order -> viewModel.completeDelivery(order) },
                            onSignOut = onSignOut
                        )
                        MainDestination.ADMIN_PORTAL -> {
                            if (viewModel.isBootstrappedAdmin) {
                                AdminDashboardScreen(
                                    adminUser = user,
                                    allUsers = allUsersAdmin,
                                    shops = shops,
                                    products = products,
                                    allOrders = allOrdersAdmin,
                                    categories = categories,
                                    coupons = coupons,
                                    siteConfig = siteConfig,
                                    infoPages = infoPages,
                                    complaints = complaints,
                                    isBusy = isBusy,
                                    onSeedCatalog = { viewModel.seedCatalogNow() },
                                    onApproveShop = { shop, status, remarks -> viewModel.adminApproveShop(shop, status, remarks) },
                                    onSaveSiteConfig = { cfg, docId, msg -> viewModel.saveSiteConfig(cfg, docId, msg) },
                                    onSaveCategory = { id, cat -> viewModel.saveCategory(id, cat) },
                                    onDeleteCategory = { id -> viewModel.deleteCategory(id) },
                                    onSaveCoupon = { c -> viewModel.saveCoupon(c) },
                                    onDeleteCoupon = { code -> viewModel.deleteCoupon(code) },
                                    onAdvanceOrder = { order, status -> viewModel.sellerAdvanceOrder(order, status) },
                                    onResolveComplaint = { id, status, reply -> viewModel.resolveComplaint(id, status, reply) },
                                    onSaveInfoPage = { page -> viewModel.saveInfoPage(page) },
                                    onSignOut = onSignOut
                                )
                            } else {
                                EmptyStateCard(
                                    icon = Icons.Default.AdminPanelSettings,
                                    title = "Admin Access Restricted",
                                    subtitle = "Super Admin features require authorized administrator privileges.",
                                    actionLabel = "Return Home",
                                    onAction = { currentDestination = MainDestination.HOME }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeInfoPage?.let { page ->
        AlertDialog(
            onDismissRequest = { activeInfoPage = null },
            title = { Text(page.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(page.body, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { activeInfoPage = null }) { Text("Close") }
            }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = notifications,
            onMarkRead = { viewModel.markNotificationRead(it) },
            onDismiss = { showNotificationsDialog = false }
        )
    }
}

@Composable
private fun NotificationsDialog(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notifications (${notifications.size})") },
        text = {
            if (notifications.isEmpty()) {
                Text("You are all caught up! Order alerts and WhatsApp notifications appear here.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().height(340.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.read) MaterialTheme.colorScheme.surfaceContainerLow
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                Text(item.message, style = MaterialTheme.typography.bodySmall)
                                if (item.whatsappPreview.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = item.whatsappPreview,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                    TextButton(
                                        onClick = { openWhatsAppUrl(context, "", item.whatsappPreview) }
                                    ) {
                                        Text("Open in WhatsApp")
                                    }
                                }
                                if (!item.read) {
                                    OutlinedButton(onClick = { onMarkRead(item.id) }) {
                                        Text("Mark as Read", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}
