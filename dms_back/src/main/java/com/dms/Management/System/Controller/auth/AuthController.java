package com.dms.Management.System.Controller.auth;

import com.dms.Management.System.dto.auth.LoginRequest;
import com.dms.Management.System.dto.auth.RegisterRequest;
import com.dms.Management.System.entity.Role;
import com.dms.Management.System.entity.Status;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;

    // ======================
    // LOGIN (PLAIN)
    // ======================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        System.out.println("LOGIN HIT: " + request.getUsername());


        var userOpt = userRepository.findByUsername(request.getUsername());

        if (userOpt.isEmpty()) {
            return ResponseEntity
                    .status(401)
                    .body("Invalid username or password");
        }

        User user = userOpt.get();

        if (!user.getPassword().equals(request.getPassword())) {
            return ResponseEntity
                    .status(401)
                    .body("Invalid username or password");
        }

        if (user.getStatus() == Status.BLOCKED) {
            return ResponseEntity
                    .status(403)
                    .body("User is blocked by admin");
        }

        return ResponseEntity.ok(
                Map.of(
                        "userId", user.getId(),
                        "role", user.getRole()
                )
        );
    }


    // ======================
    // REGISTER (PLAIN)
    // ======================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());

        // ✅ STORE PLAIN PASSWORD
        user.setPassword(request.getPassword());

        user.setRole(Role.USER);
        user.setStatus(Status.ACTIVE);

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/register-admin")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User admin = new User();
        admin.setUsername(request.getUsername());

        // ✅ STORE PLAIN PASSWORD
        admin.setPassword(request.getPassword());

        admin.setRole(Role.ADMIN);
        admin.setStatus(Status.ACTIVE);

        userRepository.save(admin);

        return ResponseEntity.ok("Admin registered successfully");
    }
}
