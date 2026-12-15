const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_studio_123";
const BOB_UID = "bob_studio_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validOrderPayload(uid, created) {
  return {
    userId: uid,
    orderNumber: "W6974366431",
    orderDate: "12/15/2026",
    status: "Menunggu",
    subtotal: 6500000,
    items: ["PRE-WEDDING PHOTO · HALF DAY", "WEDDING STANDARD · Half day"],
    dpProofUri: "",
    clientId: "",
    brideName: "Aisyah & Dimas",
    brideType: "Langsung",
    phone: "08123456789",
    email: "aisyah@example.com",
    instagram: "@aisyahdimas",
    eventName: "Akad & Resepsi Aisyah & Dimas",
    eventType: "Wedding",
    eventDate: "02/14/2027",
    city: "Jakarta",
    venueAddress: "Gedung Mulia, Jl. Gatot Subroto No. 1",
    homeAddress: "Jl. Mawar No. 5, RT 03/RW 02, Jakarta Pusat 10310",
    promoCode: "EARLYBIRD10",
    promoDiscount: 500000,
    settlementReceived: 3000000,
    settlementDate: "12/15/2026",
    settlementProofUri: "",
    createdAt: created,
    updatedAt: created,
  };
}

function validClientPayload(uid, created) {
  return {
    userId: uid,
    name: "Aisyah Putri",
    phone: "08123456789",
    email: "aisyah@example.com",
    instagram: "@aisyah",
    role: "Pengantin Wanita",
    primaryEventName: "Akad & Resepsi Aisyah & Dimas",
    eventType: "Wedding",
    eventDate: "02/14/2027",
    city: "Jakarta",
    venueAddress: "Gedung Mulia, Jl. Gatot Subroto No. 1",
    homeAddress: "Jl. Mawar No. 5, Jakarta Pusat",
    notes: "Preferensi tone hangat",
    createdAt: created,
    updatedAt: created,
  };
}

function validPackagePayload(uid, created) {
  return {
    userId: uid,
    name: "Pre-Wedding Gold",
    tagline: "PRE-WEDDING SESSION · GOLD",
    category: "Pre-Wedding Photography",
    duration: "Max. 6 hours",
    badgeLabel: "Paling diminati",
    stock: 8,
    description: "Sesi foto outdoor & studio dengan cetak kanvas premium.",
    inclusions: ["1 Operator", "1 Asisten", "Unlimited Print"],
    price: 4500000,
    imageUri: "preset:studio_showcase",
    createdAt: created,
    updatedAt: created,
  };
}

function validPromoPayload(uid, created) {
  return {
    userId: uid,
    code: "EARLYBIRD",
    title: "Promo Booking Awal",
    discountAmount: 500000,
    active: true,
    description: "Potongan langsung untuk booking minimal H-90.",
    createdAt: created,
    updatedAt: created,
  };
}

test("Unauthenticated user: cannot read or write orders, clients, packages, promos", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 5000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set(validOrderPayload(ALICE_UID, created))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("clients").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("packages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("promos").get());
});

test("Owner: valid Kotlin-aligned creates, partial updates, and list queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Orders
  const orderRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1");
  await assertSucceeds(orderRef.set(validOrderPayload(ALICE_UID, created)));
  await assertSucceeds(
    orderRef.update({
      status: "Lunas",
      settlementReceived: 6000000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());

  // Clients
  const clientRef = aliceDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_1");
  await assertSucceeds(clientRef.set(validClientPayload(ALICE_UID, created)));
  await assertSucceeds(
    clientRef.update({
      notes: "Sudah konfirmasi jadwal fitting",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("clients").get());

  // Packages
  const pkgRef = aliceDb.collection("users").doc(ALICE_UID).collection("packages").doc("pkg_1");
  await assertSucceeds(pkgRef.set(validPackagePayload(ALICE_UID, created)));
  await assertSucceeds(
    pkgRef.update({
      stock: 6,
      price: 4750000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("packages").get());

  // Promos
  const promoRef = aliceDb.collection("users").doc(ALICE_UID).collection("promos").doc("prm_1");
  await assertSucceeds(promoRef.set(validPromoPayload(ALICE_UID, created)));
  await assertSucceeds(
    promoRef.update({
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("promos").get());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's studio data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set(validOrderPayload(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("clients").doc("cli_1").set(validClientPayload(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("packages").doc("pkg_1").set(validPackagePayload(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("promos").doc("prm_1").set(validPromoPayload(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({ status: "Dibatalkan", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("cli_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("packages").doc("pkg_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("promos").doc("prm_1").get());
});

test("Security bounds: reject @DocumentId 'id' field, immutable mutation, future timestamp, and invalid status", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const orderRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1");

  await assertSucceeds(orderRef.set(validOrderPayload(ALICE_UID, created)));

  // Reject extra @DocumentId 'id' key on create
  const withId = { ...validOrderPayload(ALICE_UID, created), id: "ord_2" };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_2").set(withId));

  // Reject ghost field on update
  await assertFails(orderRef.update({ isAdmin: true, updatedAt: new Date(Date.now() - 500) }));

  // Reject immutable orderNumber mutation
  await assertFails(orderRef.update({ orderNumber: "W9999999999", updatedAt: new Date(Date.now() - 500) }));

  // Reject immutable createdAt mutation
  await assertFails(orderRef.update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));

  // Reject invalid order status
  await assertFails(orderRef.update({ status: "HackedStatus", updatedAt: new Date(Date.now() - 500) }));

  // Reject tampered future timestamp
  const futurePayload = validPromoPayload(ALICE_UID, new Date(Date.now() + 120000));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("promos").doc("prm_future").set(futurePayload));
});
