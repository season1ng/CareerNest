package com.example.careernest.data.repository

import com.example.careernest.data.model.Company
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import android.util.Log
import com.example.careernest.data.model.Review

class FirebaseCompanyRepository(
    private val firestore: FirebaseFirestore
) : CompanyRepository {

    private val companiesCollection = firestore.collection("companies")

    override suspend fun searchCompanies(query: String): List<Company> {
        return try {
            val snapshot = companiesCollection
                .orderBy("name")
                .get()
                .await()

            val companies = snapshot.documents.mapNotNull { doc ->
                val company = doc.toObject(Company::class.java)
                company?.apply { id = doc.id }
            }

            if (query.isNotBlank()) {
                val words = query.split(" ").filter { it.isNotBlank() }
                companies.filter { company ->
                    val text = "${company.name} ${company.description}"
                    words.all { word -> text.contains(word, ignoreCase = true) }
                }
            } else {
                companies
            }
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error searching companies with query: $query", e)
            emptyList()
        }
    }

    override suspend fun getCompanyById(id: String): Company? {
        return try {
            val documentSnapshot = companiesCollection.document(id).get().await()
            if (documentSnapshot.exists()) {
                val company = documentSnapshot.toObject(Company::class.java)
                company?.apply { this.id = documentSnapshot.id }
            } else {
                Log.d("FirebaseCompanyRepo", "Company with ID $id not found.")
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error getting company by ID $id", e)
            null
        }
    }

    override suspend fun getCompanyReviews(companyId: String): List<Review> {
        return try {
            val snapshot = firestore.collection("reviews")
                .whereEqualTo("companyId", companyId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val review = doc.toObject(Review::class.java)
                review?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error getting reviews for company $companyId", e)
            emptyList()
        }
    }

    override suspend fun addCompany(company: Company) {
        try {
            if (company.id.isEmpty()) {
                val docRef = companiesCollection.document()
                company.id = docRef.id
                docRef.set(company).await()
            } else {
                companiesCollection.document(company.id).set(company).await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error adding company: $company", e)
            throw e
        }
    }

    override suspend fun updateCompany(company: Company): Boolean {
        return try {
            companiesCollection.document(company.id).set(company).await()
            true
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error updating company: $company", e)
            false
        }
    }

    suspend fun deleteCompany(companyId: String): Boolean {
        return try {
            companiesCollection.document(companyId).delete().await()
            true
        } catch (e: Exception) {
            Log.e("FirebaseCompanyRepo", "Error deleting company with ID $companyId", e)
            false
        }
    }
}