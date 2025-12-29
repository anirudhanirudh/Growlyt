package com.growlyt.module.auth.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User principal for Spring Security authentication.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private UUID userId;
    private String email;
    private UUID organizationId;
    private String role;
    private List<String> permissions;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Add role as ROLE_XXX
        List<GrantedAuthority> authorities = new java.util.ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));

        // Add permissions as authorities
        if (permissions != null) {
            authorities.addAll(permissions.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList()));
        }

        return authorities;
    }

    @Override
    public String getPassword() {
        return null; // Not used for JWT authentication
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Check if user has a specific permission.
     */
    public boolean hasPermission(String permission) {
        if (permissions == null) return false;
        if (permissions.contains("*")) return true;
        return permissions.contains(permission);
    }

    /**
     * Check if user has any of the specified permissions.
     */
    public boolean hasAnyPermission(String... requiredPermissions) {
        if (permissions == null) return false;
        if (permissions.contains("*")) return true;
        for (String permission : requiredPermissions) {
            if (permissions.contains(permission)) return true;
        }
        return false;
    }

    /**
     * Check if user is an owner.
     */
    public boolean isOwner() {
        return "OWNER".equals(role);
    }

    /**
     * Check if user is an admin (owner or admin role).
     */
    public boolean isAdmin() {
        return "OWNER".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Get user ID (alias for getUserId).
     */
    public UUID getId() {
        return userId;
    }
}
