package com.msr.smartler.adminportal.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class SmartlerConfigFileService {

    private static final String CONFIG_SMARTLER_XML = "config-smartler.xml";

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String configDir;

    /** Optional override: if set, used as full path to config-smartler.xml; otherwise path is derived from config dir. */
    @Value("${smartler.config.xml.path:}")
    private String configXmlPathOverride;

    /** Resolve config file path from profile-based config dir; optional full-path override; fallback relative to working dir. */
    private Path resolvedPath() {
        Path primary;
        if (configXmlPathOverride != null && !configXmlPathOverride.isBlank()) {
            primary = Paths.get(configXmlPathOverride.trim()).normalize();
        } else {
            primary = Paths.get(configDir.trim()).resolve(CONFIG_SMARTLER_XML).toAbsolutePath().normalize();
        }
        if (Files.exists(primary) && Files.isReadable(primary)) {
            return primary;
        }
        Path fallback = Paths.get(System.getProperty("user.dir", "."))
                .resolve("..").resolve("..").resolve("config").resolve(CONFIG_SMARTLER_XML).normalize();
        if (Files.exists(fallback) && Files.isReadable(fallback)) {
            log.info("Using fallback config path: {}", fallback);
            return fallback;
        }
        return primary;
    }

    public String getContent() {
        Path path = resolvedPath();
        if (!Files.exists(path) || !Files.isReadable(path)) {
            throw new IllegalStateException("Config file not found or not readable: " + path);
        }
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to read config file: {}", path, e);
            throw new IllegalStateException("Failed to read config file: " + e.getMessage());
        }
    }

    public void saveContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content cannot be empty");
        }
        if (!validateXml(content)) {
            throw new IllegalArgumentException("Invalid XML: not well-formed");
        }
        Path path = resolvedPath();
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (Exception e) {
                log.error("Failed to create config directory: {}", parent, e);
                throw new IllegalStateException("Failed to create config directory: " + e.getMessage());
            }
        }
        if (Files.exists(path)) {
            String backupName = path.getFileName() + ".bak." + DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
                    .withZone(ZoneId.systemDefault()).format(Instant.now());
            Path backup = parent != null ? parent.resolve(backupName) : Paths.get(backupName);
            try {
                Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
                log.info("Backed up config to {}", backup);
            } catch (Exception e) {
                log.warn("Could not create backup: {}", e.getMessage());
            }
        }
        try {
            Files.writeString(path, content, StandardCharsets.UTF_8);
            log.info("Saved config to {}", path);
        } catch (Exception e) {
            log.error("Failed to write config file: {}", path, e);
            throw new IllegalStateException("Failed to save config file: " + e.getMessage());
        }
    }

    public java.util.List<String> getLines() {
        try {
            return Files.readAllLines(resolvedPath(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to read lines: {}", e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    public String getSmartlerIp() {
        try {
            String content = getContent();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            org.w3c.dom.Document doc = factory.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
            return doc.getDocumentElement().getAttribute("smartler-ip");
        } catch (Exception e) {
            log.error("Failed to get Smartler IP: {}", e.getMessage());
            return "Unknown";
        }
    }

    public boolean validateXml(String content) {
        if (content == null || content.isBlank()) {
            return false;
        }
        try {
            DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new org.xml.sax.InputSource(new java.io.StringReader(content)));
            return true;
        } catch (Exception e) {
            log.debug("XML validation failed: {}", e.getMessage());
            return false;
        }
    }
}
