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

    // POST: http://localhost:8080/api/cart/add
    @PostMapping("/add")
    public ResponseEntity<CartItem> addCart(@Valid @RequestBody CartRequest request) {
        CartItem item = cartService.addToCart(request.getUserId(), request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(item);
    }

    // GET: http://localhost:8080/api/cart/U01
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            log.warn("API WARNING: Phát hiện request lấy giỏ hàng với userId rỗng!");
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(cartService.getCartByUserId(userId));
    }

    // PUT: http://localhost:8080/api/cart/update/1?quantity=5 (CRUD - Sửa số lượng)
    @PutMapping("/update/{itemId}")
    public ResponseEntity<CartItem> updateQuantity(@PathVariable Long itemId, @RequestParam Integer quantity) {
        CartItem updated = cartService.updateCartQuantity(itemId, quantity);
        return ResponseEntity.ok(updated);
    }

    // DELETE: http://localhost:8080/api/cart/delete/1 (CRUD - Xóa 1 dòng sản phẩm)
    @DeleteMapping("/delete/{itemId}")
    public ResponseEntity<String> deleteItem(@PathVariable Long itemId) {
        cartService.deleteCartItem(itemId);
        return ResponseEntity.ok("Xóa sản phẩm khỏi giỏ hàng thành công!");
    }

    // DELETE: http://localhost:8080/api/cart/clear/U01 (CRUD - Xóa sạch giỏ hàng)
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<String> clearAll(@PathVariable String userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok("Đã xóa toàn bộ giỏ hàng của người dùng!");
    }
}