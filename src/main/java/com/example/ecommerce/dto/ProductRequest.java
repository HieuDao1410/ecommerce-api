package com.example.ecommerce.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// Khuon du lieu client gui khi tao/sua san pham
// Client chi gui categoryId (so), server tu tra ra Category tuong ung
public class ProductRequest {

    @NotBlank(message = "Ten san pham khong duoc de trong")
    private String name;

    @Size(max = 2000, message = "Mo ta toi da 2000 ky tu")
    private String description;

    @NotNull(message = "Gia khong duoc de trong")
    @DecimalMin(value = "0.0", inclusive = false, message = "Gia phai lon hon 0")
    private BigDecimal price;

    @NotNull(message = "Ton kho khong duoc de trong")
    @Min(value = 0, message = "Ton kho khong duoc am")
    private Integer stock;

    @NotNull(message = "categoryId khong duoc de trong")
    private Long categoryId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
