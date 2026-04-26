package com.cloudpan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "shares")
public class Share {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String shareCode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private FileEntity file;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    private String password;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExpireType expireType;
    
    private LocalDateTime expireAt;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private Integer viewCount = 0;
    
    @Column(nullable = false)
    private Integer downloadCount = 0;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @PrePersist
    protected void onCreate() {
        if (shareCode == null) {
            shareCode = generateShareCode();
        }
        calculateExpireTime();
    }
    
    private String generateShareCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
    
    private void calculateExpireTime() {
        if (expireType == null) {
            expireType = ExpireType.FOREVER;
        }
        
        LocalDateTime now = LocalDateTime.now();
        switch (expireType) {
            case ONE_DAY:
                expireAt = now.plusDays(1);
                break;
            case SEVEN_DAYS:
                expireAt = now.plusDays(7);
                break;
            case THIRTY_DAYS:
                expireAt = now.plusDays(30);
                break;
            case FOREVER:
            default:
                expireAt = now.plusYears(100);
                break;
        }
    }
    
    public enum ExpireType {
        ONE_DAY,
        SEVEN_DAYS,
        THIRTY_DAYS,
        FOREVER
    }
}