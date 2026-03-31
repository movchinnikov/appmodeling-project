package com.appmod.webuser.service;

import com.appmod.webuser.entity.Outbox;
import com.appmod.webuser.entity.WebUser;
import com.appmod.webuser.repository.OutboxRepository;
import com.appmod.webuser.repository.WebUserRepository;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WebUserService {

    private final WebUserRepository webUserRepository;
    private final OutboxRepository outboxRepository;
    private final UnitOfWork unitOfWork;

    public Try<WebUser> createUser(WebUser user) {
        return Try.of(() -> unitOfWork.execute(() -> {
            webUserRepository.save(user);

            Outbox outbox = Outbox.builder()
                    .aggregateId(user.getLoginId())
                    .aggregateType("WebUser")
                    .eventType("UserCreated")
                    .payload(String.format("{\"loginId\":\"%s\"}", user.getLoginId()))
                    .createdAt(LocalDateTime.now())
                    .build();
            outboxRepository.save(outbox);

            return user;
        }));
    }

    public List<WebUser> getAllUsers() {
        return webUserRepository.findAll();
    }
}
