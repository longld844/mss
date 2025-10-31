package com.se1853_jv.dto.request

data class UpdatePaperRequest(
    val title: String? = null,
    val authors: List<String>? = null,
    val journal: String? = null,
    val year: Int? = null,
    val doi: String? = null,
    val abstract: String? = null,
    val keywords: List<String>? = null,
    val status: String? = null,
    val priority: String? = null,
    val isFavorite: Boolean? = null,
    val lastReadPage: Int? = null
)

