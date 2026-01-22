package com.dms.Management.System.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TrashDocumentResponse {

    private Long id;
    private String title;
    private LocalDateTime deletedAt;
}
