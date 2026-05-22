package com.sivaiah.auth.security;


import com.sivaiah.auth.entity.Permission;
import com.sivaiah.auth.entity.User;
import com.sivaiah.auth.repository.PermissionRepository;
import com.sivaiah.auth.repository.UserRepository;
import com.sivaiah.auth.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String principal) throws UsernameNotFoundException {
        // principal format: "username:tenantId"
        String[] parts = principal.split(":");
        if (parts.length != 2) throw new UsernameNotFoundException("Invalid principal format");
        UUID tenantId = UUID.fromString(parts[1]);
        User user = userRepository.findByUsernameAndTenantId(parts[0], tenantId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + parts[0]));
        return buildDetails(user);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));
        return buildDetails(user);
    }

    private CustomUserDetails buildDetails(User user) {
        List<String> roles = userRoleRepository.findByUserId(user.getId()).stream()
                .map(ur -> ur.getRole().getName()).toList();
        List<String> permissions = permissionRepository.findPermissionsByUserId(user.getId()).stream()
                .map(Permission::getPermissionKey).toList();
        return new CustomUserDetails(user, roles, permissions);
    }
}
