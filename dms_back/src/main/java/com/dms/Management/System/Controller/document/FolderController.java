package com.dms.Management.System.Controller.document;

import com.dms.Management.System.dto.FolderResponse;
import com.dms.Management.System.entity.Folder;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.service.folder.FolderService;
import com.dms.Management.System.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;
    private final SecurityUtils securityUtils;

    // 📁 Get user folders
    @GetMapping
    public List<FolderResponse> getMyFolders() {
        return folderService.getMyFolders(securityUtils.getCurrentUser());
    }

    // 📁 Create folder
    @PostMapping
    public Folder createFolder(@RequestParam String name) {
        return folderService.createFolder(
                name,
                securityUtils.getCurrentUser()
        );
    }

    // 🗑 Move folder to trash
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFolder(@PathVariable Long id) {
        folderService.deleteFolder(id, securityUtils.getCurrentUser());
        return ResponseEntity.ok("Folder moved to trash");
    }

    // ♻ Restore folder
    @PutMapping("/{id}/restore")
    public ResponseEntity<?> restoreFolder(@PathVariable Long id) {
        folderService.restoreFolder(id, securityUtils.getCurrentUser());
        return ResponseEntity.ok("Folder restored");
    }

    // ⬇ Download folder as ZIP
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id)
            throws IOException {

        File zip = folderService.createFolderZip(
                id,
                securityUtils.getCurrentUser()
        );

        Resource resource = new FileSystemResource(zip);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + zip.getName() + "\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(zip.length())
                .body(resource);
    }

    @GetMapping("/download/all")
    public ResponseEntity<Resource> downloadEntireDrive()
            throws IOException {

        User user = securityUtils.getCurrentUser();
        File zip = folderService.downloadEntireDriveZip(user);

        Resource resource = new FileSystemResource(zip);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Drive_Backup.zip\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(zip.length())
                .body(resource);
    }

    //permanent delete
    @DeleteMapping("/folders/{id}/permanent")
    public ResponseEntity<?> permanentDeleteFolder(@PathVariable Long id) {
        folderService.permanentDelete(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> permanentDelete(@PathVariable Long id) {
        folderService.permanentDeleteForCurrentUser(id);
        return ResponseEntity.noContent().build();
    }

}
