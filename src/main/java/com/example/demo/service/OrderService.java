package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    
    public List<Order> listAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
    }
    
    @Transactional
    public Order createOrder(AppUser user, java.util.List<com.example.demo.dto.order.OrderItemRequest> itemsReq) {
        Order order = new Order();
        order.setUser(user);

        // Build items and compute total
        BigDecimal total = BigDecimal.ZERO;

        for (com.example.demo.dto.order.OrderItemRequest req : itemsReq) {
            Product product = productRepository.findById(req.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + req.getProductId()));

            int qty = req.getQuantity();
            if (product.getStock() < qty) {
                throw new IllegalStateException("Not enough stock for product " + product.getId());
            }

            // deduct stock (in same transaction)
            product.setStock(product.getStock() - qty);
            productRepository.save(product);

            BigDecimal sub = product.getPrice().multiply(BigDecimal.valueOf(qty));
            total = total.add(sub);

            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .productPrice(product.getPrice())
                    .quantity(qty)
                    .subTotal(sub)
                    .build();

            order.getItems().add(oi);
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
    
    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new EntityNotFoundException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }
}
