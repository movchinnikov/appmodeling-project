package com.appmod.shopping.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WebUserClient {

    private final RestTemplate restTemplate;
    private static final String WEBUSER_SERVICE_URL = "http://webuser-service/users/api";

    public boolean isUserActive(String loginId) {
        try {
            // In a real scenario, we'd fetch the user and check their state.
            // For now, we just check if the user exists.
            restTemplate.getForObject(WEBUSER_SERVICE_URL + "/" + loginId, Object.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
