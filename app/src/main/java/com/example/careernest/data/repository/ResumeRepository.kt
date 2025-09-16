package com.example.careernest.data.repository

import com.example.careernest.data.model.Resume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface ResumeRepository {
    suspend fun getResume(): Resume?
    suspend fun saveResume(resume: Resume)
    suspend fun deleteResume()
    fun getResumeFlow(): StateFlow<Resume?>
}

class FakeResumeRepository : ResumeRepository {
    private val _resume = MutableStateFlow<Resume?>(null)

    override suspend fun getResume(): Resume? = _resume.value

    override suspend fun saveResume(resume: Resume) {
        _resume.value = resume
    }

    override suspend fun deleteResume() {
        _resume.value = null
    }

    override fun getResumeFlow(): StateFlow<Resume?> = _resume
}