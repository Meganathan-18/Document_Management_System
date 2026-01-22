package com.dms.Management.System.repository;

import com.dms.Management.System.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByOwnerId(Long ownerId);

    Optional<Document> findByIdAndDeletedFalse(Long id);

    List<Document> findByOwnerAndDeletedFalse(User owner);

    List<Document> findByOwnerAndDeletedTrue(User owner);

    long countByDeletedTrue();

    long countByDeletedFalse();

    Optional<Document> findByIdAndOwnerAndDeletedFalse(
            Long id,
            User owner
    );

    // Search by title (case-insensitive) + owner + not deleted
    List<Document> findByTitleContainingIgnoreCaseAndOwnerAndDeletedFalse(
            String title,
            User owner
    );

    boolean existsByIdAndOwner_IdAndDeletedFalse(Long id, Long ownerId);

    List<Document> findByDeletedTrueAndDeletedAtBefore(LocalDateTime cutoff);

    List<Document> findByFolderAndDeletedFalse(Folder folder);

    List<Document> findByFolder(Folder folder);


    List<Document> findByFolderAndDeletedTrue(Folder folder);

//    List<Document> findByOwnerAndDeletedFalse(User owner);
    List<Document> findByOwnerAndFolderIsNullAndDeletedFalse(User owner);

    List<Document> findByFolderId(Long folderId);
    void deleteByFolderId(Long folderId);

    List<Document> findByCategoryAndOwnerAndDeletedFalse(
            Category category,
            User owner
    );

    @Query("""
SELECT d FROM Document d
WHERE d.deleted = false
AND (
    d.owner.id = :userId
    OR EXISTS (
        SELECT 1 FROM CategoryPermission cp
        WHERE cp.category = d.category
        AND cp.user.id = :userId
    )
)
""")
    List<Document> findAccessibleDocuments(Long userId);

    List<Document> findByOwnerAndDeletedFalseAndFolder_DeletedFalse(User owner);

    void deleteByFolder(Folder folder);

    @Query("""
SELECT DISTINCT d
FROM Document d
JOIN DocumentShare ds ON ds.document = d
WHERE ds.sharedWith.id = :userId
AND d.deleted = false
""")
    List<Document> findDocumentsSharedWithUser(Long userId);

}