package com.cloudpan.repository;

import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.FilePermission;
import com.cloudpan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FilePermissionRepository extends JpaRepository<FilePermission, Long> {
    List<FilePermission> findByFile(FileEntity file);
    
    List<FilePermission> findByUser(User user);
    
    Optional<FilePermission> findByFileAndUser(FileEntity file, User user);
    
    boolean existsByFileAndUser(FileEntity file, User user);
    
    void deleteByFile(FileEntity file);
}