package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

enum class UserRole(val label: String) {
    CUSTOMER("Customer"),
    SHOPKEEPER("Shopkeeper"),
    DELIVERY_PARTNER("Delivery Partner"),
    SUPER_ADMIN("Super Admin");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: CUSTOMER
    }
}

enum class ShopApprovalStatus(val label: String) {
    REGISTRATION_PENDING("Registration Pending"),
    OTP_PENDING("OTP Verification Pending"),
    UNDER_ADMIN_REVIEW("Under Admin Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    SUSPENDED("Suspended");

    companion object {
        fun fromRaw(raw: String?): ShopApprovalStatus =
            entries.firstOrNull { it.name == raw } ?: OTP_PENDING
    }
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    ORDER_PLACED("Order Placed", 0),
    SELLER_NOTIFIED("Seller Notified", 1),
    SELLER_ACCEPTED("Seller Accepted", 2),
    PROCESSING("Processing", 3),
    READY_FOR_DISPATCH("Ready for Dispatch", 4),
    OUT_FOR_DELIVERY("Out for Delivery", 5),
    DELIVERED("Delivered", 6),
    ORDER_REJECTED("Order Rejected", -1),
    ORDER_CANCELLED("Order Cancelled", -1),
    REFUND_REQUESTED("Refund Requested", -2),
    REFUND_PROCESSED("Refund Processed", -2);

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: ORDER_PLACED
    }
}

enum class PaymentMethod(val label: String) {
    UPI("UPI Instant Pay"),
    COD("Cash on Delivery"),
    ONLINE_CARD("Secure Online Payment");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: UPI
    }
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending"),
    PAID("Paid"),
    REFUND_REQUESTED("Refund Requested"),
    REFUNDED("Refunded");

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class AvailabilityStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    companion object {
        fun fromRaw(raw: String?): AvailabilityStatus =
            entries.firstOrNull { it.name == raw } ?: IN_STOCK
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobile: String = "",
    val role: String = UserRole.CUSTOMER.name,
    val verificationStatus: String = "VERIFIED",
    val activeAddress: String = "",
    val savedAddresses: List<String> = emptyList(),
    val wishlistProductIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "customId" to customId,
        "fullName" to fullName,
        "email" to email,
        "mobile" to mobile,
        "role" to role,
        "verificationStatus" to verificationStatus,
        "activeAddress" to activeAddress,
        "savedAddresses" to savedAddresses,
        "wishlistProductIds" to wishlistProductIds,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ShopOutlet(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val shopkeeperCustomId: String = "",
    val shopName: String = "",
    val ownerName: String = "",
    val slug: String = "",
    val shopCategory: String = "Grocery and Staples",
    val description: String = "",
    val businessIntro: String = "",
    val address: String = "",
    val city: String = "Gorakhpur",
    val contactNumber: String = "",
    val whatsappNumber: String = "",
    val whatsappGroupLink: String = "",
    val whatsappAutoNotify: Boolean = true,
    val openingHours: String = "7:00 AM - 10:00 PM",
    val logoUri: String = "",
    val coverImageUri: String = "",
    val interiorPhotos: List<String> = emptyList(),
    val exteriorPhotos: List<String> = emptyList(),
    val themePreset: String = "EMERALD_CLASSIC",
    val primaryColorHex: String = "#047857",
    val backgroundColorHex: String = "#FFFDF7",
    val textColorHex: String = "#111827",
    val layoutMode: String = "GRID",
    val featuredProductIds: List<String> = emptyList(),
    val promoBannerText: String = "",
    val versionHistory: List<String> = emptyList(),
    val approvalStatus: String = ShopApprovalStatus.OTP_PENDING.name,
    val otpVerified: Boolean = false,
    val shopOpen: Boolean = true,
    val rating: Double = 4.6,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: ShopApprovalStatus get() = ShopApprovalStatus.fromRaw(approvalStatus)
    val outletUrl: String get() = "majhuwamart.in/shop/$slug"

    fun toCreateMap(): Map<String, Any> = mapOf(
        "ownerUid" to ownerUid,
        "shopkeeperCustomId" to shopkeeperCustomId,
        "shopName" to shopName,
        "ownerName" to ownerName,
        "slug" to slug,
        "shopCategory" to shopCategory,
        "description" to description,
        "businessIntro" to businessIntro,
        "address" to address,
        "city" to city,
        "contactNumber" to contactNumber,
        "whatsappNumber" to whatsappNumber,
        "whatsappGroupLink" to whatsappGroupLink,
        "whatsappAutoNotify" to whatsappAutoNotify,
        "openingHours" to openingHours,
        "logoUri" to logoUri,
        "coverImageUri" to coverImageUri,
        "interiorPhotos" to interiorPhotos,
        "exteriorPhotos" to exteriorPhotos,
        "themePreset" to themePreset,
        "primaryColorHex" to primaryColorHex,
        "backgroundColorHex" to backgroundColorHex,
        "textColorHex" to textColorHex,
        "layoutMode" to layoutMode,
        "featuredProductIds" to featuredProductIds,
        "promoBannerText" to promoBannerText,
        "versionHistory" to versionHistory,
        "approvalStatus" to approvalStatus,
        "otpVerified" to otpVerified,
        "shopOpen" to shopOpen,
        "rating" to rating,
        "reviewCount" to reviewCount,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ShopVerification(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val shopId: String = "",
    val docType: String = "GST / Udyam Registration",
    val docReference: String = "",
    val otpVerified: Boolean = false,
    val adminRemarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconKey: String = "shopping_basket",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    val subcategories: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val shopId: String = "",
    val ownerUid: String = "",
    val shopName: String = "",
    val sku: String = "",
    val name: String = "",
    val description: String = "",
    val brand: String = "",
    val category: String = "",
    val subcategory: String = "",
    val weight: String = "",
    val mrp: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val discountPercent: Long = 0L,
    val stockCount: Long = 0L,
    val availabilityStatus: String = AvailabilityStatus.IN_STOCK.name,
    val mainImageKey: String = "",
    val galleryImages: List<String> = emptyList(),
    val variants: List<String> = emptyList(),
    val featuredSection: String = "NONE",
    val active: Boolean = true,
    val rating: Double = 4.5,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedAvailability: AvailabilityStatus get() = AvailabilityStatus.fromRaw(availabilityStatus)

    companion object {
        fun calculateDiscountPercent(mrp: Double, sellingPrice: Double): Int {
            if (mrp <= 0.0 || sellingPrice >= mrp) return 0
            return (((mrp - sellingPrice) / mrp) * 100.0).roundToInt().coerceIn(0, 99)
        }
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "shopId" to shopId,
        "ownerUid" to ownerUid,
        "shopName" to shopName,
        "sku" to sku,
        "name" to name,
        "description" to description,
        "brand" to brand,
        "category" to category,
        "subcategory" to subcategory,
        "weight" to weight,
        "mrp" to mrp,
        "sellingPrice" to sellingPrice,
        "discountPercent" to calculateDiscountPercent(mrp, sellingPrice),
        "stockCount" to stockCount,
        "availabilityStatus" to availabilityStatus,
        "mainImageKey" to mainImageKey,
        "galleryImages" to galleryImages,
        "variants" to variants,
        "featuredSection" to featuredSection,
        "active" to active,
        "rating" to rating,
        "reviewCount" to reviewCount,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val productName: String = "",
    val sku: String = "",
    val quantity: Long = 1L,
    val unitPrice: Double = 0.0,
    val mrp: Double = 0.0,
    val lineTotal: Double = 0.0,
    val weight: String = "",
    val imageKey: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "productName" to productName,
        "sku" to sku,
        "quantity" to quantity,
        "unitPrice" to unitPrice,
        "mrp" to mrp,
        "lineTotal" to lineTotal,
        "weight" to weight,
        "imageKey" to imageKey
    )
}

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerId: String = "",
    val customerCustomId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val deliveryAddress: String = "",
    val instructions: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val shopkeeperUid: String = "",
    val shopkeeperName: String = "",
    val shopWhatsapp: String = "",
    val deliveryPartnerUid: String = "",
    val deliveryPartnerName: String = "",
    val items: List<OrderLineItem> = emptyList(),
    val subtotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val couponCode: String = "",
    val couponDiscount: Double = 0.0,
    val deliveryCharge: Double = 0.0,
    val taxAmount: Double = 0.0,
    val finalPayableAmount: Double = 0.0,
    val paymentMethod: String = PaymentMethod.UPI.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val paymentRef: String = "",
    val orderStatus: String = OrderStatus.ORDER_PLACED.name,
    val estimatedDelivery: String = "30 - 45 mins",
    val whatsappNotificationText: String = "",
    val whatsappDispatched: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedOrderStatus: OrderStatus get() = OrderStatus.fromRaw(orderStatus)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
}

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val productId: String = "",
    val shopId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val title: String = "",
    val discountPercent: Long = 10L,
    val maxDiscount: Double = 100.0,
    val minOrderAmount: Double = 199.0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "ORDER",
    val orderId: String = "",
    val whatsappPreview: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomepageSection(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val subtitle: String = "",
    val visible: Boolean = true,
    val sortOrder: Long = 0L,
    val layoutStyle: String = "CAROUSEL"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "type" to type,
        "title" to title,
        "subtitle" to subtitle,
        "visible" to visible,
        "sortOrder" to sortOrder,
        "layoutStyle" to layoutStyle
    )
}

@Keep
@IgnoreExtraProperties
data class SiteConfig(
    @DocumentId val id: String = "",
    val brandName: String = "Majhuwa Mart",
    val tagline: String = "Your Local Marketplace in Your Hand.",
    val featuredBannerText: String = "Fresh Farm Produce & Daily Kirana — Delivered Direct From Local Outlets",
    val footerText: String = "Majhuwa Mart • Connecting Neighborhood Outlets to Your Doorstep",
    val supportPhone: String = "+91 84333 32020",
    val supportEmail: String = "support@majhuwamart.in",
    val sections: List<HomepageSection> = emptyList(),
    val versionLabel: String = "v1.0 Live",
    val published: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InfoPage(
    @DocumentId val id: String = "",
    val slug: String = "",
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val orderId: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeliveryJob(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val shopId: String = "",
    val shopName: String = "",
    val shopkeeperUid: String = "",
    val pickupArea: String = "",
    val dropArea: String = "",
    val deliveryCharge: Double = 25.0,
    val estimatedTime: String = "30 mins",
    val deliveryStatus: String = "READY_FOR_PICKUP",
    val assignedPartnerUid: String = "",
    val assignedPartnerName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Client-side cart & automatic billing models
data class CartEntry(
    val product: Product,
    val quantity: Int
)

data class SellerCartGroup(
    val shopId: String,
    val shopName: String,
    val shopkeeperUid: String,
    val shopkeeperName: String,
    val shopWhatsapp: String,
    val entries: List<CartEntry>,
    val mrpTotal: Double,
    val subtotal: Double,
    val productDiscount: Double,
    val couponDiscount: Double,
    val deliveryCharge: Double,
    val taxAmount: Double,
    val finalAmount: Double
)

data class BillingSummary(
    val sellerGroups: List<SellerCartGroup>,
    val grandSubtotal: Double,
    val grandProductDiscount: Double,
    val grandCouponDiscount: Double,
    val grandDeliveryCharge: Double,
    val grandTax: Double,
    val grandPayable: Double
)
