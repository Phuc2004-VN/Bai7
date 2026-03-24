package com.example.demo6.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double price; // Giá lúc mua
    
    private int quantity; // Số lượng mua

    // Món hàng này thuộc về Đơn hàng nào?
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    // Món hàng này là Sản phẩm gì?
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}