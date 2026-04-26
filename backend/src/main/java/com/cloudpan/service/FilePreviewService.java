package com.cloudpan.service;

import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.User;
import org.springframework.core.io.Resource;

public interface FilePreviewService {
    Resource getFileResource(Long fileId, User user);
    
    Resource getFileResourceForShare(String shareCode, String password);
    
    FileEntity getFileForPreview(Long fileId, User user);
    
    FileEntity getFileForShare(String shareCode, String password);
    
    boolean isImageFile(FileEntity file);
    
    boolean isVideoFile(FileEntity file);
    
    boolean isDocumentFile(FileEntity file);
    
    boolean isPreviewable(FileEntity file);
}