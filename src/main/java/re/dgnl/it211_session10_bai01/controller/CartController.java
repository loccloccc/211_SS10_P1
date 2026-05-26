package re.dgnl.it211_session10_bai01.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import re.dgnl.it211_session10_bai01.model.dto.CartRequest;
import re.dgnl.it211_session10_bai01.model.entity.CartItem;
import re.dgnl.it211_session10_bai01.service.CartService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }


    @PostMapping("/add")
    public ResponseEntity<CartItem> addCart(@Valid @RequestBody CartRequest request) {
        CartItem item = cartService.addToCart(request.getUserId(), request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(item);
    }


    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            log.warn("API WARNING: Phát hiện request lấy giỏ hàng với userId rỗng!");
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }


    @PutMapping("/update/{itemId}")
    public ResponseEntity<CartItem> updateQuantity(@PathVariable Long itemId, @RequestParam Integer quantity) {
        CartItem updated = cartService.updateCartQuantity(itemId, quantity);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{itemId}")
    public ResponseEntity<String> deleteItem(@PathVariable Long itemId) {
        cartService.deleteCartItem(itemId);
        return ResponseEntity.ok("Xóa sản phẩm khỏi giỏ hàng thành công!");
    }

    
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<String> clearAll(@PathVariable String userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok("Đã xóa toàn bộ giỏ hàng của người dùng!");
    }
}