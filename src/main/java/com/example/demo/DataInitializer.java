package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository userRepository;
    private final TradeOrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository userRepository,
                           TradeOrderRepository orderRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            AppUser client = userRepository.save(new AppUser("client", "client@amgtrade.ru", passwordEncoder.encode("password"), "CLIENT"));
            userRepository.save(new AppUser("analyst", "analyst@amgtrade.ru", passwordEncoder.encode("password"), "ANALYST"));
            AppUser admin = userRepository.save(new AppUser("admin", "admin@amgtrade.ru", passwordEncoder.encode("password"), "ADMIN"));

            if (orderRepository.count() == 0) {
                orderRepository.save(new TradeOrder("SBER", "Покупка", "Акции", 10, 285.50, "Высокий", "2026-12-31", "Лимитная заявка на просадке", client));
                orderRepository.save(new TradeOrder("OFZ-26238", "Покупка", "Облигации", 5, 590.00, "Обычный", "2026-12-20", "Долгосрочный портфель", admin));
            }
        }
    }
}