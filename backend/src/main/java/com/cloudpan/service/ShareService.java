package com.cloudpan.service;

import com.cloudpan.dto.ShareDTO;
import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;

import java.util.List;

public interface ShareService {
    ShareDTO createShare(Long fileId, Share.ExpireType expireType, String password, User user);
    
    void cancelShare(Long shareId, User user);
    
    ShareDTO getShareByCode(String shareCode);
    
    List<ShareDTO> getUserShares(User user);
    
    List<ShareDTO> getActiveUserShares(User user);
    
    boolean verifySharePassword(String shareCode, String password);
    
    void incrementDownloadCount(String shareCode);
    
    void cleanExpiredShares();
}