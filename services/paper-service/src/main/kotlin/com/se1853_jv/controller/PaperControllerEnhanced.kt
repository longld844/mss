package com.se1853_jv.controller

import com.se1853_jv.dto.request.BibTeXImportRequest
import com.se1853_jv.dto.request.CreatePaperRequest
import com.se1853_jv.dto.request.UpdatePaperRequest
import com.se1853_jv.dto.response.WrapperApiResponse
import com.se1853_jv.service.boundary.PaperServiceEnhanced
import jakarta.validation.Valid
import mu.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

private val logger = KotlinLogging.logger {}

@RestController
@RequestMapping("papers")
class PaperControllerEnhanced(
    private val paperService: PaperServiceEnhanced
) {

    @PostMapping
    fun createPaper(@Valid @RequestBody request: CreatePaperRequest): ResponseEntity<WrapperApiResponse> {
        logger.info { "Creating paper: ${request.title}" }
        val paper = paperService.createPaper(request)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.CREATED.value(),
                message = "Paper created successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/{id}")
    fun getPaper(@PathVariable id: String): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching paper: $id" }
        val paper = paperService.getPaperById(id)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Paper retrieved successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PutMapping("/{id}")
    fun updatePaper(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdatePaperRequest
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Updating paper: $id" }
        val paper = paperService.updatePaper(id, request)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Paper updated successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @DeleteMapping("/{id}")
    fun deletePaper(@PathVariable id: String): ResponseEntity<WrapperApiResponse> {
        logger.info { "Deleting paper: $id" }
        paperService.deletePaper(id)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Paper deleted successfully",
                data = null,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping
    fun getUserPapers(
        @RequestParam userId: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching papers for user: $userId" }
        val papers = paperService.getUserPapers(userId, page, size)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Papers retrieved successfully",
                data = papers,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/search")
    fun searchPapers(
        @RequestParam userId: String,
        @RequestParam query: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Searching papers with query: $query" }
        val papers = paperService.searchPapers(userId, query, page, size)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Search completed successfully",
                data = papers,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PostMapping("/upload-pdf")
    fun uploadPDF(
        @RequestParam("file") file: MultipartFile,
        @RequestParam userId: String
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Uploading PDF for user: $userId" }
        val paper = paperService.uploadPDFAndCreatePaper(file, userId)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.CREATED.value(),
                message = "PDF uploaded and paper created successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PostMapping("/import/bibtex")
    fun importBibTeX(@Valid @RequestBody request: BibTeXImportRequest): ResponseEntity<WrapperApiResponse> {
        logger.info { "Importing BibTeX for user: ${request.userId}" }
        val papers = paperService.importFromBibTeX(request)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.CREATED.value(),
                message = "BibTeX imported successfully. ${papers.size} papers created.",
                data = papers,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PutMapping("/{id}/progress")
    fun updateReadingProgress(
        @PathVariable id: String,
        @RequestParam userId: String,
        @RequestParam lastReadPage: Int
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Updating reading progress for paper: $id" }
        val paper = paperService.updateReadingProgress(id, userId, lastReadPage)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Reading progress updated successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @PutMapping("/{id}/favorite")
    fun toggleFavorite(
        @PathVariable id: String,
        @RequestParam userId: String
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Toggling favorite for paper: $id" }
        val paper = paperService.toggleFavorite(id, userId)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Favorite status updated successfully",
                data = paper,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/by-status")
    fun getPapersByStatus(
        @RequestParam userId: String,
        @RequestParam status: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching papers by status: $status" }
        val papers = paperService.getPapersByStatus(userId, status, page, size)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Papers retrieved successfully",
                data = papers,
                timestamp = LocalDateTime.now()
            )
        )
    }

    @GetMapping("/favorites")
    fun getFavoritePapers(
        @RequestParam userId: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<WrapperApiResponse> {
        logger.info { "Fetching favorite papers for user: $userId" }
        val papers = paperService.getFavoritePapers(userId, page, size)
        return ResponseEntity.ok(
            WrapperApiResponse(
                status = HttpStatus.OK.value(),
                message = "Favorite papers retrieved successfully",
                data = papers,
                timestamp = LocalDateTime.now()
            )
        )
    }
}

