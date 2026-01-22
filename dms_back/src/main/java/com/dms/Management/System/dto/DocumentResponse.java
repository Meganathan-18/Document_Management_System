package com.dms.Management.System.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class DocumentResponse {

    private Long id;
    private String title;
    private int currentVersion;
    private LocalDateTime createdAt;

    // ✅ Category info
    private Long categoryId;
    private String categoryName;
}
