package com.dms.Management.System.Controller.admin;

import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.UserRepository;
import com.dms.Management.System.service.admin.AdminDashboardService;
import com.dms.Management.System.util.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.dms.Management.System.entity.Status;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final AdminDashboardService adminDashboardService;
    private final AuthContext authContext;

    // 👥 View all users
    @GetMapping("/users")
    public List<User> getAllUsers() {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        return userRepository.findAll();
    }

    // 📊 Count users
    @GetMapping("/users/count")
    public long countUsers() {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        return userRepository.count();
    }

    @PutMapping("/users/{userId}/block")
    public ResponseEntity<?> blockUser(@PathVariable Long userId) {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(Status.BLOCKED);
        userRepository.save(user);

        return ResponseEntity.ok("User blocked successfully");
    }

    @PutMapping("/users/{userId}/unblock")
    public ResponseEntity<?> unblockUser(@PathVariable Long userId) {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(Status.ACTIVE);
        userRepository.save(user);

        return ResponseEntity.ok("User unblocked successfully");
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard() {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        return ResponseEntity.ok(adminDashboardService.getDashboardStats());
    }

    @GetMapping("/reports/categories")
    public ResponseEntity<?> categoryReport() {

        User admin = authContext.getCurrentUser();
        authContext.requireAdmin(admin);

        return ResponseEntity.ok(adminDashboardService.getCategoryReport());
    }
}
