const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "yahyasaidumodibbo@gmail.com";
const STUDENT_A_UID = "student_uid_a";
const STUDENT_B_UID = "student_uid_b";
const SAMPLE_HASH = "a".repeat(64);
const SAMPLE_SALT = "0123456789abcdef0123456789abcdef";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true });
}

function studentContext(uid, email) {
  return testEnv.authenticatedContext(uid, { email, email_verified: true });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("reg_registry").doc("CSC_2024_001").get());
  await assertFails(unauthDb.collection("dept_posts").where("published", "==", true).where("departmentCode", "==", "ENG").get());
  await assertFails(unauthDb.collection("dept_chat").where("published", "==", true).where("departmentCode", "==", "ENG").get());
});

test("Admin can manage custom reg_patterns and student can query active rules", async () => {
  const admDb = adminContext().firestore();
  const stuDb = studentContext(STUDENT_A_UID, "studentA@example.com").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    admDb.collection("reg_patterns").doc("adsu_mubi").set({
      schoolName: "Adamawa State University, Mubi",
      institutionType: "University",
      sampleFormat: "FSS/SOC/24U/0001",
      regexPattern: "^[A-Z]{3}/[A-Z]{3}/\\d{2}[UD]/\\d{4}$",
      notes: "Official modern ADSU format",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(stuDb.collection("reg_patterns").where("active", "==", true).get());
  await assertFails(stuDb.collection("reg_patterns").get());
});

test("Format-verified student registration succeeds when not in official registry", async () => {
  const stuDb = studentContext(STUDENT_A_UID, "studentA@example.com").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    stuDb.collection("students").doc("FSS_SOC_24U_0042").set({
      regNumber: "FSS/SOC/24U/0042",
      regKey: "FSS_SOC_24U_0042",
      fullName: "Musa Adamu",
      departmentCode: "SOC",
      institutionType: "University",
      institutionName: "Adamawa State University, Mubi",
      verificationTier: "FORMAT_VERIFIED",
      level: "100 Level",
      passwordSalt: SAMPLE_SALT,
      passwordHash: SAMPLE_HASH,
      accountStatus: "ACTIVE",
      ownerUid: STUDENT_A_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Department posts, replies, and group chat enforce schema and ownership", async () => {
  const stuA = studentContext(STUDENT_A_UID, "a@example.com").firestore();
  const stuB = studentContext(STUDENT_B_UID, "b@example.com").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    stuA.collection("dept_posts").doc("post_eng_1").set({
      departmentCode: "ENG",
      institutionType: "University",
      category: "DISCUSSION",
      title: "ENG 101 Poetry Notes",
      body: "Does anyone have summary notes for week 3?",
      authorUid: STUDENT_A_UID,
      authorName: "Zainab Yusuf",
      authorRegNumber: "FSS/ENG/24U/0012",
      authorLevel: "100 Level",
      authorVerified: true,
      likeCount: 0,
      replyCount: 0,
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped department query succeeds
  await assertSucceeds(
    stuB.collection("dept_posts").where("published", "==", true).where("departmentCode", "==", "ENG").get()
  );

  // Reply succeeds
  await assertSucceeds(
    stuB.collection("dept_posts").doc("post_eng_1").collection("replies").doc("rep_1").set({
      postId: "post_eng_1",
      departmentCode: "ENG",
      body: "Yes, I will share them in the group chat!",
      authorUid: STUDENT_B_UID,
      authorName: "Fatima Sani",
      authorRegNumber: "FSS/ENG/24U/0019",
      authorVerified: true,
      createdAt: now,
    })
  );

  // Group chat message succeeds
  await assertSucceeds(
    stuB.collection("dept_chat").doc("msg_1").set({
      departmentCode: "ENG",
      text: "Good morning English coursemates!",
      senderUid: STUDENT_B_UID,
      senderName: "Fatima Sani",
      senderRegNumber: "FSS/ENG/24U/0019",
      senderLevel: "100 Level",
      senderVerified: true,
      published: true,
      createdAt: now,
    })
  );

  // Deleting someone else's message fails
  await assertFails(stuA.collection("dept_chat").doc("msg_1").delete());
});

test("Only admin can publish app_config/latest with HTTPS URL and signed-in students can read it", async () => {
  const admDb = adminContext().firestore();
  const stuDb = studentContext(STUDENT_A_UID, "studentA@example.com").firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  const payload = {
    latestVersionCode: 9,
    latestVersionName: "9.0",
    downloadUrl: "https://github.com/saeedrib/STUDENT-SITE-/releases/latest",
    releaseNotes: "Bug fixes and speed improvements",
    forceUpdate: false,
    updatedAt: now,
  };

  // Unauthenticated cannot read or write
  await assertFails(unauthDb.collection("app_config").doc("latest").get());
  await assertFails(unauthDb.collection("app_config").doc("latest").set(payload));

  // Regular student cannot write or list
  await assertFails(stuDb.collection("app_config").doc("latest").set(payload));
  await assertFails(stuDb.collection("app_config").get());

  // Admin cannot publish non-HTTPS link
  await assertFails(
    admDb.collection("app_config").doc("latest").set({
      ...payload,
      downloadUrl: "http://example.com/app.apk",
    })
  );

  // Admin can publish valid HTTPS update config
  await assertSucceeds(admDb.collection("app_config").doc("latest").set(payload));

  // Signed-in student can read app_config/latest
  await assertSucceeds(stuDb.collection("app_config").doc("latest").get());

  // Nobody can delete app_config/latest
  await assertFails(admDb.collection("app_config").doc("latest").delete());
});

