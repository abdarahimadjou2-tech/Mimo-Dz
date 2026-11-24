const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_ali_123";
const TEACHER_UID = "teacher_amina_456";
const OTHER_UID = "student_karim_789";
const ADMIN_EMAIL = "abdarahimadjou10@gmail.com";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("posts").get());
  await assertFails(unauthDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauthDb.collection("rooms").get());
  await assertFails(unauthDb.collection("reports").get());
});

test("User registration, shortId lookup, and profile security bounds", async () => {
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const created = pastDate();

  // Valid student registration
  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      shortId: "DZ-4829",
      firstName: "علي",
      lastName: "بن يوسف",
      role: "STUDENT",
      verifiedTeacher: false,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      level: "3AS",
      stream: "علوم تجريبية",
      cohortKey: "3AS_علوم تجريبية",
      bio: "تلميذ بكالوريا",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // ShortId entry creation
  await assertSucceeds(
    aliDb.collection("short_ids").doc("DZ-4829").set({
      uid: STUDENT_UID,
      shortId: "DZ-4829",
      fullName: "علي بن يوسف",
      role: "STUDENT",
      level: "3AS",
      wilayaName: "16 الجزائر",
      createdAt: created,
    })
  );

  // Reject student self-verifying as teacher or setting non-zero stats
  await assertFails(
    aliDb.collection("users").doc("spoof_uid").set({
      uid: "spoof_uid",
      shortId: "DZ-9999",
      firstName: "محتال",
      lastName: "تجريبي",
      role: "STUDENT",
      verifiedTeacher: true,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      cohortKey: "3AS_علوم تجريبية",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject owner trying to escalate role/verifiedTeacher on update
  await assertFails(
    aliDb.collection("users").doc(STUDENT_UID).update({
      verifiedTeacher: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject owner trying to spoof createdAt
  await assertFails(
    aliDb.collection("users").doc(STUDENT_UID).update({
      bio: "تحديث",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Valid partial bio update succeeds
  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).update({
      bio: "تحضير بكالوريا 2026",
      updatedAt: pastDate(1000),
    })
  );
});

test("Posts, likes, comments, bookmarks, and reports flow", async () => {
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate();

  // Create post without 'id' field (DocumentId pattern)
  await assertSucceeds(
    aliDb.collection("posts").doc("post_1").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-4829",
      authorVerifiedTeacher: false,
      authorSubject: "",
      authorWilaya: "16 الجزائر",
      authorLevel: "3AS",
      authorStream: "علوم تجريبية",
      cohortKey: "3AS_علوم تجريبية",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      content: "هل يمكن شرح درس المتتاليات العددية؟",
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject extra 'id' field on post create
  await assertFails(
    aliDb.collection("posts").doc("post_bad").set({
      id: "post_bad",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-4829",
      authorVerifiedTeacher: false,
      cohortKey: "3AS_علوم تجريبية",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      content: "منشور غير صالح",
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Feed queries aligned with rules
  await assertSucceeds(
    karimDb.collection("posts").where("cohortKey", "==", "3AS_علوم تجريبية").get()
  );
  await assertSucceeds(
    karimDb.collection("posts").where("wilayaCode", "==", 16).get()
  );

  // Karim likes post_1 & increments likesCount by 1
  await assertSucceeds(
    karimDb.collection("post_likes").doc(`post_1_${OTHER_UID}`).set({
      postId: "post_1",
      userId: OTHER_UID,
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    karimDb.collection("posts").doc("post_1").update({
      likesCount: 1,
    })
  );

  // Reject arbitrary jump in likesCount (+5)
  await assertFails(
    karimDb.collection("posts").doc("post_1").update({
      likesCount: 6,
    })
  );

  // Karim cannot edit Ali's post content
  await assertFails(
    karimDb.collection("posts").doc("post_1").update({
      content: "تعديل مخترق",
      updatedAt: pastDate(1000),
    })
  );

  // Karim bookmarks post_1 under his own subcollection, cannot access Ali's bookmarks
  await assertSucceeds(
    karimDb.collection("users").doc(OTHER_UID).collection("bookmarks").doc("post_1").set({
      postId: "post_1",
      userId: OTHER_UID,
      createdAt: pastDate(1000),
    })
  );
  await assertFails(
    karimDb.collection("users").doc(STUDENT_UID).collection("bookmarks").get()
  );

  // Karim submits a report on post_1
  await assertSucceeds(
    karimDb.collection("reports").doc("rep_1").set({
      reporterId: OTHER_UID,
      reporterName: "كريم",
      targetType: "POST",
      targetId: "post_1",
      parentId: "",
      targetAuthorId: STUDENT_UID,
      targetAuthorName: "علي بن يوسف",
      targetContentPreview: "هل يمكن شرح درس المتتاليات العددية؟",
      reason: "معلومات دراسية خاطئة",
      details: "",
      status: "PENDING",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});

test("Private Teacher Rooms & General Cohort Chat isolation", async () => {
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate();

  // Seed teacher & student profiles
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(TEACHER_UID).set({
      uid: TEACHER_UID,
      shortId: "DZ-1001",
      firstName: "أمينة",
      lastName: "أستاذة",
      role: "TEACHER",
      verifiedTeacher: true,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      cycle: "ثانوي",
      subject: "رياضيات",
      cohortKey: "TEACHER_رياضيات",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      shortId: "DZ-4829",
      firstName: "علي",
      lastName: "بن يوسف",
      role: "STUDENT",
      verifiedTeacher: false,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      level: "3AS",
      stream: "علوم تجريبية",
      cohortKey: "3AS_علوم تجريبية",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  // Student cannot create a teacher room
  await assertFails(
    aliDb.collection("rooms").doc("room_fail").set({
      title: "غرفة غير مصرحة",
      subject: "رياضيات",
      teacherId: STUDENT_UID,
      teacherName: "علي",
      memberIds: [STUDENT_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Teacher creates room
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_math").set({
      title: "مراجعة الدوال الأسية",
      subject: "رياضيات",
      description: "تحضير البكالوريا",
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Teacher adds Ali to room_math
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_math").update({
      memberIds: [TEACHER_UID, STUDENT_UID],
      updatedAt: pastDate(1000),
    })
  );

  // Non-member Karim cannot read room_math or list rooms he's not in
  await assertFails(karimDb.collection("rooms").doc("room_math").get());
  await assertFails(karimDb.collection("rooms").get());

  // Ali (member) can query his rooms
  await assertSucceeds(
    aliDb.collection("rooms").where("memberIds", "array-contains", STUDENT_UID).get()
  );

  // General cohort chat message
  await assertSucceeds(
    aliDb
      .collection("cohort_chats")
      .doc("3AS_SCI")
      .collection("messages")
      .doc("msg_1")
      .set({
        cohortId: "3AS_SCI",
        authorId: STUDENT_UID,
        authorName: "علي بن يوسف",
        authorVerifiedTeacher: false,
        authorWilaya: "16 الجزائر",
        content: "بالتوفيق للجميع في المراجعة!",
        createdAt: pastDate(1000),
      })
  );

  await assertSucceeds(
    karimDb
      .collection("cohort_chats")
      .doc("3AS_SCI")
      .collection("messages")
      .where("cohortId", "==", "3AS_SCI")
      .get()
  );
});

test("Admin security: email_verified spoofing rejected, verified admin allowed", async () => {
  const created = pastDate();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("reports").doc("rep_admin").set({
      reporterId: STUDENT_UID,
      reporterName: "علي",
      targetType: "POST",
      targetId: "post_1",
      targetAuthorId: OTHER_UID,
      targetContentPreview: "محتوى مخالف",
      reason: "شتم أو إساءة لفظية",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    });
  });

  // Spoofed unverified email token must fail
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_admin", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofAdminDb.collection("reports").get());
  await assertFails(
    spoofAdminDb.collection("reports").doc("rep_admin").update({
      status: "RESOLVED",
      updatedAt: pastDate(1000),
    })
  );

  // Verified admin succeeds
  const realAdminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(realAdminDb.collection("reports").get());
  await assertSucceeds(
    realAdminDb.collection("reports").doc("rep_admin").update({
      status: "RESOLVED",
      updatedAt: pastDate(1000),
    })
  );
});
