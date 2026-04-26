package com.cloudpan.service.impl;

import com.cloudpan.common.BusinessException;
import com.cloudpan.dto.FileDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.Trash;
import com.cloudpan.entity.User;
import com.cloudpan.repository.FileEntityRepository;
import com.cloudpan.repository.FilePermissionRepository;
import com.cloudpan.repository.TrashRepository;
import com.cloudpan.repository.UserRepository;
import com.cloudpan.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    private final FileEntityRepository fileEntityRepository;
    private final UserRepository userRepository;
    private final TrashRepository trashRepository;
    private final FilePermissionRepository filePermissionRepository;
    
    public FileServiceImpl(FileEntityRepository fileEntityRepository,
                           UserRepository userRepository,
                           TrashRepository trashRepository,
                           FilePermissionRepository filePermissionRepository) {
        this.fileEntityRepository = fileEntityRepository;
        this.userRepository = userRepository;
        this.trashRepository = trashRepository;
        this.filePermissionRepository = filePermissionRepository;
    }
    
    @Override
    @Transactional
    public FileDTO createFolder(String name, Long parentId, User user) {
        FileEntity parent = null;
        if (parentId != null) {
            parent = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(parentId, user)
                    .orElseThrow(() -> new BusinessException("父文件夹不存在"));
        }
        
        if (fileEntityRepository.existsByNameAndParentAndOwnerAndIsDeletedFalse(name, parent, user)) {
            throw new BusinessException("文件夹已存在");
        }
        
        FileEntity folder = new FileEntity();
        folder.setName(name);
        folder.setIsFolder(true);
        folder.setParent(parent);
        folder.setOwner(user);
        folder.setPermissionType(FileEntity.PermissionType.PRIVATE);
        folder.setSize(0L);
        folder.setSortOrder(0);
        
        FileEntity savedFolder = fileEntityRepository.save(folder);
        return FileDTO.fromEntity(savedFolder);
    }
    
    @Override
    @Transactional
    public FileDTO uploadFile(MultipartFile file, Long parentId, User user) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        FileEntity parent = null;
        if (parentId != null) {
            parent = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(parentId, user)
                    .orElseThrow(() -> new BusinessException("父文件夹不存在"));
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException("文件名不能为空");
        }
        
        if (fileEntityRepository.existsByNameAndParentAndOwnerAndIsDeletedFalse(originalFilename, parent, user)) {
            throw new BusinessException("文件已存在");
        }
        
        String uuid = UUID.randomUUID().toString();
        String extension = "";
        int lastDotIndex = originalFilename.lastIndexOf(".");
        if (lastDotIndex > 0) {
            extension = originalFilename.substring(lastDotIndex);
        }
        
        String storedFilename = uuid + extension;
        Path uploadDir = Paths.get(uploadPath);
        
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            Path filePath = uploadDir.resolve(storedFilename);
            Files.copy(file.getInputStream(), filePath);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
        
        FileEntity fileEntity = new FileEntity();
        fileEntity.setName(originalFilename);
        fileEntity.setIsFolder(false);
        fileEntity.setSize(file.getSize());
        fileEntity.setContentType(file.getContentType());
        fileEntity.setPath(storedFilename);
        fileEntity.setParent(parent);
        fileEntity.setOwner(user);
        fileEntity.setPermissionType(FileEntity.PermissionType.PRIVATE);
        fileEntity.setSortOrder(0);
        
        FileEntity savedFile = fileEntityRepository.save(fileEntity);
        
        user.setStorageUsed(user.getStorageUsed() + file.getSize());
        userRepository.save(user);
        
        return FileDTO.fromEntity(savedFile);
    }
    
    @Override
    public List<FileDTO> listFiles(Long parentId, User user) {
        FileEntity parent = null;
        if (parentId != null) {
            parent = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(parentId, user)
                    .orElseThrow(() -> new BusinessException("文件夹不存在"));
        }
        
        List<FileEntity> files;
        if (parent == null) {
            files = fileEntityRepository.findByOwnerAndParentIsNullAndIsDeletedFalseOrderBySortOrderAsc(user);
        } else {
            files = fileEntityRepository.findByOwnerAndParentAndIsDeletedFalseOrderBySortOrderAsc(user, parent);
        }
        
        return FileDTO.fromEntityList(files);
    }
    
    @Override
    public List<FileDTO> listRootFiles(User user) {
        return listFiles(null, user);
    }
    
    @Override
    @Transactional
    public FileDTO renameFile(Long fileId, String newName, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        FileEntity parent = fileEntity.getParent();
        if (fileEntityRepository.existsByNameAndParentAndOwnerAndIsDeletedFalse(newName, parent, user)) {
            throw new BusinessException("文件名已存在");
        }
        
        fileEntity.setName(newName);
        FileEntity savedFile = fileEntityRepository.save(fileEntity);
        return FileDTO.fromEntity(savedFile);
    }
    
    @Override
    @Transactional
    public FileDTO moveFile(Long fileId, Long targetParentId, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        FileEntity targetParent = null;
        if (targetParentId != null) {
            targetParent = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(targetParentId, user)
                    .orElseThrow(() -> new BusinessException("目标文件夹不存在"));
            
            if (isDescendant(fileEntity, targetParent)) {
                throw new BusinessException("不能将文件夹移动到其子文件夹中");
            }
        }
        
        if (fileEntityRepository.existsByNameAndParentAndOwnerAndIsDeletedFalse(
                fileEntity.getName(), targetParent, user)) {
            throw new BusinessException("目标文件夹中已存在同名文件");
        }
        
        fileEntity.setParent(targetParent);
        FileEntity savedFile = fileEntityRepository.save(fileEntity);
        return FileDTO.fromEntity(savedFile);
    }
    
    private boolean isDescendant(FileEntity ancestor, FileEntity descendant) {
        if (ancestor.getId().equals(descendant.getId())) {
            return true;
        }
        if (descendant.getParent() != null) {
            return isDescendant(ancestor, descendant.getParent());
        }
        return false;
    }
    
    @Override
    @Transactional
    public void deleteFile(Long fileId, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        fileEntity.setIsDeleted(true);
        fileEntityRepository.save(fileEntity);
        
        Trash trash = new Trash();
        trash.setFile(fileEntity);
        trash.setUser(user);
        trashRepository.save(trash);
    }
    
    @Override
    public FileDTO getFileById(Long fileId, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        return FileDTO.fromEntity(fileEntity);
    }
    
    @Override
    public List<FileDTO> searchFiles(String keyword, User user) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessException("搜索关键词不能为空");
        }
        List<FileEntity> files = fileEntityRepository.searchFiles(user, keyword.trim());
        return FileDTO.fromEntityList(files);
    }
    
    @Override
    public FileEntity getFileEntityById(Long fileId) {
        return fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
    }
    
    @Override
    public boolean hasPermission(Long fileId, User user) {
        FileEntity fileEntity = getFileEntityById(fileId);
        
        if (fileEntity.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.PUBLIC) {
            return true;
        }
        
        if (fileEntity.getPermissionType() == FileEntity.PermissionType.SPECIFIED) {
            return filePermissionRepository.findByFileAndUser(fileEntity, user).isPresent();
        }
        
        return false;
    }
}