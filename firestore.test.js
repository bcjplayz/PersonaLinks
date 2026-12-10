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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("social_links").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("social_stats").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("social_links").doc("link_1").set({
      userId: ALICE_UID,
      name: "Junpei",
      role: "Classmate",
      arcana: "Magician",
      rank: 1,
      description: "Friend",
      latestEventNote: "Formed bond",
      reversed: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create, list, update, and delete social_links; invalid fields & ghost keys fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const linksRef = aliceDb.collection("users").doc(ALICE_UID).collection("social_links");

  // List empty subcollection succeeds
  await assertSucceeds(linksRef.get());

  // Valid create (no @DocumentId `id` field)
  await assertSucceeds(
    linksRef.doc("link_1").set({
      userId: ALICE_UID,
      name: "Yukari Takeba",
      role: "SEES Member",
      arcana: "Lovers",
      rank: 1,
      description: "Archery club member",
      latestEventNote: "You formed the Lovers bond with Yukari Takeba.",
      reversed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial rank-up update
  await assertSucceeds(
    linksRef.doc("link_1").update({
      rank: 2,
      latestEventNote: "Talked after practice",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid manual reverse / reconcile partial update
  await assertSucceeds(
    linksRef.doc("link_1").update({
      reversed: true,
      latestEventNote: "A rift formed in the Lovers bond.",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    linksRef.doc("link_1").update({
      reversed: false,
      latestEventNote: "You reconciled the Lovers bond.",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject non-boolean reversed field
  await assertFails(
    linksRef.doc("link_1").update({
      reversed: "yes",
      latestEventNote: "Invalid",
      updatedAt: new Date(Date.now() - 750),
    })
  );

  // Reject ghost `id` field on create
  await assertFails(
    linksRef.doc("link_ghost").set({
      id: "link_ghost",
      userId: ALICE_UID,
      name: "Akihiko",
      role: "Boxing Captain",
      arcana: "Emperor",
      rank: 1,
      description: "",
      latestEventNote: "",
      reversed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject rank > 10 or rank < 1
  await assertFails(
    linksRef.doc("link_1").update({
      rank: 11,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    linksRef.doc("link_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    linksRef.doc("link_future").set({
      userId: ALICE_UID,
      name: "Mitsuru",
      role: "Student Council",
      arcana: "Empress",
      rank: 1,
      description: "",
      latestEventNote: "",
      reversed: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(linksRef.doc("link_1").delete());
});

test("Cross-user isolation prevents Bob from reading or modifying Alice data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const past = new Date(Date.now() - 10000);
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      theme: "p3",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("social_links").doc("alice_link").set({
      userId: ALICE_UID,
      name: "Aigis",
      role: "SEES",
      arcana: "Aeon",
      rank: 5,
      description: "Android",
      latestEventNote: "Walked together",
      reversed: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("social_links").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("social_links").doc("alice_link").update({
      rank: 10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can manage user settings and social_stats with strict bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      theme: "p3",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      theme: "p5",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid theme
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      theme: "p6",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const statRef = aliceDb.collection("users").doc(ALICE_UID).collection("social_stats").doc("p3_Courage");
  await assertSucceeds(
    statRef.set({
      userId: ALICE_UID,
      themeKey: "p3",
      statName: "Courage",
      rank: 1,
      points: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    statRef.update({
      rank: 2,
      points: 14,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    statRef.update({
      rank: 5,
      points: 42,
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Reject out-of-range points
  await assertFails(
    statRef.update({
      rank: 5,
      points: 251,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject out-of-range rank
  await assertFails(
    statRef.update({
      rank: 9,
      points: 0,
      updatedAt: new Date(Date.now() - 700),
    })
  );
});

test("Owner can manage stat_tasks with strict bounds and cross-user isolation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("stat_tasks").get());

  const tasksRef = aliceDb.collection("users").doc(ALICE_UID).collection("stat_tasks");
  await assertSucceeds(tasksRef.get());

  await assertSucceeds(
    tasksRef.doc("task_study").set({
      userId: ALICE_UID,
      themeKey: "p3",
      title: "Studying",
      statNames: ["Academics", "Charm"],
      pointsPerCompletion: 2,
      repeatable: true,
      completionCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid completionCount increment
  await assertSucceeds(
    tasksRef.doc("task_study").update({
      completionCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost `id` field
  await assertFails(
    tasksRef.doc("task_ghost").set({
      id: "task_ghost",
      userId: ALICE_UID,
      themeKey: "p3",
      title: "Coffee Shop",
      statNames: ["Courage"],
      pointsPerCompletion: 1,
      repeatable: false,
      completionCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject empty statNames or pointsPerCompletion > 3
  await assertFails(
    tasksRef.doc("task_bad_stats").set({
      userId: ALICE_UID,
      themeKey: "p3",
      title: "Empty stats",
      statNames: [],
      pointsPerCompletion: 1,
      repeatable: true,
      completionCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    tasksRef.doc("task_bad_pts").set({
      userId: ALICE_UID,
      themeKey: "p3",
      title: "Too many pts",
      statNames: ["Courage"],
      pointsPerCompletion: 4,
      repeatable: true,
      completionCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("stat_tasks").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stat_tasks").doc("task_study").delete()
  );

  await assertSucceeds(tasksRef.doc("task_study").delete());
});
