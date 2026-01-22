package com.dms.Management.System.util;

import com.dms.Management.System.entity.CategoryPermission;
import com.dms.Management.System.entity.Document;
import com.dms.Management.System.entity.Permission;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.CategoryPermissionRepository;
import com.dms.Management.System.repository.DocumentShareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DocumentPermissionChecker {

    private final CategoryPermissionRepository categoryPermissionRepository;
    private final DocumentShareRepository documentShareRepository;

    public boolean canRead(Document doc, User user) {

        // 1️⃣ Owner always allowed
        if (doc.getOwner().getId().equals(user.getId())) {
            return true;
        }

        // 2️⃣ Document-level share (MOST IMPORTANT)
        if (documentShareRepository
                .findByDocument_IdAndSharedWith_Id(
                        doc.getId(),
                        user.getId()
                )
                .isPresent()) {
            return true;
        }

        // 3️⃣ Category-level permission
        if (doc.getCategory() != null) {
            return categoryPermissionRepository
                    .findByCategory_IdAndUser_Id(
                            doc.getCategory().getId(),
                            user.getId()
                    )
                    .isPresent();
        }

        return false;
    }

    public boolean canWrite(Document doc, User user) {

        // 1️⃣ Owner
        if (doc.getOwner().getId().equals(user.getId())) {
            return true;
        }

        // 2️⃣ Document-level WRITE share
        if (documentShareRepository
                .findByDocument_IdAndSharedWith_IdAndPermission(
                        doc.getId(),
                        user.getId(),
                        Permission.WRITE
                )
                .isPresent()) {
            return true;
        }

        // 3️⃣ Category-level WRITE permission
        if (doc.getCategory() != null) {
            return categoryPermissionRepository
                    .findByCategory_IdAndUser_Id(
                            doc.getCategory().getId(),
                            user.getId()
                    )
                    .map(cp -> cp.getPermission() == Permission.WRITE)
                    .orElse(false);
        }

        return false;
    }

//    public boolean canRead(Document doc, User user) {
//        if (doc.getOwner().getId().equals(user.getId())) {
//            return true;
//        }
//
//        return documentShareRepository
//                .findByDocument_IdAndSharedWith_Id(doc.getId(), user.getId())
//                .isPresent();
//    }

}


