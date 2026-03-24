package com.example.demo6.controller;

import jakarta.validation.Valid;
import com.example.demo6.model.Product;
import com.example.demo6.service.CategoryService;
import com.example.demo6.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.Page;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    // Hiển thị danh sách, tìm kiếm, lọc, sắp xếp (Có phân trang)
    @GetMapping
    public String listProducts(Model model, 
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "categoryId", required = false) Integer categoryId,
                               @RequestParam(value = "sortBy", required = false) String sortBy) {
        
        int pageSize = 5; // Bạn có thể tăng lên 10 hoặc 20 tùy ý
        
        // Gọi Service tổng hợp
        Page<Product> productPage = productService.getFilteredProducts(keyword, categoryId, sortBy, page, pageSize);
        
        // Đẩy dữ liệu lên View
        model.addAttribute("products", productPage);
        model.addAttribute("categories", categoryService.getAllCategories()); // Lấy danh sách danh mục cho Dropdown
        
        // Giữ lại trạng thái của các bộ lọc trên giao diện
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sortBy", sortBy);
        
        return "product/list"; 
    }

    // public String listProducts(Model model, @RequestParam(name = "keyword", required = false) String keyword) {
    //     List<Product> productList;
        
    //     // Nếu có từ khóa tìm kiếm thì gọi hàm search, ngược lại lấy tất cả
    //     if (keyword != null && !keyword.trim().isEmpty()) {
    //         productList = productService.searchProducts(keyword);
    //         model.addAttribute("keyword", keyword); // Giữ lại từ khóa trên ô tìm kiếm
    //     } else {
    //         productList = productService.getAllProducts();
    //     }
        
    //     model.addAttribute("products", productList);
    //     return "product/list"; 
    // }


    // Hiển thị form thêm sản phẩm
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/add"; // Trỏ đến file add.html trong templates/product
    }

    // Lưu sản phẩm (Có kiểm tra lỗi Validation)
    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product, 
                              BindingResult result, 
                              Model model) {
        
        // 1. Nếu nhập thiếu hoặc sai quy tắc (Có lỗi)
        if (result.hasErrors()) {
            // Bắt buộc phải load lại danh sách Category, nếu không dropdown sẽ bị trống và báo lỗi
            model.addAttribute("categories", categoryService.getAllCategories());
            
            // Kiểm tra xem người dùng đang ở form Add hay form Edit để trả về cho đúng
            if (product.getId() > 0) {
                return "product/edit"; // Nếu có ID tức là đang sửa
            } else {
                return "product/add";  // Nếu không có ID tức là đang thêm mới
            }
        }
        
        // 2. Nếu dữ liệu chuẩn xác -> Lưu vào Database
        productService.saveProduct(product);
        return "redirect:/products";
    }

    // Hiển thị form sửa sản phẩm
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model) {
        Product product = productService.getProductById(id);
        if (product != null) {
            model.addAttribute("product", product);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "product/edit"; // Tự tạo file edit.html tương tự add.html
        }
        return "redirect:/products";
    }

    // Xóa sản phẩm
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") int id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }
}