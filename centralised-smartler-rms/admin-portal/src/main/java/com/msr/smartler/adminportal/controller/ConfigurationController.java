package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.AppConfigurationDto;
import com.msr.smartler.adminportal.entity.AppConfiguration;
import org.springframework.security.core.userdetails.UserDetails;
import com.msr.smartler.adminportal.service.AppConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigurationController {

    private final AppConfigurationService appConfigurationService;

    @GetMapping
    @PreAuthorize("hasAuthority('CONFIG_READ') or hasAuthority('CONFIG_WRITE')")
    public String list(Model model) {
        model.addAttribute("configurations", appConfigurationService.findAll());
        return "configuration";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newForm(Model model) {
        model.addAttribute("config", new AppConfigurationDto());
        model.addAttribute("isEdit", false);
        return "configuration-form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAuthority('CONFIG_WRITE')")
    public String editForm(@PathVariable Long id, Model model) {
        AppConfiguration entity = appConfigurationService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found: " + id));
        AppConfigurationDto dto = toDto(entity);
        model.addAttribute("config", dto);
        model.addAttribute("isEdit", true);
        return "configuration-form";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String create(@Valid @ModelAttribute("config") AppConfigurationDto dto, BindingResult result,
                         @AuthenticationPrincipal UserDetails user, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "configuration-form";
        }
        try {
            appConfigurationService.create(dto.getKey(), dto.getValue(), dto.getDescription(), user.getUsername());
        } catch (IllegalArgumentException e) {
            result.rejectValue("key", "key.exists", e.getMessage());
            return "configuration-form";
        }
        redirect.addFlashAttribute("message", "Configuration created.");
        return "redirect:/config";
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasAuthority('CONFIG_WRITE')")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("config") AppConfigurationDto dto,
                         BindingResult result, @AuthenticationPrincipal UserDetails user,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "configuration-form";
        }
        AppConfiguration entity = appConfigurationService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found: " + id));
        entity.setValue(dto.getValue());
        entity.setDescription(dto.getDescription());
        appConfigurationService.save(entity, user.getUsername());
        redirect.addFlashAttribute("message", "Configuration updated.");
        return "redirect:/config";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        appConfigurationService.deleteById(id);
        redirect.addFlashAttribute("message", "Configuration deleted.");
        return "redirect:/config";
    }

    private static AppConfigurationDto toDto(AppConfiguration e) {
        return AppConfigurationDto.builder()
                .id(e.getId())
                .key(e.getKey())
                .value(e.getValue())
                .description(e.getDescription())
                .build();
    }
}
