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

async function seedUsers() {
  const created = pastDate();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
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
      cohortKey: "3AS_SCI",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(OTHER_UID).set({
      uid: OTHER_UID,
      shortId: "DZ-7721",
      firstName: "كريم",
      lastName: "مراد",
      role: "STUDENT",
      verifiedTeacher: false,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      level: "3AS",
      stream: "علوم تجريبية",
      cohortKey: "3AS_SCI",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    });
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
      cohortKey: "3AS_SCI",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    });
  });
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("posts").get());
  await assertFails(unauthDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauthDb.collection("rooms").get());
  await assertFails(unauthDb.collection("reports").get());
});

test("User registration, shortId lookup, right to erasure, and profile security bounds", async () => {
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const created = pastDate();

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
      cohortKey: "3AS_SCI",
      bio: "تلميذ بكالوريا",
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    })
  );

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

  await assertFails(
    aliDb.collection("users").doc(STUDENT_UID).update({
      verifiedTeacher: true,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).update({
      bio: "تحضير بكالوريا 2026",
      updatedAt: pastDate(1000),
    })
  );

  // Right to erasure (Algerian Law 18-07)
  await assertSucceeds(aliDb.collection("short_ids").doc("DZ-4829").delete());
  await assertSucceeds(aliDb.collection("users").doc(STUDENT_UID).delete());
});

test("Posts, atomic likes, edit post, bookmarks, and reports flow", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate();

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
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      title: "ملخص المتتاليات العددية",
      postType: "ملخص",
      content: "هل يمكن شرح درس المتتاليات العددية؟",
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Author edits own post
  await assertSucceeds(
    aliDb.collection("posts").doc("post_1").update({
      title: "ملخص المتتاليات الحسابية",
      postType: "درس",
      content: "هل يمكن شرح درس المتتاليات الحسابية؟",
      subjectTag: "رياضيات",
      cohortKey: "2AS_MATH",
      updatedAt: pastDate(1000),
    })
  );

  // Standalone likesCount increment WITHOUT creating post_likes doc MUST FAIL (atomicity)
  await assertFails(
    karimDb.collection("posts").doc("post_1").update({
      likesCount: 1,
    })
  );

  // Atomic batch creating post_likes + incrementing likesCount SUCCEEDS
  const likeBatch = karimDb.batch();
  likeBatch.set(karimDb.collection("post_likes").doc(`post_1_${OTHER_UID}`), {
    postId: "post_1",
    userId: OTHER_UID,
    createdAt: pastDate(1000),
  });
  likeBatch.update(karimDb.collection("posts").doc("post_1"), {
    likesCount: 1,
  });
  await assertSucceeds(likeBatch.commit());

  // Karim cannot edit Ali's post
  await assertFails(
    karimDb.collection("posts").doc("post_1").update({
      content: "تعديل مخترق",
      updatedAt: pastDate(1000),
    })
  );

  // Report creation succeeds
  await assertSucceeds(
    karimDb.collection("reports").doc("rep_1").set({
      reporterId: OTHER_UID,
      reporterName: "كريم",
      targetType: "POST",
      targetId: "post_1",
      parentId: "",
      targetAuthorId: STUDENT_UID,
      targetAuthorName: "علي بن يوسف",
      targetContentPreview: "هل يمكن شرح درس المتتاليات الحسابية؟",
      reason: "معلومات دراسية خاطئة",
      details: "",
      status: "PENDING",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});

test("Suspended user cannot create posts or send cohort chat messages", async () => {
  await seedUsers();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(OTHER_UID).update({
      suspended: true,
    });
  });

  const suspendedDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(
    suspendedDb.collection("posts").doc("post_spam").set({
      authorId: OTHER_UID,
      authorName: "كريم",
      authorShortId: "DZ-7721",
      authorVerifiedTeacher: false,
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      content: "منشور من حساب معلق",
      likesCount: 0,
      commentsCount: 0,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    suspendedDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("m_spam").set({
      cohortId: "3AS_SCI",
      authorId: OTHER_UID,
      authorName: "كريم",
      authorVerifiedTeacher: false,
      content: "رسالة من حساب معلق",
      createdAt: pastDate(1000),
    })
  );
});

test("Private Teacher Rooms, student leaving room, and General Cohort Chat", async () => {
  await seedUsers();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate();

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

  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_math").update({
      memberIds: [TEACHER_UID, STUDENT_UID],
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(karimDb.collection("rooms").doc("room_math").get());

  // Ali (student member) can leave the room cleanly
  await assertSucceeds(
    aliDb.collection("rooms").doc("room_math").update({
      memberIds: [TEACHER_UID],
      updatedAt: pastDate(500),
    })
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

  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_admin", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofAdminDb.collection("reports").get());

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

  const secondAdminUnverified = testEnv
    .authenticatedContext("second_admin_unverified", {
      email: "abdarahimadjou2@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(secondAdminUnverified.collection("reports").get());

  const secondAdminVerified = testEnv
    .authenticatedContext("second_admin_verified", {
      email: "abdarahimadjou2@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(secondAdminVerified.collection("reports").get());
});
