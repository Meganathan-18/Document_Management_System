package com.dms.Management.System.service.folder;

import com.dms.Management.System.config.FileStorageConfig;
import com.dms.Management.System.dto.FolderResponse;
import com.dms.Management.System.entity.Document;
import com.dms.Management.System.entity.DocumentVersion;
import com.dms.Management.System.entity.Folder;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.DocumentRepository;
import com.dms.Management.System.repository.DocumentVersionRepository;
import com.dms.Management.System.repository.FolderRepository;
import com.dms.Management.System.util.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
//import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.dms.Management.System.exception.AccessDeniedException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final FolderRepository folderRepository;
    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final SecurityUtils securityUtils;
//    private final FileStorageConfig storageConfig;

    // =========================
    // CREATE FOLDER
    // =========================
    public Folder createFolder(String name, User owner) {

        Folder folder = new Folder();
        folder.setName(name);
        folder.setOwner(owner);
        folder.setCreatedAt(LocalDateTime.now());

        return folderRepository.save(folder);
    }

    // =========================
    // LIST USER FOLDERS
    // =========================
    public List<FolderResponse> getMyFolders(User user) {

        return folderRepository.findByOwner(user)
                .stream()
                .map(folder -> new FolderResponse(
                        folder.getId(),
                        folder.getName(),
                        folder.getCreatedAt()
                ))
                .toList();
    }

    // =========================
    // DELETE FOLDER (CASCADE)
    // =========================

    @Transactional
    public void deleteFolder(Long folderId, User user) {

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        folder.setDeleted(true);
        folder.setDeletedAt(LocalDateTime.now());
        folderRepository.save(folder);

        List<Document> docs = documentRepository.findByFolder(folder);
        for (Document d : docs) {
            d.setDeleted(true);
            d.setDeletedAt(LocalDateTime.now());
        }
        documentRepository.saveAll(docs);
    }


    // =========================
    // HELPER: RECURSIVE DELETE
    // =========================
    private void deleteDirectory(File dir) {
        if (dir == null || !dir.exists()) return;

        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        dir.delete();
    }

    // =========================
    // RESTORE FOLDER
    // =========================
    @Transactional
    public void restoreFolder(Long folderId, User user) {

        Folder folder = folderRepository.findByIdAndDeletedTrue(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        folder.setDeleted(false);
        folder.setDeletedAt(null);
        folderRepository.save(folder);

        List<Document> docs =
                documentRepository.findByFolderAndDeletedTrue(folder);

        for (Document d : docs) {
            d.setDeleted(false);
            d.setDeletedAt(null);
        }
        documentRepository.saveAll(docs);
    }

    //Create ZIP Logic
    @Transactional
    public File createFolderZip(Long folderId, User user) throws IOException {

        Folder folder = folderRepository.findByIdAndDeletedFalse(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        File zip = File.createTempFile(folder.getName(), ".zip");
        zip.deleteOnExit();

        try (ZipOutputStream zos =
                     new ZipOutputStream(new FileOutputStream(zip))) {

            List<Document> docs =
                    documentRepository.findByFolderAndDeletedFalse(folder);

            for (Document doc : docs) {
                List<DocumentVersion> versions =
                        versionRepository.findByDocument(doc);

                for (DocumentVersion v : versions) {
                    File file = new File(v.getFilePath());
                    if (!file.exists()) continue;

                    String entry =
                            folder.getName() + "/" +
                                    doc.getTitle() + "/v" +
                                    v.getVersionNumber() + "_" +
                                    file.getName();

                    zos.putNextEntry(new ZipEntry(entry));
                    Files.copy(file.toPath(), zos);
                    zos.closeEntry();
                }
            }
        }
        return zip;
    }

    private String safeName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    @Transactional
    public File downloadEntireDriveZip(User user) throws IOException {

        File zipFile = File.createTempFile("MyDrive_", ".zip");

        Set<String> zipEntries = new HashSet<>(); // 🔥 PREVENT DUPLICATES

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {

            // ===== FOLDERS =====
            List<Folder> folders = folderRepository.findByOwnerAndDeletedFalse(user);

            for (Folder folder : folders) {

                List<Document> docs =
                        documentRepository.findByFolderAndDeletedFalse(folder);

                for (Document doc : docs) {
                    addDocumentToZip(
                            zos,
                            zipEntries,
                            "Folders/" + folder.getName(),
                            doc
                    );
                }
            }

            // ===== LOOSE DOCUMENTS =====
            List<Document> looseDocs =
                    documentRepository.findByOwnerAndFolderIsNullAndDeletedFalse(user);

            for (Document doc : looseDocs) {
                addDocumentToZip(
                        zos,
                        zipEntries,
                        "Loose_Documents",
                        doc
                );
            }
        }

        return zipFile;
    }

    private void addDocumentToZip(
            ZipOutputStream zos,
            Set<String> zipEntries,
            String basePath,
            Document doc
    ) throws IOException {

        List<DocumentVersion> versions =
                versionRepository.findByDocument(doc);

        for (DocumentVersion v : versions) {

            File file = new File(v.getFilePath());

            if (!file.exists()) continue;

            // 🔥 UNIQUE ENTRY NAME
            String entryName =
                    basePath + "/"
                            + doc.getId() + "_" + doc.getTitle() + "/"
                            + "v" + v.getVersionNumber()
                            + "_" + file.getName();

            // ❌ SKIP DUPLICATES
            if (!zipEntries.add(entryName)) {
                continue;
            }

            zos.putNextEntry(new ZipEntry(entryName));

            try (FileInputStream fis = new FileInputStream(file)) {
                fis.transferTo(zos);
            }

            zos.closeEntry();
        }
    }



    @Transactional
    public void permanentDelete(Long folderId) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        // delete all documents inside folder first
        documentRepository.deleteByFolderId(folderId);

        // then delete folder
        folderRepository.delete(folder);
    }

    @Transactional
    public void permanentDeleteForCurrentUser(Long folderId) {

        User user = securityUtils.getCurrentUser();

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not own this folder");
        }

        // 1. delete documents physically
        documentRepository.deleteByFolderId(folderId);

        // 2. delete folder
        folderRepository.delete(folder);
    }

}

