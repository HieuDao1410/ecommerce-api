package com.example.ecommerce.service;

import com.example.ecommerce.dto.CartItemRequest;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Lay user dang dang nhap tu SecurityContext
    User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay user"));
    }

    public List<CartItem> getMyCart() {
        return cartItemRepository.findByUserId(currentUser().getId());
    }

    // Them vao gio: neu san pham da co trong gio thi CONG DON so luong
    public CartItem addToCart(CartItemRequest req) {
        User user = currentUser();
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay san pham id = " + req.getProductId()));

        if (product.getStock() < req.getQuantity()) {
            throw new BadRequestException("San pham '" + product.getName() + "' chi con " + product.getStock() + " trong kho");
        }

        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });
        item.setQuantity(item.getQuantity() + req.getQuantity());
        return cartItemRepository.save(item);
    }

    // Doi so luong 1 dong trong gio (phai la gio CUA MINH)
    public CartItem updateQuantity(Long itemId, int quantity) {
        if (quantity < 1) throw new BadRequestException("So luong phai it nhat la 1");
        CartItem item = getOwnedItem(itemId);
        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    public void removeItem(Long itemId) {
        cartItemRepository.delete(getOwnedItem(itemId));
    }

    // Kiem tra dong gio hang thuoc ve nguoi dang dang nhap
    private CartItem getOwnedItem(Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay dong gio hang id = " + itemId));
        if (!item.getUser().getId().equals(currentUser().getId())) {
            throw new ResourceNotFoundException("Khong tim thay dong gio hang id = " + itemId);
        }
        return item;
    }
}
