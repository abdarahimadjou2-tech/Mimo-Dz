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

test("Admin full control: users list/verify/suspend/delete, posts/rooms delete, announcements & sponsored ads", async () => {
  await seedUsers();
  const created = pastDate();

  const adminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  // Admin can list all users; student cannot list other users
  await assertSucceeds(adminDb.collection("users").get());
  await assertFails(aliDb.collection("users").get());

  // Admin can verify/unverify and suspend/unsuspend users
  await assertSucceeds(
    adminDb.collection("users").doc(STUDENT_UID).update({
      suspended: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(TEACHER_UID).update({
      verifiedTeacher: false,
      updatedAt: pastDate(1000),
    })
  );

  // Admin can directly delete a post and a room
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("posts").doc("post_admin_del").set({
      authorId: OTHER_UID,
      authorName: "كريم",
      authorShortId: "DZ-7721",
      authorVerifiedTeacher: false,
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      content: "منشور للحذف الإداري",
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("rooms").doc("room_admin_del").set({
      title: "غرفة للحذف",
      subject: "رياضيات",
      description: "",
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    });
  });

  await assertSucceeds(adminDb.collection("rooms").get());
  await assertSucceeds(adminDb.collection("posts").doc("post_admin_del").delete());
  await assertSucceeds(adminDb.collection("rooms").doc("room_admin_del").delete());

  // Announcements: admin creates, signed-in reads, non-admin cannot create/delete
  await assertFails(
    aliDb.collection("announcements").doc("ann_fake").set({
      title: "إشعار مزيف",
      message: "اختبار",
      priority: "NORMAL",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      senderId: STUDENT_UID,
      senderName: "علي",
      active: true,
      createdAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "تنبيه رسمي لبكالوريا 2026",
      message: "تم فتح مراجعة الرياضيات الوطنية لجميع التلاميذ",
      priority: "IMPORTANT",
      targetAudience: "STUDENTS",
      targetWilayaCode: 16,
      targetCohortKey: "3AS_SCI",
      senderId: "real_admin",
      senderName: "إدارة MIMO DZ",
      active: true,
      createdAt: created,
    })
  );
  await assertSucceeds(aliDb.collection("announcements").get());
  await assertFails(aliDb.collection("announcements").doc("ann_1").delete());
  await assertSucceeds(adminDb.collection("announcements").doc("ann_1").delete());

  // Sponsored Ads: admin creates, validates URL scheme, signed-in reads & increments clicks atomically
  await assertFails(
    adminDb.collection("ads").doc("ad_bad_url").set({
      title: "إعلان خطير",
      description: "رابط غير صالح",
      advertiserName: "معلن",
      ctaText: "افتح",
      targetUrl: "javascript:alert(1)",
      placement: "BOTH",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      active: true,
      clicksCount: 0,
      createdBy: "real_admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliDb.collection("ads").doc("ad_student").set({
      title: "إعلان طالب",
      description: "محاولة إنشاء من طالب",
      advertiserName: "طالب",
      ctaText: "زيارة",
      targetUrl: "https://example.com",
      placement: "FEED_NATIVE",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      active: true,
      clicksCount: 0,
      createdBy: STUDENT_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("ads").doc("ad_1").set({
      title: "دورة المراجعة النهائية في الفيزياء",
      description: "دروس مباشرة وتمارين شاملة للبكالوريا بخصم خاص",
      advertiserName: "أكاديمية النجاح DZ",
      ctaText: "سجّل الآن",
      targetUrl: "https://example.com/physics-bac",
      placement: "BOTH",
      targetAudience: "STUDENTS",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      active: true,
      clicksCount: 0,
      createdBy: "real_admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliDb.collection("ads").get());
  // Student can increment clicksCount by +1 only
  await assertSucceeds(aliDb.collection("ads").doc("ad_1").update({ clicksCount: 1 }));
  await assertFails(aliDb.collection("ads").doc("ad_1").update({ clicksCount: 5 }));
  await assertFails(
    aliDb.collection("ads").doc("ad_1").update({
      title: "تعديل مخترق",
      updatedAt: pastDate(500),
    })
  );

  // Admin can pause and delete ad
  await assertSucceeds(
    adminDb.collection("ads").doc("ad_1").update({
      active: false,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(adminDb.collection("ads").doc("ad_1").delete());

  // Display-only Interstitial / All-placement ad WITHOUT targetUrl succeeds
  await assertSucceeds(
    adminDb.collection("ads").doc("ad_display_only").set({
      title: "إعلان عرض فقط بيني",
      description: "تخفيض 50% في جميع المدارس الشريكة لهذا الأسبوع",
      advertiserName: "معهد المعرفة",
      ctaText: "",
      targetUrl: "",
      placement: "INTERSTITIAL",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      active: true,
      clicksCount: 0,
      createdBy: "real_admin",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("ads").doc("ad_all_slots").set({
      title: "حملة شاملة لكل الأماكن",
      description: "بدون رابط خارجي للعرض السريع",
      advertiserName: "مكتبة الأمل",
      placement: "ALL",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      active: true,
      clicksCount: 0,
      createdBy: "real_admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Ad Settings (/app_config/ad_settings): Admin can write, student can get, student cannot write
  await assertFails(
    aliDb.collection("app_config").doc("ad_settings").set({
      interstitialEnabled: false,
      showOnAppOpen: false,
      interstitialCooldownSeconds: 30,
      interstitialEveryActions: 2,
      bannerRotateSeconds: 8,
      feedAdInterval: 3,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("app_config").doc("ad_settings").set({
      interstitialEnabled: true,
      showOnAppOpen: true,
      interstitialCooldownSeconds: 30,
      interstitialEveryActions: 2,
      bannerRotateSeconds: 8,
      feedAdInterval: 3,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliDb.collection("app_config").doc("ad_settings").get());
  await assertFails(aliDb.collection("app_config").get());

  await assertSucceeds(adminDb.collection("users").doc(OTHER_UID).delete());
});

test("Instagram-style Direct Messages, reactions, image replies, and participant isolation", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const convId = `${STUDENT_UID}_${OTHER_UID}`;
  const created = pastDate();

  // Create DM conversation between Ali and Karim
  await assertSucceeds(
    aliDb.collection("conversations").doc(convId).set({
      participantIds: [STUDENT_UID, OTHER_UID],
      participantNames: {
        [STUDENT_UID]: "علي بن يوسف",
        [OTHER_UID]: "كريم مراد",
      },
      participantVerified: {
        [STUDENT_UID]: false,
        [OTHER_UID]: false,
      },
      participantRoles: {
        [STUDENT_UID]: "STUDENT",
        [OTHER_UID]: "STUDENT",
      },
      lastMessageText: "أهلاً كريم!",
      lastSenderId: STUDENT_UID,
      unreadBy: [OTHER_UID],
      lastMessageAt: created,
      updatedAt: created,
    })
  );

  // Send image + reply message inside DM
  await assertSucceeds(
    aliDb.collection("conversations").doc(convId).collection("messages").doc("dm_1").set({
      conversationId: convId,
      senderId: STUDENT_UID,
      senderName: "علي بن يوسف",
      senderVerifiedTeacher: false,
      content: "راجع هذه الصورة للدرس",
      imageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      replyToId: "",
      replyToAuthorName: "",
      replyToPreview: "",
      reactions: {},
      createdAt: created,
    })
  );

  // Karim (participant) can read messages and toggle ❤️ reaction
  await assertSucceeds(karimDb.collection("conversations").doc(convId).collection("messages").get());
  await assertSucceeds(
    karimDb.collection("conversations").doc(convId).collection("messages").doc("dm_1").update({
      reactions: { [OTHER_UID]: "❤️" },
    })
  );

  // Outsider (Teacher not in conversation) CANNOT read or write DM conversation or messages
  await assertFails(teacherDb.collection("conversations").doc(convId).get());
  await assertFails(teacherDb.collection("conversations").doc(convId).collection("messages").get());
  await assertFails(
    teacherDb.collection("conversations").doc(convId).collection("messages").doc("dm_2").set({
      conversationId: convId,
      senderId: TEACHER_UID,
      senderName: "أمينة أستاذة",
      senderVerifiedTeacher: true,
      content: "تطفل",
      createdAt: pastDate(1000),
    })
  );

  // Cohort chat supports reactions update cleanly
  await assertSucceeds(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("cm_1").set({
      cohortId: "3AS_SCI",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      authorWilaya: "16 الجزائر",
      content: "ملخص الفيزياء جاهز",
      createdAt: created,
    })
  );
  await assertSucceeds(
    karimDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("cm_1").update({
      reactions: { [OTHER_UID]: "🔥" },
    })
  );
});



