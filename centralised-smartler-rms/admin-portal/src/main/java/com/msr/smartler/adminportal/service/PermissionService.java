package com.msr.smartler.adminportal.service;

import com.msr.smartler.adminportal.entity.Permission;
import com.msr.smartler.adminportal.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionService {

    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public List<Permission> findAll() {
        return permissionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Permission> findById(Long id) {
        return permissionRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Permission> findByName(String name) {
        return permissionRepository.findByName(name);
    }

    @Transactional
    public Permission create(String name, String description, Boolean internal) {
        if (permissionRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Permission already exists with name: " + name);
        }
        Permission p = Permission.builder()
                .name(name)
                .description(description)
                .internal(Boolean.TRUE.equals(internal))
                .build();
        p = permissionRepository.save(p);
        log.info("Created permission: {}", name);
        return p;
    }

    @Transactional
    public Permission update(Long id, String name, String description, Boolean internal) {
        Permission p = permissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + id));
        if (!p.getName().equals(name) && permissionRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Permission already exists with name: " + name);
        }
        p.setName(name);
        p.setDescription(description);
        p.setInternal(Boolean.TRUE.equals(internal));
        return permissionRepository.save(p);
    }

    @Transactional
    public void deleteById(Long id) {
        Permission p = permissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + id));
        if (!p.getRoles().isEmpty()) {
            throw new IllegalStateException("Cannot delete permission that is assigned to roles. Remove from roles first.");
        }
        permissionRepository.deleteById(id);
        log.info("Deleted permission id {}", id);
    }
}
