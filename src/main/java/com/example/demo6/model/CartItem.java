package com.example.demo6.model;

import lombok.Data;

@Data
public class CartItem {
    private Integer id;
    private String name;
    private String image;
    private double price;
    private int quantity; // Số lượng khách muốn mua
}