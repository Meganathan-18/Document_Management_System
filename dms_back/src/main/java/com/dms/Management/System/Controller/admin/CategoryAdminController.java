package com.dms.Management.System.Controller.admin;

import com.dms.Management.System.entity.Category;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.CategoryRepository;
import com.dms.Management.System.service.document.DocumentService;
import com.dms.Management.System.util.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class CategoryAdminController {

    private final CategoryRepository categoryRepository;
    private final DocumentService documentService;
    private final AuthContext authContext;   // ✅ ADD THIS

    @PostMapping
    public Category create(@RequestBody Category category) {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);      // ✅ ADMIN CHECK

        return categoryRepository.save(category);
    }

    @GetMapping
    public List<Category> getAll() {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);      // ✅ ADMIN CHECK

        return categoryRepository.findAll();
    }

    @GetMapping("/{categoryId}/documents")
    public ResponseEntity<?> byCategory(@PathVariable Long categoryId) {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);      // ✅ ADMIN CHECK

        return ResponseEntity.ok(
                documentService.getByCategory(categoryId)
        );
    }
}
