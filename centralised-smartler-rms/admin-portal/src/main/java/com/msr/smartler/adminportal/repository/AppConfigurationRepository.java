package com.msr.smartler.adminportal.repository;

import com.msr.smartler.adminportal.entity.AppConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppConfigurationRepository extends JpaRepository<AppConfiguration, Long> {

    Optional<AppConfiguration> findByKey(String key);

    boolean existsByKeyAndIdNot(String key, Long id);

    boolean existsByKey(String key);
}
