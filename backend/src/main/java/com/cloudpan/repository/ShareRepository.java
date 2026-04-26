package com.cloudpan.repository;

import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShareRepository extends JpaRepository<Share, Long> {
    Optional<Share> findByShareCodeAndIsActiveTrue(String shareCode);
    
    List<Share> findByUserOrderByCreatedAtDesc(User user);
    
    List<Share> findByUserAndIsActiveTrueOrderByCreatedAtDesc(User user);
    
    @Query("SELECT s FROM Share s WHERE s.isActive = true AND s.expireAt < :now")
    List<Share> findExpiredShares(LocalDateTime now);
}