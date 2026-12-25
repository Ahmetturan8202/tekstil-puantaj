const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { logger } = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Triggered whenever a new notification document is created under notifications/{notificationId}.
 * Sends a high-priority FCM push notification to targetToken and cleans up stale/invalid tokens.
 */
exports.sendPatronPushNotification = onDocumentCreated(
  "notifications/{notificationId}",
  async (event) => {
    const snap = event.data;
    if (!snap) {
      logger.warn("Boş doküman olayı atlandı.");
      return;
    }

    const data = snap.data();
    const notificationId = event.params.notificationId;
    const targetUid = data.targetUid;
    const targetToken = data.targetToken;
    const title = data.title || "Tekstil Puantaj Bildirimi";
    const body = data.body || "Yeni bir atölye işlemi kaydedildi.";
    const eventType = data.eventType || "GENERAL";
    const companyId = data.companyId || "";

    if (!targetToken || typeof targetToken !== "string") {
      logger.info(`Token bulunamadı, bildirim yalnızca uygulama içi listeye bırakıldı (${notificationId}).`);
      await snap.ref.update({ status: "NO_TOKEN" }).catch(() => {});
      return;
    }

    const message = {
      token: targetToken,
      notification: {
        title,
        body,
      },
      data: {
        notificationId,
        eventType,
        companyId,
        title,
        body,
      },
      android: {
        priority: "high",
        notification: {
          channelId: "tekstil_yoklama_channel",
          priority: "high",
          sound: "default",
        },
      },
    };

    try {
      const response = await admin.messaging().send(message);
      logger.info(`FCM gönderildi (${notificationId}): ${response}`);
      await snap.ref.update({
        status: "SENT",
        fcmMessageId: response,
        sentAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    } catch (err) {
      const code = err?.code || "";
      logger.error(`FCM gönderim hatası (${notificationId}): ${code}`, err);

      const isInvalidToken =
        code === "messaging/registration-token-not-registered" ||
        code === "messaging/invalid-registration-token";

      if (isInvalidToken && targetUid) {
        logger.warn(`Geçersiz FCM token temizleniyor: users/${targetUid}`);
        const db = admin.firestore();
        await db.collection("users").doc(targetUid).update({
          fcmToken: admin.firestore.FieldValue.delete(),
          fcmInvalidatedAt: admin.firestore.FieldValue.serverTimestamp(),
        }).catch(() => {});
      }

      await snap.ref.update({
        status: isInvalidToken ? "INVALID_TOKEN" : "FAILED",
        errorCode: code,
      }).catch(() => {});
    }
  }
);
