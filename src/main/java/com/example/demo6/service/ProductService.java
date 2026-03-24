package com.example.demo6.service;

import com.example.demo6.model.Product;
import com.example.demo6.repository.CategoryRepository;
import com.example.demo6.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(int id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(int id) {
        productRepository.deleteById(id);
    }

    // Hàm xử lý "Tất cả trong một": Tìm kiếm, Lọc danh mục, Sắp xếp, Phân trang
    public Page<Product> getFilteredProducts(String keyword, Integer categoryId, String sortBy, int page, int pageSize) {
        // 1. Xử lý logic Sắp xếp (Sort)
        Sort sort = Sort.unsorted(); // Mặc định là không sắp xếp
        if ("price_asc".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "price"); // Giá tăng dần
        } else if ("price_desc".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "price"); // Giá giảm dần
        }
        
        // 2. Gắn Sort vào Pageable
        Pageable pageable = PageRequest.of(page, pageSize, sort);

        // 3. Xử lý logic Lọc & Tìm kiếm
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null;

        if (hasKeyword && hasCategory) {
            return productRepository.findByNameContainingIgnoreCaseAndCategoryId(keyword, categoryId, pageable);
        } else if (hasKeyword) {
            return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (hasCategory) {
            return productRepository.findByCategoryId(categoryId, pageable);
        } else {
            return productRepository.findAll(pageable); // Lấy tất cả nếu không có bộ lọc nào
        }
    }
}