package com.dms.Management.System.Controller.Trash;

import com.dms.Management.System.dto.TrashItemResponse;
import com.dms.Management.System.service.TrashService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trash")
@RequiredArgsConstructor
public class TrashController {

    private final TrashService trashService;

    @GetMapping
    public List<TrashItemResponse> getTrash() {
        return trashService.getTrash();
    }
}
