package com.se1853_jv.controller;

import com.se1853_jv.dto.request.AddPaperToListRequest;
import com.se1853_jv.dto.request.CreateReadingListRequest;
import com.se1853_jv.dto.response.ReadingListResponse;
import com.se1853_jv.dto.response.WrapperApiResponse;
import com.se1853_jv.service.ReadingListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("reading-lists")
@RequiredArgsConstructor
@Slf4j
public class ReadingListController {
    
    private final ReadingListService readingListService;
    
    @PostMapping
    public ResponseEntity<WrapperApiResponse> createReadingList(
            @Valid @RequestBody CreateReadingListRequest request) {
        log.info("Creating reading list: {}", request.getName());
        ReadingListResponse response = readingListService.createReadingList(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WrapperApiResponse.success("Reading list created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WrapperApiResponse> getReadingList(@PathVariable String id) {
        log.info("Fetching reading list: {}", id);
        ReadingListResponse response = readingListService.getReadingListById(id);
        return ResponseEntity.ok(WrapperApiResponse.success(response));
    }
    
    @GetMapping
    public ResponseEntity<WrapperApiResponse> getUserReadingLists(@RequestParam String userId) {
        log.info("Fetching reading lists for user: {}", userId);
        List<ReadingListResponse> response = readingListService.getUserReadingLists(userId);
        return ResponseEntity.ok(WrapperApiResponse.success(response));
    }
    
    @PostMapping("/papers")
    public ResponseEntity<WrapperApiResponse> addPaperToList(
            @Valid @RequestBody AddPaperToListRequest request) {
        log.info("Adding paper to reading list");
        ReadingListResponse response = readingListService.addPaperToList(request);
        return ResponseEntity.ok(WrapperApiResponse.success("Paper added to reading list", response));
    }
    
    @DeleteMapping("/{listId}/papers/{paperId}")
    public ResponseEntity<WrapperApiResponse> removePaperFromList(
            @PathVariable String listId,
            @PathVariable String paperId) {
        log.info("Removing paper {} from reading list {}", paperId, listId);
        readingListService.removePaperFromList(listId, paperId);
        return ResponseEntity.ok(WrapperApiResponse.success("Paper removed from reading list", null));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<WrapperApiResponse> deleteReadingList(@PathVariable String id) {
        log.info("Deleting reading list: {}", id);
        readingListService.deleteReadingList(id);
        return ResponseEntity.ok(WrapperApiResponse.success("Reading list deleted successfully", null));
    }
}

