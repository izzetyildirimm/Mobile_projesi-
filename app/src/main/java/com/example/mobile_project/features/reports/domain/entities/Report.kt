package com.example.mobile_project.features.reports.domain.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

data class Report(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val creatorUid: String = "",
    val type: String = "", // security, maintenance, etc.
    val status: String = "open", // open, closed, in_progress
    val areaTag: String = "", // campus, dorm, etc.
    val address: String = "", // Adres/Konum açıklaması
    val location: GeoPoint? = null,
    val photoUrls: List<String> = emptyList(),
    val videoUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val followers: List<String> = emptyList(), // Takip eden kullanıcı ID'leri
    // Backward compatibility
    val userId: String = "",
    val userEmail: String = ""
)
