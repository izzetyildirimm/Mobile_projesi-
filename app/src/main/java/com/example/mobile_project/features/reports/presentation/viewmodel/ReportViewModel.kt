package com.example.mobile_project.features.reports.presentation.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_project.features.home.presentation.components.Notification
import com.example.mobile_project.features.home.presentation.components.NotificationType
import com.example.mobile_project.features.reports.domain.entities.Report
import com.example.mobile_project.features.reports.domain.repositories.ReportRepository
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

data class ReportState(
    val isLoading: Boolean = false,
    val reports: List<Report> = emptyList(),
    val selectedReport: Report? = null,
    val error: String? = null,
    val notifications: List<Notification> = emptyList()
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _reportState = MutableStateFlow(ReportState())
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()

    fun loadAllReports() {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true, error = null)
            
            try {
                println("🔥 Firebase: Loading all reports...")
                reportRepository.getAllReports().collect { reports ->
                    println("🔥 Firebase: Received ${reports.size} reports")
                    reports.forEach { report ->
                        println("  - ${report.title} (${report.status})")
                    }
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        reports = reports,
                        error = null
                    )
                }
            } catch (e: Exception) {
                println("❌ Firebase Error: ${e.message}")
                e.printStackTrace()
                _reportState.value = _reportState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Bilinmeyen hata oluştu"
                )
            }
        }
    }

    fun loadUserReports(userId: String) {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true, error = null)
            
            try {
                println("🔥 Firebase: Loading reports for user $userId...")
                reportRepository.getUserReports(userId).collect { reports ->
                    println("🔥 Firebase: User has ${reports.size} reports")
                    reports.forEach { report ->
                        println("  - ${report.title} (${report.status})")
                    }
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        reports = reports,
                        error = null
                    )
                }
            } catch (e: Exception) {
                println("❌ Firebase Error: ${e.message}")
                e.printStackTrace()
                _reportState.value = _reportState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Bilinmeyen hata oluştu"
                )
            }
        }
    }

    fun loadReport(reportId: String) {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true)
            
            reportRepository.getReport(reportId)
                .onSuccess { report ->
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        selectedReport = report
                    )
                }
                .onFailure { exception ->
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun createReport(report: Report, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true, error = null)
            
            reportRepository.createReport(report)
                .onSuccess {
                    _reportState.value = _reportState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure { exception ->
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun updateReport(report: Report, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true, error = null)
            
            reportRepository.updateReport(report)
                .onSuccess {
                    _reportState.value = _reportState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure { exception ->
                    _reportState.value = _reportState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun deleteReport(reportId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            reportRepository.deleteReport(reportId)
                .onSuccess {
                    onSuccess()
                }
        }
    }

    fun clearError() {
        _reportState.value = _reportState.value.copy(error = null)
    }

    fun addNotification(title: String, message: String, type: NotificationType = NotificationType.INFO) {
        val notification = Notification(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            type = type
        )
        _reportState.value = _reportState.value.copy(
            notifications = _reportState.value.notifications + notification
        )
    }

    fun dismissNotification(notificationId: String) {
        _reportState.value = _reportState.value.copy(
            notifications = _reportState.value.notifications.filter { it.id != notificationId }
        )
    }

    fun clearNotifications() {
        _reportState.value = _reportState.value.copy(notifications = emptyList())
    }

    // Upload media files to Firebase Storage using viewModelScope (survives composition)
    fun createReportWithMedia(
        report: Report,
        imageUri: Uri?,
        videoUri: Uri?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _reportState.value = _reportState.value.copy(isLoading = true, error = null)
            
            try {
                val storage = FirebaseStorage.getInstance()
                val rootRef = storage.reference
                val uploadedPhotos = mutableListOf<String>()
                var uploadedVideo: String? = null

                Log.d("CreateReport", "Starting upload - Image URI: $imageUri, Video URI: $videoUri")

                // Upload image
                if (imageUri != null) {
                    Log.d("CreateReport", "Uploading image: $imageUri")
                    val reportId = UUID.randomUUID().toString()
                    val ref = rootRef.child("images/${reportId}_${System.currentTimeMillis()}.jpg")
                    ref.putFile(imageUri).await()
                    val downloadUrl = ref.downloadUrl.await().toString()
                    uploadedPhotos.add(downloadUrl)
                    Log.d("CreateReport", "Image uploaded: $downloadUrl")
                }

                // Upload video
                if (videoUri != null) {
                    Log.d("CreateReport", "Uploading video: $videoUri")
                    try {
                        val reportId = UUID.randomUUID().toString()
                        val vref = rootRef.child("videos/${reportId}_${System.currentTimeMillis()}.mp4")
                        Log.d("CreateReport", "Video upload starting for path: videos/${reportId}_${System.currentTimeMillis()}.mp4")
                        vref.putFile(videoUri).await()
                        Log.d("CreateReport", "Video file uploaded, getting download URL...")
                        uploadedVideo = vref.downloadUrl.await().toString()
                        Log.d("CreateReport", "Video URL obtained: $uploadedVideo")
                        Log.d("CreateReport", "Video URL length: ${uploadedVideo?.length}")
                    } catch (e: Exception) {
                        Log.e("CreateReport", "Video upload error: ${e.message}", e)
                        throw e
                    }
                } else {
                    Log.d("CreateReport", "No video selected")
                }

                Log.d("CreateReport", "Media uploaded - Photos: ${uploadedPhotos.size}, Video: ${uploadedVideo != null}")

                // Create report with uploaded media URLs
                val reportWithMedia = report.copy(
                    photoUrls = uploadedPhotos,
                    videoUrl = uploadedVideo
                )

                // Save report to Firestore
                reportRepository.createReport(reportWithMedia)
                    .onSuccess {
                        Log.d("CreateReport", "Report saved to Firestore with ${uploadedPhotos.size} photos")
                        _reportState.value = _reportState.value.copy(isLoading = false)
                        onSuccess()
                    }
                    .onFailure { exception ->
                        Log.e("CreateReport", "Failed to save report: ${exception.message}", exception)
                        _reportState.value = _reportState.value.copy(
                            isLoading = false,
                            error = exception.message
                        )
                    }
            } catch (e: Exception) {
                Log.e("CreateReport", "Media upload failed: ${e.message}", e)
                _reportState.value = _reportState.value.copy(
                    isLoading = false,
                    error = "Medya yüklenemedi: ${e.message}"
                )
            }
        }
    }

    fun followReport(reportId: String, userId: String) {
        viewModelScope.launch {
            reportRepository.followReport(reportId, userId)
                .onSuccess {
                    // Reload report to update UI
                    loadReport(reportId)
                }
                .onFailure { exception ->
                    _reportState.value = _reportState.value.copy(
                        error = "Takip edilemedi: ${exception.message}"
                    )
                }
        }
    }

    fun unfollowReport(reportId: String, userId: String) {
        viewModelScope.launch {
            reportRepository.unfollowReport(reportId, userId)
                .onSuccess {
                    // Reload report to update UI
                    loadReport(reportId)
                }
                .onFailure { exception ->
                    _reportState.value = _reportState.value.copy(
                        error = "Takip bırakılamadı: ${exception.message}"
                    )
                }
        }
    }
}
