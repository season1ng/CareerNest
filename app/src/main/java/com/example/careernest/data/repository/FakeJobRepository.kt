package com.example.careernest.data.repository

import com.example.careernest.data.model.Candidate
import com.example.careernest.data.model.Job

class FakeJobRepository : JobRepository {

    // Make the job list mutable so we can add new jobs
    private val jobList = mutableListOf(
        Job(
            id = "1",
            companyLogo = "microsoft_logo",
            companyName = "Microsoft",
            title = "Technical Support Engineer",
            type = "Full Time",
            options = "On-site",
            location = "Menara Shell - KL Sentral",
            workHours = 8,
            minSalary = 5000,
            maxSalary = 6000
        ),
        Job(
            id = "2",
            companyLogo = "google_logo",
            companyName = "Google",
            title = "Android Developer",
            type = "Full Time",
            options = "Hybrid",
            location = "Singapore",
            workHours = 8,
            minSalary = 6000,
            maxSalary = 8000
        ),
        Job(
            id = "3",
            companyLogo = "google_logo",
            companyName = "Google",
            title = "Android Developer",
            type = "Full Time",
            options = "Remote",
            location = "Singapore",
            workHours = 8,
            minSalary = 5000,
            maxSalary = 7000
        )
    )

    // Map jobId to list of candidates
    private val candidatesMap = mutableMapOf<String, MutableList<Candidate>>()

    override suspend fun getJobs(): List<Job> = jobList

    override suspend fun searchJobs(
        query: String,
        types: Set<String>,
        remoteOptions: Set<String>,
        minSalary: Int?,
        maxSalary: Int?
    ): List<Job> {
        return jobList.filter { job ->
            val words = query.split(" ").filter { it.isNotBlank() }
            val text = "${job.title} ${job.companyName} ${job.location} ${job.type}"
            val matchesQuery = words.isEmpty() || words.all { word -> text.contains(word, ignoreCase = true) }

            val matchesType = types.isEmpty() || types.contains(job.type)
            val matchesRemote = remoteOptions.isEmpty() || remoteOptions.contains(job.options)
            val matchesSalary = (minSalary == null || job.minSalary >= minSalary) &&
                    (maxSalary == null || job.maxSalary <= maxSalary)

            matchesQuery && matchesType && matchesRemote && matchesSalary
        }
    }

    override suspend fun addJob(job: Job) {
        jobList.add(job)
        candidatesMap[job.id] = mutableListOf()
    }

    override suspend fun getJobById(jobId: String): Job? {
        return jobList.find { it.id == jobId }
    }

    // NEW: get candidates for a specific job
    override suspend fun getCandidatesForJob(jobId: String): List<Candidate> {
        return candidatesMap[jobId] ?: emptyList()
    }

    // Optional helper: add candidates to a job
    suspend fun addCandidatesToJob(jobId: String, newCandidates: List<Candidate>) {
        val current = candidatesMap[jobId] ?: mutableListOf()
        current.addAll(newCandidates)
        candidatesMap[jobId] = current
    }

    override suspend fun getJobsByCompany(companyName: String): List<Job> {
        return jobList.filter { it.companyName.equals(companyName, ignoreCase = true) }
    }
}
