package com.se1853_jv.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingListResponse {
    private String id;
    private String name;
    private String description;
    private String ownerId;
    private Boolean isShared;
    private Boolean isJournalClub;
    private Integer paperCount;
    private List<ReadingListPaperResponse> papers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ReadingListPaperResponse {
    private String id;
    private String paperId;
    private Integer orderIndex;
    private String addedBy;
    private LocalDateTime addedAt;
}

