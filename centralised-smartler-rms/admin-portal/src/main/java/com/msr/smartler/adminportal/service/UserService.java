package com.msr.smartler.adminportal.service;

import com.msr.smartler.adminportal.entity.Role;
import com.msr.smartler.adminportal.entity.User;
import com.msr.smartler.adminportal.repository.RoleRepository;
import com.msr.smartler.adminportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByIdWithRoles(Long id) {
        return userRepository.findByIdWithRoles(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByIdWithRolesAndPermissions(Long id) {
        return userRepository.findByIdWithRolesAndPermissions(id);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllWithRoles();
    }

    @Transactional
    public User createUser(String email, String rawPassword, Set<Long> roleIds, boolean twoFactorEnabled) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("User already exists with email: " + email);
        }
        Set<Role> roles = new HashSet<>();
        if (roleIds != null && !roleIds.isEmpty()) {
            roles = new HashSet<>(roleRepository.findAllById(roleIds));
        }
        Instant now = Instant.now();
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .enabled(true)
                .accountNonLocked(true)
                .twoFactorEnabled(twoFactorEnabled)
                .createdAt(now)
                .updatedAt(now)
                .roles(roles)
                .build();
        user = userRepository.save(user);
        log.info("Created user {}", email);
        return user;
    }

    @Transactional
    public void updateRolesAndTwoFactor(Long userId, Set<Long> roleIds, boolean twoFactorEnabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Set<Role> roles = roleIds == null || roleIds.isEmpty()
                ? new HashSet<>()
                : new HashSet<>(roleRepository.findAllById(roleIds));
        user.setRoles(roles);
        user.setTwoFactorEnabled(twoFactorEnabled);
        userRepository.save(user);
        log.info("Updated roles and 2FA for user id {}", userId);
    }

    @Transactional
    public void setEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    @Transactional
    public void setAccountNonLocked(Long userId, boolean accountNonLocked) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setAccountNonLocked(accountNonLocked);
        userRepository.save(user);
    }
}
