package com.appmod.customer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.function.Supplier;

@Service
public class UnitOfWork {

    @Transactional
    public <T> T execute(Supplier<T> action) {
        return action.get();
    }

    @Transactional
    public void execute(Runnable action) {
        action.run();
    }
}
