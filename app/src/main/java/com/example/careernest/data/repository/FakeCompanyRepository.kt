package com.example.careernest.data.repository

import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Review

class FakeCompanyRepository : CompanyRepository {
    private val companies = listOf(
        Company(
            id = "1",
            name = "Microsoft",
            rating = 4.2f,
            reviewCount = 1205,
            description = "Technology company focused on software, services, devices and solutions."
        ),
        Company(
            id = "2",
            name = "Google",
            rating = 4.4f,
            reviewCount = 2341,
            description = "Multinational technology company specializing in internet-related services."
        ),
        Company(
            id = "3",
            name = "Apple",
            rating = 4.0f,
            reviewCount = 892,
            description = "Technology company that designs and manufactures consumer electronics."
        )
    )

    override suspend fun searchCompanies(query: String): List<Company> {
        return if (query.isBlank()) {
            companies
        } else {
            companies.filter {
                it.name.contains(query, ignoreCase = true)
            }
        }
    }

    override suspend fun getCompanyById(id: String): Company? {
        return companies.find { it.id == id }
    }

    override suspend fun getCompanyReviews(companyId: String): List<Review> {
        // Return sample reviews
        return emptyList()
    }
}