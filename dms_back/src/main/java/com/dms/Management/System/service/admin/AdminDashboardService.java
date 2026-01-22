package com.dms.Management.System.service.admin;

import com.dms.Management.System.dto.admin.CategoryReportResponse;
import com.dms.Management.System.entity.Status;
import com.dms.Management.System.repository.DocumentRepository;
import com.dms.Management.System.repository.DocumentVersionRepository;
import com.dms.Management.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import com.dms.Management.System.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    //private AdminDashboardService categoryRepository;
    private final CategoryRepository categoryRepository;

    public Map<String, Long> getDashboardStats() {

        // USERS (status exists here ✅)
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(Status.ACTIVE);
        long blockedUsers = userRepository.countByStatus(Status.BLOCKED);

        // DOCUMENTS (use deleted flag ✅)
        long totalDocuments = documentRepository.count();
        long deletedDocuments = documentRepository.countByDeletedTrue();

        // VERSIONS
        long totalVersions = versionRepository.count();

        return Map.of(
                "totalUsers", totalUsers,
                "activeUsers", activeUsers,
                "blockedUsers", blockedUsers,
                "totalDocuments", totalDocuments,
                "deletedDocuments", deletedDocuments,
                "totalVersions", totalVersions
        );
    }
    public List<CategoryReportResponse> getCategoryReport() {
        return categoryRepository.getCategoryReport();
    }
}




