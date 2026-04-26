package com.cloudpan.service.impl;

import com.cloudpan.common.BusinessException;
import com.cloudpan.dto.ShareDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;
import com.cloudpan.repository.FileEntityRepository;
import com.cloudpan.repository.ShareRepository;
import com.cloudpan.service.ShareService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShareServiceImpl implements ShareService {
    
    private final ShareRepository shareRepository;
    private final FileEntityRepository fileEntityRepository;
    
    public ShareServiceImpl(ShareRepository shareRepository, FileEntityRepository fileEntityRepository) {
        this.shareRepository = shareRepository;
        this.fileEntityRepository = fileEntityRepository;
    }
    
    @Override
    @Transactional
    public ShareDTO createShare(Long fileId, Share.ExpireType expireType, String password, User user) {
        FileEntity fileEntity = fileEntityRepository.findByIdAndOwnerAndIsDeletedFalse(fileId, user)
                .orElseThrow(() -> new BusinessException("文件不存在或无权分享"));
        
        Share share = new Share();
        share.setFile(fileEntity);
        share.setUser(user);
        share.setExpireType(expireType != null ? expireType : Share.ExpireType.FOREVER);
        share.setPassword(password != null && !password.trim().isEmpty() ? password.trim() : null);
        share.setIsActive(true);
        share.setViewCount(0);
        share.setDownloadCount(0);
        
        Share savedShare = shareRepository.save(share);
        return ShareDTO.fromEntity(savedShare);
    }
    
    @Override
    @Transactional
    public void cancelShare(Long shareId, User user) {
        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new BusinessException("分享记录不存在"));
        
        if (!share.getUser().getId().equals(user.getId())) {
            throw new BusinessException("无权取消此分享");
        }
        
        share.setIsActive(false);
        shareRepository.save(share);
    }
    
    @Override
    public ShareDTO getShareByCode(String shareCode) {
        Share share = shareRepository.findByShareCodeAndIsActiveTrueWithFetch(shareCode)
                .orElseThrow(() -> new BusinessException("分享链接无效或已过期"));
        
        if (share.getExpireAt() != null && share.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("分享链接已过期");
        }
        
        return ShareDTO.fromEntity(share);
    }
    
    @Override
    public List<ShareDTO> getUserShares(User user) {
        List<Share> shares = shareRepository.findByUserOrderByCreatedAtDescWithFetch(user);
        return shares.stream()
                .map(ShareDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ShareDTO> getActiveUserShares(User user) {
        List<Share> shares = shareRepository.findByUserAndIsActiveTrueOrderByCreatedAtDescWithFetch(user);
        return shares.stream()
                .filter(share -> share.getExpireAt() == null || share.getExpireAt().isAfter(LocalDateTime.now()))
                .map(ShareDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean verifySharePassword(String shareCode, String password) {
        Share share = shareRepository.findByShareCodeAndIsActiveTrue(shareCode)
                .orElseThrow(() -> new BusinessException("分享链接无效或已过期"));
        
        if (share.getPassword() == null || share.getPassword().isEmpty()) {
            return true;
        }
        
        return share.getPassword().equals(password);
    }
    
    @Override
    @Transactional
    public void incrementDownloadCount(String shareCode) {
        Share share = shareRepository.findByShareCodeAndIsActiveTrue(shareCode)
                .orElseThrow(() -> new BusinessException("分享链接无效或已过期"));
        
        share.setDownloadCount(share.getDownloadCount() + 1);
        shareRepository.save(share);
    }
    
    @Override
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanExpiredShares() {
        LocalDateTime now = LocalDateTime.now();
        List<Share> expiredShares = shareRepository.findExpiredShares(now);
        
        for (Share share : expiredShares) {
            share.setIsActive(false);
        }
        
        shareRepository.saveAll(expiredShares);
    }
}