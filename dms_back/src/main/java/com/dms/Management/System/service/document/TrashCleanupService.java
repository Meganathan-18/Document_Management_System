package com.dms.Management.System.service.document;

import com.dms.Management.System.config.FileStorageConfig;
import com.dms.Management.System.entity.Document;
import com.dms.Management.System.entity.DocumentVersion;
import com.dms.Management.System.entity.Folder;
import com.dms.Management.System.repository.DocumentRepository;
import com.dms.Management.System.repository.DocumentVersionRepository;
import com.dms.Management.System.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrashCleanupService {

    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void autoDeleteTrash() {

        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);

        List<Document> docs =
                documentRepository.findByDeletedTrueAndDeletedAtBefore(cutoff);
        List<Folder> folders =
                folderRepository.findByDeletedTrueAndDeletedAtBefore(cutoff);

        documentRepository.deleteAll(docs);
        folderRepository.deleteAll(folders);

        log.info("🗑 Auto cleanup: {} docs, {} folders",
                docs.size(), folders.size());
    }

    @Transactional
    public void permanentlyDeleteFolder(Long folderId) {

        Folder folder = folderRepository
                .findByIdAndDeletedTrue(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        // 🔥 DELETE DOCUMENTS FIRST
        documentRepository.deleteByFolderId(folder.getId());

        // 🔥 DELETE FOLDER
        folderRepository.delete(folder);
    }
}
