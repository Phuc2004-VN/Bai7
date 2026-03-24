package com.example.demo6.controller;

import com.example.demo6.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // 1. Hiển thị trang giỏ hàng
    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("total", cartService.getTotal());
        return "cart/list"; // Trả về file giao diện giỏ hàng
    }

    // 2. Thêm sản phẩm vào giỏ
    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable("id") int id) {
        cartService.addToCart(id);
        return "redirect:/cart"; // Thêm xong chuyển thẳng tới giỏ hàng để xem
    }

    // 3. Cập nhật số lượng sản phẩm
    @PostMapping("/update")
    public String updateQuantity(@RequestParam("productId") int productId, @RequestParam("quantity") int quantity) {
        cartService.updateQuantity(productId, quantity);
        return "redirect:/cart";
    }

    // 4. Xóa một sản phẩm khỏi giỏ
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") int id) {
        cartService.removeFromCart(id);
        return "redirect:/cart";
    }

    // 5. Xóa sạch toàn bộ giỏ hàng
    @GetMapping("/clear")
    public String clearCart() {
        cartService.clear();
        return "redirect:/cart";
    }

    // 6. Xử lý nút Đặt hàng (Checkout)
    @PostMapping("/checkout")
    public String checkout() {
        cartService.checkout();
        return "redirect:/cart/success"; // Đặt xong chuyển hướng sang trang báo thành công
    }

    // 7. Trang thông báo Đặt hàng thành công
    @GetMapping("/success")
    public String checkoutSuccess() {
        return "cart/success"; // Trả về file success.html
    }
}