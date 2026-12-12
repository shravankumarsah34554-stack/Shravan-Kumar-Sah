const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "shravankumarsah34554@gmail.com";
const USER_UID = "normal_user_001";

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

test("Public read-only access succeeds for unauthenticated users on public collections, writes fail", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("gaming_files").doc("gf_1").set({
      title: "GT Sensitivity Pack",
      description: "Pro HUD & sensitivity config",
      fileUrl: "https://example.com/pack.zip",
      fileSize: "4.2 MB",
      fileType: "ZIP",
      category: "Configs",
      uploadDateLabel: "2026-12-12",
      downloadCount: 0,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("admins").doc("secret_admin").set({
      email: ADMIN_EMAIL,
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("gaming_files").get());
  await assertSucceeds(unauthDb.collection("study_materials").get());
  await assertSucceeds(unauthDb.collection("updates").get());
  await assertSucceeds(unauthDb.collection("notifications").get());
  await assertSucceeds(unauthDb.collection("app_config").doc("main").get());

  // Unauthenticated cannot read admins or write anything
  await assertFails(unauthDb.collection("admins").get());
  await assertFails(
    unauthDb.collection("gaming_files").doc("gf_hack").set({
      title: "Hack",
      description: "Hack",
      fileUrl: "https://example.com/hack.apk",
      fileSize: "1 MB",
      fileType: "APK",
      category: "APKs",
      uploadDateLabel: "2026-12-12",
      downloadCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Normal authenticated non-admin cannot write or escalate to admin", async () => {
  const userDb = testEnv
    .authenticatedContext(USER_UID, { email: "random@example.com", email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    userDb.collection("admins").doc(USER_UID).set({
      email: "random@example.com",
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    userDb.collection("updates").doc("u_1").set({
      title: "Fake update",
      body: "Fake",
      category: "ANNOUNCEMENT",
      priority: "HIGH",
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Spoofed unverified admin email is rejected", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    spoofDb.collection("updates").doc("u_spoof").set({
      title: "Spoof",
      body: "Spoof",
      category: "ANNOUNCEMENT",
      priority: "HIGH",
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Verified admin can create, update, and delete across all content collections", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    adminDb.collection("app_config").doc("main").set({
      youtubeUrl: "https://youtube.com/@gt_fill?si=V0ybaKFLX5H6DE-7",
      telegramUrl: "https://t.me/GT_FILL",
      whatsappChannelUrl: "",
      whatsappGroupUrl: "",
      youtubeLiveUrl: "https://youtube.com/live/demo123",
      youtubeLiveTitle: "GRAND GT Championship Live",
      liveActive: true,
      contactEmail: "support@grandgt.app",
      privacyPolicyText: "Privacy policy text",
      aboutText: "About GRAND GT",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("study_materials").doc("sm_1").set({
      title: "Motion Notes",
      description: "Full chapter summary",
      className: "Class 10",
      subject: "Physics",
      chapter: "Chapter 1: Motion",
      materialType: "NOTES",
      fileUrl: "https://example.com/motion.pdf",
      fileSize: "2.1 MB",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("study_materials").doc("sm_1").update({
      title: "Motion Notes (Updated)",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    adminDb.collection("notifications").doc("n_1").set({
      title: "New Study Notes",
      message: "Motion Notes uploaded",
      type: "NEW_STUDY_MATERIAL",
      targetSection: "STUDY",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Shadow update & @DocumentId rejection
  await assertFails(
    adminDb.collection("gaming_files").doc("gf_shadow").set({
      id: "gf_shadow",
      title: "Shadow",
      description: "Desc",
      fileUrl: "https://example.com/a.apk",
      fileSize: "5 MB",
      fileType: "APK",
      category: "APKs",
      uploadDateLabel: "2026-12-12",
      downloadCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Unsafe URL scheme rejected
  await assertFails(
    adminDb.collection("gaming_files").doc("gf_xss").set({
      title: "Bad URL",
      description: "Desc",
      fileUrl: "javascript:alert(1)",
      fileSize: "5 MB",
      fileType: "APK",
      category: "APKs",
      uploadDateLabel: "2026-12-12",
      downloadCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(adminDb.collection("study_materials").doc("sm_1").delete());
});
