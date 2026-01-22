package com.dms.Management.System.Controller.user;

import com.dms.Management.System.dto.CategoryPermissionResponse;
import com.dms.Management.System.dto.CategoryResponse;
import com.dms.Management.System.entity.Category;
import com.dms.Management.System.service.category.CategoryService;
import com.dms.Management.System.util.SecurityUtils;
import com.dms.Management.System.service.admin.CategoryPermissionService;
import com.dms.Management.System.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final SecurityUtils securityUtils;

    @GetMapping("/allowed")
    public List<CategoryResponse> getAllowedCategories() {
        return categoryService.getAllowedCategoriesForUser();
    }
}

