package com.se1853_jv.dto.response

import java.time.LocalDateTime

data class PaperDetailResponse(
    val id: String,
    val userId: String,
    val title: String,
    val authors: List<String>,
    val journal: String?,
    val year: Int?,
    val doi: String?,
    val abstract: String?,
    val keywords: List<String>?,
    val pdfUrl: String?,
    val pdfPath: String?,
    val status: String,
    val priority: String,
    val isFavorite: Boolean,
    val lastReadPage: Int,
    val totalPages: Int?,
    val tagIds: List<String>,
    val citationIds: List<String>,
    val metadata: PaperMetadata?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class PaperMetadata(
    val extractedAt: LocalDateTime?,
    val source: String
)

data class AnnotationResponse(
    val id: String,
    val paperId: String,
    val userId: String,
    val type: String,
    val pageNumber: Int,
    val content: String?,
    val color: String,
    val position: AnnotationPositionResponse?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class AnnotationPositionResponse(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double
)

data class PaperListResponse(
    val papers: List<PaperSummaryResponse>,
    val total: Long,
    val page: Int,
    val size: Int
)

data class PaperSummaryResponse(
    val id: String,
    val title: String,
    val authors: List<String>,
    val journal: String?,
    val year: Int?,
    val status: String,
    val priority: String,
    val isFavorite: Boolean,
    val createdAt: LocalDateTime
)

