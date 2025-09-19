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

import android.os.Parcelable
import com.google.firebase.firestore.PropertyName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Job(
    @PropertyName("id") var id: String = "",
    @PropertyName("companyLogo") val companyLogo: String = "",   // drawable name or url
    @PropertyName("companyName") val companyName: String = "",
    @PropertyName("title") val title: String = "",
    @PropertyName("type") val type: String = "",          // "Full Time" / "Part Time"
    @PropertyName("options") val options: String = "",       // "Remote" / "On-site" / "Hybrid"
    @PropertyName("location") val location: String = "",
    @PropertyName("workHours") val workHours: Int = 0,
    @PropertyName("minSalary") val minSalary: Int = 0,
    @PropertyName("maxSalary") val maxSalary: Int = 0,
    @PropertyName("description") val description: String = "",
    @PropertyName("benefits") val benefits: String = "",
    @PropertyName("companyId") val companyId: String = "",
    @PropertyName("datePosted") val datePosted: Long = 0,
    @PropertyName("applicationCount") val applicationCount: Int = 0,
    @PropertyName("department") val department: String = ""
) : Parcelable
