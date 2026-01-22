package com.dms.Management.System.repository;

import com.dms.Management.System.entity.Category;
import com.dms.Management.System.entity.CategoryPermission;
import com.dms.Management.System.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryPermissionRepository
        extends JpaRepository<CategoryPermission, Long> {

    Optional<CategoryPermission> findByCategoryAndUser(
            Category category,
            User user
    );

    List<CategoryPermission> findByUser_Id(Long userId);

    Optional<CategoryPermission> findByCategory_IdAndUser_Id(
            Long categoryId,
            Long userId
    );

    List<CategoryPermission> findByUserId(Long userId);
}
