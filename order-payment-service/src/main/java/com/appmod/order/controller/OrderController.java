package com.appmod.order.controller;

import com.appmod.order.entity.Order;
import com.appmod.order.entity.Payment;
import com.appmod.order.service.OrderService;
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
@Tag(name = "Order & Payment API", description = "Management of orders and payments")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/api")
    @ResponseBody
    @Operation(summary = "Get all orders via REST API")
    public List<Order> getAllOrdersApi() {
        return orderService.getAllOrders();
    }

    @PostMapping("/api")
    @ResponseBody
    @Operation(summary = "Place a new order via REST API")
    public ResponseEntity<Order> placeOrderApi(@RequestBody Order order) {
        return orderService.placeOrder(order)
                .map(ResponseEntity::ok)
                .getOrElse(ResponseEntity.badRequest().build());
    }

    @PostMapping("/api/{orderNumber}/pay")
    @ResponseBody
    @Operation(summary = "Process payment for an order")
    public ResponseEntity<Payment> payOrderApi(@PathVariable String orderNumber, @RequestParam String details) {
        return orderService.processPayment(orderNumber, details)
                .map(ResponseEntity::ok)
                .getOrElse(ResponseEntity.badRequest().build());
    }

    // Thymeleaf Views
    @GetMapping
    public String listOrders(java.security.Principal principal, Model model) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        // Filter by user unless admin
        List<Order> orders = loginId.equals("admin") ? 
                             orderService.getAllOrders() : 
                             orderService.getOrdersByAccount(loginId);
        model.addAttribute("orders", orders);
        return "order-list";
    }

    @GetMapping("/{orderNumber}/pay")
    public String showPayForm(@PathVariable String orderNumber, java.security.Principal principal, Model model) {
        String loginId = (principal != null) ? principal.getName() : "guest";
        model.addAttribute("orderNumber", orderNumber);
        model.addAttribute("loginId", loginId);
        return "order-pay";
    }

    @PostMapping("/{orderNumber}/pay")
    public String processPay(@PathVariable String orderNumber, @RequestParam String details) {
        orderService.processPayment(orderNumber, details);
        return "redirect:/";
    }
}
