package com.example.ecommerce.service;

import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        ProductRepository productRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    /**
     * DAT HANG TU GIO — method quan trong nhat project.
     *
     * @Transactional = "TAT CA HOAC KHONG GI CA":
     * Ben trong method nay co nhieu thao tac DB (tru kho nhieu san pham, tao don, xoa gio).
     * Neu BAT KY buoc nao nem exception (vd: san pham thu 2 het hang),
     * Spring se ROLLBACK — hoan tac het moi thay doi truoc do,
     * nhu chua co gi xay ra. Khong bao gio co chuyen kho bi tru ma don khong tao.
     */
    @Transactional
    public Order checkout() {
        User user = cartService.currentUser();
        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Gio hang dang trong, khong the dat hang");
        }

        Order order = new Order();
        order.setUser(user);
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            // 1. Kiem tra ton kho - neu thieu thi nem loi -> TOAN BO transaction rollback
            if (product.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException("San pham '" + product.getName()
                        + "' chi con " + product.getStock() + " (ban dat " + cartItem.getQuantity() + ")");
            }

            // 2. Tru kho
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            // 3. Tao dong don hang - "CHUP ANH" ten + gia tai thoi diem mua
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());          // gia luc mua
            orderItem.setQuantity(cartItem.getQuantity());
            order.addItem(orderItem);

            // 4. Cong tien: gia x so luong (BigDecimal phai dung .multiply/.add)
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotal(total);
        Order saved = orderRepository.save(order);   // cascade tu luu het OrderItem

        // 5. Dat xong thi xoa sach gio hang
        cartItemRepository.deleteByUserId(user.getId());

        return saved;
    }

    // Danh sach don hang cua toi
    public List<Order> getMyOrders() {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(cartService.currentUser().getId());
    }

    // Xem 1 don - phai la don CUA MINH
    public Order getById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay don hang id = " + id));
        if (!order.getUser().getId().equals(cartService.currentUser().getId())) {
            throw new ResourceNotFoundException("Khong tim thay don hang id = " + id);
        }
        return order;
    }
}
