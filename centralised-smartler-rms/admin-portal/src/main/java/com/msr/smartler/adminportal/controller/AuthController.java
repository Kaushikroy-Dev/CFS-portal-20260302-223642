package com.msr.smartler.adminportal.controller;

import com.msr.smartler.adminportal.dto.OtpVerifyRequest;
import com.msr.smartler.adminportal.security.CustomUserDetails;
import com.msr.smartler.adminportal.security.SessionUserDetails;
import com.msr.smartler.adminportal.security.TwoFactorAuthenticationSuccessHandler;
import com.msr.smartler.adminportal.service.OtpService;
import com.msr.smartler.adminportal.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final OtpService otpService;
    private final UserService userService;
    private final SecurityContextRepository securityContextRepository;

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/favicon.ico")
    public ResponseEntity<Void> favicon() {
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        return "login";
    }

    @GetMapping("/otp/verify")
    public String otpVerifyPage(HttpSession session, Model model) {
        Long pendingUserId = (Long) session.getAttribute(TwoFactorAuthenticationSuccessHandler.PENDING_2FA_USER_ID);
        if (pendingUserId == null) {
            return "redirect:/login";
        }
        model.addAttribute("otpVerifyRequest", new OtpVerifyRequest());
        return "otp-verification";
    }

    @PostMapping("/otp/verify")
    public String verifyOtp(@Valid OtpVerifyRequest request, HttpServletRequest servletRequest,
            HttpServletResponse servletResponse, HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            Long pendingUserId = (Long) session.getAttribute(TwoFactorAuthenticationSuccessHandler.PENDING_2FA_USER_ID);
            if (pendingUserId == null) {
                redirectAttributes.addFlashAttribute("error", "Session expired. Please log in again.");
                return "redirect:/login";
            }
            if (!otpService.validateOtp(pendingUserId, request.getOtpCode())) {
                redirectAttributes.addFlashAttribute("error", "Invalid or expired OTP.");
                return "redirect:/otp/verify";
            }
            session.removeAttribute(TwoFactorAuthenticationSuccessHandler.PENDING_2FA_USER_ID);

            var user = userService.findByIdWithRolesAndPermissions(pendingUserId)
                    .orElseThrow(() -> new IllegalStateException("User not found after OTP validation"));
            var userDetails = new CustomUserDetails(user);
            // Use session-safe principal (no JPA entity) to avoid 500 on redirect
            var sessionPrincipal = new SessionUserDetails(
                    user.getId(),
                    user.getEmail(),
                    user.getPassword(),
                    userDetails.getAuthorities(),
                    Boolean.TRUE.equals(user.getEnabled()),
                    Boolean.TRUE.equals(user.getAccountNonLocked()));
            var auth = new UsernamePasswordAuthenticationToken(sessionPrincipal, null, sessionPrincipal.getAuthorities());

            // Create and persist the SecurityContext through the proper Spring Security
            // API.
            // This ensures SecurityContextHolderFilter can load it on subsequent requests.
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            // Save via repository (writes to session with the correct attribute key)
            securityContextRepository.saveContext(context, servletRequest, servletResponse);

            return "redirect:/dashboard";
        } catch (Exception e) {
            log.error("Error during OTP verification", e);
            throw e;
        }
    }

    @PostMapping("/otp/resend")
    public String resendOtp(HttpSession session, RedirectAttributes redirectAttributes) {
        Long pendingUserId = (Long) session.getAttribute(TwoFactorAuthenticationSuccessHandler.PENDING_2FA_USER_ID);
        if (pendingUserId == null) {
            redirectAttributes.addFlashAttribute("error", "Session expired. Please log in again.");
            return "redirect:/login";
        }
        otpService.resendOtp(pendingUserId);
        redirectAttributes.addFlashAttribute("message", "A new OTP has been sent to your email.");
        return "redirect:/otp/verify";
    }
}
