package com.cloudpan.controller;

import com.cloudpan.common.Result;
import com.cloudpan.dto.FileDTO;
import com.cloudpan.entity.User;
import com.cloudpan.service.FileService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileController {
    
    private final FileService fileService;
    
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    
    @GetMapping("/list")
    public Result<List<FileDTO>> listFiles(
            @RequestParam(required = false) Long parentId,
            @AuthenticationPrincipal User user) {
        List<FileDTO> files = fileService.listFiles(parentId, user);
        return Result.success(files);
    }
    
    @GetMapping("/{fileId}")
    public Result<FileDTO> getFileById(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        FileDTO file = fileService.getFileById(fileId, user);
        return Result.success(file);
    }
    
    @PostMapping("/folder")
    public Result<FileDTO> createFolder(
            @RequestParam String name,
            @RequestParam(required = false) Long parentId,
            @AuthenticationPrincipal User user) {
        FileDTO folder = fileService.createFolder(name, parentId, user);
        return Result.success(folder);
    }
    
    @PostMapping("/upload")
    public Result<FileDTO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long parentId,
            @AuthenticationPrincipal User user) {
        FileDTO uploadedFile = fileService.uploadFile(file, parentId, user);
        return Result.success(uploadedFile);
    }
    
    @PutMapping("/{fileId}/rename")
    public Result<FileDTO> renameFile(
            @PathVariable Long fileId,
            @RequestParam String newName,
            @AuthenticationPrincipal User user) {
        FileDTO file = fileService.renameFile(fileId, newName, user);
        return Result.success(file);
    }
    
    @PutMapping("/{fileId}/move")
    public Result<FileDTO> moveFile(
            @PathVariable Long fileId,
            @RequestParam Long targetParentId,
            @AuthenticationPrincipal User user) {
        FileDTO file = fileService.moveFile(fileId, targetParentId, user);
        return Result.success(file);
    }
    
    @DeleteMapping("/{fileId}")
    public Result<Void> deleteFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        fileService.deleteFile(fileId, user);
        return Result.success();
    }
    
    @GetMapping("/search")
    public Result<List<FileDTO>> searchFiles(
            @RequestParam String keyword,
            @AuthenticationPrincipal User user) {
        List<FileDTO> files = fileService.searchFiles(keyword, user);
        return Result.success(files);
    }
}