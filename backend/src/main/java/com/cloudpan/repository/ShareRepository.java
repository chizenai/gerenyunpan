package com.cloudpan.repository;

import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShareRepository extends JpaRepository<Share, Long> {
    
    @Query("SELECT s FROM Share s JOIN FETCH s.file f JOIN FETCH s.user u WHERE s.shareCode = :shareCode AND s.isActive = true")
    Optional<Share> findByShareCodeAndIsActiveTrueWithFetch(@Param("shareCode") String shareCode);
    
    Optional<Share> findByShareCodeAndIsActiveTrue(String shareCode);
    
    @Query("SELECT s FROM Share s JOIN FETCH s.file f JOIN FETCH s.user u WHERE s.user = :user ORDER BY s.createdAt DESC")
    List<Share> findByUserOrderByCreatedAtDescWithFetch(@Param("user") User user);
    
    List<Share> findByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT s FROM Share s JOIN FETCH s.file f JOIN FETCH s.user u WHERE s.user = :user AND s.isActive = true ORDER BY s.createdAt DESC")
    List<Share> findByUserAndIsActiveTrueOrderByCreatedAtDescWithFetch(@Param("user") User user);
    
    List<Share> findByUserAndIsActiveTrueOrderByCreatedAtDesc(User user);
    
    @Query("SELECT s FROM Share s WHERE s.isActive = true AND s.expireAt < :now")
    List<Share> findExpiredShares(LocalDateTime now);
}