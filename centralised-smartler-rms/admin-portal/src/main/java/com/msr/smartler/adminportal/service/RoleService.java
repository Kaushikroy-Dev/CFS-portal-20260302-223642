package com.msr.smartler.adminportal.service;

import com.msr.smartler.adminportal.entity.Permission;
import com.msr.smartler.adminportal.entity.Role;
import com.msr.smartler.adminportal.repository.PermissionRepository;
import com.msr.smartler.adminportal.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Role> findAllWithPermissions() {
        return roleRepository.findAllWithPermissions();
    }

    @Transactional(readOnly = true)
    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Role> findByIdWithPermissions(Long id) {
        return roleRepository.findByIdWithPermissions(id);
    }

    @Transactional
    public Role create(String name, String description, Boolean internal, Set<Long> permissionIds) {
        if (roleRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Role already exists with name: " + name);
        }
        Set<Permission> permissions = permissionIds == null || permissionIds.isEmpty()
                ? new HashSet<>()
                : new HashSet<>(permissionRepository.findAllById(permissionIds));
        Role role = Role.builder()
                .name(name)
                .description(description)
                .internal(Boolean.TRUE.equals(internal))
                .permissions(permissions)
                .build();
        role = roleRepository.save(role);
        log.info("Created role: {}", name);
        return role;
    }

    @Transactional
    public Role update(Long id, String name, String description, Boolean internal, Set<Long> permissionIds) {
        Role role = roleRepository.findByIdWithPermissions(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (!role.getName().equals(name) && roleRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Role already exists with name: " + name);
        }
        role.setName(name);
        role.setDescription(description);
        role.setInternal(Boolean.TRUE.equals(internal));
        Set<Permission> permissions = permissionIds == null || permissionIds.isEmpty()
                ? new HashSet<>()
                : new HashSet<>(permissionRepository.findAllById(permissionIds));
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (!role.getUsers().isEmpty()) {
            throw new IllegalStateException("Cannot delete role that is assigned to users. Remove from users first.");
        }
        roleRepository.deleteById(id);
        log.info("Deleted role id {}", id);
    }
}
