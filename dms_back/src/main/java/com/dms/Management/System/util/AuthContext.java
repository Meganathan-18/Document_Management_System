package com.dms.Management.System.util;

import com.dms.Management.System.entity.Role;
import com.dms.Management.System.entity.Status;
import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthContext {

    private final UserRepository userRepository;
    private final HttpServletRequest request;

    public User getCurrentUser() {

        String userIdHeader = request.getHeader("X-USER-ID");

        if (userIdHeader == null) {
            throw new RuntimeException("Missing X-USER-ID header");
        }

        Long userId = Long.parseLong(userIdHeader);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getStatus() == Status.BLOCKED) {
            throw new RuntimeException("User is blocked by admin");
        }

        return user;
    }

    public void requireAdmin(User user) {
        if (user.getRole() != Role.ADMIN) {
            throw new RuntimeException("Admin access required");
        }
    }
}
