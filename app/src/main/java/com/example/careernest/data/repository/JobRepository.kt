package com.example.careernest.data.repository

import com.example.careernest.data.model.Job
import com.example.careernest.data.model.Candidate

interface JobRepository {
    suspend fun getJobs(): List<Job>
    suspend fun addJob(job: Job)
    suspend fun searchJobs(
        query: String,
        types: Set<String>,
        remoteOptions: Set<String>,
        minSalary: Int?,
        maxSalary: Int?
    ): List<Job>
    suspend fun getJobById(jobId: String): Job?
    suspend fun getCandidatesForJob(jobId: String): List<Candidate>

    suspend fun getJobsByCompany(companyName: String): List<Job>


}
