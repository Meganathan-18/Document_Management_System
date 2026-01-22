package com.dms.Management.System.repository;

import com.dms.Management.System.dto.admin.CategoryReportResponse;
import com.dms.Management.System.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    @Query("""
    SELECT new com.dms.Management.System.dto.admin.CategoryReportResponse(
        c.id,
        c.name,
        COUNT(d.id),
        SUM(CASE WHEN d.deleted = true THEN 1 ELSE 0 END),
        COUNT(DISTINCT d.owner.id)
    )
    FROM Category c
    LEFT JOIN Document d ON d.category = c
    GROUP BY c.id, c.name
""")
    List<CategoryReportResponse> getCategoryReport();

}
