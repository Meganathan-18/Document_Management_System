package com.dms.Management.System.repository;

import com.dms.Management.System.entity.DocumentShare;
import com.dms.Management.System.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentShareRepository extends JpaRepository<DocumentShare, Long> {

    Optional<DocumentShare> findByDocument_IdAndSharedWith_Id(
            Long documentId,
            Long sharedWithId
    );

    Optional<DocumentShare> findByDocument_IdAndSharedWith_IdAndPermission(
            Long documentId,
            Long sharedWithId,
            Permission permission
    );

    boolean existsByDocumentIdAndSharedWithId(
            Long documentId,
            Long sharedWithId
    );

    Optional<DocumentShare> findByDocument_IdAndSharedEmail(
            Long documentId,
            String sharedEmail
    );

}
