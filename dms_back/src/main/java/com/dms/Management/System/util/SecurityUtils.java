package com.dms.Management.System.util;

import com.dms.Management.System.entity.User;
import com.dms.Management.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final AuthContext authContext;

    public User getCurrentUser() {
        return authContext.getCurrentUser();
    }
}
