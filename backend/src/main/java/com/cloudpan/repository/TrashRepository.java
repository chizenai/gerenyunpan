package com.cloudpan.repository;

import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.Trash;
import com.cloudpan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrashRepository extends JpaRepository<Trash, Long> {
    List<Trash> findByUserOrderByDeletedAtDesc(User user);
    
    Optional<Trash> findByFile(FileEntity file);
    
    Optional<Trash> findByFileAndUser(FileEntity file, User user);
    
    @Query("SELECT t FROM Trash t WHERE t.expireAt < :now")
    List<Trash> findExpiredTrash(LocalDateTime now);
    
    void deleteByFile(FileEntity file);
}