package com.example.mobile_project.features.reports.data.repositories

import com.example.mobile_project.features.reports.domain.entities.Report
import com.example.mobile_project.features.reports.domain.repositories.ReportRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ReportRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : ReportRepository {

    override suspend fun createReport(report: Report): Result<String> {
        return try {
            val docRef = firestore.collection("reports").document()
            val reportWithId = report.copy(id = docRef.id)
            
            val data = mutableMapOf<String, Any?>(
                "title" to reportWithId.title,
                "description" to reportWithId.description,
                "creatorUid" to reportWithId.creatorUid,
                "type" to reportWithId.type,
                "status" to reportWithId.status,
                "areaTag" to reportWithId.areaTag,
                "location" to reportWithId.location,
                "photoUrls" to reportWithId.photoUrls,
                "videoUrl" to reportWithId.videoUrl,
                "createdAt" to reportWithId.createdAt,
                "updatedAt" to reportWithId.updatedAt
            )
            // Remove nulls
            val cleanData = data.filterValues { it != null }
            docRef.set(cleanData).await()
            
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateReport(report: Report): Result<Unit> {
        return try {
            firestore.collection("reports")
                .document(report.id)
                .update(mapOf(
                    "title" to report.title,
                    "description" to report.description,
                    "status" to report.status,
                    "type" to report.type,
                    "areaTag" to report.areaTag,
                    "location" to report.location,
                    "photoUrls" to report.photoUrls,
                    "updatedAt" to Timestamp.now()
                ))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteReport(reportId: String): Result<Unit> {
        return try {
            firestore.collection("reports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReport(reportId: String): Result<Report> {
        return try {
            val doc = firestore.collection("reports").document(reportId).get().await()
            val report = Report(
                id = doc.id,
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                creatorUid = doc.getString("creatorUid") ?: "",
                type = doc.getString("type") ?: "",
                status = doc.getString("status") ?: "open",
                areaTag = doc.getString("areaTag") ?: "",
                address = doc.getString("address") ?: "",
                location = doc.getGeoPoint("location"),
                photoUrls = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                videoUrl = doc.getString("videoUrl"),
                createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now(),
                followers = (doc.get("followers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                userId = doc.getString("creatorUid") ?: "",
                userEmail = ""
            )
            Result.success(report)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserReports(userId: String): Flow<List<Report>> = callbackFlow {
        val listener = firestore.collection("reports")
            .whereEqualTo("creatorUid", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val reports = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Report(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            creatorUid = doc.getString("creatorUid") ?: "",
                            type = doc.getString("type") ?: "",
                            status = doc.getString("status") ?: "open",
                            areaTag = doc.getString("areaTag") ?: "",
                            address = doc.getString("address") ?: "",
                            location = doc.getGeoPoint("location"),
                            photoUrls = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            videoUrl = doc.getString("videoUrl"),
                            createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                            updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now(),
                            followers = (doc.get("followers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            userId = doc.getString("creatorUid") ?: "",
                            userEmail = ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }?.sortedByDescending { it.createdAt?.seconds ?: 0 } ?: emptyList()
                
                trySend(reports)
            }
        
        awaitClose { listener.remove() }
    }

    override suspend fun getAllReports(): Flow<List<Report>> = callbackFlow {
        val listener = firestore.collection("reports")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val reports = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Report(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            creatorUid = doc.getString("creatorUid") ?: "",
                            type = doc.getString("type") ?: "",
                            status = doc.getString("status") ?: "open",
                            areaTag = doc.getString("areaTag") ?: "",
                            address = doc.getString("address") ?: "",
                            location = doc.getGeoPoint("location"),
                            photoUrls = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            videoUrl = doc.getString("videoUrl"),
                            createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                            updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now(),
                            userId = doc.getString("creatorUid") ?: "",
                            userEmail = ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }?.sortedByDescending { it.createdAt.seconds } ?: emptyList()
                
                trySend(reports)
            }
        
        awaitClose { listener.remove() }
    }

    override suspend fun createEmergencyAlert(message: String, creatorId: String): Result<Unit> {
        return try {
            val data = mapOf(
                "message" to message,
                "creatorUid" to creatorId,
                "createdAt" to Timestamp.now()
            )
            firestore.collection("alerts").add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> {
        return try {
            // Önce mevcut raporu al (followers listesi için)
            val reportDoc = firestore.collection("reports").document(reportId).get().await()
            val followers = (reportDoc.get("followers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val reportTitle = reportDoc.getString("title") ?: "Rapor"
            
            // Status güncelle
            firestore.collection("reports").document(reportId)
                .set(mapOf(
                    "status" to status,
                    "updatedAt" to Timestamp.now()
                ), com.google.firebase.firestore.SetOptions.merge())
                .await()
            
            // Eğer status "resolved" ise, followers'lara bildirim gönder
            if (status == "resolved" && followers.isNotEmpty()) {
                sendNotificationToFollowers(followers, reportTitle, reportId)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun sendNotificationToFollowers(followers: List<String>, reportTitle: String, reportId: String) {
        try {
            val batch = firestore.batch()
            followers.forEach { userId ->
                val notificationRef = firestore.collection("notifications").document()
                batch.set(notificationRef, mapOf(
                    "userId" to userId,
                    "title" to "İlan Çözüldü",
                    "message" to "Takip ettiğiniz '$reportTitle' ilanı çözüldü!",
                    "reportId" to reportId,
                    "type" to "report_resolved",
                    "read" to false,
                    "createdAt" to Timestamp.now()
                ))
            }
            batch.commit().await()
        } catch (e: Exception) {
            // Bildirim gönderme hatası - sessizce log
            android.util.Log.e("ReportRepository", "Failed to send notifications: ${e.message}")
        }
    }

    override suspend fun searchReports(query: String): kotlinx.coroutines.flow.Flow<List<Report>> = kotlinx.coroutines.flow.flow {
        try {
            val snap = firestore.collection("reports").get().await()
            val results = snap.documents.mapNotNull { doc ->
                try {
                    val title = doc.getString("title") ?: ""
                    val description = doc.getString("description") ?: ""
                    val matches = title.contains(query, ignoreCase = true) || description.contains(query, ignoreCase = true)
                    if (!matches) return@mapNotNull null
                    Report(
                        id = doc.id,
                        title = title,
                        description = description,
                        creatorUid = doc.getString("creatorUid") ?: "",
                        type = doc.getString("type") ?: "",
                        status = doc.getString("status") ?: "open",
                        areaTag = doc.getString("areaTag") ?: "",
                        location = doc.getGeoPoint("location"),
                        photoUrls = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                        updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now(),
                        userId = doc.getString("creatorUid") ?: "",
                        userEmail = ""
                    )
                } catch (_: Exception) { null }
            }.sortedByDescending { it.createdAt?.seconds ?: 0 }
            emit(results)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun getFollowedReports(userId: String): kotlinx.coroutines.flow.Flow<List<Report>> = kotlinx.coroutines.flow.flow {
        try {
            val follows = firestore.collection("report_follows")
                .whereEqualTo("uid", userId)
                .get()
                .await()
            val ids = follows.documents.mapNotNull { it.getString("reportId") }.filter { it.isNotEmpty() }
            val reports = mutableListOf<Report>()
            for (id in ids) {
                val doc = firestore.collection("reports").document(id).get().await()
                if (doc.exists()) {
                    try {
                        reports.add(
                            Report(
                                id = doc.id,
                                title = doc.getString("title") ?: "",
                                description = doc.getString("description") ?: "",
                                creatorUid = doc.getString("creatorUid") ?: "",
                                type = doc.getString("type") ?: "",
                                status = doc.getString("status") ?: "open",
                                areaTag = doc.getString("areaTag") ?: "",
                                location = doc.getGeoPoint("location"),
                                photoUrls = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                                createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                                updatedAt = doc.getTimestamp("updatedAt") ?: Timestamp.now(),
                                followers = (doc.get("followers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                                userId = doc.getString("creatorUid") ?: "",
                                userEmail = ""
                            )
                        )
                    } catch (_: Exception) {}
                }
            }
            emit(reports.sortedByDescending { it.createdAt?.seconds ?: 0 })
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun followReport(reportId: String, userId: String): Result<Unit> {
        return try {
            val reportRef = firestore.collection("reports").document(reportId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(reportRef)
                val currentFollowers = (snapshot.get("followers") as? List<*>)?.mapNotNull { it as? String }?.toMutableList() ?: mutableListOf()
                
                if (!currentFollowers.contains(userId)) {
                    currentFollowers.add(userId)
                    transaction.update(reportRef, "followers", currentFollowers)
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun unfollowReport(reportId: String, userId: String): Result<Unit> {
        return try {
            val reportRef = firestore.collection("reports").document(reportId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(reportRef)
                val currentFollowers = (snapshot.get("followers") as? List<*>)?.mapNotNull { it as? String }?.toMutableList() ?: mutableListOf()
                
                currentFollowers.remove(userId)
                transaction.update(reportRef, "followers", currentFollowers)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
