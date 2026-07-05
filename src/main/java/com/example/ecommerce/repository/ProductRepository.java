package com.example.ecommerce.repository;

import com.example.ecommerce.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // PHAN TRANG: Pageable = "cho toi trang so X, moi trang Y san pham"
    // Page<Product> = ket qua kem thong tin tong so trang, tong so san pham

    // Tim theo ten (chua chuoi, khong phan biet hoa thuong) + phan trang
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Loc theo danh muc + phan trang
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // Vua tim ten vua loc danh muc
    Page<Product> findByNameContainingIgnoreCaseAndCategoryId(String name, Long categoryId, Pageable pageable);
}
