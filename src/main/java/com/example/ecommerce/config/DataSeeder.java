package com.example.ecommerce.config;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Chỉ thêm dữ liệu nếu DB chưa có danh mục nào
        if (categoryRepository.count() == 0) {

            // 1. Tạo danh mục
            Category phoneCat = new Category(); phoneCat.setName("Điện thoại");
            Category laptopCat = new Category(); laptopCat.setName("Laptop & Mac");
            Category audioCat = new Category(); audioCat.setName("Âm thanh");
            Category accCat = new Category(); accCat.setName("Phụ kiện");

            categoryRepository.saveAll(Arrays.asList(phoneCat, laptopCat, audioCat, accCat));

            // 2. Tạo sản phẩm
            Product p1 = new Product();
            p1.setName("iPhone 15 Pro Max 256GB");
            p1.setPrice(new BigDecimal("29990000"));
            p1.setStock(50);
            p1.setDescription("Màn hình 6.7 inch, chip Apple A17 Pro mạnh mẽ. Khung titan siêu nhẹ và bền bỉ. Camera zoom quang học 5x sắc nét.");
            p1.setCategory(phoneCat);

            Product p2 = new Product();
            p2.setName("Samsung Galaxy S24 Ultra");
            p2.setPrice(new BigDecimal("31990000"));
            p2.setStock(30);
            p2.setDescription("Tích hợp Galaxy AI thông minh. Bút S-Pen tiện lợi. Khung viền Titanium cao cấp cùng hệ thống camera 200MP xuất sắc.");
            p2.setCategory(phoneCat);

            Product p3 = new Product();
            p3.setName("MacBook Air M3 2024 13-inch");
            p3.setPrice(new BigDecimal("27990000"));
            p3.setStock(20);
            p3.setDescription("Chip M3 thế hệ mới mang lại hiệu năng vượt trội. Thiết kế siêu mỏng nhẹ, thời lượng pin lên đến 18 giờ liên tục.");
            p3.setCategory(laptopCat);

            Product p4 = new Product();
            p4.setName("Laptop ASUS ROG Strix G15");
            p4.setPrice(new BigDecimal("25490000"));
            p4.setStock(15);
            p4.setDescription("Laptop Gaming chuẩn eSports. Card đồ họa RTX 4050, màn hình 144Hz siêu mượt mà. Hệ thống tản nhiệt thông minh.");
            p4.setCategory(laptopCat);

            Product p5 = new Product();
            p5.setName("Tai nghe AirPods Pro Gen 2");
            p5.setPrice(new BigDecimal("5990000"));
            p5.setStock(100);
            p5.setDescription("Chống ồn chủ động (ANC) tốt gấp 2 lần. Âm thanh không gian cá nhân hóa. Hộp sạc tích hợp loa và chip U1 tìm kiếm chính xác.");
            p5.setCategory(audioCat);

            Product p6 = new Product();
            p6.setName("Loa Bluetooth Marshall Acton III");
            p6.setPrice(new BigDecimal("6990000"));
            p6.setStock(5);
            p6.setDescription("Thiết kế vintage sang trọng. m thanh stereo rộng hơn thế hệ trước. Hỗ trợ Bluetooth 5.2 kết nối siêu ổn định.");
            p6.setCategory(audioCat);

            Product p7 = new Product();
            p7.setName("Sạc dự phòng Anker PowerCore 20000mAh");
            p7.setPrice(new BigDecimal("1250000"));
            p7.setStock(200);
            p7.setDescription("Dung lượng khủng 20000mAh. Hỗ trợ sạc nhanh 20W PD. Thiết kế mỏng nhẹ, an toàn tuyệt đối với công nghệ MultiProtect.");
            p7.setCategory(accCat);

            Product p8 = new Product();
            p8.setName("Chuột không dây Logitech MX Master 3S");
            p8.setPrice(new BigDecimal("2450000"));
            p8.setStock(0); // Test sản phẩm hết hàng
            p8.setDescription("Cảm biến 8K DPI track trên mọi mặt phẳng (kể cả kính). Cú click êm ái, cuộn từ tính MagSpeed siêu nhanh.");
            p8.setCategory(accCat);

            productRepository.saveAll(Arrays.asList(p1, p2, p3, p4, p5, p6, p7, p8));

            System.out.println("====== DỮ LIỆU MẪU ĐÃ ĐƯỢC TẠO THÀNH CÔNG ======");
        }
    }
}