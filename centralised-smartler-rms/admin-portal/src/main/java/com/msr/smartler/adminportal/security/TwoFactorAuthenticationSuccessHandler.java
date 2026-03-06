package com.msr.smartler.adminportal.security;

import com.msr.smartler.adminportal.entity.User;
import com.msr.smartler.adminportal.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class TwoFactorAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final OtpService otpService;

    public static final String PENDING_2FA_USER_ID = "pending2FaUserId";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        HttpSession session = request.getSession(true);

        if (!Boolean.TRUE.equals(user.getTwoFactorEnabled())) {
            session.removeAttribute(PENDING_2FA_USER_ID);
            log.info("2FA disabled for user {}, completing login without OTP", user.getEmail());
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        log.info("Credentials valid for user {}, initiating 2FA", user.getEmail());

        otpService.createAndSendOtp(user);

        session.setAttribute(PENDING_2FA_USER_ID, user.getId());

        response.sendRedirect(request.getContextPath() + "/otp/verify");
    }
}
