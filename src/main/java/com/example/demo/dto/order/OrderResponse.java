package com.example.demo.dto.order;

import java.math.BigDecimal;
import java.util.List;

public class OrderResponse {
    private Long id;
    private BigDecimal totalAmount;
    private List<OrderItemResponse> items;
    public OrderResponse() {}
    public OrderResponse(Long id, BigDecimal totalAmount, List<OrderItemResponse> items) {
        this.id = id; this.totalAmount = totalAmount; this.items = items;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }
}
