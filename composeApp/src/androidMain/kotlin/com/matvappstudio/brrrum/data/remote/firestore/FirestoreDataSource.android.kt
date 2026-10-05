package com.matvappstudio.brrrum.data.remote.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.matvappstudio.brrrum.domain.model.SubscriptionPeriod
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.domain.model.UserSubscription
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreDataSource : RemoteTokenDataSource {
    private val firestore = FirebaseFirestore.getInstance()

    private fun userDoc(uid: String) = firestore.collection("users").document(uid)

    private fun parseUserProfile(snapshot: DocumentSnapshot): UserProfile? {
        if (!snapshot.exists()) return null
        val data = snapshot.data ?: return null

        val subMap = data["subscription"] as? Map<String, Any> ?: emptyMap()
        val now = System.currentTimeMillis()
        val expiresAt = (subMap["expiresAt"] as? Number)?.toLong() ?: (data["subscriptionExpiresAt"] as? Number)?.toLong()
        val isExpired = expiresAt != null && now > expiresAt

        val tierStr = if (isExpired) "steel" else ((subMap["tier"] as? String) ?: (data["subscriptionTier"] as? String) ?: "steel")
        val tier = SubscriptionTier.entries.find { it.id == tierStr } ?: SubscriptionTier.STEEL
        val periodStr = (subMap["period"] as? String) ?: (data["subscriptionPeriod"] as? String) ?: "monthly"
        val period = SubscriptionPeriod.entries.find { it.id == periodStr } ?: SubscriptionPeriod.MONTHLY
        val subscribedAt = (subMap["subscribedAt"] as? Number)?.toLong() ?: (data["subscriptionSubscribedAt"] as? Number)?.toLong() ?: (data["createdAt"] as? Number)?.toLong()
        val willNotRenew = (subMap["willNotRenew"] as? Boolean) ?: (data["willNotRenew"] as? Boolean)

        val subscription = UserSubscription(
            tier = tier,
            period = period,
            expiresAt = if (isExpired) null else expiresAt,
            subscribedAt = subscribedAt,
            willNotRenew = if (isExpired) null else willNotRenew
        )

        return UserProfile(
            uid = snapshot.id,
            email = data["email"] as? String,
            displayName = data["displayName"] as? String,
            photoUrl = data["photoUrl"] as? String,
            isAnonymous = data["isAnonymous"] as? Boolean ?: true,
            subscription = subscription,
            tokenBalance = (data["tokenBalance"] as? Number)?.toInt() ?: 0,
            hasReceivedWelcomeBonus = data["hasReceivedWelcomeBonus"] as? Boolean ?: false,
            dailyAdWatchCount = (data["dailyAdWatchCount"] as? Number)?.toInt() ?: 0,
            lastAdWatchDate = data["lastAdWatchDate"] as? String ?: "",
            deviceId = data["deviceId"] as? String ?: ""
        )
    }

    override suspend fun getUserProfile(uid: String): UserProfile? {
        val snapshot = userDoc(uid).get().await()
        return parseUserProfile(snapshot)
    }

    override suspend fun getGuestProfileByDeviceId(deviceId: String): UserProfile? {
        return try {
            val query = firestore.collection("users")
                .whereEqualTo("deviceId", deviceId)
                .whereEqualTo("isAnonymous", true)
                .limit(1)
                .get()
                .await()
            if (!query.isEmpty) {
                parseUserProfile(query.documents.first())
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val listener = userDoc(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(parseUserProfile(snapshot))
        }
        awaitClose { listener.remove() }
    }

    override fun observeTransactions(uid: String): Flow<List<TokenTransaction>> = callbackFlow {
        val listener = userDoc(uid).collection("transactions")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val typeStr = data["type"] as? String ?: return@mapNotNull null
                    val type = try { TransactionType.valueOf(typeStr) } catch (e: Exception) { TransactionType.ANALYSIS_SPENT }
                    
                    val timestamp = when (val ts = data["timestamp"] ?: data["createdAt"]) {
                        is Number -> ts.toLong()
                        is Timestamp -> ts.toDate().time
                        else -> System.currentTimeMillis()
                    }

                    TokenTransaction(
                        id = doc.id,
                        timestamp = timestamp,
                        amount = (data["amount"] as? Number)?.toInt() ?: 0,
                        type = type
                    )
                }
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        val now = System.currentTimeMillis()
        val data = mapOf(
            "uid" to profile.uid,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "photoUrl" to profile.photoUrl,
            "isAnonymous" to profile.isAnonymous,
            "hasReceivedWelcomeBonus" to profile.hasReceivedWelcomeBonus,
            "deviceId" to profile.deviceId,
            "createdAt" to (profile.subscription.subscribedAt ?: now),
            "tokenBalance" to profile.tokenBalance,
            "subscription" to mapOf(
                "tier" to profile.subscription.tier.id,
                "period" to profile.subscription.period.id,
                "expiresAt" to profile.subscription.expiresAt,
                "subscribedAt" to (profile.subscription.subscribedAt ?: now),
                "willNotRenew" to profile.subscription.willNotRenew
            ),
            "dailyAdWatchCount" to profile.dailyAdWatchCount,
            "lastAdWatchDate" to profile.lastAdWatchDate
        )
        userDoc(profile.uid).set(data, SetOptions.merge()).await()

        if (!profile.email.isNullOrBlank()) {
            try {
                val duplicates = firestore.collection("users")
                    .whereEqualTo("email", profile.email)
                    .get()
                    .await()
                for (doc in duplicates.documents) {
                    if (doc.id != profile.uid) {
                        doc.reference.delete().await()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction) {
        val docRef = userDoc(uid)
        val txRef = docRef.collection("transactions").document(transaction.id)

        firestore.runTransaction { tx ->
            tx.update(docRef, "tokenBalance", newBalance)

            val txData = mapOf(
                "id" to transaction.id,
                "type" to transaction.type.name,
                "amount" to transaction.amount,
                "timestamp" to transaction.timestamp
            )
            tx.set(txRef, txData)
        }.await()
    }

    override suspend fun getTransactions(uid: String): List<TokenTransaction> {
        return try {
            val snapshot = userDoc(uid).collection("transactions")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val typeStr = data["type"] as? String ?: return@mapNotNull null
                val type = try { TransactionType.valueOf(typeStr) } catch (e: Exception) { TransactionType.ANALYSIS_SPENT }
                
                val timestamp = when (val ts = data["timestamp"] ?: data["createdAt"]) {
                    is Number -> ts.toLong()
                    is Timestamp -> ts.toDate().time
                    else -> System.currentTimeMillis()
                }

                TokenTransaction(
                    id = doc.id,
                    timestamp = timestamp,
                    amount = (data["amount"] as? Number)?.toInt() ?: 0,
                    type = type
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun updateLastPurchaseToken(uid: String, purchaseToken: String) {
        try {
            userDoc(uid).update("lastProcessedPurchaseToken", purchaseToken).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun deleteUserData(uid: String) {
        try {
            val txs = userDoc(uid).collection("transactions").get().await()
            for (tx in txs.documents) {
                tx.reference.delete().await()
            }
            userDoc(uid).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun deleteUserDataByEmail(email: String) {
        try {
            if (email.isNotBlank()) {
                val query = firestore.collection("users")
                    .whereEqualTo("email", email)
                    .get()
                    .await()
                for (doc in query.documents) {
                    val txs = doc.reference.collection("transactions").get().await()
                    for (tx in txs.documents) {
                        tx.reference.delete().await()
                    }
                    doc.reference.delete().await()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun savePendingPurchase(uid: String, purchaseToken: String, sku: String, period: String) {
        try {
            val data = mapOf(
                "userId" to uid,
                "purchaseToken" to purchaseToken,
                "sku" to sku,
                "period" to period,
                "timestamp" to System.currentTimeMillis()
            )
            firestore.collection("pending_purchases").document(purchaseToken).set(data).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
