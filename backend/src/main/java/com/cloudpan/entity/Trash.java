package com.cloudpan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "trash")
public class Trash {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private FileEntity file;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime deletedAt;
    
    @Column(nullable = false)
    private LocalDateTime expireAt;
    
    @PrePersist
    protected void onCreate() {
        if (expireAt == null) {
            expireAt = LocalDateTime.now().plusDays(15);
        }
    }
}