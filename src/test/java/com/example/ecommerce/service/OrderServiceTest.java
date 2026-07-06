package com.example.ecommerce.service;

import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CartService cartService;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("khach1");

        product = new Product();
        product.setId(10L);
        product.setName("iPhone 15");
        product.setPrice(new BigDecimal("1000.00"));
        product.setStock(5);

        cartItem = new CartItem();
        cartItem.setId(100L);
        cartItem.setUser(user);
        cartItem.setProduct(product);

        when(cartService.currentUser()).thenReturn(user);
    }

    @Test
    void checkout_thanhCong_phaiTruKhoVaXoaGio() {
        cartItem.setQuantity(2);   // mua 2, kho co 5 -> du hang
        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of(cartItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.checkout();

        assertEquals(3, product.getStock());                          // kho 5 - 2 = 3
        assertEquals(new BigDecimal("2000.00"), order.getTotal());    // 1000 x 2
        assertEquals(1, order.getItems().size());
        assertEquals("iPhone 15", order.getItems().get(0).getProductName());  // da "chup anh" ten
        verify(cartItemRepository).deleteByUserId(1L);                 // gio phai duoc xoa
    }

    @Test
    void checkout_khiKhongDuTonKho_phaiNemLoiVaKhongTaoDon() {
        cartItem.setQuantity(10);   // mua 10 nhung kho chi co 5
        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of(cartItem));

        assertThrows(BadRequestException.class, () -> orderService.checkout());

        // KHONG duoc tao don, KHONG duoc xoa gio khi loi
        verify(orderRepository, never()).save(any());
        verify(cartItemRepository, never()).deleteByUserId(any());
    }

    @Test
    void checkout_gioTrong_phaiNemLoi() {
        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of());

        assertThrows(BadRequestException.class, () -> orderService.checkout());
    }
}
