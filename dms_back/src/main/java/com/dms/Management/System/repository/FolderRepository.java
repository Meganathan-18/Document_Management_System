package com.dms.Management.System.repository;

import com.dms.Management.System.entity.Folder;
import com.dms.Management.System.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FolderRepository extends JpaRepository<Folder, Long> {

    List<Folder> findByOwner(User owner);

    Optional<Folder> findByIdAndDeletedTrue(Long id);

    Optional<Folder> findByIdAndDeletedFalse(Long id);

    List<Folder> findByOwnerAndDeletedTrue(User owner);

    List<Folder> findByDeletedTrueAndDeletedAtBefore(LocalDateTime time);

    List<Folder> findByOwnerAndDeletedFalse(User owner);



}
