package com.dms.Management.System.service.admin;

import com.dms.Management.System.dto.CategoryPermissionResponse;
import com.dms.Management.System.entity.*;
import com.dms.Management.System.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryPermissionService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CategoryPermissionRepository permissionRepository;

    @Transactional
    public void assign(Long categoryId, Long userId, Permission permission) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CategoryPermission cp =
                permissionRepository
                        .findByCategoryAndUser(category, user)
                        .orElse(new CategoryPermission());

        cp.setCategory(category);
        cp.setUser(user);
        cp.setPermission(permission);

        permissionRepository.save(cp);
    }

    public List<CategoryPermissionResponse> getAllowedCategories(User user) {

        return permissionRepository.findByUser_Id(user.getId())
                .stream()
                .map(cp -> new CategoryPermissionResponse(
                        cp.getCategory().getId(),
                        cp.getCategory().getName(),
                        cp.getPermission()
                ))
                .toList();
    }


    @Transactional(readOnly = true)
    public boolean canWrite(Long categoryId, Long userId) {

        return permissionRepository
                .findByCategory_IdAndUser_Id(categoryId, userId)
                .map(cp -> cp.getPermission() == Permission.WRITE)
                .orElse(false);
    }

}

