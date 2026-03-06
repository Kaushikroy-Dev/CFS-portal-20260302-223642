package com.msr.smartler.adminportal.security;

import com.msr.smartler.adminportal.entity.Permission;
import com.msr.smartler.adminportal.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomUserDetails implements UserDetails {

    private final User user;
    /** Cached so we never touch user.getRoles()/getPermissions() after construction (avoids LazyInitializationException on redirect). */
    private final Set<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.user = user;
        this.authorities = buildAuthorities(user);
    }

    private static Set<GrantedAuthority> buildAuthorities(User user) {
        var rolesSet = Optional.ofNullable(user.getRoles()).orElse(Collections.emptySet());
        Stream<GrantedAuthority> roles = rolesSet.stream()
                .filter(r -> r != null && r.getName() != null)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()));
        Stream<GrantedAuthority> permissions = rolesSet.stream()
                .filter(r -> r != null)
                .flatMap(role -> Optional.ofNullable(role.getPermissions()).orElse(Collections.<Permission>emptySet()).stream())
                .filter(p -> p != null && p.getName() != null)
                .map(perm -> new SimpleGrantedAuthority(perm.getName()));
        return Stream.concat(roles, permissions).collect(Collectors.toSet());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return Boolean.TRUE.equals(user.getAccountNonLocked());
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getEnabled());
    }

    public User getUser() {
        return user;
    }

    public Long getUserId() {
        return user.getId();
    }
}
