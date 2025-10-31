package com.se1853_jv.service.boundary

import com.se1853_jv.dto.request.CreateAnnotationRequest
import com.se1853_jv.dto.request.UpdateAnnotationRequest
import com.se1853_jv.dto.response.AnnotationResponse

interface AnnotationService {
    fun createAnnotation(request: CreateAnnotationRequest): AnnotationResponse
    fun getAnnotationById(annotationId: String): AnnotationResponse
    fun getAnnotationsByPaper(paperId: String, userId: String): List<AnnotationResponse>
    fun updateAnnotation(annotationId: String, userId: String, request: UpdateAnnotationRequest): AnnotationResponse
    fun deleteAnnotation(annotationId: String, userId: String)
    fun exportAnnotations(paperId: String, userId: String): String
    fun importAnnotations(paperId: String, userId: String, annotationsJson: String): List<AnnotationResponse>
}

