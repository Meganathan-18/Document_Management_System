package com.dms.Management.System.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryReportResponse {

    private Long categoryId;
    private String categoryName;
    private Long totalDocuments;
    private Long deletedDocuments;
    private Long totalUsers;
}
