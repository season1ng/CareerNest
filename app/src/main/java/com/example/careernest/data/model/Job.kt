/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.careernest.data.model

/**
 * A class which represents an account
 */
data class Job(
    val id: String = "",
    val companyLogo: String = "",   // for now use drawable name or url
    val companyName: String = "",
    val title: String = "",
    val type: String = "",          // "Full Time" / "Part Time"
    val options: String = "",       // "Remote" / "On-site" / "Hybrid"
    val location: String = "",
    val workHours: String = "",
    val minSalary: Int = 0,
    val maxSalary: Int = 0,
    val description: String = "",
    val benefits: String = ""
)
