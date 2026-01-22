package com.dms.Management.System.dto;

import java.time.LocalDateTime;

public record FolderResponse(
        Long id,
        String name,
        LocalDateTime createdAt
) {}
