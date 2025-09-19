package com.example.careernest.data.repository

import android.util.Log
import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Review

class FakeCompanyRepository : CompanyRepository {
    private val companies = mutableListOf(
        Company(
            id = "1",
            name = "Microsoft",
            rating = 4.2,
            reviewCount = 1205,
            description = "Technology company focused on software, services, devices and solutions."
        ),
        Company(
            id = "2",
            name = "Google",
            rating = 4.4,
            reviewCount = 2341,
            description = "Multinational technology company specializing in internet-related services."
        ),
        Company(
            id = "3",
            name = "Apple",
            rating = 4.0,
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
        return listOf(
            Review(
                id = "1",
                companyId = companyId,
                title = "Great place to work",
                content = "Really enjoyed my time here...",
                rating = 4.0,
                reviewerName = "John Doe"
            ),
            Review(
                id = "2",
                companyId = companyId,
                title = "Good work-life balance",
                content = "Flexible hours and supportive management...",
                rating = 4.5,
                reviewerName = "Jane Smith"
            )
        )
    }

    override suspend fun updateCompany(company: Company) : Boolean{
        TODO("Not yet implemented")
    }

    override suspend fun addCompany(company: Company) {
        companies.add(company)
    }
}
