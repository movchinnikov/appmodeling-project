package com.appmod.webuser.service;

import com.appmod.webuser.entity.UserState;
import com.appmod.webuser.entity.WebUser;
import com.appmod.webuser.repository.WebUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final WebUserRepository webUserRepository;
    private final UnitOfWork unitOfWork;

    @Override
    public void run(String... args) throws Exception {
        unitOfWork.execute(() -> {
            WebUser admin = webUserRepository.findById("admin").orElse(null);
            if (admin == null) {
                webUserRepository.save(WebUser.builder()
                        .loginId("admin")
                        .password("password")
                        .email("admin@example.com")
                        .state(UserState.ACTIVE)
                        .build());
            } else if (admin.getEmail() == null) {
                admin.setEmail("admin@example.com");
                webUserRepository.save(admin);
            }
        });
    }
}
