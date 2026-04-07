package com.appmod.shopping.controller;

import com.appmod.shopping.service.ShoppingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
@Tag(name = "Shopping API", description = "Product browsing and cart management")
public class ShoppingController {

    private final ShoppingService shoppingService;

    @GetMapping("/products")
    public String listProducts(java.security.Principal principal, Model model) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        model.addAttribute("products", shoppingService.getAllProducts());
        shoppingService.getCart(loginId).onSuccess(cart -> model.addAttribute("cart", cart));
        return "product-list";
    }

    @GetMapping("/cart")
    public String viewCart(java.security.Principal principal, Model model) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        shoppingService.getCart(loginId).onSuccess(cart -> model.addAttribute("cart", cart));
        model.addAttribute("loginId", (principal != null) ? loginId : null);
        return "cart-view";
    }

    @PostMapping("/cart/add")
    public String addToCart(java.security.Principal principal, 
                           @RequestParam String productId, 
                           @RequestParam Integer quantity,
                           jakarta.servlet.http.HttpServletResponse response) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        shoppingService.addToCart(loginId, productId, quantity);
        
        // Synchronously fetch cart to ensure cookie is added BEFORE the redirect response is sent
        shoppingService.getCart(loginId).forEach(cart -> {
            int total = cart.getLineItems().stream().mapToInt(com.appmod.shopping.entity.LineItem::getQuantity).sum();
            jakarta.servlet.http.Cookie countCookie = new jakarta.servlet.http.Cookie("CART-COUNT", String.valueOf(total));
            countCookie.setHttpOnly(false);
            countCookie.setPath("/");
            countCookie.setMaxAge(604800);
            response.addCookie(countCookie);
        });

        return "redirect:/products";
    }

    @PostMapping("/cart/update")
    public String updateCart(java.security.Principal principal, 
                           @RequestParam String productId, 
                           @RequestParam Integer quantity,
                           jakarta.servlet.http.HttpServletResponse response) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        shoppingService.updateCartItem(loginId, productId, quantity);
        
        shoppingService.getCart(loginId).forEach(cart -> {
            int total = cart.getLineItems().stream().mapToInt(com.appmod.shopping.entity.LineItem::getQuantity).sum();
            jakarta.servlet.http.Cookie countCookie = new jakarta.servlet.http.Cookie("CART-COUNT", String.valueOf(total));
            countCookie.setHttpOnly(false); countCookie.setPath("/"); countCookie.setMaxAge(604800); response.addCookie(countCookie);
        });

        return "redirect:/cart";
    }

    private void updateCartCookie(String loginId, jakarta.servlet.http.HttpServletResponse response) {
        shoppingService.getCart(loginId).forEach(cart -> {
            int total = cart.getLineItems().stream().mapToInt(com.appmod.shopping.entity.LineItem::getQuantity).sum();
            jakarta.servlet.http.Cookie countCookie = new jakarta.servlet.http.Cookie("CART-COUNT", String.valueOf(total));
            countCookie.setHttpOnly(false); countCookie.setPath("/"); countCookie.setMaxAge(604800); response.addCookie(countCookie);
        });
    }

    @PostMapping("/api/cart/update")
    @ResponseBody
    public org.springframework.http.ResponseEntity<Void> apiUpdateCart(java.security.Principal principal, 
                           @RequestParam String productId, 
                           @RequestParam Integer quantity,
                           jakarta.servlet.http.HttpServletResponse response) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        shoppingService.updateCartItem(loginId, productId, quantity);
        updateCartCookie(loginId, response);
        return org.springframework.http.ResponseEntity.ok().build();
    }

    @PostMapping("/cart/checkout")
    public void checkout(java.security.Principal principal, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        String loginId = (principal != null) ? principal.getName() : "guest";
        String orderNumber = shoppingService.checkout(loginId).getOrElseThrow(() -> new RuntimeException("Checkout failed"));
        
        jakarta.servlet.http.Cookie countCookie = new jakarta.servlet.http.Cookie("CART-COUNT", "0");
        countCookie.setHttpOnly(false); countCookie.setPath("/"); response.addCookie(countCookie);
        
        response.sendRedirect("/orders/" + orderNumber + "/pay");
    }
}
