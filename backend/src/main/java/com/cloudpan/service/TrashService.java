package com.cloudpan.service;

import com.cloudpan.dto.TrashDTO;
import com.cloudpan.entity.User;

import java.util.List;

public interface TrashService {
    List<TrashDTO> getTrashList(User user);
    
    void restoreFile(Long trashId, User user);
    
    void restoreAll(User user);
    
    void permanentDelete(Long trashId, User user);
    
    void emptyTrash(User user);
    
    void cleanExpiredTrash();
}