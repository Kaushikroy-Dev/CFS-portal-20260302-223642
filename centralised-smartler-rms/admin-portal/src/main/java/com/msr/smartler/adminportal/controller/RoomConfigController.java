package com.msr.smartler.adminportal.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
@RequiredArgsConstructor
@Slf4j
public class RoomConfigController {

    @Value("${smartler.location.config.dir:/usr/local/smartler/config/}")
    private String configDir;

    @Value("${smartler.location.config.room.dir:/usr/local/smartler/config/rooms/}")
    private String roomsDir;

    /** Config root (for template/default and config-smartler.xml). */
    private Path getConfigBaseDir() {
        return Paths.get(configDir).toAbsolutePath().normalize();
    }

    /** Rooms directory from profile-based property; used for all room listing and provisioning. */
    private Path getRoomsDir() {
        return Paths.get(roomsDir).toAbsolutePath().normalize();
    }

    @GetMapping("/rooms")
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasRole('ADMIN')")
    public String roomsPage(Model model) {
        model.addAttribute("pageTitle", "Room Configurations - Admin Portal");
        return "room-config";
    }

    @GetMapping("/api/rooms")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getRooms() {
        List<Map<String, Object>> roomsResponse = new ArrayList<>();
        try {
            Path roomsPath = getRoomsDir();
            File roomsDirFile = roomsPath.toFile();
            if (roomsDirFile.exists() && roomsDirFile.isDirectory()) {
                File[] roomFolders = roomsDirFile.listFiles(File::isDirectory);
                if (roomFolders != null) {
                    for (File folder : roomFolders) {
                        Map<String, Object> r = new HashMap<>();
                        r.put("id", folder.getName());
                        r.put("status", "online");

                        // count devices based on XML config? dummy 48
                        r.put("devices", 48);
                        roomsResponse.add(r);
                    }
                }
            } else {
                log.warn("Rooms directory not found: " + roomsDirFile.getAbsolutePath());
            }
        } catch (Exception e) {
            log.error("Failed to load rooms", e);
        }
        return ResponseEntity.ok(roomsResponse);
    }

    @PostMapping("/api/rooms")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_WRITE') or hasRole('ADMIN')")
    public ResponseEntity<?> addRoom(@RequestBody Map<String, String> payload) {
        String roomId = payload.get("id");
        log.info("API POST /api/rooms - Attempting to create room: {}", roomId);

        if (roomId == null || roomId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Room ID is required");
        }

        // Sanitization: Ensure no path traversal
        if (roomId.contains("..") || roomId.contains("/") || roomId.contains("\\")) {
            return ResponseEntity.badRequest().body("Invalid characters in Room ID");
        }

        try {
            Path baseDir = getConfigBaseDir();
            Path roomsPath = getRoomsDir();
            Path roomPath = roomsPath.resolve(roomId).normalize();
            log.info("Attempting to create room folder at: {}", roomPath);

            if (Files.exists(roomPath)) {
                log.warn("Room already exists: {}", roomPath);
                return ResponseEntity.status(409).body("Room '" + roomId + "' already exists.");
            }

            // Ensure 'rooms' directory exists
            if (!Files.exists(roomsPath)) {
                try {
                    if (!roomsPath.toFile().mkdirs()) {
                        throw new IOException("mkdirs returned false for " + roomsPath);
                    }
                    log.info("Created missing 'rooms' directory: {}", roomsPath);
                } catch (Exception e) {
                    log.error("Failed to create 'rooms' directory: {}", roomsPath, e);
                    return ResponseEntity.status(403)
                            .body("Permission denied: Cannot create rooms directory. Path: " + roomsPath);
                }
            }

            // Create room directory: try NIO first, fallback to File.mkdirs() (e.g. macOS quarantine/sandbox)
            try {
                Files.createDirectory(roomPath);
            } catch (java.nio.file.FileAlreadyExistsException e) {
                log.warn("Room already exists: {}", roomPath);
                return ResponseEntity.status(409).body("Room '" + roomId + "' already exists.");
            } catch (java.io.IOException e) {
                if ("Operation not permitted".equals(e.getMessage()) || (e.getCause() != null && "Operation not permitted".equals(e.getCause().getMessage()))) {
                    boolean created = roomPath.toFile().mkdirs();
                    if (!created || !Files.exists(roomPath)) {
                        log.error("Failed to create room directory (Operation not permitted): {}", roomPath, e);
                        return ResponseEntity.status(403).body(
                                "Permission denied: Cannot create room at " + roomPath + ". "
                                        + "On macOS, remove quarantine: xattr -dr com.apple.quarantine " + roomsPath + " "
                                        + "Or run the admin portal from a terminal (not IDE) so it has write access.");
                    }
                } else {
                    throw e;
                }
            }
            log.info("Successfully created room directory: {}", roomPath);

            // Provision configuration files from template
            Path roomsTemplate = roomsPath.resolve("template");
            Path defaultConfig = baseDir.resolve("default");

            boolean provisioned = false;

            if (Files.exists(roomsTemplate) && Files.isDirectory(roomsTemplate)) {
                provisionFiles(roomsTemplate, roomPath);
                log.info("Provisioned room from template: {}", roomsTemplate);
                provisioned = true;
            } else if (Files.exists(defaultConfig) && Files.isDirectory(defaultConfig)) {
                provisionFiles(defaultConfig, roomPath);
                log.info("Provisioned room from default config: {}", defaultConfig);
                provisioned = true;
            }

            // Fallback: Copy single config-smartler.xml if nothing else was provisioned
            if (!provisioned) {
                Path templateConfigFile = baseDir.resolve("config-smartler.xml").normalize();
                if (Files.exists(templateConfigFile)) {
                    Files.copy(templateConfigFile, roomPath.resolve("config-smartler.xml"));
                    log.info("Provisioned single config-smartler.xml (Fallback)");
                } else {
                    log.warn("No template source found. Room created empty.");
                }
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Room '" + roomId + "' created successfully",
                    "id", roomId));

        } catch (java.nio.file.AccessDeniedException e) {
            log.error("Permission denied creating room: {}", roomId, e);
            return ResponseEntity.status(403)
                    .body("Permission denied: The server cannot write to the config directory. Check filesystem permissions for: "
                            + e.getFile());
        } catch (Exception e) {
            log.error("Failed to create room: {}", roomId, e);
            return ResponseEntity.internalServerError()
                    .body("Failed to create room: " + e.getMessage());
        }
    }

    @PostMapping("/api/rooms/copy")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_WRITE') or hasRole('ADMIN')")
    public ResponseEntity<?> copyRoomConfig(@RequestBody Map<String, Object> payload) {
        String sourceRoomId = payload.get("sourceRoomId") != null ? payload.get("sourceRoomId").toString().trim() : null;
        String targetRoomId = payload.get("targetRoomId") != null ? payload.get("targetRoomId").toString().trim() : null;
        boolean replaceIp = Boolean.TRUE.equals(payload.get("replaceIp"));
        String newIp = payload.get("newIp") != null ? payload.get("newIp").toString().trim() : null;

        if (sourceRoomId == null || sourceRoomId.isEmpty()) {
            return ResponseEntity.badRequest().body("sourceRoomId is required");
        }
        if (targetRoomId == null || targetRoomId.isEmpty()) {
            return ResponseEntity.badRequest().body("targetRoomId is required");
        }
        if (sourceRoomId.equals(targetRoomId)) {
            return ResponseEntity.badRequest().body("Source and target room cannot be the same");
        }
        if (sourceRoomId.contains("..") || sourceRoomId.contains("/") || sourceRoomId.contains("\\")) {
            return ResponseEntity.badRequest().body("Invalid characters in sourceRoomId");
        }
        if (targetRoomId.contains("..") || targetRoomId.contains("/") || targetRoomId.contains("\\")) {
            return ResponseEntity.badRequest().body("Invalid characters in targetRoomId");
        }

        try {
            Path roomsPath = getRoomsDir();
            Path sourceRoomPath = roomsPath.resolve(sourceRoomId).normalize();
            Path targetRoomPath = roomsPath.resolve(targetRoomId).normalize();

            if (!Files.exists(sourceRoomPath) || !Files.isDirectory(sourceRoomPath)) {
                return ResponseEntity.status(404).body("Source room '" + sourceRoomId + "' not found.");
            }
            if (!Files.exists(roomsPath)) {
                if (!roomsPath.toFile().mkdirs()) {
                    return ResponseEntity.status(500).body("Could not create rooms directory.");
                }
            }

            if (!Files.exists(targetRoomPath)) {
                try {
                    Files.createDirectory(targetRoomPath);
                } catch (java.io.IOException e) {
                    if ("Operation not permitted".equals(e.getMessage()) || (e.getCause() != null && "Operation not permitted".equals(e.getCause().getMessage()))) {
                        if (!targetRoomPath.toFile().mkdirs() || !Files.exists(targetRoomPath)) {
                            return ResponseEntity.status(403).body("Permission denied: Cannot create target room directory.");
                        }
                    } else {
                        throw e;
                    }
                }
                log.info("Created target room directory: {}", targetRoomPath);
            }

            copyRoomDirectory(sourceRoomPath, targetRoomPath);
            log.info("Copied configuration from room {} to {}", sourceRoomId, targetRoomId);

            if (replaceIp && newIp != null && !newIp.isEmpty()) {
                replaceIpInCopiedFiles(targetRoomPath, newIp);
                log.info("Replaced IP in copied files with: {}", newIp);
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Configuration copied from room " + sourceRoomId + " to " + targetRoomId,
                    "sourceRoomId", sourceRoomId,
                    "targetRoomId", targetRoomId));
        } catch (Exception e) {
            log.error("Failed to copy room config from {} to {}", sourceRoomId, targetRoomId, e);
            return ResponseEntity.internalServerError()
                    .body("Failed to copy configuration: " + e.getMessage());
        }
    }

    private void copyRoomDirectory(Path sourceRoomPath, Path targetRoomPath) throws IOException {
        try (var stream = Files.walk(sourceRoomPath)) {
            stream.forEach(path -> {
                try {
                    Path relative = sourceRoomPath.relativize(path);
                    Path destination = targetRoomPath.resolve(relative);
                    if (Files.isDirectory(path)) {
                        if (!Files.exists(destination)) {
                            Files.createDirectories(destination);
                        }
                    } else {
                        Files.copy(path, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException e) {
                    log.error("Failed to copy: {}", path, e);
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private static final List<String> IP_REPLACE_FILES = Arrays.asList("config-smartler.xml");
    private static final List<String> IP_ATTRIBUTES = Arrays.asList("smartler-ip");

    private void replaceIpInCopiedFiles(Path targetRoomPath, String newIp) throws IOException {
        for (String fileName : IP_REPLACE_FILES) {
            Path file = targetRoomPath.resolve(fileName);
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                continue;
            }
            String content = Files.readString(file, StandardCharsets.UTF_8);
            for (String attr : IP_ATTRIBUTES) {
                Pattern p = Pattern.compile("(" + Pattern.quote(attr) + "\\s*=\\s*)\"[^\"]*\"");
                content = p.matcher(content).replaceAll("$1\"" + Matcher.quoteReplacement(newIp) + "\"");
            }
            Files.writeString(file, content, StandardCharsets.UTF_8);
        }
    }

    private void provisionFiles(Path source, Path target) throws java.io.IOException {
        try (var stream = Files.walk(source)) {
            stream.forEach(path -> {
                try {
                    Path relative = source.relativize(path);
                    Path destination = target.resolve(relative);
                    if (Files.isDirectory(path)) {
                        if (!Files.exists(destination)) {
                            Files.createDirectories(destination);
                        }
                    } else {
                        Files.copy(path, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (java.io.IOException e) {
                    log.error("Failed to copy template file: {}", path, e);
                }
            });
        }
    }

    @GetMapping("/api/rooms/{id}/files")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasRole('ADMIN')")
    public ResponseEntity<List<String>> getRoomFiles(@PathVariable String id) {
        if (id == null || id.contains("..") || id.contains("/") || id.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Path roomPath = getRoomsDir().resolve(id).normalize();
            if (!Files.exists(roomPath) || !Files.isDirectory(roomPath)) {
                return ResponseEntity.ok(new ArrayList<>());
            }
            List<String> names = new ArrayList<>();
            try (var stream = Files.list(roomPath)) {
                stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().toLowerCase().endsWith(".xml"))
                        .map(p -> p.getFileName().toString())
                        .sorted()
                        .forEach(names::add);
            }
            return ResponseEntity.ok(names);
        } catch (Exception e) {
            log.error("Failed to list files for room {}", id, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/api/rooms/{id}/file")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasRole('ADMIN')")
    public ResponseEntity<String> getRoomFile(@PathVariable String id, @RequestParam String name) {
        if (name == null || name.contains("..") || name.contains("/") || name.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Path roomPath = getRoomsDir().resolve(id).normalize();
            Path file = roomPath.resolve(name).normalize();
            if (!file.startsWith(roomPath) || !Files.exists(file)) {
                return ResponseEntity.ok("<!-- File not found: " + name + " for room " + id + " -->\n" +
                        "<!-- Try creating it or saving changes from code view. -->");
            }
            return ResponseEntity.ok(Files.readString(file));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("<!-- Error loading file: " + e.getMessage() + " -->");
        }
    }

    @PostMapping("/api/rooms/{id}/delete")
    @ResponseBody
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRoom(@PathVariable String id) {
        try {
            Path roomPath = getRoomsDir().resolve(id).normalize();
            if (!Files.exists(roomPath)) {
                return ResponseEntity.status(404).body("Room '" + id + "' not found.");
            }

            // Basic recursive delete
            Files.walk(roomPath)
                    .sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            log.warn("Failed to delete file/dir: {}", p);
                        }
                    });

            log.info("Successfully deleted room folder: {}", id);
            return ResponseEntity.ok(Map.of("message", "Room '" + id + "' deleted successfully"));
        } catch (Exception e) {
            log.error("Error deleting room: {}", id, e);
            return ResponseEntity.internalServerError().body("Error deleting room: " + e.getMessage());
        }
    }

    @PostMapping("/api/rooms/{id}/file")
    @ResponseBody
    @PreAuthorize("hasAuthority('CONFIG_WRITE') or hasRole('ADMIN')")
    public ResponseEntity<?> saveRoomFile(@PathVariable String id, @RequestParam String name,
            @RequestBody Map<String, String> payload) {
        try {
            String content = payload.get("content");
            if (content == null)
                return ResponseEntity.badRequest().body("No content provided");

            if (name == null || name.contains("..") || name.contains("/") || name.contains("\\")) {
                return ResponseEntity.badRequest().body("Invalid file name");
            }
            Path roomPath = getRoomsDir().resolve(id).normalize();
            if (!Files.exists(roomPath))
                Files.createDirectories(roomPath);

            Path file = roomPath.resolve(name).normalize();
            if (!file.startsWith(roomPath)) {
                return ResponseEntity.badRequest().body("Invalid file path");
            }
            Files.writeString(file, content);
            return ResponseEntity.ok(Map.of("message", "File saved successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error saving file: " + e.getMessage());
        }
    }
}
