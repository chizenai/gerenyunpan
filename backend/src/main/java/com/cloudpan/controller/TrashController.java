package com.cloudpan.controller;

import com.cloudpan.common.Result;
import com.cloudpan.dto.TrashDTO;
import com.cloudpan.entity.User;
import com.cloudpan.service.TrashService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trash")
public class TrashController {
    
    private final TrashService trashService;
    
    public TrashController(TrashService trashService) {
        this.trashService = trashService;
    }
    
    @GetMapping("/list")
    public Result<List<TrashDTO>> getTrashList(@AuthenticationPrincipal User user) {
        List<TrashDTO> trashList = trashService.getTrashList(user);
        return Result.success(trashList);
    }
    
    @PostMapping("/restore/{trashId}")
    public Result<Void> restoreFile(
            @PathVariable Long trashId,
            @AuthenticationPrincipal User user) {
        trashService.restoreFile(trashId, user);
        return Result.success();
    }
    
    @PostMapping("/restore-all")
    public Result<Void> restoreAll(@AuthenticationPrincipal User user) {
        trashService.restoreAll(user);
        return Result.success();
    }
    
    @DeleteMapping("/{trashId}")
    public Result<Void> permanentDelete(
            @PathVariable Long trashId,
            @AuthenticationPrincipal User user) {
        trashService.permanentDelete(trashId, user);
        return Result.success();
    }
    
    @DeleteMapping("/empty")
    public Result<Void> emptyTrash(@AuthenticationPrincipal User user) {
        trashService.emptyTrash(user);
        return Result.success();
    }
}