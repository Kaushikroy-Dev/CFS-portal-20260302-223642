package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.PermissionDto;
import com.msr.smartler.adminportal.entity.Permission;
import com.msr.smartler.adminportal.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/permissions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("permissions", permissionService.findAll());
        return "permissions";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("permissionDto", new PermissionDto());
        return "permission-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("permissionDto") PermissionDto dto, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "permission-form";
        }
        try {
            permissionService.create(dto.getName(), dto.getDescription(), dto.getInternal());
        } catch (IllegalArgumentException e) {
            result.rejectValue("name", "name.exists", e.getMessage());
            return "permission-form";
        }
        redirect.addFlashAttribute("message", "Permission created.");
        return "redirect:/admin/permissions";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Permission p = permissionService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + id));
        model.addAttribute("permissionDto", toDto(p));
        return "permission-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("permissionDto") PermissionDto dto,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "permission-form";
        }
        try {
            permissionService.update(id, dto.getName(), dto.getDescription(), dto.getInternal());
        } catch (IllegalArgumentException e) {
            result.rejectValue("name", "name.exists", e.getMessage());
            return "permission-form";
        }
        redirect.addFlashAttribute("message", "Permission updated.");
        return "redirect:/admin/permissions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            permissionService.deleteById(id);
            redirect.addFlashAttribute("message", "Permission deleted.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/permissions";
    }

    private static PermissionDto toDto(Permission p) {
        return PermissionDto.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .internal(p.getInternal() != null ? p.getInternal() : false)
                .build();
    }
}
