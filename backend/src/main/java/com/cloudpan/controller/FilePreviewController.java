package com.cloudpan.controller;

import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.User;
import com.cloudpan.service.FilePreviewService;
import com.cloudpan.service.PermissionService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/preview")
public class FilePreviewController {
    
    private final FilePreviewService filePreviewService;
    private final PermissionService permissionService;
    
    public FilePreviewController(FilePreviewService filePreviewService,
                                  PermissionService permissionService) {
        this.filePreviewService = filePreviewService;
        this.permissionService = permissionService;
    }
    
    @GetMapping("/{fileId}")
    public ResponseEntity<Resource> previewFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        
        FileEntity fileEntity = filePreviewService.getFileForPreview(fileId, user);
        Resource resource = filePreviewService.getFileResource(fileId, user);
        
        String contentType = fileEntity.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            contentType = "application/octet-stream";
        }
        
        boolean isPreviewable = filePreviewService.isPreviewable(fileEntity);
        if (isPreviewable && (filePreviewService.isImageFile(fileEntity) || filePreviewService.isVideoFile(fileEntity))) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                    .body(resource);
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                .body(resource);
    }
    
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user) {
        
        if (!permissionService.canDownload(fileId, user)) {
            return ResponseEntity.status(403).build();
        }
        
        FileEntity fileEntity = filePreviewService.getFileForPreview(fileId, user);
        Resource resource = filePreviewService.getFileResource(fileId, user);
        
        String contentType = fileEntity.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            contentType = "application/octet-stream";
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                .body(resource);
    }
    
    @GetMapping("/share/{shareCode}")
    public ResponseEntity<Resource> previewShareFile(
            @PathVariable String shareCode,
            @RequestParam(required = false) String password) {
        
        FileEntity fileEntity = filePreviewService.getFileForShare(shareCode, password);
        Resource resource = filePreviewService.getFileResourceForShare(shareCode, password);
        
        String contentType = fileEntity.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            contentType = "application/octet-stream";
        }
        
        boolean isPreviewable = filePreviewService.isPreviewable(fileEntity);
        if (isPreviewable && (filePreviewService.isImageFile(fileEntity) || filePreviewService.isVideoFile(fileEntity))) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                    .body(resource);
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                .body(resource);
    }
    
    @GetMapping("/share/{shareCode}/download")
    public ResponseEntity<Resource> downloadShareFile(
            @PathVariable String shareCode,
            @RequestParam(required = false) String password) {
        
        FileEntity fileEntity = filePreviewService.getFileForShare(shareCode, password);
        Resource resource = filePreviewService.getFileResourceForShare(shareCode, password);
        
        String contentType = fileEntity.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            contentType = "application/octet-stream";
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileEntity.getName()) + "\"")
                .body(resource);
    }
    
    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
        } catch (Exception e) {
            return fileName;
        }
    }
}