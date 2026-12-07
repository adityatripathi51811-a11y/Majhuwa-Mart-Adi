package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BillingSummary
import com.example.data.model.CartEntry
import com.example.data.model.Category
import com.example.data.model.Complaint
import com.example.data.model.Coupon
import com.example.data.model.DeliveryJob
import com.example.data.model.InfoPage
import com.example.data.model.NotificationItem
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.SellerCartGroup
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.SiteConfig
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import com.example.data.repository.MarketplaceSeedData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.round

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String
) : ViewModel() {

    val isBootstrappedAdmin: Boolean =
        currentUserEmail.equals(MarketplaceRepository.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private fun <T> Flow<T>.toUiState(fallback: T? = null): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (fallback != null && firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    emit(UiState.Success(fallback))
                } else {
                    val root = firestoreError ?: error
                    emit(UiState.Error(root.message ?: "Unable to sync data"))
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // Core User Profile
    val userAccountState: StateFlow<UiState<UserAccount?>> =
        repository.observeUser(currentUserId).toUiState()

    // Public/Shared Marketplace Streams (fall back to seed preview until admin seeds Firestore)
    val shopsState: StateFlow<List<ShopOutlet>> =
        repository.observeShops()
            .map { list ->
                if (list.isEmpty()) MarketplaceSeedData.starterShops(currentUserId) else list
            }
            .catch { emit(MarketplaceSeedData.starterShops(currentUserId)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.starterShops(currentUserId))

    val categoriesState: StateFlow<List<Category>> =
        repository.observeCategories()
            .map { list -> if (list.isEmpty()) MarketplaceSeedData.defaultCategories else list }
            .catch { emit(MarketplaceSeedData.defaultCategories) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.defaultCategories)

    val productsState: StateFlow<List<Product>> =
        repository.observeProducts()
            .map { list -> if (list.isEmpty()) MarketplaceSeedData.starterProducts(currentUserId) else list }
            .catch { emit(MarketplaceSeedData.starterProducts(currentUserId)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.starterProducts(currentUserId))

    val couponsState: StateFlow<List<Coupon>> =
        repository.observeCoupons()
            .map { list -> if (list.isEmpty()) MarketplaceSeedData.starterCoupons else list }
            .catch { emit(MarketplaceSeedData.starterCoupons) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.starterCoupons)

    val siteConfigState: StateFlow<SiteConfig> =
        repository.observeSiteConfig()
            .map { it ?: MarketplaceSeedData.defaultSiteConfig(currentUserId) }
            .catch { emit(MarketplaceSeedData.defaultSiteConfig(currentUserId)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.defaultSiteConfig(currentUserId))

    val infoPagesState: StateFlow<List<InfoPage>> =
        repository.observeInfoPages()
            .map { list -> if (list.isEmpty()) MarketplaceSeedData.starterInfoPages else list }
            .catch { emit(MarketplaceSeedData.starterInfoPages) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MarketplaceSeedData.starterInfoPages)

    val reviewsState: StateFlow<List<ProductReview>> =
        repository.observeReviews()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Role-Scoped Operational Streams
    val customerOrdersState: StateFlow<List<OrderRecord>> =
        repository.observeCustomerOrders(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sellerOrdersState: StateFlow<List<OrderRecord>> =
        repository.observeShopkeeperOrders(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deliveryOrdersState: StateFlow<List<OrderRecord>> =
        repository.observeDeliveryPartnerOrders(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deliveryJobsState: StateFlow<List<DeliveryJob>> =
        repository.observeDeliveryJobs()
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notificationsState: StateFlow<List<NotificationItem>> =
        repository.observeNotifications(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val complaintsState: StateFlow<List<Complaint>> =
        repository.observeComplaints(currentUserId, isBootstrappedAdmin)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Admin-only streams (only active for bootstrapped admin)
    val allUsersAdminState: StateFlow<List<UserAccount>> =
        if (isBootstrappedAdmin) {
            repository.observeAllUsers(currentUserId)
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    val allOrdersAdminState: StateFlow<List<OrderRecord>> =
        if (isBootstrappedAdmin) {
            repository.observeAllOrders(currentUserId)
                .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
                .catch { emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    // UI Controls & Local Session State
    private val _selectedLocation = MutableStateFlow("Majhuwa Bazaar, Gorakhpur (273001)")
    val selectedLocation = _selectedLocation.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _darkModeOverride = MutableStateFlow<Boolean?>(null)
    val darkModeOverride = _darkModeOverride.asStateFlow()

    private val _appliedCouponCode = MutableStateFlow("")
    val appliedCouponCode = _appliedCouponCode.asStateFlow()

    private val _cartQuantities = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cartQuantities = _cartQuantities.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy = _isBusy.asStateFlow()

    private val _lastPlacedOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    val lastPlacedOrders = _lastPlacedOrders.asStateFlow()

    // Automatic Seller-Separated Cart & Billing Calculation
    val billingSummaryState: StateFlow<BillingSummary> = combine(
        _cartQuantities,
        productsState,
        shopsState,
        couponsState,
        _appliedCouponCode
    ) { quantities, products, shops, coupons, couponCode ->
        calculateBilling(quantities, products, shops, coupons, couponCode)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        BillingSummary(emptyList(), 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    )

    val totalCartItemsCount: StateFlow<Int> = _cartQuantities
        .map { it.values.sum() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private fun calculateBilling(
        quantities: Map<String, Int>,
        products: List<Product>,
        shops: List<ShopOutlet>,
        coupons: List<Coupon>,
        couponCode: String
    ): BillingSummary {
        if (quantities.isEmpty()) {
            return BillingSummary(emptyList(), 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        }
        val productMap = products.associateBy { it.id }
        val shopMap = shops.associateBy { it.id }
        val activeCoupon = coupons.firstOrNull {
            it.active && it.code.equals(couponCode.trim(), ignoreCase = true)
        }

        val entries = quantities.mapNotNull { (pid, qty) ->
            val p = productMap[pid]
            if (p != null && qty > 0) CartEntry(p, qty) else null
        }

        val grouped = entries.groupBy { it.product.shopId }
        val sellerGroups = grouped.map { (shopId, groupEntries) ->
            val shop = shopMap[shopId]
            val mrpTotal = groupEntries.sumOf { it.product.mrp * it.quantity }
            val subtotal = groupEntries.sumOf { it.product.sellingPrice * it.quantity }
            val productDiscount = (mrpTotal - subtotal).coerceAtLeast(0.0)

            val rawCouponDiscount = if (activeCoupon != null && subtotal >= activeCoupon.minOrderAmount) {
                min(subtotal * (activeCoupon.discountPercent / 100.0), activeCoupon.maxDiscount)
            } else {
                0.0
            }
            val couponDiscount = round(rawCouponDiscount * 100.0) / 100.0
            val deliveryCharge = if (subtotal >= 499.0 || subtotal == 0.0) 0.0 else 29.0
            val taxable = (subtotal - couponDiscount).coerceAtLeast(0.0)
            val taxAmount = round(taxable * 0.05 * 100.0) / 100.0
            val finalAmount = round((taxable + deliveryCharge + taxAmount) * 100.0) / 100.0

            SellerCartGroup(
                shopId = shopId,
                shopName = shop?.shopName ?: groupEntries.first().product.shopName,
                shopkeeperUid = shop?.ownerUid ?: groupEntries.first().product.ownerUid,
                shopkeeperName = shop?.ownerName ?: "Authorized Seller",
                shopWhatsapp = shop?.whatsappNumber ?: "+91 98765 00000",
                entries = groupEntries,
                mrpTotal = mrpTotal,
                subtotal = subtotal,
                productDiscount = productDiscount,
                couponDiscount = couponDiscount,
                deliveryCharge = deliveryCharge,
                taxAmount = taxAmount,
                finalAmount = finalAmount
            )
        }

        return BillingSummary(
            sellerGroups = sellerGroups,
            grandSubtotal = sellerGroups.sumOf { it.subtotal },
            grandProductDiscount = sellerGroups.sumOf { it.productDiscount },
            grandCouponDiscount = sellerGroups.sumOf { it.couponDiscount },
            grandDeliveryCharge = sellerGroups.sumOf { it.deliveryCharge },
            grandTax = sellerGroups.sumOf { it.taxAmount },
            grandPayable = sellerGroups.sumOf { it.finalAmount }
        )
    }

    init {
        if (isBootstrappedAdmin) {
            viewModelScope.launch {
                repository.seedCatalogIfEmpty()
            }
        }
    }

    // --- Cart & Filter Controls ---

    fun updateLocation(loc: String) {
        _selectedLocation.value = loc
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryName: String?) {
        _selectedCategory.value = categoryName
    }

    fun toggleDarkMode() {
        val current = _darkModeOverride.value ?: false
        _darkModeOverride.value = !current
    }

    fun applyCoupon(code: String) {
        val trimmed = code.trim().uppercase()
        if (trimmed.isEmpty()) {
            _appliedCouponCode.value = ""
            _statusBanner.value = "Coupon removed"
            return
        }
        val match = couponsState.value.firstOrNull { it.active && it.code.equals(trimmed, ignoreCase = true) }
        if (match == null) {
            _statusBanner.value = "Invalid or inactive coupon code"
        } else {
            _appliedCouponCode.value = match.code
            _statusBanner.value = "Coupon ${match.code} applied (${match.discountPercent}% off)"
        }
    }

    fun addToCart(product: Product) {
        val current = _cartQuantities.value[product.id] ?: 0
        if (current >= product.stockCount && product.stockCount > 0) {
            _statusBanner.value = "Maximum available stock reached for ${product.name}"
            return
        }
        _cartQuantities.value = _cartQuantities.value + (product.id to (current + 1))
        _statusBanner.value = "Added ${product.name} to ${product.shopName} cart"
    }

    fun decrementCart(productId: String) {
        val current = _cartQuantities.value[productId] ?: 0
        _cartQuantities.value = if (current <= 1) {
            _cartQuantities.value - productId
        } else {
            _cartQuantities.value + (productId to (current - 1))
        }
    }

    fun removeFromCart(productId: String) {
        _cartQuantities.value = _cartQuantities.value - productId
    }

    fun clearCart() {
        _cartQuantities.value = emptyMap()
        _appliedCouponCode.value = ""
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearLastPlacedOrders() {
        _lastPlacedOrders.value = emptyList()
    }

    // --- Repository Action Wrappers ---

    private fun runAction(
        successMessage: String? = null,
        block: suspend () -> Result<*>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                if (!successMessage.isNullOrBlank()) _statusBanner.value = successMessage
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Operation failed"
            }
        }
    }

    fun seedCatalogNow() = runAction("Marketplace catalog synced to Firestore") {
        repository.seedMarketplaceCatalog()
    }

    fun registerAccount(fullName: String, mobile: String, address: String, role: UserRole) =
        runAction("Welcome to Majhuwa Mart!") {
            repository.registerUserAccount(fullName, mobile, address, role)
        }

    fun updateProfile(fullName: String, mobile: String, address: String) =
        runAction("Profile updated") {
            repository.updateUserProfile(fullName, mobile, address)
        }

    fun addAddress(current: List<String>, newAddress: String) =
        runAction("Delivery address saved") {
            repository.addSavedAddress(current, newAddress)
        }

    fun toggleWishlist(current: List<String>, productId: String) =
        runAction {
            repository.toggleWishlist(current, productId)
        }

    fun registerShopOutlet(
        shopName: String,
        ownerName: String,
        shopCategory: String,
        description: String,
        address: String,
        city: String,
        contactNumber: String,
        whatsappNumber: String,
        docType: String,
        docReference: String,
        logoUri: String,
        coverImageUri: String,
        customId: String
    ) = runAction("Outlet registered! Complete Mobile OTP verification.") {
        repository.registerShopOutlet(
            shopName, ownerName, shopCategory, description, address, city,
            contactNumber, whatsappNumber, docType, docReference, logoUri, coverImageUri, customId
        )
    }

    fun verifyShopOtp(shopId: String) = runAction("OTP verified! Application submitted for Admin Review.") {
        repository.submitShopOtpVerification(shopId)
    }

    fun adminApproveShop(shop: ShopOutlet, status: ShopApprovalStatus, remarks: String) =
        runAction("${shop.shopName} marked as ${status.label}") {
            repository.adminUpdateShopApproval(shop, status, remarks)
        }

    fun updateShopStoreBuilder(shopId: String, updates: Map<String, Any>, message: String = "Storefront updated") =
        runAction(message) {
            repository.updateShopProfileAndStoreBuilder(shopId, updates)
        }

    fun saveProduct(existingId: String?, product: Product) =
        runAction(if (existingId == null) "Product added to outlet" else "Product updated") {
            repository.saveProduct(existingId, product)
        }

    fun deleteProduct(productId: String) =
        runAction("Product deleted") {
            repository.deleteProduct(productId)
        }

    fun checkoutCart(
        customer: UserAccount,
        deliveryAddress: String,
        customerMobile: String,
        instructions: String,
        paymentMethod: PaymentMethod,
        onSuccess: (List<OrderRecord>) -> Unit
    ) {
        val summary = billingSummaryState.value
        if (summary.sellerGroups.isEmpty()) {
            _statusBanner.value = "Your cart is empty"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.placeSellerSeparatedOrders(
                customer = customer,
                sellerGroups = summary.sellerGroups,
                deliveryAddress = deliveryAddress,
                customerMobile = customerMobile,
                instructions = instructions,
                couponCode = _appliedCouponCode.value,
                paymentMethod = paymentMethod
            )
            _isBusy.value = false
            result.onSuccess { orders ->
                _lastPlacedOrders.value = orders
                clearCart()
                _statusBanner.value = "${orders.size} seller-wise order(s) placed & WhatsApp alerts triggered!"
                onSuccess(orders)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Checkout failed"
            }
        }
    }

    fun sellerAdvanceOrder(order: OrderRecord, status: OrderStatus, eta: String = order.estimatedDelivery) =
        runAction("Order ${order.orderNumber} -> ${status.label}") {
            repository.updateOrderStatusBySeller(order, status, eta)
        }

    fun customerUpdateOrder(order: OrderRecord, status: OrderStatus) =
        runAction("Order ${order.orderNumber} updated") {
            repository.updateOrderByCustomer(order, status)
        }

    fun claimDeliveryJob(job: DeliveryJob, partnerName: String) =
        runAction("Claimed ${job.orderNumber} for delivery") {
            repository.claimDeliveryJob(job, partnerName)
        }

    fun completeDelivery(order: OrderRecord) =
        runAction("${order.orderNumber} marked Delivered!") {
            repository.completeDelivery(order)
        }

    fun submitReview(productId: String, shopId: String, customerName: String, rating: Int, comment: String) =
        runAction("Thank you for your review!") {
            repository.submitReview(productId, shopId, customerName, rating, comment)
        }

    fun markNotificationRead(id: String) = viewModelScope.launch {
        repository.markNotificationRead(id)
    }

    fun sendTestWhatsApp(shop: ShopOutlet) =
        runAction("Test WhatsApp notification logged for ${shop.whatsappNumber}") {
            repository.sendTestWhatsAppNotification(shop)
        }

    fun submitComplaint(customerName: String, orderId: String, subject: String, message: String) =
        runAction("Support ticket submitted") {
            repository.submitComplaint(customerName, orderId, subject, message)
        }

    fun saveCategory(id: String?, category: Category) =
        runAction("Category saved") {
            repository.saveCategory(id, category)
        }

    fun deleteCategory(id: String) =
        runAction("Category deleted") {
            repository.deleteCategory(id)
        }

    fun saveCoupon(coupon: Coupon) =
        runAction("Coupon ${coupon.code} saved") {
            repository.saveCoupon(coupon)
        }

    fun deleteCoupon(code: String) =
        runAction("Coupon removed") {
            repository.deleteCoupon(code)
        }

    fun saveSiteConfig(config: SiteConfig, docId: String = "main", msg: String = "Website customization published") =
        runAction(msg) {
            repository.saveSiteConfig(config, docId)
        }

    fun saveInfoPage(page: InfoPage) =
        runAction("Updated ${page.title}") {
            repository.saveInfoPage(page)
        }

    fun resolveComplaint(id: String, status: String, reply: String) =
        runAction("Complaint updated") {
            repository.resolveComplaint(id, status, reply)
        }
}
