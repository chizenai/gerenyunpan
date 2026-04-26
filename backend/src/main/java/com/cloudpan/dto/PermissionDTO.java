package com.cloudpan.dto;

import com.cloudpan.entity.FilePermission;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PermissionDTO {
    private Long id;
    private Long fileId;
    private Long userId;
    private String username;
    private FilePermission.PermissionLevel permissionLevel;
    private LocalDateTime createdAt;
    
    public static PermissionDTO fromEntity(FilePermission permission) {
        if (permission == null) return null;
        
        PermissionDTO dto = new PermissionDTO();
        dto.setId(permission.getId());
        dto.setFileId(permission.getFile().getId());
        dto.setUserId(permission.getUser().getId());
        dto.setUsername(permission.getUser().getUsername());
        dto.setPermissionLevel(permission.getPermissionLevel());
        dto.setCreatedAt(permission.getCreatedAt());
        
        return dto;
    }
}