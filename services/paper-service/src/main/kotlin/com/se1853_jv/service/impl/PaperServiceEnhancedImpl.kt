package com.se1853_jv.service.impl

import com.se1853_jv.dto.request.BibTeXImportRequest
import com.se1853_jv.dto.request.CreatePaperRequest
import com.se1853_jv.dto.request.UpdatePaperRequest
import com.se1853_jv.dto.response.*
import com.se1853_jv.model.Paper
import com.se1853_jv.model.PaperMetadata
import com.se1853_jv.repository.PaperRepository
import com.se1853_jv.service.*
import com.se1853_jv.service.boundary.PaperServiceEnhanced
import mu.KotlinLogging
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

private val logger = KotlinLogging.logger {}

@Service
class PaperServiceEnhancedImpl(
    private val paperRepository: PaperRepository,
    private val fileStorageService: FileStorageService,
    private val grobidService: GrobidService,
    private val bibTeXParserService: BibTeXParserService
) : PaperServiceEnhanced {

    override fun createPaper(request: CreatePaperRequest): PaperDetailResponse {
        logger.info { "Creating paper: ${request.title} for user: ${request.userId}" }
        
        val paper = Paper(
            userId = request.userId,
            title = request.title,
            authors = request.authors,
            journal = request.journal,
            year = request.year,
            doi = request.doi,
            abstract = request.abstract,
            keywords = request.keywords ?: emptyList(),
            pdfUrl = request.pdfUrl,
            pdfPath = request.pdfPath,
            status = request.status ?: "to_read",
            priority = request.priority ?: "medium",
            isFavorite = request.isFavorite,
            metadata = PaperMetadata(
                source = request.source ?: "manual"
            ),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedPaper = paperRepository.save(paper)
        logger.info { "Created paper with ID: ${savedPaper.id}" }
        
        return convertToPaperDetailResponse(savedPaper)
    }

    override fun getPaperById(paperId: String): PaperDetailResponse {
        logger.info { "Fetching paper by ID: $paperId" }
        val paper = paperRepository.findById(paperId)
            .orElseThrow { IllegalArgumentException("Paper not found with ID: $paperId") }
        return convertToPaperDetailResponse(paper)
    }

    override fun updatePaper(paperId: String, request: UpdatePaperRequest): PaperDetailResponse {
        logger.info { "Updating paper: $paperId" }
        
        val paper = paperRepository.findById(paperId)
            .orElseThrow { IllegalArgumentException("Paper not found with ID: $paperId") }
        
        val updatedPaper = paper.copy(
            title = request.title ?: paper.title,
            authors = request.authors ?: paper.authors,
            journal = request.journal ?: paper.journal,
            year = request.year ?: paper.year,
            doi = request.doi ?: paper.doi,
            abstract = request.abstract ?: paper.abstract,
            keywords = request.keywords ?: paper.keywords,
            status = request.status ?: paper.status,
            priority = request.priority ?: paper.priority,
            isFavorite = request.isFavorite ?: paper.isFavorite,
            lastReadPage = request.lastReadPage ?: paper.lastReadPage,
            updatedAt = LocalDateTime.now()
        )
        
        val savedPaper = paperRepository.save(updatedPaper)
        logger.info { "Updated paper with ID: ${savedPaper.id}" }
        
        return convertToPaperDetailResponse(savedPaper)
    }

    override fun deletePaper(paperId: String) {
        logger.info { "Deleting paper: $paperId" }
        
        val paper = paperRepository.findById(paperId)
            .orElseThrow { IllegalArgumentException("Paper not found with ID: $paperId") }
        
        // Delete associated PDF file if exists
        paper.pdfPath?.let { fileStorageService.deleteFile(it) }
        
        paperRepository.deleteById(paperId)
        logger.info { "Deleted paper with ID: $paperId" }
    }

    override fun getUserPapers(userId: String, page: Int, size: Int): PaperListResponse {
        logger.info { "Fetching papers for user: $userId, page: $page, size: $size" }
        
        val pageable = PageRequest.of(page, size)
        // Note: This requires a custom query. For now, we'll fetch all and filter
        val allPapers = paperRepository.findAll().filter { it.userId == userId }
        val total = allPapers.size.toLong()
        
        val papers = allPapers
            .sortedByDescending { it.createdAt }
            .drop(page * size)
            .take(size)
            .map { convertToPaperSummaryResponse(it) }
        
        return PaperListResponse(
            papers = papers,
            total = total,
            page = page,
            size = size
        )
    }

    override fun searchPapers(userId: String, query: String, page: Int, size: Int): PaperListResponse {
        logger.info { "Searching papers for user: $userId with query: $query" }
        
        // Simple search implementation - can be enhanced with MongoDB text search
        val allPapers = paperRepository.findAll().filter { paper ->
            paper.userId == userId && (
                paper.title.contains(query, ignoreCase = true) ||
                paper.authors.any { it.contains(query, ignoreCase = true) } ||
                paper.journal?.contains(query, ignoreCase = true) == true ||
                paper.keywords?.any { it.contains(query, ignoreCase = true) } == true
            )
        }
        
        val total = allPapers.size.toLong()
        val papers = allPapers
            .sortedByDescending { it.createdAt }
            .drop(page * size)
            .take(size)
            .map { convertToPaperSummaryResponse(it) }
        
        return PaperListResponse(
            papers = papers,
            total = total,
            page = page,
            size = size
        )
    }

    override fun uploadPDFAndCreatePaper(file: MultipartFile, userId: String): PaperDetailResponse {
        logger.info { "Uploading PDF and creating paper for user: $userId" }
        
        // Store the PDF file
        val (pdfPath, fullPath) = fileStorageService.storePDFFile(file, userId)
        
        // Parse PDF with Grobid to extract metadata
        var title = file.originalFilename ?: "Untitled Document"
        var authors = listOf<String>()
        var journal: String? = null
        var year: Int? = null
        var doi: String? = null
        
        try {
            val pdfFile = fileStorageService.getFile(pdfPath)
            val metadata = grobidService.parsePdf(pdfFile)
            
            // Extract basic metadata from first entry if available
            if (metadata.isNotEmpty()) {
                val firstEntry = metadata[0]
                title = firstEntry["title"] ?: title
                authors = firstEntry["authors"]?.split(",")?.map { it.trim() } ?: listOf()
                journal = firstEntry["journal"]
                year = firstEntry["year"]?.toIntOrNull()
                doi = firstEntry["doi"]
            }
        } catch (e: Exception) {
            logger.error(e) { "Failed to parse PDF with Grobid, using filename as title" }
        }
        
        // Create paper with extracted metadata
        val paper = Paper(
            userId = userId,
            title = title,
            authors = authors.ifEmpty { listOf("Unknown Author") },
            journal = journal,
            year = year,
            doi = doi,
            pdfPath = pdfPath,
            pdfUrl = "/api/papers/pdf/$pdfPath",
            metadata = PaperMetadata(
                extractedAt = LocalDateTime.now(),
                source = "pdf"
            ),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        val savedPaper = paperRepository.save(paper)
        logger.info { "Created paper from PDF with ID: ${savedPaper.id}" }
        
        return convertToPaperDetailResponse(savedPaper)
    }

    override fun importFromBibTeX(request: BibTeXImportRequest): List<PaperSummaryResponse> {
        logger.info { "Importing papers from BibTeX for user: ${request.userId}" }
        
        val entries = bibTeXParserService.parseBibTeX(request.bibTexContent)
        val importedPapers = mutableListOf<PaperSummaryResponse>()
        
        for (entry in entries) {
            try {
                val paper = Paper(
                    userId = request.userId,
                    title = entry.title ?: "Untitled",
                    authors = entry.authors ?: listOf("Unknown Author"),
                    journal = entry.journal,
                    year = entry.year,
                    doi = entry.doi,
                    abstract = entry.abstract,
                    keywords = entry.keywords ?: emptyList(),
                    metadata = PaperMetadata(
                        source = "bibtex"
                    ),
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
                
                val savedPaper = paperRepository.save(paper)
                importedPapers.add(convertToPaperSummaryResponse(savedPaper))
                logger.info { "Imported paper: ${entry.title}" }
            } catch (e: Exception) {
                logger.error(e) { "Failed to import paper: ${entry.title}" }
            }
        }
        
        logger.info { "Imported ${importedPapers.size} papers from BibTeX" }
        return importedPapers
    }

    override fun updateReadingProgress(paperId: String, userId: String, lastReadPage: Int): PaperDetailResponse {
        logger.info { "Updating reading progress for paper: $paperId, page: $lastReadPage" }
        
        val paper = paperRepository.findById(paperId)
            .orElseThrow { IllegalArgumentException("Paper not found with ID: $paperId") }
        
        if (paper.userId != userId) {
            throw IllegalArgumentException("User does not have access to this paper")
        }
        
        val updatedPaper = paper.copy(
            lastReadPage = lastReadPage,
            status = if (lastReadPage > 0) "reading" else paper.status,
            updatedAt = LocalDateTime.now()
        )
        
        val savedPaper = paperRepository.save(updatedPaper)
        return convertToPaperDetailResponse(savedPaper)
    }

    override fun toggleFavorite(paperId: String, userId: String): PaperDetailResponse {
        logger.info { "Toggling favorite for paper: $paperId" }
        
        val paper = paperRepository.findById(paperId)
            .orElseThrow { IllegalArgumentException("Paper not found with ID: $paperId") }
        
        if (paper.userId != userId) {
            throw IllegalArgumentException("User does not have access to this paper")
        }
        
        val updatedPaper = paper.copy(
            isFavorite = !paper.isFavorite,
            updatedAt = LocalDateTime.now()
        )
        
        val savedPaper = paperRepository.save(updatedPaper)
        return convertToPaperDetailResponse(savedPaper)
    }

    override fun getPapersByStatus(userId: String, status: String, page: Int, size: Int): PaperListResponse {
        logger.info { "Fetching papers by status: $status for user: $userId" }
        
        val allPapers = paperRepository.findAll().filter { 
            it.userId == userId && it.status == status 
        }
        
        val total = allPapers.size.toLong()
        val papers = allPapers
            .sortedByDescending { it.updatedAt }
            .drop(page * size)
            .take(size)
            .map { convertToPaperSummaryResponse(it) }
        
        return PaperListResponse(
            papers = papers,
            total = total,
            page = page,
            size = size
        )
    }

    override fun getFavoritePapers(userId: String, page: Int, size: Int): PaperListResponse {
        logger.info { "Fetching favorite papers for user: $userId" }
        
        val allPapers = paperRepository.findAll().filter { 
            it.userId == userId && it.isFavorite 
        }
        
        val total = allPapers.size.toLong()
        val papers = allPapers
            .sortedByDescending { it.updatedAt }
            .drop(page * size)
            .take(size)
            .map { convertToPaperSummaryResponse(it) }
        
        return PaperListResponse(
            papers = papers,
            total = total,
            page = page,
            size = size
        )
    }

    private fun convertToPaperDetailResponse(paper: Paper): PaperDetailResponse {
        return PaperDetailResponse(
            id = paper.id ?: "",
            userId = paper.userId,
            title = paper.title,
            authors = paper.authors,
            journal = paper.journal,
            year = paper.year,
            doi = paper.doi,
            abstract = paper.abstract,
            keywords = paper.keywords,
            pdfUrl = paper.pdfUrl,
            pdfPath = paper.pdfPath,
            status = paper.status,
            priority = paper.priority,
            isFavorite = paper.isFavorite,
            lastReadPage = paper.lastReadPage,
            totalPages = paper.totalPages,
            tagIds = paper.tagIds,
            citationIds = paper.citationIds,
            metadata = paper.metadata?.let {
                com.se1853_jv.dto.response.PaperMetadata(
                    extractedAt = it.extractedAt,
                    source = it.source
                )
            },
            createdAt = paper.createdAt,
            updatedAt = paper.updatedAt
        )
    }

    private fun convertToPaperSummaryResponse(paper: Paper): PaperSummaryResponse {
        return PaperSummaryResponse(
            id = paper.id ?: "",
            title = paper.title,
            authors = paper.authors,
            journal = paper.journal,
            year = paper.year,
            status = paper.status,
            priority = paper.priority,
            isFavorite = paper.isFavorite,
            createdAt = paper.createdAt
        )
    }
}

