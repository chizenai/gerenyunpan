package com.cloudpan.dto;

import com.cloudpan.entity.Trash;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrashDTO {
    private Long id;
    private Long fileId;
    private String fileName;
    private Boolean isFolder;
    private Long size;
    private LocalDateTime deletedAt;
    private LocalDateTime expireAt;
    
    public static TrashDTO fromEntity(Trash trash) {
        if (trash == null) return null;
        
        TrashDTO dto = new TrashDTO();
        dto.setId(trash.getId());
        dto.setFileId(trash.getFile().getId());
        dto.setFileName(trash.getFile().getName());
        dto.setIsFolder(trash.getFile().getIsFolder());
        dto.setSize(trash.getFile().getSize());
        dto.setDeletedAt(trash.getDeletedAt());
        dto.setExpireAt(trash.getExpireAt());
        
        return dto;
    }
}