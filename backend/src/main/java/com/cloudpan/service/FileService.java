package com.cloudpan.service;

import com.cloudpan.dto.FileDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    FileDTO createFolder(String name, Long parentId, User user);
    
    FileDTO uploadFile(MultipartFile file, Long parentId, User user);
    
    List<FileDTO> listFiles(Long parentId, User user);
    
    List<FileDTO> listRootFiles(User user);
    
    FileDTO renameFile(Long fileId, String newName, User user);
    
    FileDTO moveFile(Long fileId, Long targetParentId, User user);
    
    void deleteFile(Long fileId, User user);
    
    FileDTO getFileById(Long fileId, User user);
    
    List<FileDTO> searchFiles(String keyword, User user);
    
    FileEntity getFileEntityById(Long fileId);
    
    boolean hasPermission(Long fileId, User user);
}