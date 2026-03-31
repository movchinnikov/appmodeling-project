package com.appmod.customer.controller;

import com.appmod.customer.entity.Customer;
import com.appmod.customer.service.CustomerService;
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
@Tag(name = "Customer API", description = "Management of customer profiles")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/api")
    @ResponseBody
    @Operation(summary = "Get all customers via REST API")
    public List<Customer> getAllCustomersApi() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    @Operation(summary = "Get customer profile by ID")
    public ResponseEntity<Customer> getCustomerApi(@PathVariable String id) {
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/{id}")
    @ResponseBody
    @Operation(summary = "Update customer profile")
    public ResponseEntity<Customer> updateCustomerApi(@PathVariable String id, @RequestBody Customer customer) {
        customer.setId(id);
        return customerService.updateCustomer(customer)
                .map(ResponseEntity::ok)
                .getOrElse(ResponseEntity.badRequest().build());
    }

    // Thymeleaf Views
    @GetMapping
    public String listCustomers(java.security.Principal principal, Model model) {
        if (principal == null || !principal.getName().equals("admin")) {
            return "redirect:/shopping/products";
        }
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customer-list";
    }

    @GetMapping("/{id}")
    public String viewCustomer(@PathVariable String id, Model model) {
        customerService.getCustomerById(id).ifPresent(c -> model.addAttribute("customer", c));
        return "customer-detail";
    }
}
