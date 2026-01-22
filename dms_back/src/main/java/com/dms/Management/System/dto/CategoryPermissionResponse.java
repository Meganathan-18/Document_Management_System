package com.dms.Management.System.dto;

import com.dms.Management.System.entity.Permission;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryPermissionResponse {
    private Long id;
    private String name;
    private Permission permission;
}
