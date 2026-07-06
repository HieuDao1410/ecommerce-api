package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CartItemRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Tat ca API gio hang deu can dang nhap (USER hoac ADMIN deu duoc)
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // GET /api/cart -> xem gio hang cua toi
    @GetMapping
    public List<CartItem> getMyCart() {
        return cartService.getMyCart();
    }

    // POST /api/cart -> them san pham vao gio {productId, quantity}
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartItem addToCart(@Valid @RequestBody CartItemRequest request) {
        return cartService.addToCart(request);
    }

    // PUT /api/cart/5 -> doi so luong dong gio hang id=5 {"quantity": 3}
    @PutMapping("/{itemId}")
    public CartItem updateQuantity(@PathVariable Long itemId, @RequestBody Map<String, Integer> body) {
        Integer quantity = body.get("quantity");
        if (quantity == null) quantity = 0;   // se bi service chan voi thong bao ro rang
        return cartService.updateQuantity(itemId, quantity);
    }

    // DELETE /api/cart/5 -> bo dong gio hang id=5
    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable Long itemId) {
        cartService.removeItem(itemId);
    }
}
