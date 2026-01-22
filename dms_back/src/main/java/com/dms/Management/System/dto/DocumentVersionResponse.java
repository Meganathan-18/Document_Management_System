package com.dms.Management.System.dto;

import java.time.LocalDateTime;

public class DocumentVersionResponse {

    private Long id;
    private int versionNumber;
    private LocalDateTime uploadedAt;
    private String uploadedBy;

    public DocumentVersionResponse(
            Long id,
            int versionNumber,
            LocalDateTime uploadedAt,
            String uploadedBy
    ) {
        this.id = id;
        this.versionNumber = versionNumber;
        this.uploadedAt = uploadedAt;
        this.uploadedBy = uploadedBy;
    }

    public Long getId() {
        return id;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }
}
