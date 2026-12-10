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
      admobEnabled: true,
      admobBannerEnabled: true,
      admobInterstitialEnabled: true,
      admobBannerUnitId: "ca-app-pub-3940256099942544/6300978111",
      admobInterstitialUnitId: "ca-app-pub-3940256099942544/1033173712",
      updatedAt: created,
    })
  );
  await assertSucceeds(aliDb.collection("app_config").doc("ad_settings").get());
  await assertFails(aliDb.collection("app_config").get());

  await assertSucceeds(adminDb.collection("users").doc(OTHER_UID).delete());
});

test("Instagram-style Direct Messages, reactions, image replies, and participant isolation (with mutual follow)", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const convId = `${STUDENT_UID}_${OTHER_UID}`;
  const created = pastDate();

  // One-way follow ONLY: Ali follows Karim, Karim does NOT follow Ali -> DM creation MUST FAIL
  await assertSucceeds(
    aliDb.collection("follows").doc(`${STUDENT_UID}_${OTHER_UID}`).set({
      followerId: STUDENT_UID,
      targetId: OTHER_UID,
      createdAt: created,
    })
  );
  await assertFails(
    aliDb.collection("conversations").doc(convId).set({
      participantIds: [STUDENT_UID, OTHER_UID],
      participantNames: {
        [STUDENT_UID]: "علي بن يوسف",
        [OTHER_UID]: "كريم مراد",
      },
      participantVerified: { [STUDENT_UID]: false, [OTHER_UID]: false },
      participantRoles: { [STUDENT_UID]: "STUDENT", [OTHER_UID]: "STUDENT" },
      lastMessageText: "أهلاً كريم!",
      lastSenderId: STUDENT_UID,
      unreadBy: [OTHER_UID],
      lastMessageAt: created,
      updatedAt: created,
    })
  );

  // Karim follows Ali back -> Mutual follow achieved! Now DM creation SUCCEEDS
  await assertSucceeds(
    karimDb.collection("follows").doc(`${OTHER_UID}_${STUDENT_UID}`).set({
      followerId: OTHER_UID,
      targetId: STUDENT_UID,
      createdAt: created,
    })
  );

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

  // Karim unfollows Ali -> NEW messages and lastMessageText updates MUST FAIL, while reading old history & marking read SUCCEEDS!
  await assertSucceeds(karimDb.collection("follows").doc(`${OTHER_UID}_${STUDENT_UID}`).delete());
  await assertFails(
    aliDb.collection("conversations").doc(convId).collection("messages").doc("dm_after_unfollow").set({
      conversationId: convId,
      senderId: STUDENT_UID,
      senderName: "علي بن يوسف",
      senderVerifiedTeacher: false,
      content: "رسالة بعد إلغاء المتابعة",
      createdAt: pastDate(500),
    })
  );
  await assertFails(
    aliDb.collection("conversations").doc(convId).update({
      lastMessageText: "تحديث بعد الإلغاء",
      lastSenderId: STUDENT_UID,
      unreadBy: [OTHER_UID],
      lastMessageAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  // Old messages stay readable & Karim can clear unreadBy
  await assertSucceeds(karimDb.collection("conversations").doc(convId).collection("messages").get());
  await assertSucceeds(
    karimDb.collection("conversations").doc(convId).update({
      unreadBy: [],
      updatedAt: pastDate(400),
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

test("Blocking, reporting IMAGE/USER, progressive restrictions, appeals, and Admin moderation security", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const created = pastDate();

  // Seed mutual follow first
  await assertSucceeds(
    aliDb.collection("follows").doc(`${STUDENT_UID}_${OTHER_UID}`).set({
      followerId: STUDENT_UID,
      targetId: OTHER_UID,
      createdAt: created,
    })
  );
  await assertSucceeds(
    karimDb.collection("follows").doc(`${OTHER_UID}_${STUDENT_UID}`).set({
      followerId: OTHER_UID,
      targetId: STUDENT_UID,
      createdAt: created,
    })
  );

  // Ali blocks Karim -> creating DM conversation fails & new follow by Karim fails
  await assertSucceeds(
    aliDb.collection("blocked_users").doc(`${STUDENT_UID}_${OTHER_UID}`).set({
      blockerId: STUDENT_UID,
      blockedId: OTHER_UID,
      blockedName: "كريم مراد",
      createdAt: created,
    })
  );
  await assertFails(
    karimDb.collection("conversations").doc(`${STUDENT_UID}_${OTHER_UID}`).set({
      participantIds: [STUDENT_UID, OTHER_UID],
      participantNames: { [STUDENT_UID]: "علي", [OTHER_UID]: "كريم" },
      lastMessageText: "محاولة بعد الحظر",
      lastSenderId: OTHER_UID,
      unreadBy: [STUDENT_UID],
      lastMessageAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Report IMAGE and USER succeeds
  await assertSucceeds(
    aliDb.collection("reports").doc("rep_img_1").set({
      reporterId: STUDENT_UID,
      reporterName: "علي بن يوسف",
      targetType: "IMAGE",
      targetId: "dm_img_1",
      parentId: "conv_1",
      targetAuthorId: OTHER_UID,
      targetAuthorName: "كريم مراد",
      targetContentPreview: "صورة غير مناسبة",
      reason: "محتوى غير لائق",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("reports").doc("rep_usr_1").set({
      reporterId: STUDENT_UID,
      reporterName: "علي بن يوسف",
      targetType: "USER",
      targetId: OTHER_UID,
      parentId: "",
      targetAuthorId: OTHER_UID,
      targetAuthorName: "كريم مراد",
      targetContentPreview: "مستخدم مسيء",
      reason: "تحرش أو مضايقة",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Progressive penalties & appeal rules on user_warnings
  const futureRestrictedMs = Date.now() + 15 * 60 * 1000;
  await assertSucceeds(
    aliDb.collection("user_warnings").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      userName: "علي بن يوسف",
      warningsCount: 1,
      restrictedUntilMs: 0,
      suspended: false,
      lastViolationReason: "مخالفة أولى تجريبية",
      lastViolationAtMs: Date.now(),
      appealText: "",
      appealStatus: "NONE",
      appealSubmittedAtMs: 0,
      updatedAt: created,
    })
  );

  // Escalate to temporary restriction
  await assertSucceeds(
    aliDb.collection("user_warnings").doc(STUDENT_UID).update({
      userName: "علي بن يوسف",
      warningsCount: 2,
      restrictedUntilMs: futureRestrictedMs,
      suspended: false,
      lastViolationReason: "تكرار المخالفة",
      lastViolationAtMs: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // Temporarily restricted user is blocked on backend from sending cohort chat message
  await assertFails(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("blocked_during_restrict").set({
      cohortId: "3AS_SCI",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "محاولة إرسال أثناء التقييد",
      createdAt: pastDate(200),
    })
  );

  // User CANNOT self-clear restriction
  await assertFails(
    aliDb.collection("user_warnings").doc(STUDENT_UID).update({
      restrictedUntilMs: 0,
      updatedAt: pastDate(200),
    })
  );

  // User CAN submit an appeal
  await assertSucceeds(
    aliDb.collection("user_warnings").doc(STUDENT_UID).update({
      appealText: "أعتذر وأتعهد باحترام القواعد التعليمية.",
      appealStatus: "PENDING",
      appealSubmittedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // Moderation Queue, Logs, and Config: user can log/queue own items, CANNOT read others' logs or modify moderation_config
  await assertSucceeds(
    aliDb.collection("moderation_logs").doc("log_1").set({
      userId: STUDENT_UID,
      userName: "علي بن يوسف",
      contentType: "TEXT",
      sourceLocation: "COHORT",
      decision: "REJECTED",
      category: "PROFANITY",
      reason: "شتيمة مرفوضة",
      contentPreview: "نص مخالف",
      severityScore: 6,
      actionTaken: "WARNING",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("moderation_queue").doc("q_1").set({
      senderId: STUDENT_UID,
      senderName: "علي بن يوسف",
      senderVerifiedTeacher: false,
      senderWilaya: "16 الجزائر",
      targetType: "COHORT",
      targetParentId: "3AS_SCI",
      contentType: "IMAGE",
      content: "",
      imageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      reason: "صورة غير مؤكدة",
      category: "UNCERTAIN",
      severityScore: 3,
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Non-admin CANNOT read Karim's or global queue/logs, CANNOT approve queue, CANNOT write moderation_config
  await assertFails(karimDb.collection("moderation_logs").doc("log_1").get());
  await assertFails(karimDb.collection("moderation_queue").doc("q_1").get());
  await assertFails(karimDb.collection("moderation_queue").get());
  await assertFails(
    karimDb.collection("app_config").doc("moderation_config").set({
      bannedWords: ["اختبار"],
      autoRestrictStrikes: 2,
      autoSuspendStrikes: 4,
      restrictionMinutes: 15,
      updatedAt: created,
    })
  );

  // Admin CAN manage moderation_config, list/update moderation_queue, approve appeal & lift restriction
  await assertSucceeds(
    adminDb.collection("app_config").doc("moderation_config").set({
      bannedWords: ["كلمة_ممنوعة_جديدة"],
      autoRestrictStrikes: 2,
      autoSuspendStrikes: 4,
      restrictionMinutes: 15,
      updatedAt: created,
    })
  );
  await assertSucceeds(adminDb.collection("moderation_queue").get());
  await assertSucceeds(
    adminDb.collection("moderation_queue").doc("q_1").update({
      status: "REJECTED",
      imageBase64: "",
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    adminDb.collection("user_warnings").doc(STUDENT_UID).update({
      restrictedUntilMs: 0,
      suspended: false,
      appealStatus: "APPROVED",
      updatedAt: pastDate(50),
    })
  );
});

test("Teacher Subject & Cycle Groups (TG_*_CEM / TG_*_SEC) enforce own subject, Middle/Secondary cycles, and room subject lock", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const created = pastDate();

  // Student CANNOT write to or read from TG_MATH_SEC teacher group
  await assertFails(
    aliDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").doc("stu_try").set({
      cohortId: "TG_MATH_SEC",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "تلميذ يحاول الدخول لمجموعة الأساتذة",
      createdAt: created,
    })
  );
  await assertFails(
    aliDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").get()
  );

  // Math Teacher CAN post, read, and react in TG_MATH_SEC and TG_MATH_CEM
  await assertSucceeds(
    teacherDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").doc("t_msg_sec").set({
      cohortId: "TG_MATH_SEC",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      authorWilaya: "16 الجزائر",
      content: "تنسيق أساتذة الرياضيات للطور الثانوي",
      createdAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("cohort_chats").doc("TG_MATH_CEM").collection("messages").doc("t_msg_cem").set({
      cohortId: "TG_MATH_CEM",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      authorWilaya: "16 الجزائر",
      content: "تنسيق أساتذة الرياضيات للطور المتوسط",
      createdAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").get()
  );
  await assertSucceeds(
    teacherDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").doc("t_msg_sec").update({
      reactions: { [TEACHER_UID]: "👏" },
    })
  );

  // Math Teacher CANNOT access another subject group (TG_PHYS_SEC) or old single-year key (TG_MATH_3AS)
  await assertFails(
    teacherDb.collection("cohort_chats").doc("TG_PHYS_SEC").collection("messages").doc("wrong_subj").set({
      cohortId: "TG_PHYS_SEC",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      content: "مادة أخرى",
      createdAt: created,
    })
  );
  await assertFails(
    teacherDb.collection("cohort_chats").doc("TG_PHYS_SEC").collection("messages").get()
  );
  await assertFails(
    teacherDb.collection("cohort_chats").doc("TG_MATH_3AS").collection("messages").doc("old_year").set({
      cohortId: "TG_MATH_3AS",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      content: "سنة فردية غير مسموحة",
      createdAt: created,
    })
  );

  // Math Teacher CANNOT create a private room for Physics, CAN create for Math
  await assertFails(
    teacherDb.collection("rooms").doc("room_wrong_subj").set({
      title: "غرفة الفيزياء",
      subject: "فيزياء",
      description: "وصف",
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_math_ok").set({
      title: "غرفة الرياضيات",
      subject: "رياضيات",
      description: "تمارين",
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Student still CANNOT read existing TG_MATH_SEC document
  await assertFails(
    aliDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").doc("t_msg_sec").get()
  );
});

test("Uploaded images and image reports reach admin and stay private from non-admin users", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const created = pastDate();
  const sampleImg = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==";

  // User CAN create uploaded_images record for their own upload
  await assertSucceeds(
    aliDb.collection("uploaded_images").doc("post_p1").set({
      uploaderId: STUDENT_UID,
      uploaderName: "علي بن يوسف",
      sourceType: "POST",
      sourceId: "p1",
      parentId: "3AS_SCI",
      caption: "ملخص الدوال",
      imageBase64: sampleImg,
      createdAt: created,
    })
  );

  // User CAN submit report containing imageBase64
  await assertSucceeds(
    karimDb.collection("reports").doc("rep_img_1").set({
      reporterId: OTHER_UID,
      reporterName: "كريم مراد",
      targetType: "IMAGE",
      targetId: "p1",
      parentId: "post:p1",
      targetAuthorId: STUDENT_UID,
      targetAuthorName: "علي بن يوسف",
      targetContentPreview: "صورة في منشور",
      reason: "محتوى غير لائق",
      details: "يرجى مراجعة الصورة",
      imageBase64: sampleImg,
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Non-admins CANNOT read or list /uploaded_images
  await assertFails(aliDb.collection("uploaded_images").doc("post_p1").get());
  await assertFails(karimDb.collection("uploaded_images").get());

  // Admin CAN list /uploaded_images and /reports, and CAN delete uploaded_images
  await assertSucceeds(adminDb.collection("uploaded_images").get());
  await assertSucceeds(adminDb.collection("reports").get());
  await assertSucceeds(adminDb.collection("uploaded_images").doc("post_p1").delete());
});

test("Supervisors delegation, moderation powers, AdMob Native settings, and supervisor_logs privacy", async () => {
  await seedUsers();
  const created = pastDate();
  const adminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  // Seed another protected supervisor account & a report & an uploaded image
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("admins").doc(OTHER_UID).set({
      uid: OTHER_UID,
      fullName: "كريم مراد",
      shortId: "DZ-7721",
      role: "STUDENT",
      addedBy: "real_admin",
      addedByName: "الإدارة",
      active: true,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("reports").doc("rep_sup_1").set({
      reporterId: STUDENT_UID,
      reporterName: "علي بن يوسف",
      targetType: "POST",
      targetId: "post_x",
      parentId: "",
      targetAuthorId: STUDENT_UID,
      targetAuthorName: "علي بن يوسف",
      targetContentPreview: "بلاغ لاختبار المشرف",
      reason: "شتم أو إساءة لفظية",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("uploaded_images").doc("img_sup_1").set({
      uploaderId: STUDENT_UID,
      uploaderName: "علي بن يوسف",
      sourceType: "POST",
      sourceId: "post_x",
      imageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      createdAt: created,
    });
  });

  // Main Admin updates ad_settings including AdMob Native Advanced fields
  await assertSucceeds(
    adminDb.collection("app_config").doc("ad_settings").set({
      interstitialEnabled: true,
      showOnAppOpen: true,
      interstitialCooldownSeconds: 35,
      interstitialEveryActions: 2,
      bannerRotateSeconds: 8,
      feedAdInterval: 3,
      admobEnabled: true,
      admobBannerEnabled: true,
      admobInterstitialEnabled: true,
      admobNativeEnabled: true,
      admobBannerUnitId: "ca-app-pub-7577161318472863/6617170695",
      admobInterstitialUnitId: "ca-app-pub-7577161318472863/2540701020",
      admobNativeUnitId: "ca-app-pub-7577161318472863/8698915260",
      updatedAt: created,
    })
  );

  // Regular user cannot appoint supervisor or read supervisor logs
  await assertFails(
    aliDb.collection("admins").doc(TEACHER_UID).set({
      uid: TEACHER_UID,
      fullName: "أمينة أستاذة",
      shortId: "DZ-1001",
      role: "TEACHER",
      addedBy: STUDENT_UID,
      addedByName: "علي",
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(aliDb.collection("supervisor_logs").get());

  // Main Admin promotes TEACHER_UID to Supervisor and writes log
  const promoteBatch = adminDb.batch();
  promoteBatch.set(adminDb.collection("admins").doc(TEACHER_UID), {
    uid: TEACHER_UID,
    fullName: "أمينة أستاذة",
    shortId: "DZ-1001",
    role: "TEACHER",
    addedBy: "real_admin",
    addedByName: "الإدارة",
    active: true,
    createdAt: created,
    updatedAt: created,
  });
  promoteBatch.set(adminDb.collection("supervisor_logs").doc("log_promote"), {
    actorUid: "real_admin",
    actorName: "الإدارة",
    actorRole: "SUPER_ADMIN",
    actionType: "تعيين مشرف",
    targetType: "USER",
    targetId: TEACHER_UID,
    targetName: "أمينة أستاذة",
    details: "تفعيل الصلاحيات",
    createdAt: created,
  });
  await assertSucceeds(promoteBatch.commit());

  // Promoted Supervisor CAN read their own /admins doc, moderate reports/users/images, and log own actions
  await assertSucceeds(teacherDb.collection("admins").doc(TEACHER_UID).get());
  await assertSucceeds(teacherDb.collection("reports").get());
  await assertSucceeds(
    teacherDb.collection("reports").doc("rep_sup_1").update({
      status: "DISMISSED",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    teacherDb.collection("users").doc(STUDENT_UID).update({
      suspended: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(teacherDb.collection("uploaded_images").get());
  await assertSucceeds(
    teacherDb.collection("supervisor_logs").doc("sup_act_1").set({
      actorUid: TEACHER_UID,
      actorName: "أمينة أستاذة",
      actorRole: "SUPERVISOR",
      actionType: "تعليق حساب",
      targetType: "USER",
      targetId: STUDENT_UID,
      targetName: "علي بن يوسف",
      details: "مخالفة متكررة",
      createdAt: created,
    })
  );

  // Supervisor privilege isolation checks:
  // CANNOT read supervisor_logs, list /admins, modify ad_settings, create ads/announcements, or suspend protected admin accounts
  await assertFails(teacherDb.collection("supervisor_logs").get());
  await assertFails(teacherDb.collection("admins").get());
  await assertFails(
    teacherDb.collection("app_config").doc("ad_settings").set({
      interstitialEnabled: false,
      showOnAppOpen: false,
      interstitialCooldownSeconds: 30,
      interstitialEveryActions: 2,
      bannerRotateSeconds: 8,
      feedAdInterval: 3,
      updatedAt: created,
    })
  );
  await assertFails(
    teacherDb.collection("announcements").doc("ann_sup").set({
      title: "محاولة إشعار",
      message: "غير مصرح للمشرف",
      priority: "NORMAL",
      targetAudience: "ALL",
      targetWilayaCode: 0,
      targetCohortKey: "ALL",
      senderId: TEACHER_UID,
      senderName: "أمينة",
      active: true,
      createdAt: created,
    })
  );
  await assertFails(
    teacherDb.collection("users").doc(OTHER_UID).update({
      suspended: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(teacherDb.collection("users").doc(OTHER_UID).delete());

  // Main Admin reads supervisor logs & revokes Supervisor -> Supervisor immediately loses moderation access
  await assertSucceeds(adminDb.collection("supervisor_logs").get());
  await assertSucceeds(adminDb.collection("admins").doc(TEACHER_UID).delete());
  await assertFails(teacherDb.collection("reports").get());
});

test("Bootstrapped admin can seed dz_comm users, dz_post posts, comments, and Darja cohort/teacher chats while regular users cannot spoof them", async () => {
  const adminDb = testEnv.authenticatedContext("real_admin", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const created = pastDate(60000);

  // Regular user cannot spoof dz_comm_* profile or dz_post_* with pre-populated likes
  await assertFails(
    aliDb.collection("users").doc("dz_comm_01").set({
      uid: "dz_comm_01",
      shortId: "DZ-CM01",
      firstName: "أمين",
      lastName: "بن علي",
      role: "STUDENT",
      verifiedTeacher: false,
      wilayaCode: 16,
      wilayaName: "16 الجزائر",
      level: "3AS",
      stream: "علوم تجريبية",
      cohortKey: "3AS_SCI",
      bio: "تلميذ باك",
      followersCount: 15,
      followingCount: 4,
      postsCount: 2,
      suspended: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliDb.collection("posts").doc("dz_post_01").set({
      authorId: "dz_comm_01",
      authorName: "أمين بن علي",
      authorShortId: "DZ-CM01",
      authorVerifiedTeacher: false,
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      title: "منشور تجريبي",
      postType: "ملخص",
      content: "محتوى تجريبي",
      likesCount: 24,
      commentsCount: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bootstrapped admin CAN seed dz_comm_* profile, short_id, dz_post_*, comment, and cohort/teacher chat message
  const seedBatch = adminDb.batch();
  seedBatch.set(adminDb.collection("users").doc("dz_comm_01"), {
    uid: "dz_comm_01",
    shortId: "DZ-CM01",
    firstName: "أمين",
    lastName: "بن علي",
    role: "STUDENT",
    verifiedTeacher: false,
    wilayaCode: 16,
    wilayaName: "16 الجزائر",
    level: "3AS",
    stream: "علوم تجريبية",
    cohortKey: "3AS_SCI",
    bio: "تلميذ باك علوم تجريبية",
    followersCount: 18,
    followingCount: 6,
    postsCount: 2,
    suspended: false,
    createdAt: created,
    updatedAt: created,
  });
  seedBatch.set(adminDb.collection("short_ids").doc("DZ-CM01"), {
    uid: "dz_comm_01",
    shortId: "DZ-CM01",
    fullName: "أمين بن علي",
    role: "STUDENT",
    level: "3AS",
    wilayaName: "16 الجزائر",
    createdAt: created,
  });
  seedBatch.set(adminDb.collection("posts").doc("dz_post_01"), {
    authorId: "dz_comm_01",
    authorName: "أمين بن علي",
    authorShortId: "DZ-CM01",
    authorVerifiedTeacher: false,
    authorSubject: "",
    authorWilaya: "16 الجزائر",
    authorLevel: "3AS",
    authorStream: "علوم تجريبية",
    cohortKey: "3AS_SCI",
    wilayaCode: 16,
    subjectTag: "رياضيات",
    title: "ملخص الدوال الأسية واللوغاريتمية",
    postType: "ملخص",
    content: "خاوتي هذا ملخص شباب للنهايات الشهيرة في الدالة الأسية، ربي يوفقنا في الباك!",
    likesCount: 24,
    commentsCount: 1,
    createdAt: created,
    updatedAt: created,
  });
  seedBatch.set(
    adminDb.collection("posts").doc("dz_post_01").collection("comments").doc("dz_c_01_1"),
    {
      postId: "dz_post_01",
      authorId: "dz_comm_02",
      authorName: "سيرين بوزيد",
      authorVerifiedTeacher: false,
      authorSubject: "",
      content: "يعطيك الصحة خويا أمين، ملخص هايل بزاف!",
      createdAt: pastDate(30000),
    }
  );
  seedBatch.set(
    adminDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").doc("dz_tg_1"),
    {
      cohortId: "TG_MATH_SEC",
      authorId: "dz_comm_15",
      authorName: "أ. كمال حداد",
      authorVerifiedTeacher: true,
      authorWilaya: "16 الجزائر",
      content: "السلام عليكم زملائي الأساتذة، واش راكم مع التدرج السنوي للثانوي؟",
      reactions: { dz_comm_16: "👍" },
      createdAt: created,
    }
  );
  await assertSucceeds(seedBatch.commit());
});

test("Multi-image GENERAL posts (up to 4) and backward pagination across cohort, room, and direct chats", async () => {
  await seedUsers();
  const created = pastDate(20000);
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const img = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ";

  // Student CAN create a GENERAL public post with 4 compressed images
  await assertSucceeds(
    aliDb.collection("posts").doc("post_multi_ok").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-1111",
      authorVerifiedTeacher: false,
      cohortKey: "GENERAL",
      wilayaCode: 16,
      subjectTag: "عام",
      title: "ملخص شامل للجميع",
      postType: "ملخص",
      content: "منشور عام يحتوي أربع صور للمراجعة",
      imageBase64: img,
      imageListBase64: [img, img, img, img],
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Student CANNOT attach 5 images to a post
  await assertFails(
    aliDb.collection("posts").doc("post_multi_too_many").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-1111",
      authorVerifiedTeacher: false,
      cohortKey: "GENERAL",
      wilayaCode: 16,
      subjectTag: "عام",
      content: "منشور بخمس صور مرفوض",
      imageBase64: img,
      imageListBase64: [img, img, img, img, img],
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Room member CAN paginate room messages by createdAt DESC without whereArrayContains; non-member FAILS
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_pag").set({
      title: "غرفة رياضيات",
      subject: "رياضيات",
      description: "مراجعة",
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("rooms").doc("room_pag").collection("messages").doc("rm_1").set({
      roomId: "room_pag",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "رسالة قديمة",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: pastDate(10000),
    })
  );
  await assertSucceeds(
    aliDb.collection("rooms").doc("room_pag").collection("messages")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertSucceeds(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertFails(
    karimDb.collection("rooms").doc("room_pag").collection("messages")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
});

test("Strict one-account-per-phone device_locks enforcement, no enumeration, and cleanup reclamation", async () => {
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const created = pastDate();
  const deviceHash = "a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f60001";

  // Ali registers first account + binds device lock atomically
  const regBatch = aliDb.batch();
  regBatch.set(aliDb.collection("users").doc(STUDENT_UID), {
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
  regBatch.set(aliDb.collection("device_locks").doc(deviceHash), {
    deviceHash,
    ownerUid: STUDENT_UID,
    createdAt: created,
  });
  await assertSucceeds(regBatch.commit());

  // Listing all device_locks is strictly forbidden
  await assertFails(karimDb.collection("device_locks").get());
  await assertSucceeds(karimDb.collection("device_locks").doc(deviceHash).get());

  // Second account on same phone CANNOT hijack device lock while Ali exists
  await assertFails(
    karimDb.collection("device_locks").doc(deviceHash).set({
      deviceHash,
      ownerUid: OTHER_UID,
      createdAt: pastDate(1000),
    })
  );

  // Admin deletes Ali's user record -> same device can now reclaim cleanly after stale account deletion
  await assertSucceeds(adminDb.collection("users").doc(STUDENT_UID).delete());
  await assertSucceeds(
    karimDb.collection("device_locks").doc(deviceHash).set({
      deviceHash,
      ownerUid: OTHER_UID,
      createdAt: pastDate(500),
    })
  );
  await assertSucceeds(karimDb.collection("device_locks").doc(deviceHash).delete());
});

test("Pre-creation DM get() check succeeds for mutual participants only, and chronological posts orderBy(createdAt DESC) succeeds", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const convId = `${OTHER_UID}_${STUDENT_UID}`;

  // Before conversation doc exists, participant CAN call .get() (ensureConversation flow), outsider CANNOT
  await assertSucceeds(aliDb.collection("conversations").doc(convId).get());
  await assertSucceeds(karimDb.collection("conversations").doc(convId).get());
  await assertFails(teacherDb.collection("conversations").doc(convId).get());

  // Mutual follow + create conversation + immediate message
  const created = pastDate(2000);
  await assertSucceeds(
    aliDb.collection("follows").doc(`${STUDENT_UID}_${OTHER_UID}`).set({
      followerId: STUDENT_UID,
      targetId: OTHER_UID,
      createdAt: created,
    })
  );
  await assertSucceeds(
    karimDb.collection("follows").doc(`${OTHER_UID}_${STUDENT_UID}`).set({
      followerId: OTHER_UID,
      targetId: STUDENT_UID,
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("conversations").doc(convId).set({
      participantIds: [OTHER_UID, STUDENT_UID],
      participantNames: { [STUDENT_UID]: "علي بن يوسف", [OTHER_UID]: "كريم مراد" },
      participantVerified: { [STUDENT_UID]: false, [OTHER_UID]: false },
      participantRoles: { [STUDENT_UID]: "STUDENT", [OTHER_UID]: "STUDENT" },
      lastMessageText: "",
      lastSenderId: "",
      unreadBy: [],
      lastMessageAt: created,
      updatedAt: created,
    })
  );

  // Chronological feed query (single-field orderBy createdAt DESC) succeeds
  await assertSucceeds(
    aliDb.collection("posts").orderBy("createdAt", "desc").limit(120).get()
  );
});

test("Global search bounded queries for students, teachers, and posts succeed while unbounded user list fails", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  // Unbounded dump and >120 limit remain forbidden
  await assertFails(aliDb.collection("users").get());
  await assertFails(aliDb.collection("users").limit(121).get());

  // Bounded directory, role, wilaya, and prefix queries succeed for global search
  await assertSucceeds(aliDb.collection("users").orderBy("createdAt", "desc").limit(120).get());
  await assertSucceeds(aliDb.collection("users").where("role", "==", "TEACHER").limit(80).get());
  await assertSucceeds(aliDb.collection("users").where("wilayaCode", "==", 16).limit(60).get());
  await assertSucceeds(
    aliDb.collection("users")
      .where("firstName", ">=", "ك")
      .where("firstName", "<=", "ك\uf8ff")
      .limit(30)
      .get()
  );
  await assertSucceeds(aliDb.collection("posts").where("subjectTag", "==", "رياضيات").limit(40).get());
});

test("Compressed video posts, Reels metadata, and fallback video_blobs chunks respect auth & size bounds", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate(5000);

  // Student publishes a compressed Reel post
  await assertSucceeds(
    aliDb.collection("posts").doc("reel_post_1").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-4829",
      authorVerifiedTeacher: false,
      cohortKey: "GENERAL",
      wilayaCode: 16,
      subjectTag: "فيزياء",
      title: "ملخص قوانين نيوتن في 30 ثانية",
      postType: "درس",
      content: "شرح سريع لقوانين نيوتن الثلاثة للبكالوريا",
      videoUrl: "firestore://video_blobs/blob_reel_1",
      videoThumbnailBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      videoDurationSec: 32,
      videoSizeBytes: 1850000,
      reelPost: true,
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Oversized duration (> 300s) is rejected
  await assertFails(
    aliDb.collection("posts").doc("reel_too_long").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-4829",
      authorVerifiedTeacher: false,
      cohortKey: "GENERAL",
      wilayaCode: 16,
      subjectTag: "فيزياء",
      content: "فيديو طويل جدا",
      videoUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/video.mp4",
      videoDurationSec: 600,
      videoSizeBytes: 5000000,
      reelPost: true,
      likesCount: 0,
      commentsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner writes video_blobs metadata + chunk, peer can read for playback, peer cannot delete or spoof owner
  await assertSucceeds(
    aliDb.collection("video_blobs").doc("blob_reel_1").set({
      ownerUid: STUDENT_UID,
      totalChunks: 1,
      totalBytes: 1024,
      mimeType: "video/mp4",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("video_blobs").doc("blob_reel_1").collection("chunks").doc("0").set({
      ownerUid: STUDENT_UID,
      index: 0,
      dataBase64: "AAAAIGZ0eXBpc29t",
      createdAt: created,
    })
  );

  await assertSucceeds(karimDb.collection("video_blobs").doc("blob_reel_1").get());
  await assertSucceeds(karimDb.collection("video_blobs").doc("blob_reel_1").collection("chunks").get());
  await assertFails(karimDb.collection("video_blobs").doc("blob_reel_1").delete());
  await assertFails(
    karimDb.collection("video_blobs").doc("blob_reel_1").collection("chunks").doc("1").set({
      ownerUid: STUDENT_UID,
      index: 1,
      dataBase64: "AAAA",
      createdAt: created,
    })
  );

  // Owner can delete their video_blob
  await assertSucceeds(aliDb.collection("video_blobs").doc("blob_reel_1").delete());
});

test("Strict student cohort isolation and teacher public vs private groups with search discovery & self-join", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore(); // 3AS_SCI
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore(); // 3AS_SCI
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore(); // TEACHER (رياضيات)
  const created = pastDate(5000);

  // 1. Seed a message in another level/stream cohort (4AM and 3AS_MATH)
  await assertSucceeds(
    teacherDb.collection("cohort_chats").doc("4AM").collection("messages").doc("t_4am_1").set({
      cohortId: "4AM",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      authorWilaya: "16 الجزائر",
      content: "نصيحة للرابعة متوسط",
      createdAt: created,
    })
  );

  // Student in 3AS_SCI CANNOT read, list, write, or react in 4AM or 3AS_MATH
  await assertFails(aliDb.collection("cohort_chats").doc("4AM").collection("messages").get());
  await assertFails(aliDb.collection("cohort_chats").doc("4AM").collection("messages").doc("t_4am_1").get());
  await assertFails(
    aliDb.collection("cohort_chats").doc("4AM").collection("messages").doc("stu_wrong").set({
      cohortId: "4AM",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "تطفل على مستوى آخر",
      createdAt: pastDate(1000),
    })
  );
  await assertFails(
    aliDb.collection("cohort_chats").doc("3AS_MATH").collection("messages").doc("stu_wrong_stream").set({
      cohortId: "3AS_MATH",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "تطفل على شعبة أخرى",
      createdAt: pastDate(1000),
    })
  );
  await assertFails(
    aliDb.collection("cohort_chats").doc("4AM").collection("messages").doc("t_4am_1").update({
      reactions: { [STUDENT_UID]: "👍" },
    })
  );

  // Student in 3AS_SCI CAN access own 3AS_SCI cohort chat
  await assertSucceeds(aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").get());

  // 2. Teacher creates a PUBLIC group and a PRIVATE group
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_public_math").set({
      title: "مجموعة المراجعة العامة رياضيات",
      subject: "رياضيات",
      description: "مفتوحة لجميع تلاميذ البكالوريا",
      publicRoom: true,
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_private_math").set({
      title: "فوج الدعم الخاص",
      subject: "رياضيات",
      description: "للتلاميذ المدعوين فقط",
      publicRoom: false,
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Student search query for public rooms SUCCEEDS and finds room_public_math, CANNOT list/get/join room_private_math
  await assertSucceeds(
    aliDb.collection("rooms").where("publicRoom", "==", true).limit(80).get()
  );
  await assertSucceeds(aliDb.collection("rooms").doc("room_public_math").get());
  await assertFails(aliDb.collection("rooms").doc("room_private_math").get());
  await assertFails(
    aliDb.collection("rooms").doc("room_private_math").update({
      memberIds: [TEACHER_UID, STUDENT_UID],
      updatedAt: pastDate(500),
    })
  );

  // Student CANNOT read or send messages in public room BEFORE joining
  await assertFails(aliDb.collection("rooms").doc("room_public_math").collection("messages").get());

  // Student CANNOT add another user when self-joining, CANNOT hijack title/publicRoom
  await assertFails(
    aliDb.collection("rooms").doc("room_public_math").update({
      memberIds: [TEACHER_UID, OTHER_UID],
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliDb.collection("rooms").doc("room_public_math").update({
      memberIds: [TEACHER_UID, STUDENT_UID],
      title: "عنوان مخترق",
      updatedAt: pastDate(500),
    })
  );

  // Student CAN self-join the public room cleanly
  await assertSucceeds(
    aliDb.collection("rooms").doc("room_public_math").update({
      memberIds: [TEACHER_UID, STUDENT_UID],
      updatedAt: pastDate(400),
    })
  );

  // After joining, student CAN read & write messages in the public room
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_public_math").collection("messages").doc("pub_msg_1").set({
      roomId: "room_public_math",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      content: "مرحباً بكم في المجموعة العامة",
      memberIds: [TEACHER_UID],
      createdAt: created,
    })
  );
  await assertSucceeds(aliDb.collection("rooms").doc("room_public_math").collection("messages").doc("pub_msg_1").get());
  await assertSucceeds(aliDb.collection("rooms").doc("room_public_math").collection("messages").get());
  await assertSucceeds(
    aliDb.collection("rooms").doc("room_public_math").collection("messages").doc("pub_msg_2").set({
      roomId: "room_public_math",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "شكراً أستاذة على فتح المجموعة",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: pastDate(200),
    })
  );

  // Non-member Karim still CANNOT read messages inside room_public_math until he joins
  await assertFails(karimDb.collection("rooms").doc("room_public_math").collection("messages").get());

  // Teacher can switch room between public & private
  await assertSucceeds(
    teacherDb.collection("rooms").doc("room_private_math").update({
      publicRoom: true,
      updatedAt: pastDate(100),
    })
  );
});

test("Broadcast channels vs chat groups, online presence, profile avatar, studyPoints, polls, views, and bounded liker/follower queries", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const created = pastDate(5000);

  // 1. Broadcast Channel (broadcastOnly: true) -> teacher can publish, student members CANNOT send messages
  await assertSucceeds(
    teacherDb.collection("rooms").doc("channel_math").set({
      title: "قناة أستاذة الرياضيات",
      subject: "رياضيات",
      description: "ملخصات وتنبيهات فقط",
      publicRoom: true,
      broadcastOnly: true,
      teacherId: TEACHER_UID,
      teacherName: "أمينة أستاذة",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("rooms").doc("channel_math").collection("messages").doc("ch_msg_1").set({
      roomId: "channel_math",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      content: "ملف الدرس الأول متاح الآن",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: pastDate(2000),
    })
  );
  await assertFails(
    aliDb.collection("rooms").doc("channel_math").collection("messages").doc("ch_msg_stu").set({
      roomId: "channel_math",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "محاولة نشر داخل قناة بث",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: pastDate(1500),
    })
  );
  // Teacher toggles broadcastOnly to false -> student can now send messages
  await assertSucceeds(
    teacherDb.collection("rooms").doc("channel_math").update({
      broadcastOnly: false,
      updatedAt: pastDate(1200),
    })
  );
  await assertSucceeds(
    aliDb.collection("rooms").doc("channel_math").collection("messages").doc("ch_msg_stu_ok").set({
      roomId: "channel_math",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "شكراً أستاذة الآن المجموعة مفتوحة للنقاش",
      memberIds: [TEACHER_UID, STUDENT_UID],
      createdAt: pastDate(1000),
    })
  );

  // 2. Presence, avatarBase64, and bounded monotonic studyPoints
  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).update({
      online: true,
      lastActiveAtMs: Date.now(),
      updatedAt: pastDate(900),
    })
  );
  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).update({
      avatarBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      updatedAt: pastDate(800),
    })
  );
  await assertSucceeds(
    aliDb.collection("users").doc(STUDENT_UID).update({
      studyPoints: 10,
      updatedAt: pastDate(700),
    })
  );
  await assertFails(
    aliDb.collection("users").doc(STUDENT_UID).update({
      studyPoints: 5000,
      updatedAt: pastDate(600),
    })
  );

  // 3. Interactive post quiz/poll + view increment + bounded likers/followers queries
  await assertSucceeds(
    teacherDb.collection("posts").doc("quiz_post_1").set({
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorShortId: "DZ-1001",
      authorVerifiedTeacher: true,
      authorAvatarBase64: "",
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      title: "سؤال سريع في الدوال",
      postType: "سؤال",
      content: "ما هي مشتقة ln(x)؟",
      likesCount: 0,
      commentsCount: 0,
      viewsCount: 0,
      pollQuestion: "مشتقة ln(x) هي:",
      pollOptions: ["1/x", "x", "e^x"],
      pollCorrectIndex: 0,
      pollVotes: {},
      createdAt: created,
      updatedAt: created,
    })
  );

  // Ali votes option 0 -> succeeds; hijacking Karim's UID or out-of-range index fails
  await assertSucceeds(
    aliDb.collection("posts").doc("quiz_post_1").update({
      pollVotes: { [STUDENT_UID]: 0 },
    })
  );
  await assertFails(
    aliDb.collection("posts").doc("quiz_post_1").update({
      pollVotes: { [STUDENT_UID]: 0, [OTHER_UID]: 2 },
    })
  );
  await assertFails(
    karimDb.collection("posts").doc("quiz_post_1").update({
      pollVotes: { [STUDENT_UID]: 0, [OTHER_UID]: 5 },
    })
  );

  // View counter increments atomically by +1 only
  await assertSucceeds(
    aliDb.collection("posts").doc("quiz_post_1").update({
      viewsCount: 1,
    })
  );
  await assertFails(
    karimDb.collection("posts").doc("quiz_post_1").update({
      viewsCount: 99,
    })
  );

  // Bounded post_likes & follows list queries succeed (limit <= 100), unbounded rejected
  await assertSucceeds(
    aliDb.collection("post_likes").where("postId", "==", "quiz_post_1").limit(50).get()
  );
  await assertFails(aliDb.collection("post_likes").get());
  await assertSucceeds(
    aliDb.collection("follows").where("targetId", "==", TEACHER_UID).limit(50).get()
  );
  await assertFails(aliDb.collection("follows").get());

  // 4. Expanded video_blobs chunk index (e.g. chunk 12 out of 14, up to 12 MB) succeeds
  await assertSucceeds(
    aliDb.collection("video_blobs").doc("blob_hd_1").set({
      ownerUid: STUDENT_UID,
      totalChunks: 14,
      totalBytes: 7500000,
      mimeType: "video/mp4",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("video_blobs").doc("blob_hd_1").collection("chunks").doc("12").set({
      ownerUid: STUDENT_UID,
      index: 12,
      dataBase64: "AAAAIGZ0eXBpc29t",
      createdAt: created,
    })
  );
});

test("Challenge rooms: invite code, public call, spectator stage request, voice/mic lock, stop room, and kick", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const created = pastDate();

  // 1. Ali creates an INVITE_CODE challenge room and matching code lookup entry
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_code_1").set({
      hostId: STUDENT_UID,
      hostName: "علي بن يوسف",
      hostAvatarBase64: "",
      hostVerifiedTeacher: false,
      title: "تحدي الدوال الأسية",
      subject: "رياضيات",
      cohortKey: "3AS_SCI",
      description: "حل التمرين رقم 3",
      topicImageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      inviteCode: "K8M4P2",
      mode: "INVITE_CODE",
      publicInvite: false,
      allowSpectators: true,
      status: "ACTIVE",
      micLockedAll: false,
      activeSpeakerUid: "",
      activeSpeakerName: "",
      speakerIds: [STUDENT_UID],
      viewerIds: [],
      requestSpeakerIds: [],
      mutedSpeakerIds: [],
      kickedIds: [],
      participantNames: { [STUDENT_UID]: "علي بن يوسف" },
      participantVerified: { [STUDENT_UID]: false },
      broadcastSentAtMs: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("challenge_codes").doc("K8M4P2").set({
      inviteCode: "K8M4P2",
      roomId: "ch_code_1",
      hostId: STUDENT_UID,
      hostName: "علي بن يوسف",
      title: "تحدي الدوال الأسية",
      subject: "رياضيات",
      status: "ACTIVE",
      createdAt: created,
    })
  );

  // Listing all codes is denied, direct lookup by exact code succeeds
  await assertFails(karimDb.collection("challenge_codes").get());
  await assertSucceeds(karimDb.collection("challenge_codes").doc("K8M4P2").get());

  // Karim joins via invite code as speaker; cannot tamper with hostId
  await assertFails(
    karimDb.collection("challenge_rooms").doc("ch_code_1").update({
      hostId: OTHER_UID,
      speakerIds: [STUDENT_UID, OTHER_UID],
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    karimDb.collection("challenge_rooms").doc("ch_code_1").update({
      speakerIds: [STUDENT_UID, OTHER_UID],
      participantNames: { [STUDENT_UID]: "علي بن يوسف", [OTHER_UID]: "كريم مراد" },
      participantVerified: { [STUDENT_UID]: false, [OTHER_UID]: false },
      updatedAt: pastDate(2000),
    })
  );

  // 2. Teacher creates a PUBLIC_CALL challenge room + sends CHALLENGE_INVITE notification
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").set({
      hostId: TEACHER_UID,
      hostName: "أمينة أستاذة",
      hostAvatarBase64: "",
      hostVerifiedTeacher: true,
      title: "مراجعة شاملة في الفيزياء",
      subject: "فيزياء",
      cohortKey: "3AS_SCI",
      description: "",
      topicImageBase64: "",
      inviteCode: "PH99AA",
      mode: "PUBLIC_CALL",
      publicInvite: true,
      allowSpectators: true,
      status: "ACTIVE",
      micLockedAll: false,
      activeSpeakerUid: "",
      activeSpeakerName: "",
      speakerIds: [TEACHER_UID],
      viewerIds: [],
      requestSpeakerIds: [],
      mutedSpeakerIds: [],
      kickedIds: [],
      participantNames: { [TEACHER_UID]: "أمينة أستاذة" },
      participantVerified: { [TEACHER_UID]: true },
      broadcastSentAtMs: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("users").doc(STUDENT_UID).collection("notifications").doc("notif_ch_1").set({
      targetUserId: STUDENT_UID,
      actorId: TEACHER_UID,
      actorName: "أمينة أستاذة",
      type: "CHALLENGE_INVITE",
      message: "أمينة أستاذة تدعوك لحل تمرين",
      referenceId: "ch_pub_1",
      read: false,
      createdAt: created,
    })
  );

  // Ali enters as spectator
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").update({
      viewerIds: [STUDENT_UID],
      participantNames: { [TEACHER_UID]: "أمينة أستاذة", [STUDENT_UID]: "علي بن يوسف" },
      participantVerified: { [TEACHER_UID]: true, [STUDENT_UID]: false },
      updatedAt: pastDate(1800),
    })
  );

  // Spectator CANNOT post text or audio messages before stage approval
  await assertFails(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_spec_fail").set({
      roomId: "ch_pub_1",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "محاولة إرسال كمشاهد",
      createdAt: pastDate(1700),
    })
  );

  // Spectator submits stage request, Teacher approves
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").update({
      requestSpeakerIds: [STUDENT_UID],
      updatedAt: pastDate(1600),
    })
  );
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").update({
      speakerIds: [TEACHER_UID, STUDENT_UID],
      viewerIds: [],
      requestSpeakerIds: [],
      updatedAt: pastDate(1500),
    })
  );

  // Promoted speaker can toggle active speaking indicator + send text/voice note
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").update({
      activeSpeakerUid: STUDENT_UID,
      activeSpeakerName: "علي بن يوسف",
      updatedAt: pastDate(1400),
    })
  );
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_voice_ok").set({
      roomId: "ch_pub_1",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "",
      audioBase64: "AAAAIGZ0eXBpc29tSVNP",
      audioDurationSec: 8,
      createdAt: pastDate(1300),
    })
  );

  // Teacher locks global mic -> voice note & speaking indicator blocked, text comment still allowed
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").update({
      micLockedAll: true,
      activeSpeakerUid: "",
      activeSpeakerName: "",
      updatedAt: pastDate(1200),
    })
  );
  await assertFails(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").update({
      activeSpeakerUid: STUDENT_UID,
      activeSpeakerName: "علي بن يوسف",
      updatedAt: pastDate(1150),
    })
  );
  await assertFails(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_voice_locked").set({
      roomId: "ch_pub_1",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "",
      audioBase64: "AAAAIGZ0eXBpc29tSVNP",
      audioDurationSec: 5,
      createdAt: pastDate(1100),
    })
  );
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_text_ok").set({
      roomId: "ch_pub_1",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "المايك مقفول، ها هو حلي مكتوباً",
      createdAt: pastDate(1050),
    })
  );

  // Teacher kicks Ali -> Ali cannot read room or write messages
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").update({
      speakerIds: [TEACHER_UID],
      kickedIds: [STUDENT_UID],
      updatedAt: pastDate(900),
    })
  );
  await assertFails(aliDb.collection("challenge_rooms").doc("ch_pub_1").get());
  await assertFails(
    aliDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_kicked_fail").set({
      roomId: "ch_pub_1",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "لن ينجح",
      createdAt: pastDate(800),
    })
  );

  // Teacher stops the room -> even non-kicked messages rejected when STOPPED
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").update({
      status: "STOPPED",
      updatedAt: pastDate(700),
    })
  );
  await assertFails(
    teacherDb.collection("challenge_rooms").doc("ch_pub_1").collection("messages").doc("msg_stopped_fail").set({
      roomId: "ch_pub_1",
      authorId: TEACHER_UID,
      authorName: "أمينة أستاذة",
      authorVerifiedTeacher: true,
      content: "رسالة بعد الإيقاف",
      createdAt: pastDate(600),
    })
  );
});

test("Voice messages in cohort chat, VOICE/VIDEO moderation logs, and atomic comment decrement", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const created = pastDate(2000);

  // Voice message in cohort chat succeeds
  await assertSucceeds(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("voice_cohort_1").set({
      cohortId: "3AS_SCI",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      authorWilaya: "16 الجزائر",
      content: "",
      audioBase64: "AAAAIGZ0eXBpc29tSVNP",
      audioDurationSec: 6,
      createdAt: created,
    })
  );

  // Too-short empty audio without text fails
  await assertFails(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("voice_cohort_bad").set({
      cohortId: "3AS_SCI",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      content: "",
      audioBase64: "short",
      audioDurationSec: 2,
      createdAt: created,
    })
  );

  // VOICE and VIDEO moderation logs succeed
  await assertSucceeds(
    aliDb.collection("moderation_logs").doc("log_voice_1").set({
      userId: STUDENT_UID,
      userName: "علي بن يوسف",
      contentType: "VOICE",
      sourceLocation: "COHORT",
      decision: "REJECTED",
      category: "GEMINI_AI_VOICE",
      reason: "ذكر رقم هاتف أو مخالفة صوتية",
      contentPreview: "رسالة صوتية مرفوضة",
      severityScore: 7,
      actionTaken: "WARNED",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("moderation_logs").doc("log_video_1").set({
      userId: STUDENT_UID,
      userName: "علي بن يوسف",
      contentType: "VIDEO",
      sourceLocation: "POST",
      decision: "REJECTED",
      category: "GEMINI_AI_REEL",
      reason: "محتوى ريلز غير تعليمي أو مخالف",
      contentPreview: "فيديو ريلز",
      severityScore: 8,
      actionTaken: "SUSPENDED",
      createdAt: created,
    })
  );

  // Post commentsCount increment & decrement (-1 when >= 1) succeed
  await assertSucceeds(
    aliDb.collection("posts").doc("post_comment_dec").set({
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorShortId: "DZ-4829",
      authorVerifiedTeacher: false,
      cohortKey: "3AS_SCI",
      wilayaCode: 16,
      subjectTag: "رياضيات",
      content: "سؤال في الدوال",
      likesCount: 0,
      commentsCount: 0,
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );
  await assertSucceeds(
    aliDb.collection("posts").doc("post_comment_dec").update({ commentsCount: 1 })
  );
  await assertSucceeds(
    aliDb.collection("posts").doc("post_comment_dec").update({ commentsCount: 0 })
  );
  await assertFails(
    aliDb.collection("posts").doc("post_comment_dec").update({ commentsCount: -1 })
  );
});

test("Notifications (MESSAGE, NEW_POST) and Challenge arena live quiz rounds & bounded scoreboard", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const created = pastDate(2000);

  // 1. MESSAGE & NEW_POST notifications succeed with actorId == auth.uid, fail on spoofed actorId or bad type
  await assertSucceeds(
    aliDb.collection("users").doc(OTHER_UID).collection("notifications").doc("notif_msg_1").set({
      targetUserId: OTHER_UID,
      actorId: STUDENT_UID,
      actorName: "علي بن يوسف",
      type: "MESSAGE",
      message: "أرسل لك رسالة جديدة",
      referenceId: "conv_1",
      read: false,
      createdAt: created,
    })
  );
  await assertSucceeds(
    teacherDb.collection("users").doc(STUDENT_UID).collection("notifications").doc("notif_post_1").set({
      targetUserId: STUDENT_UID,
      actorId: TEACHER_UID,
      actorName: "أمينة أستاذة",
      type: "NEW_POST",
      message: "نشرت ملخصاً جديداً",
      referenceId: "post_123",
      read: false,
      createdAt: created,
    })
  );
  await assertFails(
    karimDb.collection("users").doc(STUDENT_UID).collection("notifications").doc("notif_spoof").set({
      targetUserId: STUDENT_UID,
      actorId: TEACHER_UID,
      actorName: "منتحل",
      type: "MESSAGE",
      message: "انتحال",
      read: false,
      createdAt: created,
    })
  );

  // 2. Host creates ChallengeRoom with difficulty & rewardPoints, launches quiz round
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_quiz_1").set({
      hostId: TEACHER_UID,
      hostName: "أمينة أستاذة",
      hostAvatarBase64: "",
      hostVerifiedTeacher: true,
      title: "أولمبياد الفيزياء المباشر",
      subject: "فيزياء",
      cohortKey: "3AS_SCI",
      description: "تحدي سريع",
      topicImageBase64: "",
      inviteCode: "QZ2026",
      mode: "PUBLIC_CALL",
      publicInvite: true,
      allowSpectators: true,
      status: "ACTIVE",
      difficulty: "HARD",
      rewardPoints: 30,
      micLockedAll: false,
      activeSpeakerUid: "",
      activeSpeakerName: "",
      speakerIds: [TEACHER_UID, STUDENT_UID],
      viewerIds: [OTHER_UID],
      requestSpeakerIds: [],
      mutedSpeakerIds: [],
      kickedIds: [],
      participantNames: {
        [TEACHER_UID]: "أمينة أستاذة",
        [STUDENT_UID]: "علي بن يوسف",
        [OTHER_UID]: "كريم مراد",
      },
      participantVerified: { [TEACHER_UID]: true, [STUDENT_UID]: false, [OTHER_UID]: false },
      scoreboard: {},
      activeQuestion: "",
      quizOptions: [],
      correctOptionIndex: -1,
      quizAnswers: {},
      roundEndsAtMs: 0,
      roundNumber: 0,
      broadcastSentAtMs: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      activeQuestion: "ما هي وحدة الطاقة الحركية؟",
      quizOptions: ["الجول", "الواط", "النيوتن"],
      correctOptionIndex: 0,
      quizAnswers: {},
      roundEndsAtMs: Date.now() + 60000,
      roundNumber: 1,
      updatedAt: pastDate(1500),
    })
  );

  // Participant (Ali) submits valid answer & increments own scoreboard within rewardPoints -> succeeds
  await assertSucceeds(
    aliDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      [`quizAnswers.${STUDENT_UID}`]: 0,
      [`scoreboard.${STUDENT_UID}`]: 30,
      updatedAt: pastDate(1200),
    })
  );

  // Answering a second time in the same round fails
  await assertFails(
    aliDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      [`quizAnswers.${STUDENT_UID}`]: 1,
      [`scoreboard.${STUDENT_UID}`]: 32,
      updatedAt: pastDate(1100),
    })
  );

  // Spectator (Karim) inflating scoreboard beyond rewardPoints fails
  await assertFails(
    karimDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      [`quizAnswers.${OTHER_UID}`]: 0,
      [`scoreboard.${OTHER_UID}`]: 999,
      updatedAt: pastDate(1000),
    })
  );

  // Spectator (Karim) submitting valid answer succeeds, and host can award bonus points
  await assertSucceeds(
    karimDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      [`quizAnswers.${OTHER_UID}`]: 2,
      [`scoreboard.${OTHER_UID}`]: 2,
      updatedAt: pastDate(900),
    })
  );
  await assertSucceeds(
    teacherDb.collection("challenge_rooms").doc("ch_quiz_1").update({
      [`scoreboard.${OTHER_UID}`]: 7,
      updatedAt: pastDate(800),
    })
  );
});

test("Daily active student visits tracking, expanded moderation_logs metadata, and admin oversight across chats and challenges", async () => {
  await seedUsers();
  const aliDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const karimDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext("real_admin", {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const created = pastDate(2000);
  const dateKey = "2026-12-10";
  const aliVisitId = `${dateKey}_${STUDENT_UID}`;

  // 1. User records own daily app visit (create + increment update), cannot spoof another user or list all visits
  await assertSucceeds(
    aliDb.collection("daily_visits").doc(aliVisitId).set({
      uid: STUDENT_UID,
      dateKey,
      shortId: "DZ-4829",
      fullName: "علي بن يوسف",
      role: "STUDENT",
      wilayaName: "16 الجزائر",
      cohortKey: "3AS_SCI",
      visitCount: 1,
      lastSeenAtMs: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliDb.collection("daily_visits").doc(aliVisitId).update({
      shortId: "DZ-4829",
      fullName: "علي بن يوسف",
      role: "STUDENT",
      wilayaName: "16 الجزائر",
      cohortKey: "3AS_SCI",
      visitCount: 2,
      lastSeenAtMs: Date.now(),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    karimDb.collection("daily_visits").doc(aliVisitId).get()
  );
  await assertFails(
    karimDb.collection("daily_visits").doc(aliVisitId).update({
      visitCount: 3,
      lastSeenAtMs: Date.now(),
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    aliDb.collection("daily_visits").where("dateKey", "==", dateKey).get()
  );
  await assertFails(
    karimDb.collection("daily_visits").doc(`${dateKey}_${STUDENT_UID}`).set({
      uid: STUDENT_UID,
      dateKey,
      fullName: "منتحل",
      role: "STUDENT",
      visitCount: 1,
      lastSeenAtMs: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin CAN list all daily_visits for any dateKey
  await assertSucceeds(
    adminDb.collection("daily_visits").where("dateKey", "==", dateKey).get()
  );

  // 2. Expanded moderation_logs fields (userShortId, userWilaya, targetParentId, longer preview/reason) succeed
  await assertSucceeds(
    aliDb.collection("moderation_logs").doc("log_rich_1").set({
      userId: STUDENT_UID,
      userName: "علي بن يوسف",
      userShortId: "DZ-4829",
      userWilaya: "16 الجزائر",
      targetParentId: "3AS_SCI",
      contentType: "TEXT",
      sourceLocation: "COHORT",
      decision: "REJECTED",
      category: "GEMINI_AI_TEXT",
      reason: "تم حذف الرسالة بسبب مخالفة قواعد الاحترام والنقاش التعليمي المحترم",
      contentPreview: "رسالة طويلة تحتوي على نص مرفوض للمراجعة الكاملة من طرف الإدارة في لوحة الرقابة",
      severityScore: 7,
      actionTaken: "DELETED",
      createdAt: created,
    })
  );
  await assertSucceeds(adminDb.collection("moderation_logs").get());

  // 3. Admin can list & inspect teacher group chats, cohort chats, private rooms, and challenge rooms + delete any message/room
  await assertSucceeds(
    adminDb.collection("cohort_chats").doc("TG_MATH_SEC").collection("messages").get()
  );
  await assertSucceeds(
    aliDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("msg_admin_del").set({
      cohortId: "3AS_SCI",
      authorId: STUDENT_UID,
      authorName: "علي بن يوسف",
      authorVerifiedTeacher: false,
      authorWilaya: "16 الجزائر",
      content: "رسالة للمراقبة الإدارية",
      createdAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").get()
  );
  await assertSucceeds(
    adminDb.collection("cohort_chats").doc("3AS_SCI").collection("messages").doc("msg_admin_del").delete()
  );
  await assertSucceeds(adminDb.collection("challenge_rooms").get());
});



