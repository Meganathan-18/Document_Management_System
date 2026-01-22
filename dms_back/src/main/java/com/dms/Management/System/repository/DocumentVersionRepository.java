package com.dms.Management.System.repository;

import com.dms.Management.System.entity.Document;
import com.dms.Management.System.entity.DocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocumentVersionRepository
        extends JpaRepository<DocumentVersion, Long> {

    @Query("""
        select dv
        from DocumentVersion dv
        join fetch dv.uploadedBy
        where dv.document.id = :documentId
    """)
    List<DocumentVersion> findByDocumentId(@Param("documentId") Long documentId);

    @Query("""
        select dv
        from DocumentVersion dv
        join fetch dv.document d
        join fetch d.owner
        where dv.id = :versionId and d.id = :documentId
    """)
    Optional<DocumentVersion> findForDownload(
            @Param("versionId") Long versionId,
            @Param("documentId") Long documentId
    );

    @Query("""
    select dv
    from DocumentVersion dv
    where dv.document.id = :documentId
    order by dv.versionNumber desc
    limit 1
""")
    Optional<DocumentVersion> findLatestByDocumentId(
            @Param("documentId") Long documentId
    );
//    Optional<DocumentVersion>
//    findTopByDocumentIdOrderByVersionNumberDesc(Long documentId);

    Optional<DocumentVersion> findByDocumentIdAndVersionNumber(
            Long documentId,
            int versionNumber
    );

    List<DocumentVersion> findByDocument(Document document);

    void deleteByDocument(Document doc);
}
