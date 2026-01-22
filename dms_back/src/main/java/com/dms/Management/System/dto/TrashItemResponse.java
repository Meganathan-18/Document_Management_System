package com.dms.Management.System.dto;

import java.time.LocalDateTime;

public class TrashItemResponse {

    private Long id;
    private String name;
    private String type; // DOCUMENT / FOLDER
    private LocalDateTime deletedAt;

    public TrashItemResponse(
            Long id,
            String name,
            String type,
            LocalDateTime deletedAt
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.deletedAt = deletedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
}
