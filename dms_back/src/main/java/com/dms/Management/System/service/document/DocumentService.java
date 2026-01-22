package com.dms.Management.System.service.document;

import com.dms.Management.System.config.FileStorageConfig;
import com.dms.Management.System.dto.*;
import com.dms.Management.System.entity.*;
import com.dms.Management.System.repository.*;
import com.dms.Management.System.service.admin.CategoryPermissionService;
//import com.dms.Management.System.util.DocumentPermissionChecker;
import com.dms.Management.System.util.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.dms.Management.System.repository.CategoryRepository;
import com.dms.Management.System.util.DocumentPermissionChecker;
import java.io.File;
import java.io.IOException;
//import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.Extension;
import java.time.LocalDateTime;
//import org.springframework.security.access.AccessDeniedException;
import com.dms.Management.System.exception.AccessDeniedException;
import com.dms.Management.System.service.email.EmailService;


import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.FileOutputStream;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final DocumentShareRepository shareRepository;
    private final UserRepository userRepository;
    private final FileStorageConfig storageConfig;
    private final SecurityUtils securityUtils;
    private final FolderRepository folderRepository;
    private final CategoryRepository categoryRepository;
    private final DocumentPermissionChecker permissionChecker;
    private final CategoryPermissionService categoryPermissionService;
    private final EmailService emailService;
    // =========================
    // UPLOAD NEW DOCUMENT
    // =========================
    public DocumentVersionResponse upload(
            String title,
            Long categoryId,          // ✅ optional
            MultipartFile file,
            User owner
    ) throws Exception {

        validateFile(file);

        Category category = null;

        // ✅ ONLY if category is selected → check permission
        if (categoryId != null) {


            boolean canWrite =
                    categoryPermissionService.canWrite(categoryId, owner.getId());

            if (!canWrite) {
                throw new AccessDeniedException(
                        "You do not have WRITE permission for this category"
                );
            }

            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
        }

        // 🔥 ZIP HANDLING (ALLOWED both with & without category)
        if (file.getOriginalFilename().toLowerCase().endsWith(".zip")) {
            extractZipAndCreateDocuments(file, title, owner, category);
            return null; // or custom ZIP response
        }

        // =========================
        // NORMAL FILE UPLOAD
        // =========================
        Document document = new Document();
        document.setTitle(title);
        document.setOwner(owner);
        document.setCategory(category);   // ✅ may be NULL
        document.setCurrentVersion(1);
        document.setCreatedAt(LocalDateTime.now());
        document.setDeleted(false);

        document = documentRepository.save(document);

        DocumentVersion version =
                saveFileAndCreateVersion(document, file, 1, owner);

        return toDto(version);
    }


    public List<DocumentResponse> getByCategory(Long categoryId) {

        User user = securityUtils.getCurrentUser();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return documentRepository
                .findByCategoryAndOwnerAndDeletedFalse(category, user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================
    // UPLOAD NEW VERSION
    // =========================
    public DocumentVersionResponse uploadNewVersion(
            Long documentId,
            MultipartFile file,
            User user
    ) throws Exception {

        validateFile(file);

        Document document = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

//        if (!document.getOwner().getId().equals(user.getId())) {
//
//            boolean hasWriteAccess =
//                    shareRepository
//                            .findByDocument_IdAndSharedWith_IdAndPermission(
//                                    documentId,
//                                    user.getId(),
//                                    Permission.WRITE
//                            )
//                            .isPresent();
//
//            if (!hasWriteAccess) {
//                throw new RuntimeException("Write access denied");
//            }
//        }
        if (!permissionChecker.canWrite(document, user)) {
            throw new AccessDeniedException("Write access denied");
        }


        int nextVersion = document.getCurrentVersion() + 1;

        DocumentVersion version =
                saveFileAndCreateVersion(document, file, nextVersion, user);

        document.setCurrentVersion(nextVersion);
        documentRepository.save(document);

        return toDto(version);
    }

    // =========================
    // LIST VERSIONS
    // =========================
    public List<DocumentVersionResponse> getVersions(
            Long documentId,
            User user
    ) {

        Document document = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

//        if (document.getOwner().getId().equals(user.getId())) {
//            return versionRepository.findByDocumentId(documentId)
//                    .stream()
//                    .map(this::toDto)
//                    .toList();
//        } else {
//            boolean hasReadAccess =
//                    shareRepository
//                            .findByDocument_IdAndSharedWith_Id(documentId, user.getId())
//                            .isPresent();
//
//            if (!hasReadAccess) {
//                throw new RuntimeException("Access denied");
//            }
//        }
        if (!permissionChecker.canRead(document, user)) {
            throw new AccessDeniedException("Read access denied");
        }


        return versionRepository.findByDocumentId(documentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // =========================
    // DOWNLOAD VERSION
    // =========================
    public DocumentVersion getVersionForDownload(
            Long documentId,
            Long versionId,
            User user
    ) {

        DocumentVersion version =
                versionRepository.findForDownload(versionId, documentId)
                        .orElseThrow(() -> new RuntimeException("Version not found"));

//        boolean isOwner =
//                version.getDocument().getOwner().getId().equals(user.getId());
//
//        boolean hasReadAccess =
//                shareRepository
//                        .findByDocument_IdAndSharedWith_Id(documentId, user.getId())
//                        .isPresent();
//
//        if (!isOwner && !hasReadAccess) {
//            throw new RuntimeException("Access denied");
//        }

        Document doc = version.getDocument();

        if (!permissionChecker.canRead(doc, user)) {
            throw new AccessDeniedException("Read access denied");
        }

        return version;
    }

    // =========================
    // SHARE DOCUMENT
    // =========================
//    public void shareDocument(
//            Long documentId,
//            ShareDocumentRequest request,
//            User owner
//    ) {
//
//        Document document = documentRepository
//                .findByIdAndDeletedFalse(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found"));
//
//        if (!document.getOwner().getId().equals(owner.getId())) {
//            throw new RuntimeException("Only owner can share");
//        }
//
//        User targetUser = userRepository.findById(request.getUserId())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        DocumentShare share = shareRepository
//                .findByDocument_IdAndSharedWith_Id(documentId, targetUser.getId())
//                .orElse(new DocumentShare());
//
//        share.setDocument(document);
//        share.setSharedWith(targetUser);
//        share.setPermission(request.getPermission());
//
//        shareRepository.save(share);
//    }

    public void shareDocument(
            Long documentId,
            ShareDocumentRequest request,
            User owner
    ) {
        Document document = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!document.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Only owner can share");
        }

        String email = request.getEmail().toLowerCase();

        User existingUser = userRepository.findByEmail(email).orElse(null);

        DocumentShare share = shareRepository
                .findByDocument_IdAndSharedEmail(documentId, email)
                .orElse(new DocumentShare());

        share.setDocument(document);
        share.setSharedEmail(email);
        share.setPermission(request.getPermission());

        if (existingUser != null) {
            share.setSharedWith(existingUser);
            share.setStatus(ShareStatus.ACCEPTED);
        } else {
            share.setStatus(ShareStatus.PENDING);
        }

        shareRepository.save(share);

        // 📧 Send email invite
        emailService.sendShareInvite(
                email,
                document.getTitle(),
                owner.getUsername()
        );
    }

//    @Service
//    public class EmailService {
//
//        public void sendShareInvite(
//                String toEmail,
//                String documentTitle,
//                String ownerName
//        ) {
//            // Temporary log (later replace with JavaMailSender)
//            System.out.println(
//                    "Invite sent to " + toEmail +
//                            " for document '" + documentTitle +
//                            "' by " + ownerName
//            );
//        }
//    }

    // =========================
    // DELETE (SOFT DELETE)
    // =========================
    @Transactional
    public void deleteDocument(Long documentId) {

        User user = securityUtils.getCurrentUser();

        Document document = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!document.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Only owner can delete");
        }

        document.setDeleted(true);
        document.setDeletedAt(LocalDateTime.now());

        documentRepository.save(document);
    }

    @Transactional
    public void deleteFolder(Long folderId, User user) {

        Folder folder = folderRepository
                .findByIdAndDeletedFalse(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        // 1️⃣ Soft delete documents
        List<Document> docs =
                documentRepository.findByFolderAndDeletedFalse(folder);

        for (Document d : docs) {
            d.setDeleted(true);
            d.setDeletedAt(LocalDateTime.now());
        }
        documentRepository.saveAll(docs); // ✅ REQUIRED

        // 2️⃣ Soft delete folder
        folder.setDeleted(true);
        folder.setDeletedAt(LocalDateTime.now());
        folderRepository.save(folder); // ✅ REQUIRED
    }




    // =========================
    // LIST TRASH
    // =========================
    public List<TrashItemResponse> getTrash() {

        User user = securityUtils.getCurrentUser();
        List<TrashItemResponse> items = new ArrayList<>();

        // Documents
        documentRepository.findByOwnerAndDeletedTrue(user)
                .forEach(d -> items.add(
                        new TrashItemResponse(
                                d.getId(),
                                d.getTitle(),
                                "DOCUMENT",
                                d.getDeletedAt()
                        )
                ));

        // Folders
        folderRepository.findByOwnerAndDeletedTrue(user)
                .forEach(f -> items.add(
                        new TrashItemResponse(
                                f.getId(),
                                f.getName(),
                                "FOLDER",
                                f.getDeletedAt()
                        )
                ));

        return items;
    }



    @Transactional
    public void restoreFolder(Long folderId, User user) {

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        folder.setDeleted(false);
        folder.setDeletedAt(null);
        folderRepository.save(folder);

        // Restore all documents inside
        List<Document> documents =
                documentRepository.findByFolder(folder);

        for (Document doc : documents) {
            doc.setDeleted(false);
            doc.setDeletedAt(null);
        }

        documentRepository.saveAll(documents);
    }


    // =========================
    // HELPERS
    // =========================
    private DocumentVersion saveFileAndCreateVersion(
            Document document,
            MultipartFile file,
            int versionNumber,
            User user
    ) throws Exception {

        String dirPath =
                storageConfig.getStoragePath()
                        + "/user-" + document.getOwner().getId()
                        + "/document-" + document.getId();

        new File(dirPath).mkdirs();

        String safeFilename =
                file.getOriginalFilename().replaceAll("[\\\\/:*?\"<>|]", "_");

        String filePath = dirPath + "/v" + versionNumber + "_" + safeFilename;

        file.transferTo(new File(filePath));

        // NEW → extract extension
        String extension = safeFilename.substring(safeFilename.lastIndexOf('.') + 1).toLowerCase();

        DocumentVersion version = new DocumentVersion();
        version.setDocument(document);
        version.setVersionNumber(versionNumber);
        version.setFilePath(filePath);
        version.setUploadedAt(LocalDateTime.now());
        version.setUploadedBy(user);

        // ⚠️ MUST ADD THIS (fix)
        version.setFileType(extension);
        version.setFileSize(file.getSize());

        return versionRepository.save(version);
    }

    private DocumentVersion saveFileAndCreateVersionWithPath(
            Document document,
            MultipartFile file,
            int versionNumber,
            User user,
            String folderName,
            String relativePath
    ) throws Exception {

        String baseDir =
                storageConfig.getStoragePath()
                        + "/user-" + user.getId()
                        + "/folders/" + folderName;

        File targetFile = new File(baseDir, relativePath);

        // 🔐 Security check (VERY IMPORTANT)
        if (!targetFile.getCanonicalPath()
                .startsWith(new File(baseDir).getCanonicalPath())) {
            throw new RuntimeException("Invalid folder structure");
        }

        targetFile.getParentFile().mkdirs();
        file.transferTo(targetFile);

        String extension =
                targetFile.getName()
                        .substring(targetFile.getName().lastIndexOf('.') + 1)
                        .toLowerCase();

        DocumentVersion version = new DocumentVersion();
        version.setDocument(document);
        version.setVersionNumber(versionNumber);
        version.setFilePath(targetFile.getAbsolutePath());
        version.setUploadedAt(LocalDateTime.now());
        version.setUploadedBy(user);
        version.setFileType(extension);
        version.setFileSize(file.getSize());

        return versionRepository.save(version);
    }

    private DocumentVersionResponse toDto(DocumentVersion version) {
        return new DocumentVersionResponse(
                version.getId(),
                version.getVersionNumber(),
                version.getUploadedAt(),
                version.getUploadedBy().getUsername()
        );
    }

    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            "pdf", "doc", "docx",
            "xls", "xlsx",
            "png", "jpg", "jpeg",
            "txt", "csv",
            "zip"
    );

    private void validateFile(MultipartFile file) {

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // 10 MB limit
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File exceeds 10MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.contains(".")) {
            throw new RuntimeException("Invalid file");
        }

        String extension =
                filename.substring(filename.lastIndexOf('.') + 1)
                        .toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException(
                    "File type not allowed: " + extension
            );
        }
    }


    // =========================
    // RESTORE FROM TRASH
    // =========================

    @Transactional
    public void restoreDocument(Long documentId) {

        User user = securityUtils.getCurrentUser();

        Document document = documentRepository
                .findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!document.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Only owner can restore");
        }

        document.setDeleted(false);
        document.setDeletedAt(null);

        documentRepository.save(document);
    }

    public List<DocumentResponse> searchDocuments(
            Long documentId,
            String title
    ) {
        User user = securityUtils.getCurrentUser();

        if (documentId != null) {
            return documentRepository
                    .findByIdAndOwnerAndDeletedFalse(documentId, user)
                    .map(this::toResponse)
                    .map(List::of)
                    .orElse(List.of());
        }

        if (title != null && !title.isBlank()) {
            return documentRepository
                    .findByTitleContainingIgnoreCaseAndOwnerAndDeletedFalse(
                            title,
                            user
                    )
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        throw new RuntimeException("Provide documentId or title");
    }

    public List<DocumentResponse> getMyDocuments(User user) {
        return documentRepository
                .findByOwnerAndDeletedFalse(user)
                .stream()
                .map(this::toResponse)   // ✅ reuse helper
                .toList();
    }

    private DocumentResponse toResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getTitle(),
                document.getCurrentVersion(),
                document.getCreatedAt(),
                document.getCategory() != null ? document.getCategory().getId() : null,
                document.getCategory() != null ? document.getCategory().getName() : null
        );
    }


    public DocumentVersion getLatestVersionForDownload(
            Long documentId,
            User user
    ) {

        Document document = documentRepository
                .findByIdAndDeletedFalse(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!permissionChecker.canRead(document, user)) {
            throw new AccessDeniedException("Read access denied");
        }


        return versionRepository
                .findLatestByDocumentId(documentId)
                .orElseThrow(() -> new RuntimeException("No versions found"));
    }

    @Transactional
    public void permanentDelete(Long id, String username) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!doc.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your document");
        }

        documentRepository.delete(doc);
    }

    @Transactional
    public void permanentDeleteFolder(Long id, User user) {

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        documentRepository.deleteByFolder(folder); // 🔥 delete docs first
        folderRepository.delete(folder);
    }
    @Transactional
    public void permanentDeleteDocument(Long id, User user) {

        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (!doc.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your document");
        }

        versionRepository.deleteByDocument(doc);
        documentRepository.delete(doc);
    }

    @Transactional
    public void uploadFolder(
            String folderName,
            MultipartFile[] files,
            User owner
    ) throws Exception {

        if (files == null || files.length == 0) {
            throw new RuntimeException("Folder is empty");
        }

        for (MultipartFile file : files) {

            // Reuse existing validation
            validateFile(file);

            // originalFilename contains relative path
            // Example: ProjectDocs/images/logo.png
            String relativePath = file.getOriginalFilename();

            if (relativePath == null) {
                continue;
            }

            // Extract actual filename
            String filename =
                    new File(relativePath).getName();

            // Create Document per file
            Document document = new Document();
            document.setTitle(filename);
            document.setOwner(owner);
            document.setCurrentVersion(1);
            document.setCreatedAt(LocalDateTime.now());
            document.setDeleted(false);

            document = documentRepository.save(document);

            // Save file under folder structure
            saveFileAndCreateVersionWithPath(
                    document,
                    file,
                    1,
                    owner,
                    folderName,
                    relativePath
            );
        }
    }

    private void extractZipAndCreateDocuments(
            MultipartFile zipFile,
            String folderName,
            User owner,
            Category category
    ) throws Exception {

        Path baseDir = Path.of(
                storageConfig.getStoragePath(),
                "user-" + owner.getId(),
                "folders",
                folderName
        );

        Files.createDirectories(baseDir);

        try (var zis = new java.util.zip.ZipInputStream(zipFile.getInputStream())) {

            java.util.zip.ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {

                if (entry.isDirectory()) {
                    continue;
                }

                Path targetPath = baseDir.resolve(entry.getName()).normalize();

                // 🔐 ZIP path traversal protection
                if (!targetPath.startsWith(baseDir)) {
                    throw new RuntimeException("Invalid ZIP entry");
                }

                Files.createDirectories(targetPath.getParent());
                Files.copy(zis, targetPath);

                String filename = targetPath.getFileName().toString();

                // =========================
                // CREATE DOCUMENT
                // =========================
                Document document = new Document();
                document.setTitle(filename);
                document.setOwner(owner);
                document.setCategory(category); // ✅ optional
                document.setCurrentVersion(1);
                document.setCreatedAt(LocalDateTime.now());
                document.setDeleted(false);

                document = documentRepository.save(document);

                // =========================
                // CREATE VERSION
                // =========================
                String extension =
                        filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();

                DocumentVersion version = new DocumentVersion();
                version.setDocument(document);
                version.setVersionNumber(1);
                version.setFilePath(targetPath.toString());
                version.setUploadedAt(LocalDateTime.now());
                version.setUploadedBy(owner);
                version.setFileType(extension);
                version.setFileSize(Files.size(targetPath));

                versionRepository.save(version);
            }
        }
    }

    @Transactional
    public DocumentVersionResponse uploadIntoFolder(
            Long folderId,
            MultipartFile file,
            User owner
    ) throws Exception {

        validateFile(file);

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        // Security check
        if (!folder.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        // Create document
        Document document = new Document();
        document.setTitle(file.getOriginalFilename());
        document.setOwner(owner);
        document.setFolder(folder);
        document.setCurrentVersion(1);
        document.setCreatedAt(LocalDateTime.now());
        document.setDeleted(false);

        document = documentRepository.save(document);

        // Save file
        DocumentVersion version =
                saveFileAndCreateVersion(document, file, 1, owner);

        return toDto(version);
    }

    public List<DocumentResponse> getDocumentsInFolder(
            Long folderId,
            User user
    ) {

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        // 🔐 SECURITY: only owner can view
        if (!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not your folder");
        }

        return documentRepository
                .findByFolderAndDeletedFalse(folder)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional
    public File downloadAllDocumentsZip(User user) throws IOException {

        File zipFile = File.createTempFile("MyDrive_", ".zip");
        zipFile.deleteOnExit();

        try (ZipOutputStream zos =
                     new ZipOutputStream(new FileOutputStream(zipFile))) {

            // 1️⃣ Documents inside folders
            List<Folder> folders =
                    folderRepository.findByOwnerAndDeletedFalse(user);

            for (Folder folder : folders) {

                List<Document> docs =
                        documentRepository.findByFolderAndDeletedFalse(folder);

                for (Document doc : docs) {
                    addDocumentVersionsToZip(
                            zos,
                            folder.getName() + "/" + doc.getTitle(),
                            doc
                    );
                }
            }

            // 2️⃣ Documents NOT inside any folder
            List<Document> looseDocs =
                    documentRepository
                            .findByOwnerAndFolderIsNullAndDeletedFalse(user);

            for (Document doc : looseDocs) {
                addDocumentVersionsToZip(
                        zos,
                        "LooseFiles/" + doc.getTitle(),
                        doc
                );
            }
        }

        return zipFile;
    }

    private void addDocumentVersionsToZip(
            ZipOutputStream zos,
            String basePath,
            Document doc
    ) throws IOException {

        List<DocumentVersion> versions =
                versionRepository.findByDocument(doc);

        for (DocumentVersion version : versions) {

            File file = new File(version.getFilePath());
            if (!file.exists()) continue;

            String entryName =
                    safeName(basePath) +
                            "/v" + version.getVersionNumber() +
                            "_" + file.getName();

            zos.putNextEntry(new ZipEntry(entryName));
            Files.copy(file.toPath(), zos);
            zos.closeEntry();
        }
    }

    private String safeName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    public List<DocumentResponse> getSharedWithMe(User user) {

        return documentRepository
                .findDocumentsSharedWithUser(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

}
