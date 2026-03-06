package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.UserDto;
import com.msr.smartler.adminportal.entity.User;
import com.msr.smartler.adminportal.service.RoleService;
import com.msr.smartler.adminportal.service.UserService;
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
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_MANAGE')")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    @GetMapping("/users")
    public String userManagement(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", roleService.findAll());
        return "user-management";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("userDto", UserDto.builder().enabled(true).accountNonLocked(true).twoFactorEnabled(false).build());
        model.addAttribute("roles", roleService.findAll());
        return "user-form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("userDto") UserDto dto, BindingResult result,
                             Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("roles", roleService.findAll());
            return "user-form";
        }
        try {
            userService.createUser(dto.getEmail(), dto.getPassword(), dto.getRoleIds(),
                    Boolean.TRUE.equals(dto.getTwoFactorEnabled()));
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "email.exists", e.getMessage());
            model.addAttribute("roles", roleService.findAll());
            return "user-form";
        }
        redirect.addFlashAttribute("message", "User created.");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/edit-roles")
    public String editRolesForm(@PathVariable Long id, Model model) {
        User user = userService.findByIdWithRoles(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        Set<Long> roleIds = user.getRoles().stream().map(r -> r.getId()).collect(Collectors.toSet());
        model.addAttribute("user", user);
        model.addAttribute("roleIds", roleIds);
        model.addAttribute("roles", roleService.findAll());
        return "user-roles-form";
    }

    @PostMapping("/users/{id}/roles")
    public String updateRoles(@PathVariable Long id,
                              @RequestParam(value = "roleIds", required = false) Set<Long> roleIds,
                              @RequestParam(value = "twoFactorEnabled", defaultValue = "false") boolean twoFactorEnabled,
                              RedirectAttributes redirect) {
        userService.updateRolesAndTwoFactor(id, roleIds != null ? roleIds : Set.of(), twoFactorEnabled);
        redirect.addFlashAttribute("message", "Roles and 2FA updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle-enabled")
    public String toggleEnabled(@PathVariable Long id, RedirectAttributes redirect) {
        User user = userService.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        userService.setEnabled(id, !user.getEnabled());
        redirect.addFlashAttribute("message", "User " + (user.getEnabled() ? "disabled" : "enabled") + ".");
        return "redirect:/admin/users";
    }
}
