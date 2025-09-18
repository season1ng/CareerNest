package com.example.careernest.data.repository

import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Review

interface CompanyRepository {
    suspend fun searchCompanies(query: String): List<Company>
    suspend fun getCompanyById(id: String): Company?
    suspend fun getCompanyReviews(companyId: String): List<Review>
    suspend fun addCompany(company: Company)
    suspend fun updateCompany(company: Company)
    suspend fun getReviewsForCompany(companyId: String): List<Review>
}
