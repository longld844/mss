package com.se1853_jv.service;

import com.se1853_jv.dto.request.AddPaperToListRequest;
import com.se1853_jv.dto.request.CreateReadingListRequest;
import com.se1853_jv.dto.response.ReadingListResponse;
import com.se1853_jv.model.ReadingList;
import com.se1853_jv.model.ReadingListPaper;
import com.se1853_jv.repository.ReadingListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReadingListService {
    
    private final ReadingListRepository readingListRepository;
    
    @Transactional
    public ReadingListResponse createReadingList(CreateReadingListRequest request) {
        log.info("Creating reading list: {}", request.getName());
        
        ReadingList readingList = ReadingList.builder()
                .name(request.getName())
                .description(request.getDescription())
                .ownerId(request.getOwnerId())
                .isShared(request.getIsShared() != null ? request.getIsShared() : false)
                .isJournalClub(request.getIsJournalClub() != null ? request.getIsJournalClub() : false)
                .build();
        
        ReadingList saved = readingListRepository.save(readingList);
        log.info("Created reading list with ID: {}", saved.getId());
        
        return convertToResponse(saved);
    }
    
    public ReadingListResponse getReadingListById(String id) {
        log.info("Fetching reading list by ID: {}", id);
        ReadingList readingList = readingListRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reading list not found with ID: " + id));
        return convertToResponse(readingList);
    }
    
    public List<ReadingListResponse> getUserReadingLists(String userId) {
        log.info("Fetching reading lists for user: {}", userId);
        List<ReadingList> lists = readingListRepository.findByOwnerId(userId);
        return lists.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ReadingListResponse addPaperToList(AddPaperToListRequest request) {
        log.info("Adding paper {} to reading list {}", request.getPaperId(), request.getReadingListId());
        
        ReadingList readingList = readingListRepository.findById(request.getReadingListId())
                .orElseThrow(() -> new IllegalArgumentException("Reading list not found"));
        
        // Determine order index
        int orderIndex = request.getOrderIndex() != null ? 
                request.getOrderIndex() : readingList.getPapers().size();
        
        ReadingListPaper paper = ReadingListPaper.builder()
                .readingList(readingList)
                .paperId(request.getPaperId())
                .orderIndex(orderIndex)
                .addedBy(request.getAddedBy())
                .build();
        
        readingList.getPapers().add(paper);
        ReadingList saved = readingListRepository.save(readingList);
        
        log.info("Added paper to reading list");
        return convertToResponse(saved);
    }
    
    @Transactional
    public void removePaperFromList(String listId, String paperId) {
        log.info("Removing paper {} from reading list {}", paperId, listId);
        
        ReadingList readingList = readingListRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("Reading list not found"));
        
        readingList.getPapers().removeIf(p -> p.getPaperId().equals(paperId));
        readingListRepository.save(readingList);
        
        log.info("Removed paper from reading list");
    }
    
    @Transactional
    public void deleteReadingList(String id) {
        log.info("Deleting reading list: {}", id);
        
        if (!readingListRepository.existsById(id)) {
            throw new IllegalArgumentException("Reading list not found with ID: " + id);
        }
        
        readingListRepository.deleteById(id);
        log.info("Deleted reading list with ID: {}", id);
    }
    
    private ReadingListResponse convertToResponse(ReadingList readingList) {
        return ReadingListResponse.builder()
                .id(readingList.getId())
                .name(readingList.getName())
                .description(readingList.getDescription())
                .ownerId(readingList.getOwnerId())
                .isShared(readingList.getIsShared())
                .isJournalClub(readingList.getIsJournalClub())
                .paperCount(readingList.getPapers().size())
                .createdAt(readingList.getCreatedAt())
                .updatedAt(readingList.getUpdatedAt())
                .build();
    }
}

