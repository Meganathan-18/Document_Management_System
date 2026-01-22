package com.dms.Management.System.service;

import com.dms.Management.System.dto.TrashItemResponse;
import com.dms.Management.System.entity.Folder;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.DocumentRepository;
import com.dms.Management.System.repository.FolderRepository;
import com.dms.Management.System.util.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrashService {

    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final SecurityUtils securityUtils;

    public List<TrashItemResponse> getTrash() {

        User user = securityUtils.getCurrentUser();
        List<TrashItemResponse> items = new ArrayList<>();

        documentRepository.findByOwnerAndDeletedTrue(user)
                .forEach(d ->
                        items.add(new TrashItemResponse(
                                d.getId(),
                                d.getTitle(),
                                "DOCUMENT",
                                d.getDeletedAt()
                        )));

        folderRepository.findByOwnerAndDeletedTrue(user)
                .forEach(f ->
                        items.add(new TrashItemResponse(
                                f.getId(),
                                f.getName(),
                                "FOLDER",
                                f.getDeletedAt()
                        )));

        return items;
    }



}
