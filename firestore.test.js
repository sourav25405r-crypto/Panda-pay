const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user: denied on profile, orders, and accounts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("accounts").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      agentCode: "PP-9999",
      panelActive: true,
      availableBalancePaise: 0,
      totalCommissionPaise: 0,
      todayPayInPaise: 0,
      todayPayoutPaise: 0,
      tier: "SILVER",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("AgentProfile: owner can create, toggle panelActive, and update balances; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Create valid profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rabi Agent",
      email: "rabi@example.com",
      agentCode: "PP-8492",
      panelActive: true,
      availableBalancePaise: 0,
      totalCommissionPaise: 0,
      todayPayInPaise: 0,
      todayPayoutPaise: 0,
      tier: "SILVER",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Toggle panelActive
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      panelActive: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Update balance fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      availableBalancePaise: 500000,
      totalCommissionPaise: 9000,
      todayPayInPaise: 500000,
      todayPayoutPaise: 0,
      tier: "GOLD",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable agentCode edit
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      agentCode: "PP-0001",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      panelActive: true,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      panelActive: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Listing users collection is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("PanelOrder: owner creates, transitions PENDING -> SUCCESS once, and terminal status is locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Create PENDING PAYIN order (omits null optional accountId/note, no id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      orderType: "PAYIN",
      channel: "UPI_QR",
      amountPaise: 250000,
      commissionPaise: 4500,
      status: "PENDING",
      referenceUtr: "UTR418902331",
      counterparty: "Aarav Traders",
      note: "UPI QR receipt",
      createdAt: past,
      updatedAt: past,
    })
  );

  // List own orders succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Cross-user read/list fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Transition PENDING -> SUCCESS succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      status: "SUCCESS",
      referenceUtr: "UTR418902331",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: updating SUCCESS -> FAILED must FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      status: "FAILED",
      referenceUtr: "UTR418902331",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject writing extra "id" field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_2").set({
      id: "ord_2",
      userId: ALICE_UID,
      orderType: "PAYIN",
      channel: "UPI_ID",
      amountPaise: 10000,
      commissionPaise: 180,
      status: "PENDING",
      referenceUtr: "UTR999111222",
      counterparty: "Test",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("SettlementAccount: owner creates, updates primaryAccount, deletes; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("accounts").doc("acc_1").set({
      userId: ALICE_UID,
      accountType: "UPI",
      holderName: "Rabi Mahato",
      identifier: "rabi@okicici",
      ifscOrProvider: "ICICI UPI",
      primaryAccount: true,
      verified: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("accounts").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("accounts").doc("acc_1").update({
      primaryAccount: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("accounts").doc("acc_1").delete()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("accounts").doc("acc_1").delete()
  );
});
