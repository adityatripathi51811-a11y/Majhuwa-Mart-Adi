package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AvailabilityStatus
import com.example.data.model.Category
import com.example.data.model.Complaint
import com.example.data.model.Coupon
import com.example.data.model.DeliveryJob
import com.example.data.model.HomepageSection
import com.example.data.model.InfoPage
import com.example.data.model.NotificationItem
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.SellerCartGroup
import com.example.data.model.ShopApprovalStatus
import com.example.data.model.ShopOutlet
import com.example.data.model.ShopVerification
import com.example.data.model.SiteConfig
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "adityatripathi51811@gmail.com"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.handleFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- Real-time Observers ---

    fun observeUser(uid: String): Flow<UserAccount?> = flow {
        requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    fun observeAllUsers(adminUid: String): Flow<List<UserAccount>> = flow {
        requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "users", adminUid)
        )
    }

    fun observeShops(): Flow<List<ShopOutlet>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("shops")
                .snapshots()
                .map { it.toObjects(ShopOutlet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "shops", uid)
        )
    }

    fun observeCategories(): Flow<List<Category>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("categories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .handleFirestoreErrors(OperationType.LIST, "categories", uid)
        )
    }

    fun observeProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("products")
                .snapshots()
                .map { it.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "products", uid)
        )
    }

    fun observeCustomerOrders(customerUid: String): Flow<List<OrderRecord>> = flow {
        requireUserId()
        emitAll(
            db.collection("orders")
                .whereEqualTo("customerId", customerUid)
                .snapshots()
                .map { it.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "orders", customerUid)
        )
    }

    fun observeShopkeeperOrders(shopkeeperUid: String): Flow<List<OrderRecord>> = flow {
        requireUserId()
        emitAll(
            db.collection("orders")
                .whereEqualTo("shopkeeperUid", shopkeeperUid)
                .snapshots()
                .map { it.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "orders", shopkeeperUid)
        )
    }

    fun observeDeliveryPartnerOrders(partnerUid: String): Flow<List<OrderRecord>> = flow {
        requireUserId()
        emitAll(
            db.collection("orders")
                .whereEqualTo("deliveryPartnerUid", partnerUid)
                .snapshots()
                .map { it.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "orders", partnerUid)
        )
    }

    fun observeAllOrders(adminUid: String): Flow<List<OrderRecord>> = flow {
        requireUserId()
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { it.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "orders", adminUid)
        )
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
        requireUserId()
        emitAll(
            db.collection("notifications")
                .whereEqualTo("recipientUid", uid)
                .snapshots()
                .map { it.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "notifications", uid)
        )
    }

    fun observeCoupons(): Flow<List<Coupon>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("coupons")
                .snapshots()
                .map { it.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "coupons", uid)
        )
    }

    fun observeSiteConfig(): Flow<SiteConfig?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("site_config").document("main")
                .snapshots()
                .map { it.toObject(SiteConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.GET, "site_config/main", uid)
        )
    }

    fun observeInfoPages(): Flow<List<InfoPage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("info_pages")
                .snapshots()
                .map { it.toObjects(InfoPage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "info_pages", uid)
        )
    }

    fun observeReviews(): Flow<List<ProductReview>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reviews")
                .snapshots()
                .map { it.toObjects(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "reviews", uid)
        )
    }

    fun observeDeliveryJobs(): Flow<List<DeliveryJob>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("delivery_jobs")
                .snapshots()
                .map { it.toObjects(DeliveryJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "delivery_jobs", uid)
        )
    }

    fun observeComplaints(uid: String, isAdmin: Boolean): Flow<List<Complaint>> = flow {
        requireUserId()
        val query = if (isAdmin) {
            db.collection("complaints")
        } else {
            db.collection("complaints").whereEqualTo("customerId", uid)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreErrors(OperationType.LIST, "complaints", uid)
        )
    }

    // --- Seeding (Admin Only) ---

    suspend fun seedCatalogIfEmpty(): Result<Unit> {
        return try {
            requireUserId()
            val exists = db.collection("site_config").document("main").get().await().exists()
            if (!exists) {
                seedMarketplaceCatalog()
            } else {
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedMarketplaceCatalog(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val siteRef = db.collection("site_config").document("main")
            batch.set(siteRef, MarketplaceSeedData.siteConfigMap(MarketplaceSeedData.defaultSiteConfig(uid)))

            MarketplaceSeedData.defaultCategories.forEach { cat ->
                batch.set(db.collection("categories").document(cat.id), MarketplaceSeedData.categoryMap(cat))
            }
            MarketplaceSeedData.starterCoupons.forEach { coupon ->
                batch.set(db.collection("coupons").document(coupon.id), MarketplaceSeedData.couponMap(coupon))
            }
            MarketplaceSeedData.starterInfoPages.forEach { page ->
                batch.set(db.collection("info_pages").document(page.id), MarketplaceSeedData.infoPageMap(page))
            }
            MarketplaceSeedData.starterShops(uid).forEach { shop ->
                batch.set(db.collection("shops").document(shop.id), shop.toCreateMap())
            }
            MarketplaceSeedData.starterProducts(uid).forEach { product ->
                batch.set(db.collection("products").document(product.id), product.toCreateMap())
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedMarketplaceCatalog")
            Result.failure(e)
        }
    }

    // --- User Registration & Profile ---

    fun generateCustomId(prefix: String, uid: String): String {
        val code = (abs(uid.hashCode()) % 89999) + 10000
        return "MM-$prefix-$code"
    }

    suspend fun registerUserAccount(
        fullName: String,
        mobile: String,
        address: String,
        requestedRole: UserRole
    ): Result<UserAccount> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val email = auth.currentUser?.email ?: ""
        val path = "users/$uid"
        return try {
            val effectiveRole = if (email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && requestedRole == UserRole.SUPER_ADMIN) {
                UserRole.SUPER_ADMIN
            } else if (requestedRole == UserRole.SUPER_ADMIN) {
                UserRole.CUSTOMER
            } else {
                requestedRole
            }
            val prefix = when (effectiveRole) {
                UserRole.CUSTOMER -> "CUS"
                UserRole.SHOPKEEPER -> "SHP"
                UserRole.DELIVERY_PARTNER -> "DLV"
                UserRole.SUPER_ADMIN -> "ADM"
            }
            val account = UserAccount(
                id = uid,
                userId = uid,
                customId = generateCustomId(prefix, uid),
                fullName = fullName.trim().take(120),
                email = email,
                mobile = mobile.trim().take(25),
                role = effectiveRole.name,
                verificationStatus = if (effectiveRole == UserRole.SHOPKEEPER) "OTP_PENDING" else "VERIFIED",
                activeAddress = address.trim().take(400),
                savedAddresses = if (address.isNotBlank()) listOf(address.trim().take(400)) else emptyList(),
                wishlistProductIds = emptyList()
            )
            db.collection("users").document(uid).set(account.toCreateMap()).await()
            if (effectiveRole == UserRole.SUPER_ADMIN && email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
                db.collection("admins").document(uid).set(
                    mapOf("email" to email, "createdAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(account)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(fullName: String, mobile: String, activeAddress: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to fullName.trim().take(120),
                    "mobile" to mobile.trim().take(25),
                    "activeAddress" to activeAddress.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addSavedAddress(currentAddresses: List<String>, newAddress: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = newAddress.trim().take(400)
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("Address cannot be blank"))
        val updated = (currentAddresses + trimmed).distinct().take(10)
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "savedAddresses" to updated,
                    "activeAddress" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(currentWishlist: List<String>, productId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val updated = if (currentWishlist.contains(productId)) {
            currentWishlist - productId
        } else {
            (currentWishlist + productId).take(50)
        }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "wishlistProductIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Shopkeeper Registration, OTP Verification & Admin Approval ---

    suspend fun registerShopOutlet(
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
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val slug = shopName.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "outlet-${uid.take(6)}" }
        val shopId = "shop_${uid.take(16)}"
        return try {
            val outlet = ShopOutlet(
                id = shopId,
                ownerUid = uid,
                shopkeeperCustomId = customId.ifBlank { generateCustomId("SHP", uid) },
                shopName = shopName.trim().take(120),
                ownerName = ownerName.trim().take(120),
                slug = slug.take(120),
                shopCategory = shopCategory.take(80),
                description = description.trim().take(1000),
                businessIntro = "Welcome to ${shopName.trim()} — your neighborhood quality outlet.",
                address = address.trim().take(400),
                city = city.trim().ifBlank { "Gorakhpur" }.take(100),
                contactNumber = contactNumber.trim().take(25),
                whatsappNumber = whatsappNumber.trim().take(25),
                logoUri = logoUri,
                coverImageUri = coverImageUri,
                approvalStatus = ShopApprovalStatus.OTP_PENDING.name,
                otpVerified = false,
                shopOpen = true,
                rating = 5.0,
                reviewCount = 0
            )
            db.collection("shops").document(shopId).set(outlet.toCreateMap()).await()
            db.collection("shop_verifications").document(shopId).set(
                mapOf(
                    "ownerUid" to uid,
                    "shopId" to shopId,
                    "docType" to docType.take(80),
                    "docReference" to docReference.take(300),
                    "otpVerified" to false,
                    "adminRemarks" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(shopId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "shops/$shopId")
            Result.failure(e)
        }
    }

    suspend fun submitShopOtpVerification(shopId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("shops").document(shopId),
                mapOf(
                    "otpVerified" to true,
                    "approvalStatus" to ShopApprovalStatus.UNDER_ADMIN_REVIEW.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("shop_verifications").document(shopId),
                mapOf(
                    "otpVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "verificationStatus" to ShopApprovalStatus.UNDER_ADMIN_REVIEW.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "shops/$shopId")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateShopApproval(
        shop: ShopOutlet,
        newStatus: ShopApprovalStatus,
        remarks: String
    ): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("shops").document(shop.id),
                mapOf(
                    "approvalStatus" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "recipientUid" to shop.ownerUid,
                    "title" to "Outlet Status: ${newStatus.label}",
                    "message" to if (remarks.isNotBlank()) remarks else "Your outlet ${shop.shopName} status is now ${newStatus.label}.",
                    "type" to "SHOP_VERIFICATION",
                    "orderId" to shop.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "shops/${shop.id}")
            Result.failure(e)
        }
    }

    suspend fun updateShopProfileAndStoreBuilder(
        shopId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        return try {
            requireUserId()
            val payload = updates.toMutableMap().apply {
                this["updatedAt"] = FieldValue.serverTimestamp()
            }
            db.collection("shops").document(shopId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "shops/$shopId")
            Result.failure(e)
        }
    }

    // --- Product CRUD ---

    suspend fun saveProduct(existingId: String?, product: Product): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val stockStatus = when {
                product.stockCount <= 0L -> AvailabilityStatus.OUT_OF_STOCK.name
                product.stockCount <= 5L -> AvailabilityStatus.LOW_STOCK.name
                else -> AvailabilityStatus.IN_STOCK.name
            }
            val autoDiscount = Product.calculateDiscountPercent(product.mrp, product.sellingPrice)
            if (existingId.isNullOrBlank()) {
                val docRef = db.collection("products").document()
                val newProduct = product.copy(
                    ownerUid = uid,
                    discountPercent = autoDiscount.toLong(),
                    availabilityStatus = stockStatus
                )
                docRef.set(newProduct.toCreateMap()).await()
            } else {
                db.collection("products").document(existingId).update(
                    mapOf(
                        "sku" to product.sku.take(60),
                        "name" to product.name.take(160),
                        "description" to product.description.take(1500),
                        "brand" to product.brand.take(80),
                        "category" to product.category.take(80),
                        "subcategory" to product.subcategory.take(80),
                        "weight" to product.weight.take(40),
                        "mrp" to product.mrp,
                        "sellingPrice" to product.sellingPrice,
                        "discountPercent" to autoDiscount,
                        "stockCount" to product.stockCount,
                        "availabilityStatus" to stockStatus,
                        "mainImageKey" to product.mainImageKey,
                        "variants" to product.variants.take(10),
                        "featuredSection" to product.featuredSection,
                        "active" to product.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products/${existingId ?: "new"}")
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "products/$productId")
            Result.failure(e)
        }
    }

    // --- Seller-Separated Order Placement & Automatic WhatsApp Notification ---

    fun buildWhatsAppOrderMessage(
        orderNumber: String,
        customerName: String,
        customerMobile: String,
        group: SellerCartGroup,
        deliveryAddress: String,
        instructions: String,
        paymentMethod: PaymentMethod
    ): String {
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val lines = group.entries.joinToString("\n") { entry ->
            val lineTotal = entry.product.sellingPrice * entry.quantity
            "• ${entry.product.name} (${entry.product.weight}) x ${entry.quantity} @ Rs.${entry.product.sellingPrice.toInt()} = Rs.${lineTotal.toInt()}"
        }
        return buildString {
            appendLine("*MAJHUWA MART - NEW ORDER*")
            appendLine("Order ID: $orderNumber")
            appendLine("Date: $nowStr")
            appendLine("Shop: ${group.shopName} (${group.shopId})")
            appendLine("Seller: ${group.shopkeeperName}")
            appendLine("Customer: $customerName ($customerMobile)")
            appendLine("Delivery Address: $deliveryAddress")
            if (instructions.isNotBlank()) appendLine("Instructions: $instructions")
            appendLine("---")
            appendLine(lines)
            appendLine("---")
            appendLine("Total Payable: Rs.${String.format(Locale.US, "%.2f", group.finalAmount)} (${paymentMethod.label})")
        }.trim().take(1900)
    }

    suspend fun placeSellerSeparatedOrders(
        customer: UserAccount,
        sellerGroups: List<SellerCartGroup>,
        deliveryAddress: String,
        customerMobile: String,
        instructions: String,
        couponCode: String,
        paymentMethod: PaymentMethod
    ): Result<List<OrderRecord>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (sellerGroups.isEmpty()) return Result.failure(IllegalArgumentException("Cart is empty"))
        return try {
            val batch = db.batch()
            val createdOrders = mutableListOf<OrderRecord>()
            val baseNum = (System.currentTimeMillis() % 89999 + 10000).toInt()

            sellerGroups.forEachIndexed { idx, group ->
                val orderRef = db.collection("orders").document()
                val orderNumber = "MM-ORD-${baseNum + idx}"
                val paymentStatus = if (paymentMethod == PaymentMethod.COD) {
                    PaymentStatus.PENDING.name
                } else {
                    PaymentStatus.PAID.name
                }
                val paymentRef = if (paymentMethod == PaymentMethod.COD) {
                    "COD-${orderNumber}"
                } else {
                    "PAY-${System.currentTimeMillis().toString().takeLast(8)}-$idx"
                }

                val waText = buildWhatsAppOrderMessage(
                    orderNumber = orderNumber,
                    customerName = customer.fullName.ifBlank { "Majhuwa Customer" },
                    customerMobile = customerMobile.ifBlank { customer.mobile },
                    group = group,
                    deliveryAddress = deliveryAddress,
                    instructions = instructions,
                    paymentMethod = paymentMethod
                )

                val lineItems = group.entries.map { entry ->
                    OrderLineItem(
                        productId = entry.product.id,
                        productName = entry.product.name,
                        sku = entry.product.sku,
                        quantity = entry.quantity.toLong(),
                        unitPrice = entry.product.sellingPrice,
                        mrp = entry.product.mrp,
                        lineTotal = entry.product.sellingPrice * entry.quantity,
                        weight = entry.product.weight,
                        imageKey = entry.product.mainImageKey
                    )
                }

                val payload = mapOf(
                    "orderNumber" to orderNumber,
                    "customerId" to uid,
                    "customerCustomId" to customer.customId,
                    "customerName" to customer.fullName.ifBlank { "Majhuwa Customer" },
                    "customerMobile" to customerMobile.ifBlank { customer.mobile }.take(25),
                    "deliveryAddress" to deliveryAddress.take(400),
                    "instructions" to instructions.take(400),
                    "shopId" to group.shopId,
                    "shopName" to group.shopName,
                    "shopkeeperUid" to group.shopkeeperUid,
                    "shopkeeperName" to group.shopkeeperName,
                    "shopWhatsapp" to group.shopWhatsapp,
                    "items" to lineItems.map { it.toMap() },
                    "subtotal" to group.subtotal,
                    "discountAmount" to group.productDiscount,
                    "couponCode" to couponCode,
                    "couponDiscount" to group.couponDiscount,
                    "deliveryCharge" to group.deliveryCharge,
                    "taxAmount" to group.taxAmount,
                    "finalPayableAmount" to group.finalAmount,
                    "paymentMethod" to paymentMethod.name,
                    "paymentStatus" to paymentStatus,
                    "paymentRef" to paymentRef,
                    "orderStatus" to OrderStatus.ORDER_PLACED.name,
                    "estimatedDelivery" to "30 - 45 mins",
                    "whatsappNotificationText" to waText,
                    "whatsappDispatched" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(orderRef, payload)

                // Notify seller (isolated to shopkeeperUid)
                val sellerNotifRef = db.collection("notifications").document()
                batch.set(
                    sellerNotifRef,
                    mapOf(
                        "recipientUid" to group.shopkeeperUid,
                        "title" to "New Order $orderNumber • ${group.shopName}",
                        "message" to "Rs.${String.format(Locale.US, "%.2f", group.finalAmount)} • ${group.entries.size} item(s) from ${customer.fullName}",
                        "type" to "WHATSAPP_ORDER",
                        "orderId" to orderRef.id,
                        "whatsappPreview" to waText,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // Notify customer confirmation
                val custNotifRef = db.collection("notifications").document()
                batch.set(
                    custNotifRef,
                    mapOf(
                        "recipientUid" to uid,
                        "title" to "Order Confirmed: $orderNumber",
                        "message" to "Sent to ${group.shopName} • Total Rs.${String.format(Locale.US, "%.2f", group.finalAmount)}",
                        "type" to "ORDER",
                        "orderId" to orderRef.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                createdOrders.add(
                    OrderRecord(
                        id = orderRef.id,
                        orderNumber = orderNumber,
                        customerId = uid,
                        customerCustomId = customer.customId,
                        customerName = customer.fullName,
                        customerMobile = customerMobile,
                        deliveryAddress = deliveryAddress,
                        instructions = instructions,
                        shopId = group.shopId,
                        shopName = group.shopName,
                        shopkeeperUid = group.shopkeeperUid,
                        shopkeeperName = group.shopkeeperName,
                        shopWhatsapp = group.shopWhatsapp,
                        items = lineItems,
                        subtotal = group.subtotal,
                        discountAmount = group.productDiscount,
                        couponCode = couponCode,
                        couponDiscount = group.couponDiscount,
                        deliveryCharge = group.deliveryCharge,
                        taxAmount = group.taxAmount,
                        finalPayableAmount = group.finalAmount,
                        paymentMethod = paymentMethod.name,
                        paymentStatus = paymentStatus,
                        paymentRef = paymentRef,
                        orderStatus = OrderStatus.ORDER_PLACED.name,
                        whatsappNotificationText = waText,
                        whatsappDispatched = true
                    )
                )
            }

            batch.commit().await()
            Result.success(createdOrders)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "orders")
            Result.failure(e)
        }
    }

    // --- Order Lifecycle & Delivery Partner Dispatch ---

    suspend fun updateOrderStatusBySeller(
        order: OrderRecord,
        newStatus: OrderStatus,
        estimatedDelivery: String = order.estimatedDelivery
    ): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            val updates = mutableMapOf<String, Any>(
                "orderStatus" to newStatus.name,
                "estimatedDelivery" to estimatedDelivery.take(100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == OrderStatus.REFUND_PROCESSED) {
                updates["paymentStatus"] = PaymentStatus.REFUNDED.name
            }
            batch.update(db.collection("orders").document(order.id), updates)

            // When ready for dispatch, publish a delivery job to the board (no phone PII)
            if (newStatus == OrderStatus.READY_FOR_DISPATCH) {
                val jobRef = db.collection("delivery_jobs").document(order.id)
                batch.set(
                    jobRef,
                    mapOf(
                        "orderId" to order.id,
                        "orderNumber" to order.orderNumber,
                        "shopId" to order.shopId,
                        "shopName" to order.shopName,
                        "shopkeeperUid" to order.shopkeeperUid,
                        "pickupArea" to order.shopName,
                        "dropArea" to order.deliveryAddress.take(80),
                        "deliveryCharge" to (if (order.deliveryCharge > 0) order.deliveryCharge else 25.0),
                        "estimatedTime" to estimatedDelivery.ifBlank { "25 mins" },
                        "deliveryStatus" to "READY_FOR_PICKUP",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Notify customer
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "recipientUid" to order.customerId,
                    "title" to "${order.orderNumber}: ${newStatus.label}",
                    "message" to "Update from ${order.shopName}",
                    "type" to "ORDER",
                    "orderId" to order.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun updateOrderByCustomer(order: OrderRecord, newStatus: OrderStatus): Result<Unit> {
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "orderStatus" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == OrderStatus.REFUND_REQUESTED) {
                updates["paymentStatus"] = PaymentStatus.REFUND_REQUESTED.name
            }
            db.collection("orders").document(order.id).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    suspend fun claimDeliveryJob(job: DeliveryJob, partnerName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("delivery_jobs").document(job.id),
                mapOf(
                    "deliveryStatus" to "OUT_FOR_DELIVERY",
                    "assignedPartnerUid" to uid,
                    "assignedPartnerName" to partnerName.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("orders").document(job.orderId),
                mapOf(
                    "deliveryPartnerUid" to uid,
                    "deliveryPartnerName" to partnerName.take(120),
                    "orderStatus" to OrderStatus.OUT_FOR_DELIVERY.name,
                    "estimatedDelivery" to "Arriving in 15 mins",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "delivery_jobs/${job.id}")
            Result.failure(e)
        }
    }

    suspend fun completeDelivery(order: OrderRecord): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("orders").document(order.id),
                mapOf(
                    "orderStatus" to OrderStatus.DELIVERED.name,
                    "paymentStatus" to PaymentStatus.PAID.name,
                    "estimatedDelivery" to "Delivered",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("delivery_jobs").document(order.id),
                mapOf(
                    "deliveryStatus" to "DELIVERED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "recipientUid" to order.customerId,
                    "title" to "${order.orderNumber} Delivered!",
                    "message" to "Delivered by ${order.deliveryPartnerName}. Thank you for shopping with ${order.shopName}.",
                    "type" to "DELIVERY",
                    "orderId" to order.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/${order.id}")
            Result.failure(e)
        }
    }

    // --- Reviews, Notifications, Complaints ---

    suspend fun submitReview(
        productId: String,
        shopId: String,
        customerName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("reviews").document().set(
                mapOf(
                    "productId" to productId,
                    "shopId" to shopId,
                    "customerId" to uid,
                    "customerName" to customerName.take(120),
                    "rating" to rating.coerceIn(1, 5),
                    "comment" to comment.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reviews")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId).update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
            Result.failure(e)
        }
    }

    suspend fun sendTestWhatsAppNotification(shop: ShopOutlet): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val preview = "*TEST WHATSAPP NOTIFICATION*\nOutlet: ${shop.shopName}\nWhatsApp: ${shop.whatsappNumber}\nStatus: Connected & Verified."
            db.collection("notifications").document().set(
                mapOf(
                    "recipientUid" to uid,
                    "title" to "Test WhatsApp Dispatch (${shop.shopName})",
                    "message" to "Test alert queued for ${shop.whatsappNumber}",
                    "type" to "WHATSAPP_TEST",
                    "orderId" to shop.id,
                    "whatsappPreview" to preview,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
            Result.failure(e)
        }
    }

    suspend fun submitComplaint(
        customerName: String,
        orderId: String,
        subject: String,
        message: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("complaints").document().set(
                mapOf(
                    "customerId" to uid,
                    "customerName" to customerName.take(120),
                    "orderId" to orderId.take(128),
                    "subject" to subject.trim().take(160),
                    "message" to message.trim().take(1500),
                    "status" to "OPEN",
                    "adminReply" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "complaints")
            Result.failure(e)
        }
    }

    // --- Admin Controls: Categories, Coupons, Site Customization, Info Pages, Complaints ---

    suspend fun saveCategory(id: String?, category: Category): Result<Unit> {
        return try {
            requireUserId()
            val ref = if (id.isNullOrBlank()) db.collection("categories").document() else db.collection("categories").document(id)
            ref.set(MarketplaceSeedData.categoryMap(category)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories")
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("categories").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "categories/$id")
            Result.failure(e)
        }
    }

    suspend fun saveCoupon(coupon: Coupon): Result<Unit> {
        return try {
            requireUserId()
            val codeClean = coupon.code.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9_]"), "")
            db.collection("coupons").document(codeClean).set(
                MarketplaceSeedData.couponMap(coupon.copy(code = codeClean))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coupons")
            Result.failure(e)
        }
    }

    suspend fun deleteCoupon(couponId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("coupons").document(couponId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "coupons/$couponId")
            Result.failure(e)
        }
    }

    suspend fun saveSiteConfig(config: SiteConfig, docId: String = "main"): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("site_config").document(docId).set(
                MarketplaceSeedData.siteConfigMap(config.copy(updatedBy = uid))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "site_config/$docId")
            Result.failure(e)
        }
    }

    suspend fun saveInfoPage(page: InfoPage): Result<Unit> {
        return try {
            requireUserId()
            db.collection("info_pages").document(page.id.ifBlank { page.slug }).set(
                MarketplaceSeedData.infoPageMap(page)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "info_pages")
            Result.failure(e)
        }
    }

    suspend fun resolveComplaint(complaintId: String, status: String, reply: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to status,
                    "adminReply" to reply.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "complaints/$complaintId")
            Result.failure(e)
        }
    }
}
