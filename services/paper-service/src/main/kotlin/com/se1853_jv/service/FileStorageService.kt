package com.se1853_jv.service

import mu.KotlinLogging
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*

private val logger = KotlinLogging.logger {}

@Service
class FileStorageService {
    
    @Value("\${file.storage.location:./uploads/pdfs}")
    private lateinit var storageLocation: String
    
    fun init() {
        try {
            val path = Paths.get(storageLocation)
            if (!Files.exists(path)) {
                Files.createDirectories(path)
                logger.info { "Created storage directory: $storageLocation" }
            }
        } catch (e: IOException) {
            logger.error(e) { "Could not initialize storage location" }
            throw RuntimeException("Could not initialize storage location", e)
        }
    }
    
    fun storePDFFile(file: MultipartFile, userId: String): Pair<String, String> {
        init()
        
        if (file.isEmpty) {
            throw IllegalArgumentException("Cannot store empty file")
        }
        
        if (file.contentType != "application/pdf") {
            throw IllegalArgumentException("Only PDF files are allowed")
        }
        
        try {
            // Generate unique filename
            val originalFilename = file.originalFilename ?: "document.pdf"
            val fileExtension = originalFilename.substringAfterLast(".", "pdf")
            val uniqueFilename = "${UUID.randomUUID()}_${System.currentTimeMillis()}.$fileExtension"
            
            // Create user directory if it doesn't exist
            val userDir = Paths.get(storageLocation, userId)
            if (!Files.exists(userDir)) {
                Files.createDirectories(userDir)
            }
            
            // Store the file
            val destinationPath = userDir.resolve(uniqueFilename)
            Files.copy(file.inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING)
            
            logger.info { "Stored PDF file: $uniqueFilename for user: $userId" }
            
            // Return both the relative path and the full path
            val relativePath = "$userId/$uniqueFilename"
            val fullPath = destinationPath.toString()
            
            return Pair(relativePath, fullPath)
        } catch (e: IOException) {
            logger.error(e) { "Failed to store PDF file" }
            throw RuntimeException("Failed to store PDF file", e)
        }
    }
    
    fun deleteFile(filePath: String) {
        try {
            val path = Paths.get(storageLocation, filePath)
            if (Files.exists(path)) {
                Files.delete(path)
                logger.info { "Deleted file: $filePath" }
            }
        } catch (e: IOException) {
            logger.error(e) { "Failed to delete file: $filePath" }
        }
    }
    
    fun getFile(filePath: String): File {
        val path = Paths.get(storageLocation, filePath)
        if (!Files.exists(path)) {
            throw IllegalArgumentException("File not found: $filePath")
        }
        return path.toFile()
    }
}

