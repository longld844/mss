package com.se1853_jv.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "annotations")
data class Annotation(
    @Id
    val id: String? = null,
    val paperId: String,
    val userId: String,
    val type: String, // highlight, note
    val pageNumber: Int,
    val content: String? = null,
    val color: String = "#FFFF00",
    val position: AnnotationPosition? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

data class AnnotationPosition(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double
)