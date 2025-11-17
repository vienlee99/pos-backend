package com.example.demo.controller;

import com.example.demo.dto.order.OrderCreateRequest;
import com.example.demo.model.AppUser;
import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import com.example.demo.service.UserService; // service to get current user or register users
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderCreateRequest req) {
    	AppUser user = userService.getCurrentUser()
    			.orElseThrow(() -> new RuntimeException("User not authenticated"));
        Order order = orderService.createOrder(user, req.getItems());
        return ResponseEntity.ok(order);
    }
    
    @GetMapping
    public List<Order> list() {
        return orderService.listAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable Long id) {
        Order o = orderService.getById(id);
        return ResponseEntity.ok(o);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
