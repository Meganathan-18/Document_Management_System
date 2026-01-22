    package com.dms.Management.System.Controller.document;

    import com.dms.Management.System.dto.DocumentResponse;
    import com.dms.Management.System.dto.ShareDocumentRequest;
    import com.dms.Management.System.entity.DocumentVersion;
    import com.dms.Management.System.entity.User;
    import com.dms.Management.System.service.folder.FolderService;
    import com.dms.Management.System.util.SecurityUtils;
    import lombok.RequiredArgsConstructor;
//    import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
    //import org.springframework.security.core.Authentication;
    import org.springframework.core.io.FileSystemResource;
    import org.springframework.core.io.Resource;
    import org.springframework.http.HttpHeaders;
    import org.springframework.http.MediaType;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.multipart.MultipartFile;
    import com.dms.Management.System.service.document.DocumentService;

    import java.io.File;
    import java.io.IOException;
    import java.util.List;

    import static org.springframework.http.MediaTypeFactory.getMediaType;

    @RequiredArgsConstructor
    @RestController
    @RequestMapping("/api/documents")
    public class DocumentController {

        private final SecurityUtils securityUtils;
        private final DocumentService documentService;
        private final FolderService folderService;


        @GetMapping
        public ResponseEntity<?> getMyDocuments() {
            return ResponseEntity.ok(
                    documentService.getMyDocuments(
                            securityUtils.getCurrentUser()
                    )
            );
        }


        @GetMapping("/{documentId}/versions/{versionId}/download")
        public ResponseEntity<Resource> download(
                @PathVariable Long documentId,
                @PathVariable Long versionId
        ) {

            User currentUser = securityUtils.getCurrentUser();

            DocumentVersion version =
                    documentService.getVersionForDownload(documentId, versionId, currentUser);

            File file = new File(version.getFilePath());

            if (!file.exists()) {
                throw new RuntimeException("File not found on server");
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + file.getName() + "\"")
                    .contentLength(file.length())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        }

        @GetMapping("/{documentId}/versions")
        public ResponseEntity<?> listVersions(@PathVariable Long documentId) {

            return ResponseEntity.ok(
                    documentService.getVersions(
                            documentId,
                            securityUtils.getCurrentUser()
                    )
            );
        }

        @PostMapping("/{documentId}/versions")
        public ResponseEntity<?> uploadNewVersion(
                @PathVariable Long documentId,
                @RequestParam MultipartFile file
        ) throws Exception {

            return ResponseEntity.ok(
                    documentService.uploadNewVersion(
                            documentId,
                            file,
                            securityUtils.getCurrentUser()
                    )
            );
        }

        @PostMapping("/{documentId}/share")
        public ResponseEntity<?> share(
                @PathVariable Long documentId,
                @RequestBody ShareDocumentRequest request
        ) {
            documentService.shareDocument(
                    documentId,
                    request,
                    securityUtils.getCurrentUser()
            );
            return ResponseEntity.ok("Document shared");
        }

        @DeleteMapping("/{documentId}")
        public ResponseEntity<?> delete(@PathVariable Long documentId) {
            documentService.deleteDocument(documentId);
            return ResponseEntity.ok("Document moved to trash");
        }

        // 📂 VIEW TRASH
        @GetMapping("/trash")
        public ResponseEntity<?> trash() {
            return ResponseEntity.ok(documentService.getTrash());
        }


        // ♻ RESTORE

        @PutMapping("/{documentId}/restore")
        public ResponseEntity<?> restore(@PathVariable Long documentId) {
            documentService.restoreDocument(documentId);
            return ResponseEntity.ok("Document restored successfully");
        }

        @GetMapping("/search")
        public ResponseEntity<?> searchDocuments(
                @RequestParam(required = false) Long documentId,
                @RequestParam(required = false) String title
        ) {
            return ResponseEntity.ok(
                    documentService.searchDocuments(documentId, title)
            );
        }

        @GetMapping("/{documentId}/download")
        public ResponseEntity<Resource> downloadLatest(
                @PathVariable Long documentId
        ) {
            User user = securityUtils.getCurrentUser();

            DocumentVersion version =
                    documentService.getLatestVersionForDownload(documentId, user);

            File file = new File(version.getFilePath());
            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + file.getName() + "\"")
                    .contentLength(file.length())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        }

        @GetMapping("/{documentId}/view")
        public ResponseEntity<Resource> viewLatest(@PathVariable Long documentId) {

            User currentUser = securityUtils.getCurrentUser();

            DocumentVersion version =
                    documentService.getLatestVersionForDownload(
                            documentId, currentUser
                    );

            File file = new File(version.getFilePath());

            if (!file.exists()) {
                throw new RuntimeException("File not found");
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + file.getName() + "\""
                    )
                    .contentType(getMediaType(file.getName()))
                    .body(resource);
        }

        @GetMapping("/{documentId}/versions/{versionId}/view")
        public ResponseEntity<Resource> viewVersion(
                @PathVariable Long documentId,
                @PathVariable Long versionId
        ) {
            User currentUser = securityUtils.getCurrentUser();

            DocumentVersion version =
                    documentService.getVersionForDownload(
                            documentId, versionId, currentUser
                    );

            File file = new File(version.getFilePath());

            if (!file.exists()) {
                throw new RuntimeException("File not found");
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + file.getName() + "\""
                    )
                    .contentType(getMediaType(file.getName()))
                    .body(resource);
        }
        private MediaType getMediaType(String filename) {
            if (filename.endsWith(".pdf")) {
                return MediaType.APPLICATION_PDF;
            }
            if (filename.endsWith(".png")) {
                return MediaType.IMAGE_PNG;
            }
            if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
                return MediaType.IMAGE_JPEG;
            }
            return MediaType.APPLICATION_OCTET_STREAM;
        }

//        @DeleteMapping("/documents/{id}/permanent")
        @DeleteMapping("/{id}/permanent")
        public ResponseEntity<?> permanentDelete(@PathVariable Long id) {
            User user = securityUtils.getCurrentUser();
            documentService.permanentDelete(id, user.getUsername());
            return ResponseEntity.ok("Deleted permanently");
        }


        @PostMapping("/upload-folder")
        public ResponseEntity<?> uploadFolder(
                @RequestParam String folderName,
                @RequestParam MultipartFile[] files
        ) throws Exception {

            User user = securityUtils.getCurrentUser();

            documentService.uploadFolder(folderName, files, user);

            return ResponseEntity.ok("Folder uploaded successfully");
        }

        @PostMapping("/folders")
        public ResponseEntity<?> createFolder(
                @RequestParam String name
        ) {
            User user = securityUtils.getCurrentUser();
            folderService.createFolder(name, user);
            return ResponseEntity.ok("Folder created");
        }

        @PostMapping("/folders/{folderId}/upload")
        public ResponseEntity<?> uploadIntoFolder(
                @PathVariable Long folderId,
                @RequestParam MultipartFile file
        ) throws Exception {

            User user = securityUtils.getCurrentUser();

            return ResponseEntity.ok(
                    documentService.uploadIntoFolder(folderId, file, user)
            );
        }

        @GetMapping("/folders")
        public ResponseEntity<?> getMyFolders() {

            User user = securityUtils.getCurrentUser();

            return ResponseEntity.ok(
                    folderService.getMyFolders(user)
            );
        }


        @GetMapping("/folders/{folderId}/documents")
        public ResponseEntity<?> getDocumentsInFolder(
                @PathVariable Long folderId
        ) {

            User user = securityUtils.getCurrentUser();

            return ResponseEntity.ok(
                    documentService.getDocumentsInFolder(folderId, user)
            );
        }


        @DeleteMapping("/folders/{folderId}")
        public ResponseEntity<?> deleteFolder(
                @PathVariable Long folderId
        ) {

            User user = securityUtils.getCurrentUser();

            folderService.deleteFolder(folderId, user);

            return ResponseEntity.ok("Folder deleted successfully");
        }

        @GetMapping("/download/all")
        public ResponseEntity<Resource> downloadAll() throws IOException {

            User user = securityUtils.getCurrentUser();
            File zip = documentService.downloadAllDocumentsZip(user);

            Resource resource = new FileSystemResource(zip);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"MyDrive.zip\""
                    )
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(zip.length())
                    .body(resource);
        }

        @GetMapping("/category/{categoryId}")
        public ResponseEntity<?> getByCategory(@PathVariable Long categoryId) {
            return ResponseEntity.ok(
                    documentService.getByCategory(categoryId)
            );
        }


        @PostMapping("/upload")
        public ResponseEntity<?> upload(
                @RequestParam String title,
                @RequestParam(required = false) Long categoryId,
                @RequestParam MultipartFile file
        ) throws Exception {

            return ResponseEntity.ok(
                    documentService.upload(
                            title,
                            categoryId,
                            file,
                            securityUtils.getCurrentUser()
                    )
            );
        }

        @GetMapping("/shared-with-me")
        public ResponseEntity<?> sharedWithMe() {

            User user = securityUtils.getCurrentUser();

            return ResponseEntity.ok(
                    documentService.getSharedWithMe(user)
            );
        }

    }
