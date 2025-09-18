package com.example.careernest.data.repository

import com.example.careernest.data.model.Review

interface ReviewRepository {
    suspend fun getReviewsByCompanyId(companyId: String): List<Review>
    suspend fun getReviewById(reviewId: String): Review?
    suspend fun addReview(review: Review)
    suspend fun updateReview(review: Review): Boolean
    suspend fun deleteReview(reviewId: String): Boolean
}