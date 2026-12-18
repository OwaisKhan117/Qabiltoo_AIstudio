const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const AYESHA_UID = "ayesha_uid_01";
const OMAR_UID = "omar_uid_02";
const INTRUDER_UID = "intruder_uid_03";
const ADMIN_UID = "admin_uid_99";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId: uid,
    displayName: "Omar F.",
    initials: "OF",
    age: 29,
    gender: "male",
    city: "Bengaluru",
    country: "India",
    profession: "Climate Data Scientist",
    education: "M.Tech, IISc",
    sectAndPractice: "Sunni • Practicing",
    prayerHabit: "Prays 5 times daily",
    nikahTimeline: "Within 6 months",
    openToRelocate: true,
    waliRelation: "Elder Brother",
    waliActive: false,
    tier: "BLUE",
    trustScore: 75,
    bio: "I research climate data and value family conversations rooted in deen.",
    familySummary: "Grounded family from Mysuru.",
    active: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("profiles").where("active", "==", true).get());
  await assertFails(unauthDb.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID)));
});

test("Profiles: owner creates BLUE profile, updates personal bio, but cannot self-upgrade to GOLD", async () => {
  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  await assertSucceeds(omarDb.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID)));

  // Reject self-granting GOLD on create
  const ayeshaDb = testEnv.authenticatedContext(AYESHA_UID).firestore();
  await assertFails(
    ayeshaDb.collection("profiles").doc(AYESHA_UID).set(validProfilePayload(AYESHA_UID, { tier: "GOLD", trustScore: 99 }))
  );

  // Allow owner editing bio
  await assertSucceeds(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      bio: "Updated bio focused on climate research and nikah.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject owner self-escalating tier or trustScore
  await assertFails(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      tier: "GOLD",
      trustScore: 98,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Allow valid createdBy enum values and reject invalid values
  await assertSucceeds(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      createdBy: "PARENT",
      onBehalfOf: "family",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      createdBy: "INVALID_ROLE",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("PII Split Collection: owner reads/writes private contact; other members are denied", async () => {
  const now = new Date(Date.now() - 2000);
  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();

  await assertSucceeds(
    omarDb.collection("users").doc(OMAR_UID).collection("private").doc("contact").set({
      userId: OMAR_UID,
      email: "omar@example.com",
      phone: "+91 98204 51109",
      includeWaliFromStart: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(omarDb.collection("users").doc(OMAR_UID).collection("private").doc("contact").get());
  await assertFails(intruderDb.collection("users").doc(OMAR_UID).collection("private").doc("contact").get());
});

test("Proposals & Atomic Mutual Matches: recipient accepts proposal and opens chat; third party blocked", async () => {
  const now = new Date(Date.now() - 3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID));
    await db.collection("profiles").doc(AYESHA_UID).set(validProfilePayload(AYESHA_UID, { displayName: "Ayesha S.", initials: "AS" }));
  });

  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const ayeshaDb = testEnv.authenticatedContext(AYESHA_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();

  // Omar sends proposal to Ayesha
  await assertSucceeds(
    omarDb.collection("proposals").doc("prop_1").set({
      senderUid: OMAR_UID,
      recipientUid: AYESHA_UID,
      participantUids: [OMAR_UID, AYESHA_UID],
      message: "Assalamu Alaikum, our families share similar values.",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped participant query succeeds; unfiltered query fails
  await assertSucceeds(ayeshaDb.collection("proposals").where("participantUids", "array-contains", AYESHA_UID).get());
  await assertFails(intruderDb.collection("proposals").get());
  await assertFails(intruderDb.collection("proposals").doc("prop_1").get());

  // Forging a match without accepting the proposal must fail
  await assertFails(
    omarDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`).set({
      proposalId: "prop_1",
      participantUids: [AYESHA_UID, OMAR_UID],
      waliChaperoneEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Atomic batch by recipient accepting proposal + creating match succeeds
  const batch = ayeshaDb.batch();
  batch.update(ayeshaDb.collection("proposals").doc("prop_1"), {
    status: "ACCEPTED",
    updatedAt: new Date(Date.now() - 1000),
  });
  batch.set(ayeshaDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`), {
    proposalId: "prop_1",
    participantUids: [AYESHA_UID, OMAR_UID],
    waliChaperoneEnabled: true,
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertSucceeds(batch.commit());

  // Matched participant can send halal chat message; intruder cannot read or send
  await assertSucceeds(
    omarDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`).collection("messages").doc("msg_1").set({
      senderUid: OMAR_UID,
      senderName: "Omar F.",
      participantUids: [AYESHA_UID, OMAR_UID],
      text: "Wa Alaikum Assalam!",
      waliVisible: true,
      createdAt: new Date(Date.now() - 500),
    })
  );
  // Intruder cannot read msg_1, run an unfiltered list, or send a message into Omar & Ayesha's chat
  await assertFails(
    intruderDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    intruderDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`).collection("messages").get()
  );
  await assertFails(
    intruderDb.collection("matches").doc(`${AYESHA_UID}_${OMAR_UID}`).collection("messages").doc("msg_bad").set({
      senderUid: INTRUDER_UID,
      senderName: "Intruder",
      participantUids: [AYESHA_UID, OMAR_UID],
      text: "Unauthorized",
      waliVisible: true,
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Admin RBAC: email spoofing without email_verified fails; Console /admins doc approves verification", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("admins").doc(ADMIN_UID).set({ role: "admin" });
    await db.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID));
    await db.collection("verificationRequests").doc("vr_1").set({
      userId: OMAR_UID,
      memberName: "Omar F.",
      city: "Bengaluru",
      documentType: "Government ID + Selfie",
      waliContactStatus: "Brother confirmed",
      targetTier: "GOLD",
      decision: "PENDING",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Spoofed unverified email cannot approve
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: "mohdowaiskhan15@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofedDb.collection("verificationRequests").doc("vr_1").update({
      decision: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Genuine Console admin approves verification and upgrades profile
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const batch = adminDb.batch();
  batch.update(adminDb.collection("verificationRequests").doc("vr_1"), {
    decision: "APPROVED",
    updatedAt: new Date(Date.now() - 500),
  });
  batch.update(adminDb.collection("profiles").doc(OMAR_UID), {
    tier: "GOLD",
    trustScore: 95,
    waliActive: true,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch.commit());
});

test("Family Details & Multi-Photo Gallery: owner updates family details & up to 3 photos; >3 photos rejected", async () => {
  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  await assertSucceeds(omarDb.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID)));

  await assertSucceeds(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      fatherName: "Haji Kareem F.",
      motherName: "Zainab Begum",
      brothersCount: 2,
      sistersCount: 1,
      fatherOccupation: "Business",
      photoGallery: ["data:image/jpeg;base64,AAA", "data:image/jpeg;base64,BBB"],
      photoPrivacy: "mutual_or_approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject more than 3 photos
  await assertFails(
    omarDb.collection("profiles").doc(OMAR_UID).update({
      photoGallery: ["p1", "p2", "p3", "p4"],
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Photo Requests: requester sends, target accepts/declines, intruder denied", async () => {
  const now = new Date(Date.now() - 2000);
  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const ayeshaDb = testEnv.authenticatedContext(AYESHA_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();

  await assertSucceeds(
    omarDb.collection("photoRequests").doc("pr_1").set({
      requesterUid: OMAR_UID,
      requesterName: "Omar F.",
      targetUid: AYESHA_UID,
      targetName: "Ayesha S.",
      participantUids: [OMAR_UID, AYESHA_UID],
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(ayeshaDb.collection("photoRequests").where("participantUids", "array-contains", AYESHA_UID).get());
  await assertFails(intruderDb.collection("photoRequests").doc("pr_1").get());
  await assertFails(intruderDb.collection("photoRequests").get());

  // Requester cannot self-accept
  await assertFails(
    omarDb.collection("photoRequests").doc("pr_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Target accepts photo request
  await assertSucceeds(
    ayeshaDb.collection("photoRequests").doc("pr_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Unlimited Leads: member logs own visit/interest/purchase; cannot list all or edit followUpStatus; Admin lists & updates follow-up", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ role: "admin" });
  });

  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  // Omar logs visiting Unlimited Plans
  await assertSucceeds(
    omarDb.collection("unlimitedLeads").doc(`lead_${OMAR_UID}`).set({
      userId: OMAR_UID,
      profileId: OMAR_UID,
      memberName: "Omar F.",
      mobileNumber: "+91 98204 51109",
      email: "omar@example.com",
      stage: "VISITOR",
      followUpStatus: "PENDING",
      activityAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Omar updates own lead to INTERESTED when clicking Platinum Plan
  await assertSucceeds(
    omarDb.collection("unlimitedLeads").doc(`lead_${OMAR_UID}`).update({
      stage: "INTERESTED",
      planId: "platinum",
      planName: "Platinum Plan",
      planPriceInr: 1999,
      activityAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Omar cannot tamper with admin followUpStatus
  await assertFails(
    omarDb.collection("unlimitedLeads").doc(`lead_${OMAR_UID}`).update({
      followUpStatus: "CONVERTED",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Non-admin cannot list all leads or read another member's lead
  await assertFails(intruderDb.collection("unlimitedLeads").get());
  await assertFails(intruderDb.collection("unlimitedLeads").doc(`lead_${OMAR_UID}`).get());

  // Admin can list all leads and update follow-up status
  await assertSucceeds(adminDb.collection("unlimitedLeads").get());
  await assertSucceeds(
    adminDb.collection("unlimitedLeads").doc(`lead_${OMAR_UID}`).update({
      followUpStatus: "CONTACTED",
      followUpNotes: "Called member; interested in 6-month Platinum plan.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Server Opposite-Gender Enforcement: Groom can only query Brides; Bride can only query Grooms; unfiltered list denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("profiles").doc(OMAR_UID).set(validProfilePayload(OMAR_UID, { gender: "male" }));
    await db.collection("profiles").doc(AYESHA_UID).set(
      validProfilePayload(AYESHA_UID, { displayName: "Ayesha S.", initials: "AS", gender: "female" })
    );
    await db.collection("profiles").doc(INTRUDER_UID).set(
      validProfilePayload(INTRUDER_UID, { displayName: "Tariq N.", initials: "TN", gender: "male" })
    );
  });

  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const ayeshaDb = testEnv.authenticatedContext(AYESHA_UID).firestore();

  // Groom querying Brides succeeds
  await assertSucceeds(
    omarDb.collection("profiles").where("active", "==", true).where("gender", "==", "female").get()
  );
  // Groom tampering query params to list Grooms or unfiltered profiles is denied server-side
  await assertFails(
    omarDb.collection("profiles").where("active", "==", true).where("gender", "==", "male").get()
  );
  await assertFails(
    omarDb.collection("profiles").where("active", "==", true).get()
  );
  await assertFails(omarDb.collection("profiles").doc(INTRUDER_UID).get());

  // Bride querying Grooms succeeds, querying Brides fails
  await assertSucceeds(
    ayeshaDb.collection("profiles").where("active", "==", true).where("gender", "==", "male").get()
  );
  await assertFails(
    ayeshaDb.collection("profiles").where("active", "==", true).where("gender", "==", "female").get()
  );
});

test("Blocked Profiles & Password Security Hash: owner-only enforcement and plaintext password rejection", async () => {
  const now = new Date(Date.now() - 2000);
  const omarDb = testEnv.authenticatedContext(OMAR_UID).firestore();
  const intruderDb = testEnv.authenticatedContext(INTRUDER_UID).firestore();

  // Owner can block another profile; cannot block self; intruder cannot read
  await assertSucceeds(
    omarDb.collection("users").doc(OMAR_UID).collection("blocked").doc(AYESHA_UID).set({
      blockedUid: AYESHA_UID,
      displayName: "Ayesha S.",
      createdAt: now,
    })
  );
  await assertFails(
    omarDb.collection("users").doc(OMAR_UID).collection("blocked").doc(OMAR_UID).set({
      blockedUid: OMAR_UID,
      displayName: "Omar F.",
      createdAt: now,
    })
  );
  await assertFails(
    intruderDb.collection("users").doc(OMAR_UID).collection("blocked").get()
  );

  // Password hash accepts salted PBKDF2 format; rejects plaintext strings
  await assertSucceeds(
    omarDb.collection("users").doc(OMAR_UID).collection("private").doc("security").set({
      userId: OMAR_UID,
      hash: "$pbkdf2-sha256$120000$0123456789abcdef0123456789abcdef$abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
      algorithm: "PBKDF2WithHmacSHA256",
      updatedAt: now,
    })
  );
  await assertFails(
    omarDb.collection("users").doc(OMAR_UID).collection("private").doc("security").set({
      userId: OMAR_UID,
      hash: "MyPlaintextPassword123!",
      algorithm: "plaintext",
      updatedAt: now,
    })
  );
  await assertFails(
    intruderDb.collection("users").doc(OMAR_UID).collection("private").doc("security").get()
  );
});


