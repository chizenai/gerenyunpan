package com.cloudpan.service.impl;

import com.cloudpan.common.BusinessException;
import com.cloudpan.dto.TrashDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.Trash;
import com.cloudpan.entity.User;
import com.cloudpan.repository.FileEntityRepository;
import com.cloudpan.repository.TrashRepository;
import com.cloudpan.service.TrashService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrashServiceImpl implements TrashService {
    
    private final TrashRepository trashRepository;
    private final FileEntityRepository fileEntityRepository;
    
    public TrashServiceImpl(TrashRepository trashRepository, FileEntityRepository fileEntityRepository) {
        this.trashRepository = trashRepository;
        this.fileEntityRepository = fileEntityRepository;
    }
    
    @Override
    public List<TrashDTO> getTrashList(User user) {
        List<Trash> trashList = trashRepository.findByUserOrderByDeletedAtDescWithFetch(user);
        return trashList.stream()
                .map(TrashDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void restoreFile(Long trashId, User user) {
        Trash trash = trashRepository.findById(trashId)
                .orElseThrow(() -> new BusinessException("回收站记录不存在"));
        
        if (!trash.getUser().getId().equals(user.getId())) {
            throw new BusinessException("无权操作此文件");
        }
        
        FileEntity fileEntity = trash.getFile();
        fileEntity.setIsDeleted(false);
        fileEntityRepository.save(fileEntity);
        
        trashRepository.delete(trash);
    }
    
    @Override
    @Transactional
    public void restoreAll(User user) {
        List<Trash> trashList = trashRepository.findByUserOrderByDeletedAtDesc(user);
        
        for (Trash trash : trashList) {
            FileEntity fileEntity = trash.getFile();
            fileEntity.setIsDeleted(false);
            fileEntityRepository.save(fileEntity);
        }
        
        trashList.forEach(trashRepository::delete);
    }
    
    @Override
    @Transactional
    public void permanentDelete(Long trashId, User user) {
        Trash trash = trashRepository.findById(trashId)
                .orElseThrow(() -> new BusinessException("回收站记录不存在"));
        
        if (!trash.getUser().getId().equals(user.getId())) {
            throw new BusinessException("无权操作此文件");
        }
        
        FileEntity fileEntity = trash.getFile();
        deleteFileFromDisk(fileEntity);
        
        trashRepository.delete(trash);
        fileEntityRepository.delete(fileEntity);
    }
    
    @Override
    @Transactional
    public void emptyTrash(User user) {
        List<Trash> trashList = trashRepository.findByUserOrderByDeletedAtDesc(user);
        
        for (Trash trash : trashList) {
            FileEntity fileEntity = trash.getFile();
            deleteFileFromDisk(fileEntity);
            fileEntityRepository.delete(fileEntity);
        }
        
        trashList.forEach(trashRepository::delete);
    }
    
    @Override
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanExpiredTrash() {
        LocalDateTime now = LocalDateTime.now();
        List<Trash> expiredTrash = trashRepository.findExpiredTrash(now);
        
        for (Trash trash : expiredTrash) {
            FileEntity fileEntity = trash.getFile();
            deleteFileFromDisk(fileEntity);
            fileEntityRepository.delete(fileEntity);
        }
        
        expiredTrash.forEach(trashRepository::delete);
    }
    
    private void deleteFileFromDisk(FileEntity fileEntity) {
        if (!fileEntity.getIsFolder() && fileEntity.getPath() != null) {
            try {
                Path filePath = Paths.get("./uploads/", fileEntity.getPath());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}