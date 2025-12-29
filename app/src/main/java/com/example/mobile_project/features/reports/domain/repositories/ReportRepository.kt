package com.example.mobile_project.features.reports.domain.repositories

import com.example.mobile_project.features.reports.domain.entities.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    suspend fun createReport(report: Report): Result<String>
    suspend fun updateReport(report: Report): Result<Unit>
    suspend fun deleteReport(reportId: String): Result<Unit>
    suspend fun getReport(reportId: String): Result<Report>
    suspend fun getUserReports(userId: String): Flow<List<Report>>
    suspend fun getAllReports(): Flow<List<Report>>
    
    // New methods
    suspend fun updateReportStatus(reportId: String, status: String): Result<Unit>
    suspend fun searchReports(query: String): Flow<List<Report>>
    suspend fun getFollowedReports(userId: String): Flow<List<Report>>
    suspend fun createEmergencyAlert(message: String, creatorId: String): Result<Unit>
    suspend fun followReport(reportId: String, userId: String): Result<Unit>
    suspend fun unfollowReport(reportId: String, userId: String): Result<Unit>
}
