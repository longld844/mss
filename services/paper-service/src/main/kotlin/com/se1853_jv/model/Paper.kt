package com.se1853_jv.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "papers")
data class Paper(
    @Id
    val id: String? = null,
    val userId: String,
    val title: String,
    val authors: List<String>,
    val journal: String? = null,
    val year: Int? = null,
    val doi: String? = null,
    val abstract: String? = null,
    val keywords: List<String>? = emptyList(),
    val pdfUrl: String? = null,
    val pdfPath: String? = null,
    val status: String = "to_read", // to_read, reading, finished
    val priority: String = "medium", // high, medium, low
    val isFavorite: Boolean = false,
    val lastReadPage: Int = 0,
    val totalPages: Int? = null,
    val tagIds: List<String> = emptyList(),
    val citationIds: List<String> = emptyList(),
    val metadata: PaperMetadata? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

data class PaperMetadata(
    val extractedAt: LocalDateTime? = null,
    val source: String = "manual" // manual, doi, bibtex, pdf
)
