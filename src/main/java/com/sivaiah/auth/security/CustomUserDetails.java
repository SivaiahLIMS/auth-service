package com.sivaiah.auth.security;

import com.sivaiah.auth.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public class CustomUserDetails implements UserDetails {
    private final UUID userId;
    private final String username;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final String password;
    private final UUID tenantId;
    private final String tenantCode;
    private final UUID branchId;
    private final String branchCode;
    private final boolean active;
    private final boolean accountLocked;
    private final List<String> roles;
    private final List<String> permissions;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(User user, List<String> roles, List<String> permissions) {
        this.userId      = user.getId();
        this.username    = user.getUsername();
        this.email       = user.getEmail();
        this.firstName   = user.getFirstName();
        this.lastName    = user.getLastName();
        this.password    = user.getPasswordHash();
        this.tenantId    = user.getTenant().getId();
        this.tenantCode  = user.getTenant().getCode();
        this.branchId    = user.getBranch() != null ? user.getBranch().getId() : null;
        this.branchCode  = user.getBranch() != null ? user.getBranch().getCode() : null;
        this.active        = user.isActive();
        this.accountLocked = user.isAccountLocked();
        this.roles       = roles;
        this.permissions = permissions;
        this.authorities = Stream.concat(
                roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)),
                permissions.stream().map(SimpleGrantedAuthority::new)
        ).collect(Collectors.toSet());
    }

    @Override public boolean isAccountNonExpired()    { return true; }
    @Override public boolean isAccountNonLocked()     { return !accountLocked; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()              { return active; }
}
