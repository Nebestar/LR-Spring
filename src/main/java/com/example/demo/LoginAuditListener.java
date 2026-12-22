package com.example.demo;

import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
public class LoginAuditListener implements ApplicationListener<AuthenticationSuccessEvent> {
    private final AppUserRepository userRepository;
    private final LoginHistoryRepository loginHistoryRepository;

    public LoginAuditListener(AppUserRepository userRepository, LoginHistoryRepository loginHistoryRepository) {
        this.userRepository = userRepository;
        this.loginHistoryRepository = loginHistoryRepository;
    }

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        String ip = "127.0.0.1";
        if (event.getAuthentication().getDetails() instanceof WebAuthenticationDetails details) {
            ip = details.getRemoteAddress();
        }
        String finalIp = ip;
        userRepository.findByUsername(username)
                .ifPresent(user -> loginHistoryRepository.save(new LoginHistory(user, finalIp)));
    }
}