package com.msr.smartler.adminportal.security;

import com.msr.smartler.adminportal.entity.User;
import com.msr.smartler.adminportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailWithRolesAndPermissions(username)
                .orElseThrow(() -> {
                    log.warn("Login failed for unknown user: {}", username);
                    return new UsernameNotFoundException("User not found: " + username);
                });
        return new CustomUserDetails(user);
    }
}
