package com.se1853_jv.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.se1853_jv.dto.request.CreateAnnotationRequest
import com.se1853_jv.dto.request.UpdateAnnotationRequest
import com.se1853_jv.dto.response.AnnotationPositionResponse
import com.se1853_jv.dto.response.AnnotationResponse
import com.se1853_jv.model.Annotation
import com.se1853_jv.model.AnnotationPosition
import com.se1853_jv.repository.AnnotationRepository
import com.se1853_jv.service.boundary.AnnotationService
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.time.LocalDateTime

private val logger = KotlinLogging.logger {}

@Service
class AnnotationServiceImpl(
    private val annotationRepository: AnnotationRepository,
    private val objectMapper: ObjectMapper
) : AnnotationService {

    override fun createAnnotation(request: CreateAnnotationRequest): AnnotationResponse {
        logger.info { "Creating annotation for paper: ${request.paperId}" }
        
        val annotation = Annotation(
            paperId = request.paperId,
            userId = request.userId,
            type = request.type,
            pageNumber = request.pageNumber,
            content = request.content,
            color = request.color ?: "#FFFF00",
            position = request.position?.let {
                AnnotationPosition(
                    x = it.x,
                    y = it.y,
                    width = it.width,
                    height = it.height
                )
            },
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedAnnotation = annotationRepository.save(annotation)
        logger.info { "Created annotation with ID: ${savedAnnotation.id}" }
        
        return convertToAnnotationResponse(savedAnnotation)
    }

    override fun getAnnotationById(annotationId: String): AnnotationResponse {
        logger.info { "Fetching annotation by ID: $annotationId" }
        val annotation = annotationRepository.findById(annotationId)
            .orElseThrow { IllegalArgumentException("Annotation not found with ID: $annotationId") }
        return convertToAnnotationResponse(annotation)
    }

    override fun getAnnotationsByPaper(paperId: String, userId: String): List<AnnotationResponse> {
        logger.info { "Fetching annotations for paper: $paperId, user: $userId" }
        val annotations = annotationRepository.findByPaperIdAndUserId(paperId, userId)
        return annotations.map { convertToAnnotationResponse(it) }
    }

    override fun updateAnnotation(
        annotationId: String,
        userId: String,
        request: UpdateAnnotationRequest
    ): AnnotationResponse {
        logger.info { "Updating annotation: $annotationId" }
        
        val annotation = annotationRepository.findById(annotationId)
            .orElseThrow { IllegalArgumentException("Annotation not found with ID: $annotationId") }
        
        if (annotation.userId != userId) {
            throw IllegalArgumentException("User does not have permission to update this annotation")
        }
        
        val updatedAnnotation = annotation.copy(
            content = request.content ?: annotation.content,
            color = request.color ?: annotation.color,
            position = request.position?.let {
                AnnotationPosition(
                    x = it.x,
                    y = it.y,
                    width = it.width,
                    height = it.height
                )
            } ?: annotation.position,
            updatedAt = LocalDateTime.now()
        )
        
        val savedAnnotation = annotationRepository.save(updatedAnnotation)
        logger.info { "Updated annotation with ID: ${savedAnnotation.id}" }
        
        return convertToAnnotationResponse(savedAnnotation)
    }

    override fun deleteAnnotation(annotationId: String, userId: String) {
        logger.info { "Deleting annotation: $annotationId" }
        
        val annotation = annotationRepository.findById(annotationId)
            .orElseThrow { IllegalArgumentException("Annotation not found with ID: $annotationId") }
        
        if (annotation.userId != userId) {
            throw IllegalArgumentException("User does not have permission to delete this annotation")
        }
        
        annotationRepository.deleteById(annotationId)
        logger.info { "Deleted annotation with ID: $annotationId" }
    }

    override fun exportAnnotations(paperId: String, userId: String): String {
        logger.info { "Exporting annotations for paper: $paperId" }
        
        val annotations = annotationRepository.findByPaperIdAndUserId(paperId, userId)
        val exportData = annotations.map { convertToAnnotationResponse(it) }
        
        val json = objectMapper.writeValueAsString(exportData)
        logger.info { "Exported ${annotations.size} annotations" }
        
        return json
    }

    override fun importAnnotations(paperId: String, userId: String, annotationsJson: String): List<AnnotationResponse> {
        logger.info { "Importing annotations for paper: $paperId" }
        
        try {
            val importedAnnotations: List<Map<String, Any>> = objectMapper.readValue(annotationsJson)
            val savedAnnotations = mutableListOf<AnnotationResponse>()
            
            for (annotationData in importedAnnotations) {
                try {
                    val annotation = Annotation(
                        paperId = paperId,
                        userId = userId,
                        type = annotationData["type"] as? String ?: "note",
                        pageNumber = (annotationData["pageNumber"] as? Number)?.toInt() ?: 1,
                        content = annotationData["content"] as? String,
                        color = annotationData["color"] as? String ?: "#FFFF00",
                        position = (annotationData["position"] as? Map<*, *>)?.let {
                            AnnotationPosition(
                                x = (it["x"] as? Number)?.toDouble() ?: 0.0,
                                y = (it["y"] as? Number)?.toDouble() ?: 0.0,
                                width = (it["width"] as? Number)?.toDouble() ?: 0.0,
                                height = (it["height"] as? Number)?.toDouble() ?: 0.0
                            )
                        },
                        createdAt = LocalDateTime.now(),
                        updatedAt = LocalDateTime.now()
                    )
                    
                    val savedAnnotation = annotationRepository.save(annotation)
                    savedAnnotations.add(convertToAnnotationResponse(savedAnnotation))
                } catch (e: Exception) {
                    logger.error(e) { "Failed to import annotation" }
                }
            }
            
            logger.info { "Imported ${savedAnnotations.size} annotations" }
            return savedAnnotations
        } catch (e: Exception) {
            logger.error(e) { "Failed to parse annotations JSON" }
            throw IllegalArgumentException("Invalid annotations JSON format")
        }
    }

    private fun convertToAnnotationResponse(annotation: Annotation): AnnotationResponse {
        return AnnotationResponse(
            id = annotation.id ?: "",
            paperId = annotation.paperId,
            userId = annotation.userId,
            type = annotation.type,
            pageNumber = annotation.pageNumber,
            content = annotation.content,
            color = annotation.color,
            position = annotation.position?.let {
                AnnotationPositionResponse(
                    x = it.x,
                    y = it.y,
                    width = it.width,
                    height = it.height
                )
            },
            createdAt = annotation.createdAt,
            updatedAt = annotation.updatedAt
        )
    }
}

