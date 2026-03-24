package com.example.demo6.repository;

import com.example.demo6.model.Product;

import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    Page<Product> findByNameContainingIgnoreCase(String name, org.springframework.data.domain.Pageable pageable);

    // 1. Chỉ lọc theo ID Danh mục
    Page<Product> findByCategoryId(int categoryId, org.springframework.data.domain.Pageable pageable);
    
    // 2. Vừa tìm theo Tên, vừa lọc theo ID Danh mục
    Page<Product> findByNameContainingIgnoreCaseAndCategoryId(String name, int categoryId, org.springframework.data.domain.Pageable pageable);
}