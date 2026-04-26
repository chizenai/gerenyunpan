package com.cloudpan.service;

import com.cloudpan.dto.PermissionDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.FilePermission;
import com.cloudpan.entity.User;

import java.util.List;

public interface PermissionService {
    void setFilePermission(Long fileId, FileEntity.PermissionType permissionType, User user);
    
    PermissionDTO addUserPermission(Long fileId, Long userId, FilePermission.PermissionLevel level, User owner);
    
    void removeUserPermission(Long fileId, Long userId, User owner);
    
    void updateUserPermission(Long fileId, Long userId, FilePermission.PermissionLevel level, User owner);
    
    List<PermissionDTO> getFilePermissions(Long fileId, User owner);
    
    boolean canView(Long fileId, User user);
    
    boolean canDownload(Long fileId, User user);
    
    boolean canEdit(Long fileId, User user);
    
    FilePermission.PermissionLevel getUserPermissionLevel(Long fileId, User user);
}