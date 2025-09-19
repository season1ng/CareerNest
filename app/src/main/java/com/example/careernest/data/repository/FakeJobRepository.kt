package com.example.careernest.data.repository

import com.example.careernest.data.model.Job

class FakeJobRepository : JobRepository {
    private val jobList = listOf(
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
        // No-op for fake repo
    }

    override suspend fun getJobById(jobId: String): Job? {
        return jobList.find { it.id == jobId }
    }

    override suspend fun getJobsByCompany(companyId: String): List<Job> {
        return jobList.filter { it.companyName.equals(companyId, ignoreCase = true) }
    }
    override suspend fun incrementApplicationCount(jobId: String) {
        jobList.find { it.id == jobId }?.applicationCount?.plus(1)
    }
}