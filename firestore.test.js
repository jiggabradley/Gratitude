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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users cannot read or write entries, intentions, or preferences", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/entries`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/intentions`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/settings/preferences`).get()
  );
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/entries/2026-12-18`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-18",
      mood: "Grateful",
      gratitudeOne: "Morning coffee",
      gratitudeTwo: "",
      gratitudeThree: "",
      reflectionNote: "",
      promptUsed: "",
      energyScore: 4,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, list, and partially update GratitudeEntry; rejects invalid payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/entries`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/entries/2026-12-18`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-18",
      mood: "Grateful",
      gratitudeOne: "Quiet morning walk",
      gratitudeTwo: "Supportive friend",
      gratitudeThree: "Warm tea",
      reflectionNote: "Feeling grounded today.",
      promptUsed: "What small kindness comforted you today?",
      energyScore: 4,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/entries/2026-12-18`).update({
      mood: "Radiant",
      gratitudeOne: "Quiet morning walk in the sun",
      gratitudeTwo: "Supportive friend",
      gratitudeThree: "Warm tea",
      reflectionNote: "Feeling deeply grounded.",
      promptUsed: "What small kindness comforted you today?",
      energyScore: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/entries/2026-12-18`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` field in create payload
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/entries/2026-12-19`).set({
      id: "2026-12-19",
      userId: ALICE_UID,
      dateKey: "2026-12-19",
      mood: "Calm",
      gratitudeOne: "Rain",
      gratitudeTwo: "",
      gratitudeThree: "",
      reflectionNote: "",
      promptUsed: "",
      energyScore: 3,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/entries/2026-12-20`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-20",
      mood: "Calm",
      gratitudeOne: "Rain",
      gratitudeTwo: "",
      gratitudeThree: "",
      reflectionNote: "",
      promptUsed: "",
      energyScore: 3,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, toggle, and delete DailyIntention; cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/intentions/int_1`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-18",
      title: "10 minutes of mindful breathing",
      timeSlot: "Morning",
      category: "Mindfulness",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/intentions/int_1`).update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read, update, or delete Alice's intention
  await assertFails(bobDb.doc(`users/${ALICE_UID}/intentions/int_1`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/intentions/int_1`).update({
      completed: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/intentions/int_1`).delete());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/intentions/int_1`).delete()
  );
});

test("Subscription preferences enforce exclusive Plus themes only for paid subscribers", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Free user CANNOT select an exclusive Plus theme
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/settings/preferences`).set({
      userId: ALICE_UID,
      planTier: "FREE",
      subscriptionStatus: "FREE",
      selectedThemeId: "golden_hour",
      autoRenew: false,
      billingCycleNote: "Free plan",
      dailyReminderLabel: "08:30 AM",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Free user CAN select morning_linen
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/settings/preferences`).set({
      userId: ALICE_UID,
      planTier: "FREE",
      subscriptionStatus: "FREE",
      selectedThemeId: "morning_linen",
      autoRenew: false,
      billingCycleNote: "Basic planner & Morning Linen theme included",
      dailyReminderLabel: "08:30 AM",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Upgrading to PLUS_YEARLY unlocks exclusive themes
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/settings/preferences`).update({
      planTier: "PLUS_YEARLY",
      subscriptionStatus: "ACTIVE",
      selectedThemeId: "midnight_indigo",
      autoRenew: true,
      billingCycleNote: "Renews annually ($35.99/yr)",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Downgrading to FREE while keeping exclusive theme is rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/settings/preferences`).update({
      planTier: "FREE",
      subscriptionStatus: "FREE",
      autoRenew: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Downgrading to FREE with morning_linen succeeds
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/settings/preferences`).update({
      planTier: "FREE",
      subscriptionStatus: "FREE",
      selectedThemeId: "morning_linen",
      autoRenew: false,
      billingCycleNote: "Basic planner & Morning Linen theme included",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
