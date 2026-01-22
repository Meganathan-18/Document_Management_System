package com.dms.Management.System.Controller.admin;

import com.dms.Management.System.entity.Permission;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.service.admin.CategoryPermissionService;
import com.dms.Management.System.util.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/category-permissions")
@RequiredArgsConstructor
public class CategoryPermissionAdminController {

    private final CategoryPermissionService service;
    private final AuthContext authContext;   // ✅ ADD THIS

    @PostMapping
    public ResponseEntity<?> assign(
            @RequestParam Long categoryId,
            @RequestParam Long userId,
            @RequestParam Permission permission
    ) {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);     // ✅ ADMIN CHECK

        service.assign(categoryId, userId, permission);
        return ResponseEntity.ok("Permission assigned");
    }
}
