package com.dms.Management.System.dto;

import com.dms.Management.System.entity.Permission;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareDocumentRequest {
//    private Long userId;
//    private Permission permission;

    private String email;
    private Permission permission;
}
