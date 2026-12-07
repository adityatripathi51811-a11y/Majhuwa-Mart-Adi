const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "cus_alice_101";
const OTHER_CUSTOMER_UID = "cus_charlie_102";
const SELLER_UID = "shp_sharma_201";
const OTHER_SELLER_UID = "shp_gupta_202";
const DELIVERY_UID = "dlv_ravi_301";
const ADMIN_UID = "adm_super_001";
const ADMIN_EMAIL = "adityatripathi51811@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(unauthDb.collection("shops").get());
  await assertFails(unauthDb.collection("products").get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("site_config").doc("main").get());
});

test("User PII isolation and anti-privilege-escalation checks", async () => {
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const charlieDb = testEnv.authenticatedContext(OTHER_CUSTOMER_UID, {
    email: "charlie@gmail.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  // Customer cannot self-assign SUPER_ADMIN role
  await assertFails(
    aliceDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      customId: "MM-CUS-10001",
      fullName: "Alice",
      email: "alice@gmail.com",
      role: "SUPER_ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid customer creation (NO @DocumentId id key in map)
  await assertSucceeds(
    aliceDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      customId: "MM-CUS-10001",
      fullName: "Alice Verma",
      email: "alice@gmail.com",
      mobile: "9876543210",
      role: "CUSTOMER",
      verificationStatus: "VERIFIED",
      activeAddress: "12 MG Road, Majhuwa",
      savedAddresses: ["12 MG Road, Majhuwa"],
      wishlistProductIds: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shadow update / role escalation rejected
  await assertFails(
    aliceDb.collection("users").doc(CUSTOMER_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read rejected
  await assertFails(charlieDb.collection("users").doc(CUSTOMER_UID).get());

  // Valid partial update of address & wishlist succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(CUSTOMER_UID).update({
      activeAddress: "45 Station Road, Majhuwa",
      wishlistProductIds: ["prod_1"],
      updatedAt: pastDate(500),
    })
  );
});

test("Email spoofing attack against bootstrapped admin fails", async () => {
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const ts = pastDate(5000);
  await assertFails(
    spoofAdminDb.collection("categories").doc("cat_grocery").set({
      name: "Grocery",
      iconKey: "shopping_basket",
      sortOrder: 1,
      active: true,
      subcategories: ["Rice", "Pulses"],
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Shopkeeper verification, admin approval, and cross-seller product isolation", async () => {
  const sellerDb = testEnv.authenticatedContext(SELLER_UID, {
    email: "sharma@gmail.com",
    email_verified: true,
  }).firestore();
  const otherSellerDb = testEnv.authenticatedContext(OTHER_SELLER_UID, {
    email: "gupta@gmail.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const ts = pastDate(10000);

  // Seller cannot create a pre-approved shop
  await assertFails(
    sellerDb.collection("shops").doc("shop_sharma").set({
      ownerUid: SELLER_UID,
      shopkeeperCustomId: "MM-SHP-10001",
      shopName: "Sharma General Store",
      ownerName: "Rajesh Sharma",
      slug: "sharma-general-store",
      approvalStatus: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Seller creates OTP_PENDING shop
  await assertSucceeds(
    sellerDb.collection("shops").doc("shop_sharma").set({
      ownerUid: SELLER_UID,
      shopkeeperCustomId: "MM-SHP-10001",
      shopName: "Sharma General Store",
      ownerName: "Rajesh Sharma",
      slug: "sharma-general-store",
      shopCategory: "Grocery & Staples",
      description: "Daily fresh kirana staples",
      address: "Main Bazaar, Majhuwa",
      city: "Gorakhpur",
      contactNumber: "9876500001",
      whatsappNumber: "9876500001",
      whatsappAutoNotify: true,
      openingHours: "7:00 AM - 10:00 PM",
      themePreset: "EMERALD_CLASSIC",
      layoutMode: "GRID",
      approvalStatus: "OTP_PENDING",
      otpVerified: false,
      shopOpen: true,
      rating: 4.8,
      reviewCount: 12,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Seller verifies OTP -> moves to UNDER_ADMIN_REVIEW
  await assertSucceeds(
    sellerDb.collection("shops").doc("shop_sharma").update({
      otpVerified: true,
      approvalStatus: "UNDER_ADMIN_REVIEW",
      updatedAt: pastDate(5000),
    })
  );

  // Seller cannot approve themselves
  await assertFails(
    sellerDb.collection("shops").doc("shop_sharma").update({
      approvalStatus: "APPROVED",
      updatedAt: pastDate(4000),
    })
  );

  // Verified Admin approves shop
  await assertSucceeds(
    adminDb.collection("shops").doc("shop_sharma").update({
      approvalStatus: "APPROVED",
      updatedAt: pastDate(3000),
    })
  );

  // Seller creates product in their own shop
  await assertSucceeds(
    sellerDb.collection("products").doc("prod_rice").set({
      shopId: "shop_sharma",
      ownerUid: SELLER_UID,
      shopName: "Sharma General Store",
      sku: "MM-SKU-101",
      name: "Basmati Rice 5kg",
      brand: "India Gate",
      category: "Rice and Grains",
      weight: "5 kg",
      mrp: 650.0,
      sellingPrice: 549.0,
      discountPercent: 16,
      stockCount: 40,
      availabilityStatus: "IN_STOCK",
      featuredSection: "BEST_SELLING",
      active: true,
      rating: 4.7,
      reviewCount: 8,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Other seller cannot hijack or delete Sharma's product or shop
  await assertFails(
    otherSellerDb.collection("products").doc("prod_rice").update({
      sellingPrice: 1.0,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(otherSellerDb.collection("products").doc("prod_rice").delete());
  await assertFails(
    otherSellerDb.collection("shops").doc("shop_sharma").update({
      shopName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("Seller-wise order isolation, filtered queries, and full lifecycle", async () => {
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const charlieDb = testEnv.authenticatedContext(OTHER_CUSTOMER_UID, {
    email: "charlie@gmail.com",
    email_verified: true,
  }).firestore();
  const sellerDb = testEnv.authenticatedContext(SELLER_UID, {
    email: "sharma@gmail.com",
    email_verified: true,
  }).firestore();
  const deliveryDb = testEnv.authenticatedContext(DELIVERY_UID, {
    email: "ravi@gmail.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(10000);

  // Seed delivery partner user profile
  await assertSucceeds(
    deliveryDb.collection("users").doc(DELIVERY_UID).set({
      userId: DELIVERY_UID,
      customId: "MM-DLV-10001",
      fullName: "Ravi Kumar",
      email: "ravi@gmail.com",
      role: "DELIVERY_PARTNER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Customer places order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1001").set({
      orderNumber: "MM-ORD-10001",
      customerId: CUSTOMER_UID,
      customerCustomId: "MM-CUS-10001",
      customerName: "Alice Verma",
      customerMobile: "9876543210",
      deliveryAddress: "12 MG Road",
      shopId: "shop_sharma",
      shopName: "Sharma General Store",
      shopkeeperUid: SELLER_UID,
      shopkeeperName: "Rajesh Sharma",
      shopWhatsapp: "9876500001",
      items: [
        {
          productId: "prod_rice",
          productName: "Basmati Rice 5kg",
          sku: "MM-SKU-101",
          quantity: 2,
          unitPrice: 549.0,
          lineTotal: 1098.0,
        },
      ],
      subtotal: 1098.0,
      discountAmount: 202.0,
      couponDiscount: 0.0,
      deliveryCharge: 0.0,
      taxAmount: 54.9,
      finalPayableAmount: 1152.9,
      paymentMethod: "UPI",
      paymentStatus: "PAID",
      orderStatus: "ORDER_PLACED",
      whatsappDispatched: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query alignment: customer filtered query succeeds; unfiltered query fails; other customer cannot read
  await assertSucceeds(aliceDb.collection("orders").where("customerId", "==", CUSTOMER_UID).get());
  await assertSucceeds(sellerDb.collection("orders").where("shopkeeperUid", "==", SELLER_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(charlieDb.collection("orders").doc("ord_1001").get());

  // Seller advances order through lifecycle to READY_FOR_DISPATCH
  await assertSucceeds(
    sellerDb.collection("orders").doc("ord_1001").update({
      orderStatus: "SELLER_ACCEPTED",
      updatedAt: pastDate(4000),
    })
  );
  await assertSucceeds(
    sellerDb.collection("orders").doc("ord_1001").update({
      orderStatus: "READY_FOR_DISPATCH",
      estimatedDelivery: "25 mins",
      updatedAt: pastDate(3000),
    })
  );

  // Delivery partner claims READY_FOR_DISPATCH order & marks DELIVERED
  await assertSucceeds(
    deliveryDb.collection("orders").doc("ord_1001").update({
      deliveryPartnerUid: DELIVERY_UID,
      deliveryPartnerName: "Ravi Kumar",
      orderStatus: "OUT_FOR_DELIVERY",
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    deliveryDb.collection("orders").doc("ord_1001").update({
      orderStatus: "DELIVERED",
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state locking: seller cannot modify DELIVERED order
  await assertFails(
    sellerDb.collection("orders").doc("ord_1001").update({
      orderStatus: "ORDER_REJECTED",
      updatedAt: pastDate(500),
    })
  );
});

test("Admin customization engine, categories, coupons, and info pages", async () => {
  const aliceDb = testEnv.authenticatedContext(CUSTOMER_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);

  // Non-admin cannot modify site_config or coupons
  await assertFails(
    aliceDb.collection("site_config").doc("main").set({
      brandName: "Hacked Mart",
      tagline: "No",
      sections: [],
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin writes site_config, coupon, info_page
  await assertSucceeds(
    adminDb.collection("site_config").doc("main").set({
      brandName: "Majhuwa Mart",
      tagline: "Your Local Marketplace in Your Hand.",
      featuredBannerText: "Up to 25% OFF on Daily Kirana & Fresh Produce",
      footerText: "Majhuwa Mart Marketplace",
      sections: [
        { id: "hero", type: "HERO_SLIDER", title: "Promotional Offers", visible: true, sortOrder: 0 },
      ],
      versionLabel: "v1.0",
      published: true,
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("coupons").doc("MAJHUWA10").set({
      code: "MAJHUWA10",
      title: "10% Off First Order",
      discountPercent: 10,
      maxDiscount: 150.0,
      minOrderAmount: 299.0,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Customer can read site_config & coupons
  await assertSucceeds(aliceDb.collection("site_config").doc("main").get());
  await assertSucceeds(aliceDb.collection("coupons").get());
});
