package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.RoleDto;
import com.msr.smartler.adminportal.entity.Role;
import com.msr.smartler.adminportal.service.PermissionService;
import com.msr.smartler.adminportal.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("roles", roleService.findAllWithPermissions());
        return "roles";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("roleDto", RoleDto.builder().internal(false).build());
        model.addAttribute("permissions", permissionService.findAll());
        return "role-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("roleDto") RoleDto dto, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("permissions", permissionService.findAll());
            return "role-form";
        }
        try {
            roleService.create(dto.getName(), dto.getDescription(), dto.getInternal(), dto.getPermissionIds());
        } catch (IllegalArgumentException e) {
            result.rejectValue("name", "name.exists", e.getMessage());
            model.addAttribute("permissions", permissionService.findAll());
            return "role-form";
        }
        redirect.addFlashAttribute("message", "Role created.");
        return "redirect:/admin/roles";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Role role = roleService.findByIdWithPermissions(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        Set<Long> permissionIds = role.getPermissions().stream().map(p -> p.getId()).collect(Collectors.toSet());
        RoleDto dto = RoleDto.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .internal(role.getInternal() != null ? role.getInternal() : false)
                .permissionIds(permissionIds)
                .build();
        model.addAttribute("roleDto", dto);
        model.addAttribute("permissions", permissionService.findAll());
        return "role-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("roleDto") RoleDto dto,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("permissions", permissionService.findAll());
            return "role-form";
        }
        try {
            roleService.update(id, dto.getName(), dto.getDescription(), dto.getInternal(), dto.getPermissionIds());
        } catch (IllegalArgumentException e) {
            result.rejectValue("name", "name.exists", e.getMessage());
            model.addAttribute("permissions", permissionService.findAll());
            return "role-form";
        }
        redirect.addFlashAttribute("message", "Role updated.");
        return "redirect:/admin/roles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            roleService.deleteById(id);
            redirect.addFlashAttribute("message", "Role deleted.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/roles";
    }
}
