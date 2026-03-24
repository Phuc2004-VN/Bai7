package com.example.demo6.service;

import com.example.demo6.model.Order;
import com.example.demo6.model.OrderDetail;
import com.example.demo6.repository.OrderDetailRepository;
import com.example.demo6.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import com.example.demo6.model.CartItem;
import com.example.demo6.model.Product;
import com.example.demo6.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;

@Service
@SessionScope // Rất quan trọng: Giữ giỏ hàng sống trong suốt phiên làm việc của User
public class CartService {

    // Danh sách các món hàng đang có trong giỏ
    private List<CartItem> items = new ArrayList<>();

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    // Lấy danh sách giỏ hàng
    public List<CartItem> getItems() {
        return items;
    }

    // 1. Thêm sản phẩm vào giỏ
    public void addToCart(int productId) {
        // Kiểm tra xem sản phẩm này đã có trong giỏ chưa
        for (CartItem item : items) {
            if (item.getId() == productId) {
                // Nếu có rồi thì chỉ tăng số lượng lên 1
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }

        // Nếu chưa có, lấy từ Database lên và thêm vào giỏ
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            CartItem newItem = new CartItem();
            newItem.setId(product.getId());
            newItem.setName(product.getName());
            newItem.setImage(product.getImage());
            newItem.setPrice(product.getPrice());
            newItem.setQuantity(1); // Mặc định mua 1 cái
            items.add(newItem);
        }
    }

    // 2. Cập nhật số lượng
    public void updateQuantity(int productId, int quantity) {
        for (CartItem item : items) {
            if (item.getId() == productId) {
                item.setQuantity(quantity);
                break;
            }
        }
    }

    // 3. Xóa sản phẩm khỏi giỏ
    public void removeFromCart(int productId) {
        items.removeIf(item -> item.getId() == productId);
    }

    // 4. Xóa sạch giỏ hàng (Dùng khi đã thanh toán xong)
    public void clear() {
        items.clear();
    }

    // 5. Tính tổng tiền
    public double getTotal() {
        return items.stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
    }

    // 6. Xử lý đặt hàng (Checkout)
    @Transactional // Rất quan trọng: Đảm bảo nếu lỗi giữa chừng thì sẽ hủy toàn bộ, không bị lưu thiếu dữ liệu
    public void checkout() {
        if (items.isEmpty()) return; // Giỏ trống thì không làm gì cả

        // Bước 1: Tạo và lưu Đơn hàng (Order)
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(getTotal());
        order.setPaid(false); // Mặc định là chưa thanh toán
        
        orderRepository.save(order); // Lưu xuống DB để lấy mã ID của Đơn hàng

        // Bước 2: Lưu từng món hàng vào Chi tiết đơn hàng (OrderDetail)
        for (CartItem item : items) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order); // Món này thuộc về đơn hàng vừa tạo ở trên
            
            // Món này là Sản phẩm nào? (Chỉ cần tạo đối tượng chứa ID là đủ để JPA lưu khóa ngoại)
            Product product = new Product();
            product.setId(item.getId());
            detail.setProduct(product);
            
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            
            orderDetailRepository.save(detail); // Lưu chi tiết xuống DB
        }

        // Bước 3: Đặt hàng thành công thì xóa sạch giỏ hàng hiện tại
        clear();
    }
}