package com.se1853_jv.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProgressRequest {
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotBlank(message = "Paper ID is required")
    private String paperId;
    
    @Min(value = 0, message = "Last read page must be >= 0")
    private Integer lastReadPage;
    
    private Integer totalPages;
    
    private Integer readingTimeMinutes;
    
    private String status; // TO_READ, READING, FINISHED
}

