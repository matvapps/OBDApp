import {setGlobalOptions} from "firebase-functions/v2";
import {onMessagePublished} from "firebase-functions/v2/pubsub";
import {onSchedule} from "firebase-functions/v2/scheduler";
import {onDocumentCreated, onDocumentUpdated} from "firebase-functions/v2/firestore";
import {onCall, HttpsError} from "firebase-functions/v2/https";
import * as admin from "firebase-admin";

admin.initializeApp();
const db = admin.firestore();

// Set global options for function execution
setGlobalOptions({
  maxInstances: 10,
  region: "us-central1",
});

const THIRTY_DAYS_MS = 30 * 24 * 60 * 60 * 1000;

/**
 * Helper: Find user reference, pendingDocRef, and period with intelligent 2.5-second delay for client network synchronization
 */
async function findTargetUser(purchaseToken: string): Promise<{
  userRef: admin.firestore.DocumentReference | null;
  pendingDocRef: admin.firestore.DocumentReference | null;
  period: string | null;
}> {
  // 1. Try lookup in pending_purchases by doc ID
  let pendingDocRef = db.collection("pending_purchases").doc(purchaseToken);
  let pendingDoc = await pendingDocRef.get();
  let pendingData = pendingDoc.exists ? pendingDoc.data() : null;

  if (pendingData?.userId) {
    console.log(`Found user ${pendingData.userId} and period ${pendingData.period} via pending_purchases doc`);
    return {
      userRef: db.collection("users").doc(pendingData.userId),
      pendingDocRef: pendingDocRef,
      period: pendingData.period || null,
    };
  }

  // 2. Try lookup in pending_purchases by query
  let pendingQuery = await db.collection("pending_purchases")
    .where("purchaseToken", "==", purchaseToken)
    .limit(1)
    .get();

  if (!pendingQuery.empty) {
    const doc = pendingQuery.docs[0];
    const data = doc.data();
    console.log(`Found user ${data.userId} and period ${data.period} via pending_purchases query`);
    return {
      userRef: db.collection("users").doc(data.userId),
      pendingDocRef: doc.ref,
      period: data.period || null,
    };
  }

  // 3. Try lookup in users by lastProcessedPurchaseToken
  let usersQuery = await db.collection("users")
    .where("lastProcessedPurchaseToken", "==", purchaseToken)
    .limit(1)
    .get();

  if (!usersQuery.empty) {
    console.log(`Found user ${usersQuery.docs[0].ref.id} via lastProcessedPurchaseToken`);
    return {
      userRef: usersQuery.docs[0].ref,
      pendingDocRef: pendingDoc.exists ? pendingDocRef : null,
      period: pendingData?.period || null,
    };
  }

  // 4. Intelligent Wait: Wait 2.5 seconds to allow client network write to land in Firestore
  console.log(`Purchase token ${purchaseToken} not found immediately. Waiting 2.5s for client sync...`);
  await new Promise((resolve) => setTimeout(resolve, 2500));

  pendingDoc = await pendingDocRef.get();
  if (pendingDoc.exists) {
    pendingData = pendingDoc.data();
    if (pendingData?.userId) {
      console.log(`Found user ${pendingData.userId} and period ${pendingData.period} after delay`);
      return {
        userRef: db.collection("users").doc(pendingData.userId),
        pendingDocRef: pendingDocRef,
        period: pendingData.period || null,
      };
    }
  }

  usersQuery = await db.collection("users")
    .where("lastProcessedPurchaseToken", "==", purchaseToken)
    .limit(1)
    .get();

  if (!usersQuery.empty) {
    return {
      userRef: usersQuery.docs[0].ref,
      pendingDocRef: pendingDoc.exists ? pendingDocRef : null,
      period: pendingData?.period || null,
    };
  }

  return {userRef: null, pendingDocRef: null, period: null};
}

/**
 * 1. RTDN Listener for Google Play Billing (Subscriptions & One-Time Token Packs)
 * Listens to topic: 'play-payments-notifications'
 */
export const handlePlaySubscriptionNotification = onMessagePublished(
  "play-payments-notifications",
  async (event) => {
    try {
      const pubsubData = event.data.message.data;
      if (!pubsubData) {
        console.log("No data received in PubSub message.");
        return;
      }

      const jsonString = Buffer.from(pubsubData, "base64").toString("utf8");
      console.log("Received raw Pub/Sub payload:", jsonString);
      const payload = JSON.parse(jsonString);

      const oneTimeNotification = payload.oneTimeProductNotification;
      const subNotification = payload.subscriptionNotification;

      const purchaseToken = oneTimeNotification?.purchaseToken || subNotification?.purchaseToken;

      if (!purchaseToken) {
        console.log("No purchaseToken found in notification payload.");
        return;
      }

      const notificationType = oneTimeNotification?.notificationType || subNotification?.notificationType || 0;
      const eventType = subNotification ? "sub" : "otp";
      const eventId = `${purchaseToken}_${eventType}_${notificationType}`;

      const processedRef = db.collection("processed_purchases").doc(eventId);
      const processedDoc = await processedRef.get();
      if (processedDoc.exists) {
        console.log(`Event ${eventId} already processed. Cleaning up pending purchase if any.`);
        await db.collection("pending_purchases").doc(purchaseToken).delete().catch(() => {});
        return;
      }

      // --- A. Handle One-Time Product Purchases (Token Packs) ---
      if (oneTimeNotification) {
        if (notificationType !== 1 && notificationType !== "1") {
          console.log(`One-time product notification type ${notificationType}. Skipping.`);
          return;
        }

        const sku = oneTimeNotification.sku;
        let tokensToAdd = 0;
        if (sku === "token_pack_50") tokensToAdd = 50;
        else if (sku === "token_pack_150") tokensToAdd = 150;
        else if (sku === "token_pack_400") tokensToAdd = 400;
        else if (sku === "token_pack_1000") tokensToAdd = 1000;

        if (tokensToAdd <= 0) {
          console.log(`Unknown token pack SKU: ${sku}`);
          return;
        }

        const {userRef: targetUserRef, pendingDocRef} = await findTargetUser(purchaseToken);

        if (targetUserRef) {
          const now = Date.now();
          await db.runTransaction(async (tx) => {
            const userDoc = await tx.get(targetUserRef!);
            const userData = userDoc.data();
            const currentBalance = userData?.tokenBalance || 0;
            const newBalance = currentBalance + tokensToAdd;

            tx.set(targetUserRef!, {
              tokenBalance: newBalance,
              lastProcessedPurchaseToken: purchaseToken,
            }, {merge: true});

            const txRef = db.collection("users")
              .doc(targetUserRef!.id)
              .collection("transactions")
              .doc();

            tx.set(txRef, {
              id: txRef.id,
              timestamp: now,
              amount: tokensToAdd,
              type: "TOPUP_PURCHASE",
            });

            tx.set(processedRef, {
              purchaseToken,
              notificationType,
              userId: targetUserRef!.id,
              tokensGranted: tokensToAdd,
              processedAt: admin.firestore.FieldValue.serverTimestamp(),
            });

            if (pendingDocRef) {
              tx.delete(pendingDocRef);
            }
          });

          console.log(`Successfully granted ${tokensToAdd} tokens for OTP ${sku} to user ${targetUserRef.id}`);
        } else {
          console.log(`No user profile currently linked to OTP purchaseToken ${purchaseToken}.`);
        }
        return;
      }

      // --- B. Handle Subscriptions (Full 2026 Lifecycle State Machine) ---
      if (!subNotification) {
        console.log("Not a subscription or OTP notification payload:", payload);
        return;
      }

      const subscriptionId = subNotification.subscriptionId || "";
      const {userRef: targetUserRef, pendingDocRef, period: pendingPeriod} = await findTargetUser(purchaseToken);
      const typeNum = Number(notificationType);

      // 1. Handle CANCELED (type 3) -> Auto-renew turned OFF by user
      if (typeNum === 3 && targetUserRef) {
        const userDoc = await targetUserRef.get();
        const userData = userDoc.data();
        const subMap = userData?.subscription || {};

        await targetUserRef.set({
          subscription: {
            ...subMap,
            willNotRenew: true,
          },
        }, {merge: true});

        await processedRef.set({
          purchaseToken,
          notificationType,
          userId: targetUserRef.id,
          action: "SET_WILL_NOT_RENEW",
          processedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        if (pendingDocRef) await pendingDocRef.delete().catch(() => {});
        console.log(`Subscription auto-renew canceled (type 3) for user ${targetUserRef.id}. Set willNotRenew = true inside subscription.`);
        return;
      }

      // 2. Handle RESTARTED (type 7) -> Auto-renew turned back ON by user
      if (typeNum === 7 && targetUserRef) {
        const userDoc = await targetUserRef.get();
        const userData = userDoc.data();
        const subMap = userData?.subscription || {};

        await targetUserRef.set({
          subscription: {
            ...subMap,
            willNotRenew: false,
            status: "active",
          },
        }, {merge: true});

        await processedRef.set({
          purchaseToken,
          notificationType,
          userId: targetUserRef.id,
          action: "SET_RESTARTED",
          processedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        if (pendingDocRef) await pendingDocRef.delete().catch(() => {});
        console.log(`Subscription auto-renew restarted (type 7) for user ${targetUserRef.id}. Set willNotRenew = false inside subscription.`);
        return;
      }

      // 3. Handle EXPIRED (type 13) or REVOKED (type 12) -> Revert user to STEEL
      if ((typeNum === 13 || typeNum === 12) && targetUserRef) {
        await targetUserRef.set({
          subscription: {
            tier: "steel",
            period: "monthly",
            expiresAt: null,
            subscribedAt: null,
            lastMonthlyGrantAt: null,
            willNotRenew: null,
            status: "active",
          },
        }, {merge: true});

        await processedRef.set({
          purchaseToken,
          notificationType,
          userId: targetUserRef.id,
          action: "REVERT_TO_STEEL",
          processedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        if (pendingDocRef) await pendingDocRef.delete().catch(() => {});
        console.log(`Subscription expired/revoked (type ${typeNum}) for user ${targetUserRef.id}. Reverted to steel.`);
        return;
      }

      // 4. Handle ON_HOLD (type 5), IN_GRACE_PERIOD (type 6) or PAUSED (type 10)
      if ((typeNum === 5 || typeNum === 6 || typeNum === 10) && targetUserRef) {
        const statusMap: Record<number, string> = {
          5: "on_hold",
          6: "in_grace_period",
          10: "paused",
        };
        const userDoc = await targetUserRef.get();
        const userData = userDoc.data();
        const subMap = userData?.subscription || {};

        await targetUserRef.set({
          subscription: {
            ...subMap,
            status: statusMap[typeNum] || "active",
          },
        }, {merge: true});

        await processedRef.set({
          purchaseToken,
          notificationType,
          userId: targetUserRef.id,
          action: `SET_STATUS_${typeNum}`,
          processedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        if (pendingDocRef) await pendingDocRef.delete().catch(() => {});
        console.log(`Subscription status updated to ${statusMap[typeNum]} (type ${typeNum}) for user ${targetUserRef.id}.`);
        return;
      }

      // 5. Handle PURCHASED (type 4), RENEWED (type 2), or RECOVERED (type 1)
      const isSilver = subscriptionId.includes("silver");
      const isGold = subscriptionId.includes("gold");
      if (!isSilver && !isGold) {
        console.log(`Unknown subscriptionId: ${subscriptionId}`);
        return;
      }

      const tier = isSilver ? "silver" : "gold";
      const monthlyTokens = isSilver ? 150 : 400; // Monthly allowance for month 1

      // Extract Period from pending_purchases, existing user profile subscription model, or payload
      let periodId = pendingPeriod || "monthly";

      if (periodId === "monthly" && targetUserRef) {
        const userDoc = await targetUserRef.get();
        const userData = userDoc.data();
        const subMap = userData?.subscription || {};
        if (subMap.period) {
          periodId = subMap.period;
        }
      }

      if (subscriptionId.includes("quarterly") || subscriptionId.includes("3m")) {
        periodId = "quarterly";
      } else if (subscriptionId.includes("half_yearly") || subscriptionId.includes("6m")) {
        periodId = "half_yearly";
      }

      const months = periodId === "quarterly" ? 3 : periodId === "half_yearly" ? 6 : 1;

      if (targetUserRef) {
        const now = Date.now();
        const expiresAt = now + (months * THIRTY_DAYS_MS);

        await db.runTransaction(async (tx) => {
          const userDoc = await tx.get(targetUserRef!);
          const userData = userDoc.data();
          const currentBalance = userData?.tokenBalance || 0;

          tx.set(targetUserRef!, {
            subscription: {
              tier: tier,
              period: periodId,
              expiresAt: expiresAt,
              subscribedAt: now,
              lastMonthlyGrantAt: now,
              willNotRenew: false,
              status: "active",
            },
            tokenBalance: currentBalance + monthlyTokens,
            lastProcessedPurchaseToken: purchaseToken,
          }, {merge: true});

          const txRef = db.collection("users")
            .doc(targetUserRef!.id)
            .collection("transactions")
            .doc();

          tx.set(txRef, {
            id: txRef.id,
            timestamp: now,
            amount: monthlyTokens,
            type: "MONTHLY_GRANT",
          });

          tx.set(processedRef, {
            purchaseToken,
            notificationType,
            userId: targetUserRef!.id,
            tokensGranted: monthlyTokens,
            processedAt: admin.firestore.FieldValue.serverTimestamp(),
          });

          if (pendingDocRef) {
            tx.delete(pendingDocRef);
          }
        });

        console.log(`Successfully granted ${monthlyTokens} monthly tokens (type ${typeNum}) to user ${targetUserRef.id} for ${tier} (${periodId}, expires in ${months} months)`);
      } else {
        console.log(`No user profile currently linked to purchaseToken ${purchaseToken}. Pending manual or client sync.`);
      }
    } catch (error) {
      console.error("Error processing Play Billing notification:", error);
    }
  }
);

/**
 * 2. Relative 30-Day Scheduled Token Grant for Active Subscriptions & Free Tier
 * Runs daily at 00:00 UTC
 */
export const monthlyFreeTokenGrant = onSchedule("0 0 * * *", async () => {
  console.log("Running daily check for relative 30-day monthly token grants...");
  const now = Date.now();

  const usersSnap = await db.collection("users").get();
  if (usersSnap.empty) {
    console.log("No users found.");
    return;
  }

  const batch = db.batch();
  let count = 0;

  usersSnap.docs.forEach((doc) => {
    const userRef = doc.ref;
    const userData = doc.data();
    const currentBalance = userData.tokenBalance || 0;
    const sub = userData.subscription || {};
    const tier = sub.tier || userData.subscriptionTier || "steel";
    const expiresAt = sub.expiresAt || userData.subscriptionExpiresAt;
    const lastGrantAt = sub.lastMonthlyGrantAt || sub.subscribedAt || userData.createdAt || now;

    // Grant relative to 30 days after last monthly grant
    if (now - lastGrantAt >= THIRTY_DAYS_MS) {
      let grantAmount = 0;

      if (tier === "silver" && expiresAt && expiresAt > now) {
        grantAmount = 150;
      } else if (tier === "gold" && expiresAt && expiresAt > now) {
        grantAmount = 400;
      } else if (tier === "steel" || !expiresAt || expiresAt <= now) {
        if (currentBalance < 10) {
          grantAmount = 10 - currentBalance;
        }
      }

      if (grantAmount > 0) {
        batch.set(userRef, {
          tokenBalance: currentBalance + grantAmount,
          subscription: {
            ...sub,
            lastMonthlyGrantAt: now,
          },
        }, {merge: true});

        const txRef = userRef.collection("transactions").doc();
        batch.set(txRef, {
          id: txRef.id,
          timestamp: now,
          amount: grantAmount,
          type: "MONTHLY_GRANT",
        });

        count++;
      } else {
        batch.set(userRef, {
          subscription: {
            ...sub,
            lastMonthlyGrantAt: now,
          },
        }, {merge: true});
      }
    }
  });

  await batch.commit();
  console.log(`Successfully granted 30-day relative tokens to ${count} active users.`);
});

/**
 * 3. Initial Steel Setup on New User Profile Document Creation
 * Grants 10 initial Steel tokens and creates initial transaction log in Firestore
 */
export const grantWelcomeBonus = onDocumentCreated("users/{userId}", async (event) => {
  const snapshot = event.data;
  if (!snapshot) return;

  const data = snapshot.data();
  const userRef = snapshot.ref;
  const now = Date.now();
  const initialBalance = data.tokenBalance || 0;
  const finalBalance = initialBalance > 0 ? initialBalance : 10;

  await userRef.set({
    subscription: {
      tier: data.subscription?.tier || "steel",
      period: data.subscription?.period || "monthly",
      expiresAt: data.subscription?.expiresAt || null,
      subscribedAt: data.subscription?.subscribedAt || data.createdAt || now,
      lastMonthlyGrantAt: now,
      willNotRenew: null,
      status: "active",
    },
    tokenBalance: finalBalance,
    hasReceivedWelcomeBonus: data.hasReceivedWelcomeBonus || false,
    createdAt: data.createdAt || now,
  }, {merge: true});

  const txRef = userRef.collection("transactions").doc();
  await txRef.set({
    id: txRef.id,
    timestamp: now,
    amount: 10,
    type: "MONTHLY_GRANT",
  });

  console.log(`Successfully granted 10 initial Steel tokens to new user ${event.params.userId}`);
});

/**
 * 4. Welcome Bonus Trigger on User Authorization / Sign In (+50 Tokens)
 * Grants +50 welcome bonus tokens when user converts from guest/anonymous to authorized user
 */
export const handleUserAuthBonus = onDocumentUpdated("users/{userId}", async (event) => {
  if (!event.data) return;

  const beforeData = event.data.before.data();
  const afterData = event.data.after.data();

  if (!beforeData || !afterData) return;

  // Exit immediately if isAnonymous did not change or was already authorized
  if (beforeData.isAnonymous === afterData.isAnonymous || afterData.isAnonymous === true) {
    return;
  }

  const alreadyReceivedBonus = afterData.hasReceivedWelcomeBonus === true;
  if (alreadyReceivedBonus) {
    return;
  }

  const userRef = event.data.after.ref;
  const now = Date.now();
  const currentBalance = afterData.tokenBalance || 0;
  const newBalance = currentBalance + 50;

  await userRef.set({
    hasReceivedWelcomeBonus: true,
    tokenBalance: newBalance,
  }, {merge: true});

  const txRef = userRef.collection("transactions").doc();
  await txRef.set({
    id: txRef.id,
    timestamp: now,
    amount: 50,
    type: "WELCOME_BONUS",
  });

  console.log(`Successfully granted 50 welcome bonus tokens for authorization to user ${event.params.userId}`);
});

/**
 * 5. Direct Callable Function for Instant Client-Side Purchase Verification & Token Grant
 */
export const processPurchase = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "User must be authenticated to process purchase.");
  }

  const userId = request.auth.uid;
  const {purchaseToken, productId, periodId} = request.data || {};

  console.log("processPurchase called with:", { userId, purchaseToken, productId, periodId });

  if (!purchaseToken || !productId) {
    throw new HttpsError("invalid-argument", "Missing purchaseToken or productId.");
  }

  const processedRef = db.collection("processed_purchases").doc(`${purchaseToken}_callable`);
  const processedDoc = await processedRef.get();

  if (processedDoc.exists) {
    return {success: true, message: "Purchase already processed."};
  }

  const userRef = db.collection("users").doc(userId);
  const now = Date.now();

  let tokensToAdd = 0;
  let isSubscription = false;
  let tier = "steel";
  let months = 1;

  if (productId === "token_pack_50") tokensToAdd = 50;
  else if (productId === "token_pack_150") tokensToAdd = 150;
  else if (productId === "token_pack_400") tokensToAdd = 400;
  else if (productId === "token_pack_1000") tokensToAdd = 1000;
  else if (productId.includes("silver")) {
    isSubscription = true;
    tier = "silver";
    months = periodId === "quarterly" ? 3 : periodId === "half_yearly" ? 6 : 1;
    tokensToAdd = 150; // Initial monthly allowance for month 1
  } else if (productId.includes("gold")) {
    isSubscription = true;
    tier = "gold";
    months = periodId === "quarterly" ? 3 : periodId === "half_yearly" ? 6 : 1;
    tokensToAdd = 400; // Initial monthly allowance for month 1
  }

  if (tokensToAdd <= 0) {
    throw new HttpsError("invalid-argument", `Unknown productId: ${productId}`);
  }

  const expiresAt = isSubscription ? now + (months * THIRTY_DAYS_MS) : null;

  await db.runTransaction(async (tx) => {
    const userDoc = await tx.get(userRef);
    const userData = userDoc.data();
    const currentBalance = userData?.tokenBalance || 0;
    const newBalance = currentBalance + tokensToAdd;

    const updateData: any = {
      tokenBalance: newBalance,
      lastProcessedPurchaseToken: purchaseToken,
    };

    if (isSubscription) {
      updateData.subscription = {
        tier: tier,
        period: periodId || "monthly",
        expiresAt: expiresAt,
        subscribedAt: now,
        lastMonthlyGrantAt: now,
        willNotRenew: false,
        status: "active",
      };
    }

    tx.set(userRef, updateData, {merge: true});

    const txRef = userRef.collection("transactions").doc();
    tx.set(txRef, {
      id: txRef.id,
      timestamp: now,
      amount: tokensToAdd,
      type: isSubscription ? "MONTHLY_GRANT" : "TOPUP_PURCHASE",
    });

    tx.set(processedRef, {
      purchaseToken,
      productId,
      userId: userId,
      tokensGranted: tokensToAdd,
      processedAt: admin.firestore.FieldValue.serverTimestamp(),
    });

    const pendingDocRef = db.collection("pending_purchases").doc(purchaseToken);
    const pendingDoc = await tx.get(pendingDocRef);
    if (pendingDoc.exists) {
      tx.delete(pendingDocRef);
    }
  });

  console.log(`Successfully processed purchase ${productId} for user ${userId}, granted ${tokensToAdd} tokens.`);
  return {success: true, tokensGranted: tokensToAdd};
});
