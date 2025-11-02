package com.se1853_jv.controller;

import com.se1853_jv.dto.request.UpdateProgressRequest;
import com.se1853_jv.dto.response.ReadingProgressResponse;
import com.se1853_jv.dto.response.WrapperApiResponse;
import com.se1853_jv.service.ReadingProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("reading-workflows")
@RequiredArgsConstructor
@Slf4j
public class ReadingProgressController {
    
    private final ReadingProgressService progressService;
    
    @PostMapping("/progress")
    public ResponseEntity<WrapperApiResponse> updateProgress(
            @Valid @RequestBody UpdateProgressRequest request) {
        log.info("Updating reading progress");
        ReadingProgressResponse response = progressService.updateProgress(request);
        return ResponseEntity.ok(WrapperApiResponse.success("Progress updated successfully", response));
    }
    
    @GetMapping("/progress")
    public ResponseEntity<WrapperApiResponse> getProgress(
            @RequestParam String userId,
            @RequestParam String paperId) {
        log.info("Fetching progress for paper: {} by user: {}", paperId, userId);
        ReadingProgressResponse response = progressService.getProgress(userId, paperId);
        return ResponseEntity.ok(WrapperApiResponse.success(response));
    }
    
    @GetMapping("/progress/user/{userId}")
    public ResponseEntity<WrapperApiResponse> getUserProgress(@PathVariable String userId) {
        log.info("Fetching all progress for user: {}", userId);
        List<ReadingProgressResponse> response = progressService.getUserProgress(userId);
        return ResponseEntity.ok(WrapperApiResponse.success(response));
    }
    
    @GetMapping("/progress/user/{userId}/status/{status}")
    public ResponseEntity<WrapperApiResponse> getUserProgressByStatus(
            @PathVariable String userId,
            @PathVariable String status) {
        log.info("Fetching progress by status: {} for user: {}", status, userId);
        List<ReadingProgressResponse> response = progressService.getUserProgressByStatus(userId, status);
        return ResponseEntity.ok(WrapperApiResponse.success(response));
    }
}

