package com.msr.smartler.adminportal.service;

import com.msr.smartler.adminportal.entity.AppConfiguration;
import com.msr.smartler.adminportal.repository.AppConfigurationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppConfigurationService {

    private final AppConfigurationRepository appConfigurationRepository;

    @Transactional(readOnly = true)
    public List<AppConfiguration> findAll() {
        return appConfigurationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<AppConfiguration> findById(Long id) {
        return appConfigurationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<AppConfiguration> findByKey(String key) {
        return appConfigurationRepository.findByKey(key);
    }

    @Transactional
    public AppConfiguration save(AppConfiguration entity, String updatedBy) {
        entity.setUpdatedBy(updatedBy);
        entity.setUpdatedAt(Instant.now());
        AppConfiguration saved = appConfigurationRepository.save(entity);
        log.info("Configuration saved: key={} by {}", entity.getKey(), updatedBy);
        return saved;
    }

    @Transactional
    public AppConfiguration create(String key, String value, String description, String updatedBy) {
        if (appConfigurationRepository.existsByKey(key)) {
            throw new IllegalArgumentException("Configuration key already exists: " + key);
        }
        AppConfiguration entity = AppConfiguration.builder()
                .key(key)
                .value(value)
                .description(description)
                .updatedBy(updatedBy)
                .updatedAt(Instant.now())
                .build();
        return appConfigurationRepository.save(entity);
    }

    @Transactional
    public void deleteById(Long id) {
        appConfigurationRepository.deleteById(id);
        log.info("Configuration deleted: id={}", id);
    }
}
