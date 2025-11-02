package com.se1853_jv.repository;

import com.se1853_jv.model.ReadingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReadingProgressRepository extends JpaRepository<ReadingProgress, String> {
    Optional<ReadingProgress> findByUserIdAndPaperId(String userId, String paperId);
    List<ReadingProgress> findByUserId(String userId);
    List<ReadingProgress> findByUserIdAndStatus(String userId, ReadingProgress.ReadingStatus status);
}

