package com.se1853_jv.repository;

import com.se1853_jv.model.ReadingList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReadingListRepository extends JpaRepository<ReadingList, String> {
    List<ReadingList> findByOwnerId(String ownerId);
    List<ReadingList> findByIsSharedTrue();
    List<ReadingList> findByIsJournalClubTrue();
}

