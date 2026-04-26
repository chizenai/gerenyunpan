package com.cloudpan.dto;

import com.cloudpan.entity.Share;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShareDTO {
    private Long id;
    private String shareCode;
    private Long fileId;
    private String fileName;
    private Boolean isFolder;
    private Long fileSize;
    private Long userId;
    private String username;
    private Boolean hasPassword;
    private Share.ExpireType expireType;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
    private Integer viewCount;
    private Integer downloadCount;
    private Boolean isActive;
    
    public static ShareDTO fromEntity(Share share) {
        if (share == null) return null;
        
        ShareDTO dto = new ShareDTO();
        dto.setId(share.getId());
        dto.setShareCode(share.getShareCode());
        dto.setFileId(share.getFile().getId());
        dto.setFileName(share.getFile().getName());
        dto.setIsFolder(share.getFile().getIsFolder());
        dto.setFileSize(share.getFile().getSize());
        dto.setUserId(share.getUser().getId());
        dto.setUsername(share.getUser().getUsername());
        dto.setHasPassword(share.getPassword() != null && !share.getPassword().isEmpty());
        dto.setExpireType(share.getExpireType());
        dto.setExpireAt(share.getExpireAt());
        dto.setCreatedAt(share.getCreatedAt());
        dto.setViewCount(share.getViewCount());
        dto.setDownloadCount(share.getDownloadCount());
        dto.setIsActive(share.getIsActive());
        
        return dto;
    }
}