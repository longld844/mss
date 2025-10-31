package com.se1853_jv.service.boundary

import com.se1853_jv.dto.request.BibTeXImportRequest
import com.se1853_jv.dto.request.CreatePaperRequest
import com.se1853_jv.dto.request.UpdatePaperRequest
import com.se1853_jv.dto.response.PaperDetailResponse
import com.se1853_jv.dto.response.PaperListResponse
import com.se1853_jv.dto.response.PaperSummaryResponse
import org.springframework.web.multipart.MultipartFile

interface PaperServiceEnhanced {
    fun createPaper(request: CreatePaperRequest): PaperDetailResponse
    fun getPaperById(paperId: String): PaperDetailResponse
    fun updatePaper(paperId: String, request: UpdatePaperRequest): PaperDetailResponse
    fun deletePaper(paperId: String)
    fun getUserPapers(userId: String, page: Int, size: Int): PaperListResponse
    fun searchPapers(userId: String, query: String, page: Int, size: Int): PaperListResponse
    fun uploadPDFAndCreatePaper(file: MultipartFile, userId: String): PaperDetailResponse
    fun importFromBibTeX(request: BibTeXImportRequest): List<PaperSummaryResponse>
    fun updateReadingProgress(paperId: String, userId: String, lastReadPage: Int): PaperDetailResponse
    fun toggleFavorite(paperId: String, userId: String): PaperDetailResponse
    fun getPapersByStatus(userId: String, status: String, page: Int, size: Int): PaperListResponse
    fun getFavoritePapers(userId: String, page: Int, size: Int): PaperListResponse
}

