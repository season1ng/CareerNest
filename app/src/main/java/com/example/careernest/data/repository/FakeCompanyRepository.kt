package com.example.careernest.data.repository

import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Review

class FakeCompanyRepository : CompanyRepository {

    private val companies = mutableListOf(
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

    private val reviews = mutableListOf(
        Review(
            id = "r1",
            companyId = "1",
            rating = 5f,
            title = "Great place to work",
            content = "I really enjoy the culture and benefits at Microsoft.",
            reviewerName = "Alice",
            date = "2025-09-01",
            pros = "Work-life balance",
            cons = "Big corporate hierarchy"
        ),
        Review(
            id = "r2",
            companyId = "2",
            rating = 4.5f,
            title = "Innovative environment",
            content = "Google offers a lot of growth opportunities.",
            reviewerName = "Bob",
            date = "2025-09-05",
            pros = "Innovation, perks",
            cons = "Competitive pressure"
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
        return reviews.filter { it.companyId == companyId }
    }

    override suspend fun addCompany(company: Company) {
        companies.add(company)
    }

    override suspend fun updateCompany(company: Company) {
        val index = companies.indexOfFirst { it.id == company.id }
        if (index != -1) {
            companies[index] = company
        }
    }

    override suspend fun getReviewsForCompany(companyId: String): List<Review> {
        // Return some fake data for testing
        return listOf(
            Review(
                id = "1",
                companyId = companyId,
                title = "Great place to work",
                content = "Really enjoyed my time here...",
                rating = 4.0f,
                reviewerName = "John Doe",
                pros = "Good work-life balance",
                cons = "Limited growth opportunities",
                date = "2024-01-15"
            )
        )
    }
}
