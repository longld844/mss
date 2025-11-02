package com.se1853_jv.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateAnnotationRequest(
    @field:NotBlank(message = "Paper ID is required")
    val paperId: String,
    
    @field:NotBlank(message = "User ID is required")
    val userId: String,
    
    @field:NotBlank(message = "Type is required")
    val type: String, // highlight, note
    
    @field:NotNull(message = "Page number is required")
    val pageNumber: Int,
    
    val content: String? = null,
    val color: String? = "#FFFF00",
    val position: AnnotationPosition? = null
)

data class UpdateAnnotationRequest(
    val content: String? = null,
    val color: String? = null,
    val position: AnnotationPosition? = null
)

data class AnnotationPosition(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double
)

