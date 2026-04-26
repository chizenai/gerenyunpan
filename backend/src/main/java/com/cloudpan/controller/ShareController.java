package com.cloudpan.controller;

import com.cloudpan.common.Result;
import com.cloudpan.dto.ShareDTO;
import com.cloudpan.entity.Share;
import com.cloudpan.entity.User;
import com.cloudpan.service.ShareService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shares")
public class ShareController {
    
    private final ShareService shareService;
    
    public ShareController(ShareService shareService) {
        this.shareService = shareService;
    }
    
    @PostMapping("/create")
    public Result<ShareDTO> createShare(
            @RequestParam Long fileId,
            @RequestParam(required = false) Share.ExpireType expireType,
            @RequestParam(required = false) String password,
            @AuthenticationPrincipal User user) {
        ShareDTO share = shareService.createShare(fileId, expireType, password, user);
        return Result.success(share);
    }
    
    @DeleteMapping("/{shareId}")
    public Result<Void> cancelShare(
            @PathVariable Long shareId,
            @AuthenticationPrincipal User user) {
        shareService.cancelShare(shareId, user);
        return Result.success();
    }
    
    @GetMapping("/list")
    public Result<List<ShareDTO>> getUserShares(@AuthenticationPrincipal User user) {
        List<ShareDTO> shares = shareService.getUserShares(user);
        return Result.success(shares);
    }
    
    @GetMapping("/active")
    public Result<List<ShareDTO>> getActiveUserShares(@AuthenticationPrincipal User user) {
        List<ShareDTO> shares = shareService.getActiveUserShares(user);
        return Result.success(shares);
    }
    
    @GetMapping("/code/{shareCode}")
    public Result<ShareDTO> getShareByCode(@PathVariable String shareCode) {
        ShareDTO share = shareService.getShareByCode(shareCode);
        return Result.success(share);
    }
    
    @PostMapping("/verify/{shareCode}")
    public Result<Boolean> verifySharePassword(
            @PathVariable String shareCode,
            @RequestParam(required = false) String password) {
        boolean valid = shareService.verifySharePassword(shareCode, password);
        return Result.success(valid);
    }
}