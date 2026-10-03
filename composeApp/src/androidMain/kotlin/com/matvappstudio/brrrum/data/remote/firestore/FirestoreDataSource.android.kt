package com.matvappstudio.brrrum.data.remote.firestore

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.matvappstudio.brrrum.domain.model.SubscriptionTier
import com.matvappstudio.brrrum.domain.model.TokenTransaction
import com.matvappstudio.brrrum.domain.model.TransactionType
import com.matvappstudio.brrrum.domain.model.UserProfile
import kotlinx.coroutines.tasks.await

class FirestoreDataSource : RemoteTokenDataSource {
    private val firestore = FirebaseFirestore.getInstance()

    private fun userDoc(uid: String) = firestore.collection("users").document(uid)

    override suspend fun getUserProfile(uid: String): UserProfile? {
        val snapshot = userDoc(uid).get().await()
        if (!snapshot.exists()) return null

        val data = snapshot.data ?: return null
        val tokensMap = data["tokens"] as? Map<String, Any> ?: emptyMap()
        val subMap = data["subscription"] as? Map<String, Any> ?: emptyMap()

        val tierStr = subMap["tier"] as? String ?: "steel"
        val tier = SubscriptionTier.entries.find { it.id == tierStr } ?: SubscriptionTier.STEEL

        return UserProfile(
            uid = uid,
            email = data["email"] as? String,
            displayName = data["displayName"] as? String,
            photoUrl = data["photoUrl"] as? String,
            isAnonymous = data["isAnonymous"] as? Boolean ?: true,
            subscriptionTier = tier,
            subscriptionExpiresAt = (subMap["expiresAt"] as? Number)?.toLong(),
            tokenBalance = (tokensMap["balance"] as? Number)?.toInt() ?: 0,
            hasReceivedWelcomeBonus = data["hasReceivedWelcomeBonus"] as? Boolean ?: false,
            dailyAdWatchCount = (tokensMap["dailyAdWatchCount"] as? Number)?.toInt() ?: 0,
            lastAdWatchDate = tokensMap["lastAdWatchDate"] as? String ?: ""
        )
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        val data = mapOf(
            "uid" to profile.uid,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "photoUrl" to profile.photoUrl,
            "isAnonymous" to profile.isAnonymous,
            "hasReceivedWelcomeBonus" to profile.hasReceivedWelcomeBonus,
            "tokens" to mapOf(
                "balance" to profile.tokenBalance,
                "dailyAdWatchCount" to profile.dailyAdWatchCount,
                "lastAdWatchDate" to profile.lastAdWatchDate
            ),
            "subscription" to mapOf(
                "tier" to profile.subscriptionTier.id,
                "status" to "active",
                "expiresAt" to profile.subscriptionExpiresAt
            )
        )
        userDoc(profile.uid).set(data).await()
    }

    override suspend fun updateTokenBalance(uid: String, newBalance: Int, transaction: TokenTransaction) {
        val docRef = userDoc(uid)
        val txRef = docRef.collection("transactions").document(transaction.id)

        firestore.runTransaction { tx ->
            tx.update(docRef, "tokens.balance", newBalance)

            val txData = mapOf(
                "id" to transaction.id,
                "type" to transaction.type.name,
                "amount" to transaction.amount,
                "balanceAfter" to newBalance,
                "description" to transaction.description,
                "createdAt" to FieldValue.serverTimestamp()
            )
            tx.set(txRef, txData)
        }.await()
    }

    override suspend fun grantWelcomeBonusAtomic(uid: String): Boolean {
        val docRef = userDoc(uid)
        var granted = false

        firestore.runTransaction { tx ->
            val snapshot = tx.get(docRef)
            val alreadyReceived = snapshot.getBoolean("hasReceivedWelcomeBonus") ?: false
            if (alreadyReceived) {
                granted = false
                return@runTransaction
            }

            val currentBalance = (snapshot.get("tokens.balance") as? Number)?.toInt() ?: 0
            val newBalance = currentBalance + 50

            tx.update(docRef, mapOf(
                "hasReceivedWelcomeBonus" to true,
                "tokens.balance" to newBalance
            ))

            val txRef = docRef.collection("transactions").document()
            val txData = mapOf(
                "id" to txRef.id,
                "type" to TransactionType.WELCOME_BONUS.name,
                "amount" to 50,
                "balanceAfter" to newBalance,
                "description" to "Вітальний бонус за реєстрацію",
                "createdAt" to FieldValue.serverTimestamp()
            )
            tx.set(txRef, txData)
            granted = true
        }.await()

        return granted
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
                TokenTransaction(
                    id = doc.id,
                    timestamp = (data["timestamp"] as? Number)?.toLong() ?: 1700000000000L,
                    amount = (data["amount"] as? Number)?.toInt() ?: 0,
                    type = type,
                    description = data["description"] as? String ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
