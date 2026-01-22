package com.dms.Management.System.util;

import com.dms.Management.System.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AdminGuard {

    private static final String ADMIN_USERNAME = "admin";

    public void check(User user) {
        if (user == null || !ADMIN_USERNAME.equals(user.getUsername())) {
            throw new RuntimeException("Access denied: Admin only");
        }
    }
}
