package com.example.careernest.data.repository

import com.example.careernest.data.model.Review
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import android.util.Log

class FirebaseReviewRepository(
    private val firestore: FirebaseFirestore
) : ReviewRepository {

    private val reviewsCollection = firestore.collection("reviews")

    override suspend fun getReviewsByCompanyId(companyId: String): List<Review> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("companyId", companyId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val review = doc.toObject(Review::class.java)
                review?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error getting reviews for company $companyId", e)
            emptyList()
        }
    }

    override suspend fun getReviewById(reviewId: String): Review? {
        return try {
            val documentSnapshot = reviewsCollection.document(reviewId).get().await()
            if (documentSnapshot.exists()) {
                val review = documentSnapshot.toObject(Review::class.java)
                review?.apply { id = documentSnapshot.id }
            } else {
                Log.d("FirebaseReviewRepo", "Review with ID $reviewId not found.")
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error getting review by ID $reviewId", e)
            null
        }
    }

    override suspend fun addReview(review: Review) {
        try {
            if (review.id.isEmpty()) {
                val docRef = reviewsCollection.document()
                review.id = docRef.id
                docRef.set(review).await()
            } else {
                reviewsCollection.document(review.id).set(review).await()
            }

            // Update company rating after adding review
            updateCompanyRating(review.companyId)
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error adding review: $review", e)
            throw e
        }
    }

    override suspend fun updateReview(review: Review): Boolean {
        return try {
            reviewsCollection.document(review.id).set(review).await()
            // Update company rating after updating review
            updateCompanyRating(review.companyId)
            true
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error updating review: $review", e)
            false
        }
    }

    override suspend fun deleteReview(reviewId: String): Boolean {
        return try {
            // Get review to know which company's rating to update
            val review = getReviewById(reviewId)

            reviewsCollection.document(reviewId).delete().await()

            // Update company rating after deleting review
            review?.let { updateCompanyRating(it.companyId) }

            true
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error deleting review with ID $reviewId", e)
            false
        }
    }

    suspend fun getReviewsByUserId(userId: String): List<Review> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val review = doc.toObject(Review::class.java)
                review?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error getting reviews for user $userId", e)
            emptyList()
        }
    }

    private suspend fun updateCompanyRating(companyId: String) {
        try {
            // Get all reviews for this company
            val reviews = getReviewsByCompanyId(companyId)

            if (reviews.isNotEmpty()) {
                val averageRating = reviews.map { it.rating }.average().toFloat()
                val reviewCount = reviews.size

                // Update company document
                firestore.collection("companies").document(companyId)
                    .update(
                        mapOf(
                            "rating" to averageRating,
                            "reviewCount" to reviewCount
                        )
                    )
                    .await()
            } else {
                // No reviews, reset rating
                firestore.collection("companies").document(companyId)
                    .update(
                        mapOf(
                            "rating" to 0f,
                            "reviewCount" to 0
                        )
                    )
                    .await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseReviewRepo", "Error updating company rating for $companyId", e)
        }
    }
}