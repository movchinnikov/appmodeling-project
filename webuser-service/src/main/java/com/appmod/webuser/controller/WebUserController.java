package com.appmod.webuser.controller;

import com.appmod.webuser.entity.WebUser;
import com.appmod.webuser.entity.UserState;
import com.appmod.webuser.service.WebUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
@Tag(name = "WebUser API", description = "Management of web users")
public class WebUserController {

    private final WebUserService webUserService;
    private final com.appmod.webuser.security.JwtUtils jwtUtils;

    @GetMapping("/api")
    @ResponseBody
    @Operation(summary = "Get all users via REST API")
    public List<WebUser> getAllUsersApi() {
        return webUserService.getAllUsers();
    }

    @PostMapping("/api")
    @ResponseBody
    @Operation(summary = "Create a new user via REST API")
    public ResponseEntity<WebUser> createUserApi(@RequestBody WebUser user) {
        return webUserService.createUser(user)
                .map(ResponseEntity::ok)
                .getOrElseGet(e -> ResponseEntity.badRequest().build());
    }

    // Thymeleaf Views
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", webUserService.getAllUsers());
        return "user-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("user", new WebUser());
        return "user-add";
    }

    @PostMapping("/add")
    public String addUser(@ModelAttribute WebUser user) {
        user.setState(UserState.ACTIVE);
        webUserService.createUser(user);
        return "redirect:/login"; // Context-relative redirect
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "user-login";
    }

    @PostMapping("/login")
    public void login(@RequestParam String loginId, @RequestParam String password, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        // Simple simulation: just check if user exists
        boolean found = webUserService.getAllUsers().stream()
                .anyMatch(u -> u.getLoginId().equals(loginId));

        if (found) {
            String accessToken = jwtUtils.generateAccessToken(loginId);
            String refreshToken = jwtUtils.generateRefreshToken(loginId);

            // Access Token Cookie (Secure, HttpOnly)
            jakarta.servlet.http.Cookie accessCookie = new jakarta.servlet.http.Cookie("ACCESS-TOKEN", accessToken);
            accessCookie.setHttpOnly(true);
            accessCookie.setPath("/");
            accessCookie.setMaxAge(900); // 15 min
            response.addCookie(accessCookie);

            // Refresh Token Cookie (Secure, HttpOnly)
            jakarta.servlet.http.Cookie refreshCookie = new jakarta.servlet.http.Cookie("REFRESH-TOKEN", refreshToken);
            refreshCookie.setHttpOnly(true);
            refreshCookie.setPath("/");
            refreshCookie.setMaxAge(604800); // 7 days
            response.addCookie(refreshCookie);

            // LOGGED-IN Cookie (Non-HttpOnly for UI visibility)
            jakarta.servlet.http.Cookie loggedCookie = new jakarta.servlet.http.Cookie("LOGGED-IN", "true");
            loggedCookie.setHttpOnly(false);
            loggedCookie.setPath("/");
            loggedCookie.setMaxAge(604800);
            response.addCookie(loggedCookie);

            // USER-NAME Cookie (Non-HttpOnly for Welcome message)
            jakarta.servlet.http.Cookie nameCookie = new jakarta.servlet.http.Cookie("USER-NAME", loginId);
            nameCookie.setHttpOnly(false);
            nameCookie.setPath("/");
            nameCookie.setMaxAge(604800);
            response.addCookie(nameCookie);

            // Use direct redirect to avoid Spring's prefix-aware "redirect:..." logic
            response.sendRedirect("/shopping/products");
        } else {
            response.sendRedirect("/users/login?error");
        }
    }

    @GetMapping("/logout")
    public void logout(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        // Clear all cookies
        String[] cookiesToClear = {"ACCESS-TOKEN", "REFRESH-TOKEN", "LOGGED-IN", "USER-NAME", "CART-COUNT"};
        for (String cName : cookiesToClear) {
            jakarta.servlet.http.Cookie c = new jakarta.servlet.http.Cookie(cName, null);
            c.setHttpOnly(false);
            c.setPath("/");
            c.setMaxAge(0);
            response.addCookie(c);
        }
        response.sendRedirect("/users/login");
    }
}
