package com.msr.smartler.adminportal.config;

import com.msr.smartler.adminportal.security.CustomUserDetailsService;
import com.msr.smartler.adminportal.security.TwoFactorAuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

        private final CustomUserDetailsService userDetailsService;
        private final TwoFactorAuthenticationSuccessHandler successHandler;
        private final SecurityContextRepository securityContextRepository;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/login", "/otp/verify", "/otp/resend",
                                                                "/css/**", "/js/**", "/favicon.ico", "/error")
                                                .permitAll()
                                                .anyRequest().authenticated())
                                .csrf(csrf -> csrf
                                                .ignoringRequestMatchers("/config/smartler/save", "/api/**"))
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .permitAll()
                                                .usernameParameter("email")
                                                .passwordParameter("password")
                                                .successHandler(successHandler))
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout")
                                                .permitAll())
                                .sessionManagement(session -> session
                                                .sessionFixation().migrateSession())
                                .securityContext(sc -> {
                                    sc.securityContextRepository(securityContextRepository);
                                });

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}
