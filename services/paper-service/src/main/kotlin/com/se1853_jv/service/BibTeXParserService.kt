package com.se1853_jv.service

import com.se1853_jv.dto.request.BibTeXEntry
import mu.KotlinLogging
import org.springframework.stereotype.Service
import java.util.regex.Pattern

private val logger = KotlinLogging.logger {}

@Service
class BibTeXParserService {
    
    fun parseBibTeX(bibTexContent: String): List<BibTeXEntry> {
        logger.info { "Parsing BibTeX content" }
        val entries = mutableListOf<BibTeXEntry>()
        
        // Pattern to match BibTeX entries
        val entryPattern = Pattern.compile(
            "@(\\w+)\\{([^,]+),([^@]*?)\\n\\}",
            Pattern.DOTALL or Pattern.MULTILINE
        )
        
        val matcher = entryPattern.matcher(bibTexContent)
        
        while (matcher.find()) {
            val type = matcher.group(1).lowercase()
            val citationKey = matcher.group(2).trim()
            val content = matcher.group(3)
            
            val fields = parseFields(content)
            
            entries.add(
                BibTeXEntry(
                    type = type,
                    citationKey = citationKey,
                    title = fields["title"],
                    authors = parseAuthors(fields["author"]),
                    journal = fields["journal"] ?: fields["booktitle"],
                    year = fields["year"]?.toIntOrNull(),
                    doi = fields["doi"],
                    abstract = fields["abstract"],
                    keywords = parseKeywords(fields["keywords"])
                )
            )
        }
        
        logger.info { "Parsed ${entries.size} BibTeX entries" }
        return entries
    }
    
    private fun parseFields(content: String): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        
        // Pattern to match field = {value} or field = "value"
        val fieldPattern = Pattern.compile(
            "(\\w+)\\s*=\\s*[{\"](.*?)[}\"]",
            Pattern.DOTALL
        )
        
        val matcher = fieldPattern.matcher(content)
        
        while (matcher.find()) {
            val key = matcher.group(1).lowercase().trim()
            val value = matcher.group(2).trim()
            fields[key] = value
        }
        
        return fields
    }
    
    private fun parseAuthors(authorString: String?): List<String>? {
        if (authorString.isNullOrBlank()) return null
        
        // Split by "and" and clean up
        return authorString
            .split(" and ")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
    
    private fun parseKeywords(keywordString: String?): List<String>? {
        if (keywordString.isNullOrBlank()) return null
        
        // Split by comma or semicolon
        return keywordString
            .split("[,;]".toRegex())
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
}

