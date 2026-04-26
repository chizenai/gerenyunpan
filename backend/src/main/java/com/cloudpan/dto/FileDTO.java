package com.cloudpan.dto;

import com.cloudpan.entity.FileEntity;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class FileDTO {
    private Long id;
    private String name;
    private Boolean isFolder;
    private Long size;
    private String contentType;
    private Long parentId;
    private Long ownerId;
    private FileEntity.PermissionType permissionType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer sortOrder;
    private List<FileDTO> children = new ArrayList<>();
    
    public static FileDTO fromEntity(FileEntity entity) {
        if (entity == null) return null;
        
        FileDTO dto = new FileDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setIsFolder(entity.getIsFolder());
        dto.setSize(entity.getSize());
        dto.setContentType(entity.getContentType());
        dto.setParentId(entity.getParent() != null ? entity.getParent().getId() : null);
        dto.setOwnerId(entity.getOwner() != null ? entity.getOwner().getId() : null);
        dto.setPermissionType(entity.getPermissionType());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setSortOrder(entity.getSortOrder());
        
        return dto;
    }
    
    public static List<FileDTO> fromEntityList(List<FileEntity> entities) {
        List<FileDTO> dtos = new ArrayList<>();
        for (FileEntity entity : entities) {
            dtos.add(fromEntity(entity));
        }
        return dtos;
    }
}