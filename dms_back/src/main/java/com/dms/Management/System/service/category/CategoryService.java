package com.dms.Management.System.service.category;

import com.dms.Management.System.dto.CategoryResponse;
import com.dms.Management.System.entity.Category;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.CategoryRepository;
import com.dms.Management.System.repository.CategoryPermissionRepository;
import com.dms.Management.System.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    //private final CategoryRepository categoryRepository;
    private final CategoryPermissionRepository categoryPermissionRepository;
    private final SecurityUtils securityUtils;

    /**
     * Returns categories the current user is allowed to access
     */
    public List<CategoryResponse> getAllowedCategoriesForUser() {

        User user = securityUtils.getCurrentUser();

        return categoryPermissionRepository
                .findByUserId(user.getId())   // ✅ FIX 1
                .stream()
                .map(cp -> cp.getCategory())  // 🔁 change if name differs
                .distinct()
                .map(this::toResponse)
                .toList();
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
