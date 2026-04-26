package com.cloudpan.service.impl;

import com.cloudpan.common.BusinessException;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;
import com.cloudpan.repository.FileEntityRepository;
import com.cloudpan.repository.ShareRepository;
import com.cloudpan.service.FilePreviewService;
import com.cloudpan.service.PermissionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class FilePreviewServiceImpl implements FilePreviewService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    private final FileEntityRepository fileEntityRepository;
    private final ShareRepository shareRepository;
    private final PermissionService permissionService;
    
    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg"
    );
    
    private static final List<String> VIDEO_EXTENSIONS = Arrays.asList(
            ".mp4", ".webm", ".ogg", ".mov", ".avi", ".mkv"
    );
    
    private static final List<String> DOCUMENT_EXTENSIONS = Arrays.asList(
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt"
    );
    
    public FilePreviewServiceImpl(FileEntityRepository fileEntityRepository,
                                   ShareRepository shareRepository,
                                   PermissionService permissionService) {
        this.fileEntityRepository = fileEntityRepository;
        this.shareRepository = shareRepository;
        this.permissionService = permissionService;
    }
    
    @Override
    public Resource getFileResource(Long fileId, User user) {
        FileEntity fileEntity = getFileForPreview(fileId, user);
        return getResourceFromPath(fileEntity.getPath());
    }
    
    @Override
    public Resource getFileResourceForShare(String shareCode, String password) {
        FileEntity fileEntity = getFileForShare(shareCode, password);
        return getResourceFromPath(fileEntity.getPath());
    }
    
    @Override
    public FileEntity getFileForPreview(Long fileId, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndIsDeletedFalse(fileId)
                .orElseThrow(() -> new BusinessException("文件不存在"));
        
        if (fileEntity.getIsFolder()) {
            throw new BusinessException("不能预览文件夹");
        }
        
        if (!permissionService.canView(fileId, user)) {
            throw new BusinessException("无权访问此文件");
        }
        
        return fileEntity;
    }
    
    @Override
    public FileEntity getFileForShare(String shareCode, String password) {
        Share share = shareRepository.findByShareCodeAndIsActiveTrue(shareCode)
                .orElseThrow(() -> new BusinessException("分享链接无效或已过期"));
        
        if (share.getExpireAt() != null && share.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("分享链接已过期");
        }
        
        if (share.getPassword() != null && !share.getPassword().isEmpty()) {
            if (password == null || !share.getPassword().equals(password)) {
                throw new BusinessException("密码错误");
            }
        }
        
        FileEntity fileEntity = share.getFile();
        if (fileEntity.getIsDeleted()) {
            throw new BusinessException("文件已被删除");
        }
        
        if (!fileEntity.getIsFolder()) {
            share.setViewCount(share.getViewCount() + 1);
            shareRepository.save(share);
        }
        
        return fileEntity;
    }
    
    @Override
    public boolean isImageFile(FileEntity file) {
        if (file == null || file.getName() == null) return false;
        String fileName = file.getName().toLowerCase();
        return IMAGE_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }
    
    @Override
    public boolean isVideoFile(FileEntity file) {
        if (file == null || file.getName() == null) return false;
        String fileName = file.getName().toLowerCase();
        return VIDEO_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }
    
    @Override
    public boolean isDocumentFile(FileEntity file) {
        if (file == null || file.getName() == null) return false;
        String fileName = file.getName().toLowerCase();
        return DOCUMENT_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }
    
    @Override
    public boolean isPreviewable(FileEntity file) {
        if (file == null || file.getIsFolder()) return false;
        return isImageFile(file) || isVideoFile(file) || isDocumentFile(file);
    }
    
    private Resource getResourceFromPath(String path) {
        try {
            Path file = Paths.get(uploadPath).resolve(path);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new BusinessException("文件不存在或无法读取");
            }
        } catch (MalformedURLException e) {
            throw new BusinessException("文件路径错误: " + e.getMessage());
        }
    }
}