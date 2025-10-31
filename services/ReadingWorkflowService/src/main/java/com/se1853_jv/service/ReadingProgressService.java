package com.se1853_jv.service;

import com.se1853_jv.dto.request.UpdateProgressRequest;
import com.se1853_jv.dto.response.ReadingProgressResponse;
import com.se1853_jv.model.ReadingProgress;
import com.se1853_jv.repository.ReadingProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReadingProgressService {
    
    private final ReadingProgressRepository progressRepository;
    
    @Transactional
    public ReadingProgressResponse updateProgress(UpdateProgressRequest request) {
        log.info("Updating progress for paper: {} by user: {}", request.getPaperId(), request.getUserId());
        
        ReadingProgress progress = progressRepository
                .findByUserIdAndPaperId(request.getUserId(), request.getPaperId())
                .orElse(ReadingProgress.builder()
                        .userId(request.getUserId())
                        .paperId(request.getPaperId())
                        .build());
        
        if (request.getLastReadPage() != null) {
            progress.setLastReadPage(request.getLastReadPage());
        }
        
        if (request.getTotalPages() != null) {
            progress.setTotalPages(request.getTotalPages());
        }
        
        if (request.getReadingTimeMinutes() != null) {
            progress.setReadingTimeMinutes(
                    progress.getReadingTimeMinutes() + request.getReadingTimeMinutes()
            );
        }
        
        if (request.getStatus() != null) {
            progress.setStatus(ReadingProgress.ReadingStatus.valueOf(request.getStatus()));
            
            if (progress.getStatus() == ReadingProgress.ReadingStatus.FINISHED && 
                progress.getFinishedAt() == null) {
                progress.setFinishedAt(LocalDateTime.now());
            }
        } else {
            // Auto-update status based on progress
            if (progress.getLastReadPage() > 0) {
                progress.setStatus(ReadingProgress.ReadingStatus.READING);
            }
            
            if (progress.getTotalPages() != null && 
                progress.getLastReadPage().equals(progress.getTotalPages())) {
                progress.setStatus(ReadingProgress.ReadingStatus.FINISHED);
                if (progress.getFinishedAt() == null) {
                    progress.setFinishedAt(LocalDateTime.now());
                }
            }
        }
        
        ReadingProgress saved = progressRepository.save(progress);
        log.info("Updated progress with ID: {}", saved.getId());
        
        return convertToResponse(saved);
    }
    
    public ReadingProgressResponse getProgress(String userId, String paperId) {
        log.info("Fetching progress for paper: {} by user: {}", paperId, userId);
        
        ReadingProgress progress = progressRepository
                .findByUserIdAndPaperId(userId, paperId)
                .orElseThrow(() -> new IllegalArgumentException("Progress not found"));
        
        return convertToResponse(progress);
    }
    
    public List<ReadingProgressResponse> getUserProgress(String userId) {
        log.info("Fetching all progress for user: {}", userId);
        
        List<ReadingProgress> progressList = progressRepository.findByUserId(userId);
        return progressList.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ReadingProgressResponse> getUserProgressByStatus(String userId, String status) {
        log.info("Fetching progress by status: {} for user: {}", status, userId);
        
        ReadingProgress.ReadingStatus readingStatus = ReadingProgress.ReadingStatus.valueOf(status);
        List<ReadingProgress> progressList = progressRepository.findByUserIdAndStatus(userId, readingStatus);
        
        return progressList.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private ReadingProgressResponse convertToResponse(ReadingProgress progress) {
        Double progressPercentage = null;
        if (progress.getTotalPages() != null && progress.getTotalPages() > 0) {
            progressPercentage = (progress.getLastReadPage().doubleValue() / progress.getTotalPages()) * 100;
        }
        
        return ReadingProgressResponse.builder()
                .id(progress.getId())
                .userId(progress.getUserId())
                .paperId(progress.getPaperId())
                .lastReadPage(progress.getLastReadPage())
                .totalPages(progress.getTotalPages())
                .readingTimeMinutes(progress.getReadingTimeMinutes())
                .status(progress.getStatus().name())
                .progressPercentage(progressPercentage)
                .createdAt(progress.getCreatedAt())
                .updatedAt(progress.getUpdatedAt())
                .finishedAt(progress.getFinishedAt())
                .build();
    }
}

