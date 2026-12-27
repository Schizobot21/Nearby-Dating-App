const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfilePayload(uid, ts) {
  return {
    userId: uid,
    username: "cyber_alice",
    displayName: "Alice",
    age: 26,
    headline: "Neon nights & synth",
    bio: "Exploring Nearby",
    genderIdentity: "Woman",
    sexualOrientation: "Everyone",
    zipCode: "94107",
    height: "5'6\"",
    bodyType: "Average",
    eyeColor: "Brown",
    race: "Mixed",
    interests: ["Synthwave", "Coffee walks"],
    vipActive: false,
    vipTier: "NONE",
    onlyVisibleToVip: false,
    termsAccepted: true,
    termsVersion: "1.0",
    analyticsOptIn: false,
    crashDiagnosticsOptIn: true,
    locationOptIn: false,
    createdAt: ts,
    updatedAt: ts,
  };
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("live_directory").where("privateStream", "==", false).get());
  await assertFails(unauthDb.collection("safety_reports").doc("rep_1").set({
    reporterUid: ALICE_UID,
    targetProfileId: "demo_maya",
    reason: "Spam",
    createdAt: ts,
  }));
});

test("User profile: owner create, partial update, cross-user deny, ghost field deny", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid owner create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfilePayload(ALICE_UID, created))
  );

  // Valid partial update (VIP upgrade & visibility toggle)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vipActive: true,
      vipTier: "ANNUAL",
      onlyVisibleToVip: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      headline: "Future hack",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({
    displayName: "Hijacked",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Reject underage user
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validUserProfilePayload(BOB_UID, created),
      age: 17,
    })
  );
});

test("Consent audit records: create valid, immutable update denied, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("consents").doc("c_1").set({
      userId: ALICE_UID,
      termsVersion: "1.0",
      privacyVersion: "1.0",
      acceptedAdult: true,
      acceptedTerms: true,
      analyticsOptIn: false,
      crashDiagnosticsOptIn: true,
      createdAt: ts,
    })
  );

  // Must accept terms
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("consents").doc("c_2").set({
      userId: ALICE_UID,
      termsVersion: "1.0",
      privacyVersion: "1.0",
      acceptedAdult: true,
      acceptedTerms: false,
      analyticsOptIn: false,
      crashDiagnosticsOptIn: true,
      createdAt: ts,
    })
  );

  // Cannot mutate audit record
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("consents").doc("c_1").update({
      acceptedTerms: false,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("consents").doc("c_1").get());
});

test("Private messages with optional image URI: owner CRUD, cross-user deny", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_1").set({
      userId: ALICE_UID,
      profileId: "demo_maya",
      fromUser: true,
      content: "Check out this neon photo!",
      imageUri: "content://media/picker/123",
      readFlag: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_1").update({
      readFlag: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("messages").doc("msg_1").update({
      content: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("messages").get());
});

test("Live directory: public readable by all, private readable ONLY by host or invited viewers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Public stream
  await assertSucceeds(
    aliceDb.collection("live_directory").doc("stream_pub").set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      title: "Public Chill Stream",
      category: "Chill Chat",
      privateStream: false,
      allowedViewerIds: [],
      liveActive: true,
      viewerCount: 5,
      peakViewers: 10,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Private stream inviting ONLY Bob
  await assertSucceeds(
    aliceDb.collection("live_directory").doc("stream_priv").set({
      hostUid: ALICE_UID,
      hostName: "Alice",
      title: "VIP Private Hang",
      category: "Q&A",
      privateStream: true,
      allowedViewerIds: [BOB_UID],
      liveActive: true,
      viewerCount: 1,
      peakViewers: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob can read both public and invited private
  await assertSucceeds(bobDb.collection("live_directory").doc("stream_pub").get());
  await assertSucceeds(bobDb.collection("live_directory").doc("stream_priv").get());
  await assertSucceeds(bobDb.collection("live_directory").where("privateStream", "==", false).get());
  await assertSucceeds(bobDb.collection("live_directory").where("allowedViewerIds", "array-contains", BOB_UID).get());

  // Charlie cannot read Alice's private stream
  await assertFails(charlieDb.collection("live_directory").doc("stream_priv").get());

  // Unfiltered list must fail because private docs exist
  await assertFails(charlieDb.collection("live_directory").get());

  // Non-host cannot modify stream
  await assertFails(bobDb.collection("live_directory").doc("stream_pub").update({
    viewerCount: 999,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Safety reports: reporter can create & read own, cannot update/delete or read others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("safety_reports").doc("rep_1").set({
      reporterUid: ALICE_UID,
      targetProfileId: "demo_devon",
      reason: "Harassment",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("safety_reports").where("reporterUid", "==", ALICE_UID).get()
  );

  await assertFails(bobDb.collection("safety_reports").doc("rep_1").get());
  await assertFails(aliceDb.collection("safety_reports").doc("rep_1").delete());
});

test("Monetization: wallet, immutable transactions, subscriptions, $50 min payout & creator settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  // Wallet: valid owner write, negative balance rejected, cross-user denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("primary").set({
      userId: ALICE_UID,
      coinBalance: 1500,
      lifetimeCoinsPurchased: 2200,
      lifetimeCoinsSpent: 700,
      pendingCreatorCents: 6840,
      lifetimeCreatorCents: 14840,
      totalPaidOutCents: 8000,
      giftEarningsCents: 7140,
      subscriptionEarningsCents: 5600,
      privateShowEarningsCents: 2100,
      referralInvitesCount: 7,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("primary").update({
      coinBalance: -10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wallet").doc("primary").get());

  // Transactions: owner create valid, immutable update denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      txType: "GIFT_SENT",
      title: "Sent Neon Rose",
      counterpartyName: "Maya",
      targetId: "live_maya",
      coinDelta: -10,
      grossCents: 10,
      creatorShareCents: 7,
      platformShareCents: 3,
      txStatus: "COMPLETED",
      giftId: "rose",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      coinDelta: 9999,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").get());

  // Subscriptions: price range $4.99 - $49.99 enforced
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("demo_maya").set({
      userId: ALICE_UID,
      creatorId: "demo_maya",
      creatorName: "Maya",
      creatorHandle: "@maya_clay",
      monthlyPriceCents: 999,
      subActive: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("demo_devon").set({
      userId: ALICE_UID,
      creatorId: "demo_devon",
      creatorName: "Devon",
      creatorHandle: "@devon35mm",
      monthlyPriceCents: 199,
      subActive: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Payouts: minimum $50.00 (5000 cents) enforced and immutable once created
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payouts").doc("pay_1").set({
      userId: ALICE_UID,
      amountCents: 5000,
      destinationLabel: "Bank Transfer (masked)",
      payoutStatus: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payouts").doc("pay_low").set({
      userId: ALICE_UID,
      amountCents: 2500,
      destinationLabel: "Bank Transfer (masked)",
      payoutStatus: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payouts").doc("pay_1").update({
      payoutStatus: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Creator settings: owner write & cross-user deny
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("creator_settings").doc("primary").set({
      userId: ALICE_UID,
      monthlySubPriceCents: 1499,
      privateShowRateCoins: 500,
      privateShowsEnabled: true,
      subscriberOnlyLivesEnabled: true,
      referralCode: "cyber_alice",
      payoutMethodLabel: "Bank Transfer (masked)",
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("creator_settings").doc("primary").get());
});

