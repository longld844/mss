package com.se1853_jv.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddPaperToListRequest {
    
    @NotBlank(message = "Reading list ID is required")
    private String readingListId;
    
    @NotBlank(message = "Paper ID is required")
    private String paperId;
    
    private Integer orderIndex;
    
    private String addedBy;
}

