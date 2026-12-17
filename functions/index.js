const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { setGlobalOptions } = require("firebase-functions/v2");
const admin = require("firebase-admin");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-mimodz-41561943-6706-4c93-b929-9967fa99540b";
const REGION = "europe-west1";

setGlobalOptions({
  region: REGION,
  maxInstances: 10,
});

const db = getFirestore(DATABASE_ID);

function sanitizeTopic(raw) {
  return String(raw || "")
    .replace(/[^a-zA-Z0-9\-_.~%]/g, "_")
    .slice(0, 120);
}

function isSeededRecord(docId, actorId) {
  const id = String(docId || "");
  const actor = String(actorId || "");
  return (
    id.startsWith("dz_") ||
    id.startsWith("seed_") ||
    actor.startsWith("seed_")
  );
}

function titleForNotification(type, actorName) {
  const name = actorName || "MIMO DZ";
  switch (type) {
    case "MESSAGE":
      return `رسالة جديدة • ${name}`;
    case "COMMENT":
      return `تعليق جديد • ${name}`;
    case "LIKE":
      return `تفاعل جديد • ${name}`;
    case "FOLLOW":
      return `متابع جديد • ${name}`;
    case "NEW_POST":
      return `منشور جديد • ${name}`;
    case "ROOM_INVITE":
      return "دعوة لغرفة دراسة";
    case "CHALLENGE_INVITE":
      return "دعوة لتحدي دراسي";
    default:
      return name;
  }
}

async function sendDataPush(target, payload) {
  const stringData = {};
  for (const [k, v] of Object.entries(payload)) {
    stringData[k] = String(v == null ? "" : v);
  }
  const message = {
    ...target,
    data: stringData,
    android: {
      priority: "high",
      ttl: 3600 * 1000,
    },
  };
  return getMessaging().send(message);
}

/**
 * 1) Instant push for direct messages, comments, likes, follows, follower posts, room & challenge invites
 */
exports.onUserNotificationCreated = onDocumentCreated(
  {
    document: "users/{uid}/notifications/{notifId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data() || {};
    const uid = event.params.uid;
    const notifId = event.params.notifId;
    const actorId = String(data.actorId || "");

    if (!uid || isSeededRecord(notifId, actorId) || actorId === uid) return;

    const type = String(data.type || "GENERAL");
    const actorName = String(data.actorName || "").trim();
    const body = String(data.message || "").trim() || "لديك إشعار جديد في MIMO DZ";
    const referenceId = String(data.referenceId || "");
    const topic = sanitizeTopic(`mimo_uid_${uid}`);

    await sendDataPush(
      { topic },
      {
        type,
        referenceId,
        actorId,
        uniqueKey: `notif_${notifId}`,
        title: titleForNotification(type, actorName),
        body: body.slice(0, 220),
      }
    );
  }
);

/**
 * 2) Instant push for public cohort & teacher group chats
 */
exports.onCohortChatMessageCreated = onDocumentCreated(
  {
    document: "cohort_chats/{chatId}/messages/{msgId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data() || {};
    const chatId = event.params.chatId;
    const msgId = event.params.msgId;
    const authorId = String(data.authorId || "");

    if (!chatId || !authorId || isSeededRecord(msgId, authorId)) return;

    const isTeacherGroup = chatId.startsWith("TG_");
    const topic = sanitizeTopic(
      isTeacherGroup ? `mimo_tg_${chatId}` : `mimo_cohort_${chatId}`
    );
    const authorName = String(data.authorName || "مستخدم").trim();
    const content = String(data.content || "").trim();
    const preview =
      content ||
      (String(data.audioBase64 || "").length > 0
        ? "أرسل رسالة صوتية"
        : "أرسل صورة في الدردشة");

    await sendDataPush(
      { topic },
      {
        type: isTeacherGroup ? "TEACHER_CHAT" : "COHORT_CHAT",
        referenceId: chatId,
        actorId: authorId,
        uniqueKey: `cohort_${chatId}_${msgId}`,
        title: isTeacherGroup
          ? `مجموعة الأساتذة • ${authorName}`
          : `دردشة الشعبة • ${authorName}`,
        body: preview.slice(0, 220),
      }
    );
  }
);

/**
 * 3) Instant push for private study room messages
 */
exports.onRoomMessageCreated = onDocumentCreated(
  {
    document: "rooms/{roomId}/messages/{msgId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data() || {};
    const roomId = event.params.roomId;
    const msgId = event.params.msgId;
    const authorId = String(data.authorId || "");

    if (!roomId || !authorId || isSeededRecord(msgId, authorId)) return;

    let memberIds = Array.isArray(data.memberIds) ? data.memberIds : [];
    let roomTitle = "غرفة دراسة";
    const roomSnap = await db.collection("rooms").doc(roomId).get().catch(() => null);
    if (roomSnap && roomSnap.exists) {
      const roomData = roomSnap.data() || {};
      if (roomData.title) roomTitle = String(roomData.title);
      if (memberIds.length === 0 && Array.isArray(roomData.memberIds)) {
        memberIds = roomData.memberIds;
      }
    }

    const recipients = Array.from(
      new Set(memberIds.map((id) => String(id || "").trim()))
    ).filter((id) => id && id !== authorId);

    if (recipients.length === 0) return;

    const authorName = String(data.authorName || "عضو").trim();
    const content = String(data.content || "").trim();
    const preview =
      content ||
      (String(data.audioBase64 || "").length > 0
        ? "أرسل رسالة صوتية"
        : "أرسل رسالة جديدة في الغرفة");

    // Batch in chunks of 5 topics using FCM topic condition to stay fast and cheap
    for (let i = 0; i < recipients.length; i += 5) {
      const chunk = recipients.slice(i, i + 5);
      const condition = chunk
        .map((uid) => `'${sanitizeTopic(`mimo_uid_${uid}`)}' in topics`)
        .join(" || ");
      await sendDataPush(
        { condition },
        {
          type: "ROOM_MESSAGE",
          referenceId: roomId,
          actorId: authorId,
          uniqueKey: `room_${roomId}_${msgId}`,
          title: `${roomTitle} • ${authorName}`,
          body: preview.slice(0, 220),
        }
      );
    }
  }
);

/**
 * 4) Instant push for new study posts to matching cohort / wilaya subscribers
 */
exports.onPostCreated = onDocumentCreated(
  {
    document: "posts/{postId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data() || {};
    const postId = event.params.postId;
    const authorId = String(data.authorId || "");

    if (!authorId || isSeededRecord(postId, authorId)) return;

    const cohortKey = String(data.cohortKey || "").trim();
    const wilayaCode = Number(data.wilayaCode || 0);
    const topicSet = new Set();
    if (cohortKey) topicSet.add(sanitizeTopic(`mimo_cohort_${cohortKey}`));
    if (wilayaCode > 0) topicSet.add(sanitizeTopic(`mimo_wilaya_${wilayaCode}`));
    if (topicSet.size === 0) topicSet.add("mimo_all");

    const topics = Array.from(topicSet);
    const target =
      topics.length === 1
        ? { topic: topics[0] }
        : { condition: topics.map((t) => `'${t}' in topics`).join(" || ") };

    const authorName = String(data.authorName || "طالب").trim();
    const titleText = String(data.title || "").trim();
    const contentText = String(data.content || "").trim();
    const subjectTag = String(data.subjectTag || "الدراسة").trim();
    const body = titleText || contentText || `نشر محتوى جديداً في ${subjectTag}`;

    await sendDataPush(
      target,
      {
        type: "NEW_POST",
        referenceId: postId,
        actorId: authorId,
        uniqueKey: `post_${postId}`,
        title: `منشور جديد من ${authorName}`,
        body: body.slice(0, 220),
      }
    );
  }
);

/**
 * 5) Instant push for official admin announcements
 */
exports.onAnnouncementCreated = onDocumentCreated(
  {
    document: "announcements/{annId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;
    const data = snap.data() || {};
    const annId = event.params.annId;
    const senderId = String(data.senderId || "");

    if (data.active === false || isSeededRecord(annId, senderId)) return;

    const targetWilayaCode = Number(data.targetWilayaCode || 0);
    const targetCohortKey = String(data.targetCohortKey || "ALL").trim();
    let topic = "mimo_all";
    if (targetWilayaCode > 0) {
      topic = sanitizeTopic(`mimo_wilaya_${targetWilayaCode}`);
    } else if (targetCohortKey && targetCohortKey !== "ALL") {
      topic = sanitizeTopic(`mimo_cohort_${targetCohortKey}`);
    }

    const title = String(data.title || "").trim() || "إعلان من إدارة MIMO DZ";
    const body = String(data.message || "").trim() || "لديك تنبيه رسمي جديد";

    await sendDataPush(
      { topic },
      {
        type: "ANNOUNCEMENT",
        referenceId: annId,
        actorId: senderId,
        uniqueKey: `ann_${annId}`,
        title: title.slice(0, 100),
        body: body.slice(0, 220),
      }
    );
  }
);
