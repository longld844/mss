package com.se1853_jv.controller

import com.se1853_jv.dto.request.CreateAnnotationRequest
import com.se1853_jv.dto.request.UpdateAnnotationRequest
import com.se1853_jv.dto.response.WrapperApiResponse
import com.se1853_jv.service.boundary.AnnotationService
import jakarta.validation.Valid
import mu.KotlinLogging
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

private val logger = KotlinLogging.logger {}

@RestController
@RequestMapping("annotations")
class AnnotationController(
    private val annotationService: AnnotationService
) {

    @PostMapping
    fun createAnnotation(@Valid @RequestBody request: CreateAnnotationRequest): ResponseEntity<WrapperApiResponse> {
        logger.info { "Creating annotation for paper: ${request.paperId}" }
        val annotation = annotationService.createAnnotation(request)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.CREATED.value(),
                message = "Annotation created successfully",
                data = annotation,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/{id}")
    fun getAnnotation(@PathVariable id: String): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching annotation: $id" }
        val annotation = annotationService.getAnnotationById(id)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Annotation retrieved successfully",
                data = annotation,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/paper/{paperId}")
    fun getAnnotationsByPaper(
        @PathVariable paperId: String,
        @RequestParam userId: String
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching annotations for paper: $paperId" }
        val annotations = annotationService.getAnnotationsByPaper(paperId, userId)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Annotations retrieved successfully",
                data = annotations,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PutMapping("/{id}")
    fun updateAnnotation(
        @PathVariable id: String,
        @RequestParam userId: String,
        @Valid @RequestBody request: UpdateAnnotationRequest
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Updating annotation: $id" }
        val annotation = annotationService.updateAnnotation(id, userId, request)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Annotation updated successfully",
                data = annotation,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @DeleteMapping("/{id}")
    fun deleteAnnotation(
        @PathVariable id: String,
        @RequestParam userId: String
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Deleting annotation: $id" }
        annotationService.deleteAnnotation(id, userId)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Annotation deleted successfully",
                data = null,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/export/{paperId}")
    fun exportAnnotations(
        @PathVariable paperId: String,
        @RequestParam userId: String
    ): ResponseEntity<String> {
        logger.info { "Exporting annotations for paper: $paperId" }
        val annotationsJson = annotationService.exportAnnotations(paperId, userId)
        
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.setContentDispositionFormData("attachment", "annotations_$paperId.json")
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(annotationsJson)
    }

    @PostMapping("/import/{paperId}")
    fun importAnnotations(
        @PathVariable paperId: String,
        @RequestParam userId: String,
        @RequestBody annotationsJson: String
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Importing annotations for paper: $paperId" }
        val annotations = annotationService.importAnnotations(paperId, userId, annotationsJson)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.CREATED.value(),
                message = "Annotations imported successfully. ${annotations.size} annotations created.",
                data = annotations,
                timestamp = LocalDateTime.now()
            )
        )
    }
}

