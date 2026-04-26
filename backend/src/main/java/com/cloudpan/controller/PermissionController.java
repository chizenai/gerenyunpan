package com.cloudpan.controller;

import com.cloudpan.common.Result;
import com.cloudpan.dto.PermissionDTO;
import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.FilePermission;
import com.cloudpan.entity.User;
import com.cloudpan.service.PermissionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {
    
    private final PermissionService permissionService;
    
    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }
    
    @PutMapping("/file/{fileId}")
    public Result<Void> setFilePermission(
            @PathVariable Long fileId,
            @RequestParam FileEntity.PermissionType permissionType,
            @AuthenticationPrincipal User user) {
        permissionService.setFilePermission(fileId, permissionType, user);
        return Result.success();
    }
    
    @PostMapping("/file/{fileId}/user")
    public Result<PermissionDTO> addUserPermission(
            @PathVariable Long fileId,
            @RequestParam Long userId,
            @RequestParam FilePermission.PermissionLevel level,
            @AuthenticationPrincipal User owner) {
        PermissionDTO permission = permissionService.addUserPermission(fileId, userId, level, owner);
        return Result.success(permission);
    }
    
    @DeleteMapping("/file/{fileId}/user/{userId}")
    public Result<Void> removeUserPermission(
            @PathVariable Long fileId,
            @PathVariable Long userId,
            @AuthenticationPrincipal User owner) {
        permissionService.removeUserPermission(fileId, userId, owner);
        return Result.success();
    }
    
    @PutMapping("/file/{fileId}/user/{userId}")
    public Result<Void> updateUserPermission(
            @PathVariable Long fileId,
            @PathVariable Long userId,
            @RequestParam FilePermission.PermissionLevel level,
            @AuthenticationPrincipal User owner) {
        permissionService.updateUserPermission(fileId, userId, level, owner);
        return Result.success();
    }
    
    @GetMapping("/file/{fileId}")
    public Result<List<PermissionDTO>> getFilePermissions(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User owner) {
        List<PermissionDTO> permissions = permissionService.getFilePermissions(fileId, owner);
        return Result.success(permissions);
    }
    
    @GetMapping("/file/{fileId}/can-view")
    public Result<Boolean> canView(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        boolean canView = permissionService.canView(fileId, user);
        return Result.success(canView);
    }
    
    @GetMapping("/file/{fileId}/can-download")
    public Result<Boolean> canDownload(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        boolean canDownload = permissionService.canDownload(fileId, user);
        return Result.success(canDownload);
    }
    
    @GetMapping("/file/{fileId}/can-edit")
    public Result<Boolean> canEdit(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        boolean canEdit = permissionService.canEdit(fileId, user);
        return Result.success(canEdit);
    }
}