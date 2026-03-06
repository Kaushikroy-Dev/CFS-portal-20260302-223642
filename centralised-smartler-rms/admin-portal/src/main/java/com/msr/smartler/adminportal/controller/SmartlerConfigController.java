package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.ControllerConfigDto;
import com.msr.smartler.adminportal.service.SmartlerConfigFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/config/smartler")
@RequiredArgsConstructor
@Slf4j
public class SmartlerConfigController {

    private final SmartlerConfigFileService smartlerConfigFileService;

    @GetMapping
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasRole('ADMIN')")
    public String page(Model model) {
        try {
            String xmlContent = smartlerConfigFileService.getContent();
            List<String> xmlLines = smartlerConfigFileService.getLines();
            String smartlerIp = smartlerConfigFileService.getSmartlerIp();

            List<ControllerConfigDto> controllers = parseControllers(xmlContent);

            model.addAttribute("xmlLines", xmlLines);
            model.addAttribute("smartlerIp", smartlerIp);
            model.addAttribute("controllers", controllers);
            model.addAttribute("pageTitle", "Property Configuration - Admin Portal");

            return "smartler-config";
        } catch (Exception e) {
            log.error("Error loading property config", e);
            model.addAttribute("error", "Failed to load configuration: " + e.getMessage());
            model.addAttribute("xmlLines", new ArrayList<String>());
            model.addAttribute("controllers", new ArrayList<ControllerConfigDto>());
            model.addAttribute("smartlerIp", "—");
            model.addAttribute("pageTitle", "Property Configuration - Admin Portal");
            return "smartler-config";
        }
    }

    @PostMapping("/save")
    @PreAuthorize("hasAuthority('CONFIG_WRITE') or hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<?> save(@RequestBody Map<String, String> payload) {
        try {
            String content = payload.get("content");
            if (content == null || content.isEmpty()) {
                return ResponseEntity.badRequest().body("Content cannot be empty");
            }
            smartlerConfigFileService.saveContent(content);
            return ResponseEntity.ok().body(Map.of("message", "Configuration saved successfully"));
        } catch (Exception e) {
            log.error("Error saving property config", e);
            return ResponseEntity.internalServerError().body("Failed to save configuration: " + e.getMessage());
        }
    }

    private List<ControllerConfigDto> parseControllers(String xmlContent) throws Exception {
        List<ControllerConfigDto> result = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));

        NodeList controllersSection = doc.getElementsByTagName("controllers");
        if (controllersSection.getLength() == 0)
            return result;

        NodeList controllerNodes = controllersSection.item(0).getChildNodes();
        for (int i = 0; i < controllerNodes.getLength(); i++) {
            Node node = controllerNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element el = (Element) node;
                ControllerConfigDto controller = ControllerConfigDto.builder()
                        .name(el.getTagName())
                        .displayName(formatName(el.getTagName()))
                        .enabled("true".equalsIgnoreCase(el.getAttribute("enable")))
                        .settings(new ArrayList<>())
                        .build();

                NodeList childNodes = el.getChildNodes();
                for (int j = 0; j < childNodes.getLength(); j++) {
                    Node child = childNodes.item(j);
                    if (child.getNodeType() == Node.ELEMENT_NODE) {
                        Element childEl = (Element) child;
                        controller.getSettings().add(ControllerConfigDto.SettingDto.builder()
                                .name(childEl.getTagName())
                                .displayName(formatName(childEl.getTagName()))
                                .enabled("true".equalsIgnoreCase(childEl.getAttribute("enable")))
                                .value(childEl.getAttribute("value"))
                                .build());
                    }
                }
                result.add(controller);
            }
        }
        return result;
    }

    private String formatName(String tagName) {
        if (tagName == null)
            return "";
        String formatted = tagName.replace("-controller", "").replace("-", " ");
        return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
    }
}
