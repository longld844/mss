package com.se1853_jv.repository

import com.se1853_jv.model.Annotation
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface AnnotationRepository : MongoRepository<Annotation, String> {
    fun findByPaperId(paperId: String): List<Annotation>
    fun findByPaperIdAndUserId(paperId: String, userId: String): List<Annotation>
    fun deleteByPaperId(paperId: String)
}

