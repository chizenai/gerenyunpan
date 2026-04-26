package com.cloudpan.repository;

import com.cloudpan.entity.FileEntity;
import com.cloudpan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileEntityRepository extends JpaRepository<FileEntity, Long> {
    List<FileEntity> findByOwnerAndParentIsNullAndIsDeletedFalseOrderBySortOrderAsc(User owner);
    
    List<FileEntity> findByOwnerAndParentAndIsDeletedFalseOrderBySortOrderAsc(User owner, FileEntity parent);
    
    List<FileEntity> findByOwnerAndIsDeletedFalse(User owner);
    
    List<FileEntity> findByOwnerAndIsFolderAndIsDeletedFalse(User owner, Boolean isFolder);
    
    Optional<FileEntity> findByIdAndOwnerAndIsDeletedFalse(Long id, User owner);
    
    Optional<FileEntity> findByIdAndIsDeletedFalse(Long id);
    
    boolean existsByNameAndParentAndIsDeletedFalse(String name, FileEntity parent);
    
    boolean existsByNameAndParentAndOwnerAndIsDeletedFalse(String name, FileEntity parent, User owner);
    
    @Query("SELECT f FROM FileEntity f WHERE f.owner = :owner AND f.isDeleted = false AND f.name LIKE %:keyword%")
    List<FileEntity> searchFiles(@Param("owner") User owner, @Param("keyword") String keyword);
    
    @Query("SELECT f FROM FileEntity f WHERE f.owner = :owner AND f.isDeleted = true")
    List<FileEntity> findDeletedFiles(@Param("owner") User owner);
}