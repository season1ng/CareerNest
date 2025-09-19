package com.example.careernest.data.repository

import com.example.careernest.data.model.Job

interface JobRepository {
    suspend fun getJobs(): List<Job>
    suspend fun addJob(job: Job)
    suspend fun searchJobs(query: String, types: Set<String>, remoteOptions: Set<String>, minSalary: Int?, maxSalary: Int?): List<Job>
    suspend fun getJobById(jobId: String): Job?
    suspend fun getJobsByCompany(companyId: String): List<Job>
    suspend fun incrementApplicationCount(jobId: String)
}