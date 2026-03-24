package com.example.demo6.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "orders") // Đổi tên bảng thành orders để tránh lỗi cú pháp SQL
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime orderDate; // Ngày đặt hàng
    
    private boolean isPaid; // Trạng thái thanh toán
    
    private double totalAmount; // Tổng tiền

    // Liên kết với tài khoản người mua (Giả sử bạn đã có class Account từ bài demo5)
    // Nếu bạn không dùng Account, có thể tạm comment 2 dòng dưới này lại
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    // Một đơn hàng có nhiều chi tiết đơn hàng
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderDetail> orderDetails;
}