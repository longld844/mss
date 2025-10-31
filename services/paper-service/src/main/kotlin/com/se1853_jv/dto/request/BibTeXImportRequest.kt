package com.se1853_jv.dto.request

import jakarta.validation.constraints.NotBlank

data class BibTeXImportRequest(
    @field:NotBlank(message = "User ID is required")
    val userId: String,
    
    @field:NotBlank(message = "BibTeX content is required")
    val bibTexContent: String
)

data class BibTeXEntry(
    val type: String, // article, book, inproceedings, etc.
    val citationKey: String,
    val title: String?,
    val authors: List<String>?,
    val journal: String?,
    val year: Int?,
    val doi: String?,
    val abstract: String?,
    val keywords: List<String>?
)

