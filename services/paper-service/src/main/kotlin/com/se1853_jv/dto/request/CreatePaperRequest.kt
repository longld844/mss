package com.se1853_jv.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class CreatePaperRequest(
    @field:NotBlank(message = "User ID is required")
    val userId: String,
    
    @field:NotBlank(message = "Title is required")
    val title: String,
    
    @field:NotEmpty(message = "At least one author is required")
    val authors: List<String>,
    
    val journal: String? = null,
    val year: Int? = null,
    val doi: String? = null,
    val abstract: String? = null,
    val keywords: List<String>? = emptyList(),
    val pdfUrl: String? = null,
    val pdfPath: String? = null,
    val status: String? = "to_read", // to_read, reading, finished
    val priority: String? = "medium", // high, medium, low
    val isFavorite: Boolean = false,
    val source: String? = "manual" // manual, doi, bibtex, pdf
)

