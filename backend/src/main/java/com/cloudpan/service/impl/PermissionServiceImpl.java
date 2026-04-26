package com.cloudpan.service.impl;

import com.cloudpan.common.BusinessException;
import com.cloudpan.dto.PermissionDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.FilePermission;
import com.cloudpan.entity.User;
import com.cloudpan.repository.FileEntityRepository;
import com.cloudpan.repository.FilePermissionRepository;
import com.cloudpan.repository.UserRepository;
import com.cloudpan.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {
    
    private final FileEntityRepository fileEntityRepository;
    private final FilePermissionRepository filePermissionRepository;
    private final UserRepository userRepository;
    
    public PermissionServiceImpl(FileEntityRepository fileEntityRepository,
                                 FilePermissionRepository filePermissionRepository,
                                 UserRepository userRepository) {
        this.fileEntityRepository = fileEntityRepository;
        this.filePermissionRepository = filePermissionRepository;
        this.userRepository = userRepository;
    }
    
    @Override
    @Transactional
    public void setFilePermission(Long fileId, FileEntity.PermissionType permissionType, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        fileEntity.setPermissionType(permissionType);
        fileEntityRepository.save(fileEntity);
        
        if (permissionType != FileEntity.PermissionType.SPECIFIED) {
            filePermissionRepository.deleteByFile(fileEntity);
        }
    }
    
    @Override
    @Transactional
    public PermissionDTO addUserPermission(Long fileId, Long userId, FilePermission.PermissionLevel level, User owner) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, owner)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getPermissionType() != FileEntity.PermissionType.SPECIFIED) {
            fileEntity.setPermissionType(FileEntity.PermissionType.SPECIFIED);
            fileEntityRepository.save(fileEntity);
        }
        
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (filePermissionRepository.existsByFileAndUser(fileEntity, targetUser)) {
            throw new BusinessException("该用户已有权限");
        }
        
        FilePermission permission = new FilePermission();
        permission.setFile(fileEntity);
        permission.setUser(targetUser);
        permission.setPermissionLevel(level);
        
        FilePermission savedPermission = filePermissionRepository.save(permission);
        return PermissionDTO.fromEntity(savedPermission);
    }
    
    @Override
    @Transactional
    public void removeUserPermission(Long fileId, Long userId, User owner) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, owner)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        FilePermission permission = filePermissionRepository.findByFileAndUser(fileEntity, targetUser)
                .orElseThrow(() -> new BusinessException("该用户没有权限"));
        
        filePermissionRepository.delete(permission);
    }
    
    @Override
    @Transactional
    public void updateUserPermission(Long fileId, Long userId, FilePermission.PermissionLevel level, User owner) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, owner)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        FilePermission permission = filePermissionRepository.findByFileAndUser(fileEntity, targetUser)
                .orElseThrow(() -> new BusinessException("该用户没有权限"));
        
        permission.setPermissionLevel(level);
        filePermissionRepository.save(permission);
    }
    
    @Override
    public List<PermissionDTO> getFilePermissions(Long fileId, User owner) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, owner)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        List<FilePermission> permissions = filePermissionRepository.findByFile(fileEntity);
        return permissions.stream()
                .map(PermissionDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean canView(Long fileId, User user) {
        if (user == null) return false;
        
        FileEntity fileEntity = fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PRIVATE) {
            return false;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PUBLIC) {
            return true;
        }
        
        return filePermissionRepository.findByFileAndUser(fileEntity, user)
                .map(p -> true)
                .orElse(false);
    }
    
    @Override
    public boolean canDownload(Long fileId, User user) {
        if (user == null) return false;
        
        FileEntity fileEntity = fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PRIVATE) {
            return false;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PUBLIC) {
            return true;
        }
        
        return filePermissionRepository.findByFileAndUser(fileEntity, user)
                .map(p -> p.getPermissionLevel() == FilePermission.PermissionLevel.DOWNLOAD ||
                          p.getPermissionLevel() == FilePermission.PermissionLevel.EDIT)
                .orElse(false);
    }
    
    @Override
    public boolean canEdit(Long fileId, User user) {
        if (user == null) return false;
        
        FileEntity fileEntity = fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PRIVATE || 
            fileEntity.getPermissionType() == FileEntity.PermissionType.PUBLIC) {
            return false;
        }
        
        return filePermissionRepository.findByFileAndUser(fileEntity, user)
                .map(p -> p.getPermissionLevel() == FilePermission.PermissionLevel.EDIT)
                .orElse(false);
    }
    
    @Override
    public FilePermission.PermissionLevel getUserPermissionLevel(Long fileId, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getOwner().getId().equals(user.getId())) {
            return FilePermission.PermissionLevel.EDIT;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PUBLIC) {
            return FilePermission.PermissionLevel.DOWNLOAD;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.SPECIFIED) {
            return filePermissionRepository.findByFileAndUser(fileEntity, user)
                    .map(FilePermission::getPermissionLevel)
                    .orElse(null);
        }
        
        return null;
    }
}