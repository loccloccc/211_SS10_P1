package re.dgnl.it211_session10_bai01.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.dgnl.it211_session10_bai01.model.entity.CartItem;
import re.dgnl.it211_session10_bai01.repository.CartItemRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CartService {

    private final CartItemRepository cartItemRepository;

    public CartService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public CartItem addToCart(String userId, String productId, Integer quantity) {
        log.info("XỬ LÝ GIỎ HÀNG: Nhận yêu cầu thêm sản phẩm - User: {}, SP: {}, SL: {}", userId, productId, quantity);
        if (productId == null || productId.trim().isEmpty() || quantity <= 0) {
            log.warn("CẢNH BÁO BẢO MẬT: Phát hiện dữ liệu bất thường! User [{}] cố tình gửi productId rỗng hoặc số lượng âm ({}).", userId, quantity);
            throw new IllegalArgumentException("Dữ liệu sản phẩm hoặc số lượng không hợp lệ!");
        }

        Optional<CartItem> oldItemOpt = cartItemRepository.findByUserIdAndProductId(userId, productId);

        CartItem result;
        if (oldItemOpt.isPresent()) {
            CartItem oldItem = oldItemOpt.get();
            int currentQty = oldItem.getQuantity();
            oldItem.setQuantity(currentQty + quantity);
            result = cartItemRepository.save(oldItem);
            log.info("KẾT QUẢ: Cộng dồn số lượng thành công cho User: {}, SP: {} (Cũ: {} -> Mới: {})", userId, productId, currentQty, result.getQuantity());
        } else {
            CartItem newItem = CartItem.builder()
                    .userId(userId)
                    .productId(productId)
                    .quantity(quantity)
                    .build();
            result = cartItemRepository.save(newItem);
            log.info("KẾT QUẢ: Thêm mới sản phẩm vào giỏ thành công cho User: {}, SP: {}, SL: {}", userId, productId, quantity);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCartByUserId(String userId) {
        log.info("CRUD GIỎ HÀNG: Truy vấn toàn bộ sản phẩm của User: {}", userId);
        return cartItemRepository.findByUserId(userId);
    }

    @Transactional
    public CartItem updateCartQuantity(Long itemId, Integer newQuantity) {
        log.info("CRUD GIỎ HÀNG: Yêu cầu sửa số lượng bản ghi ID: {} thành SL mới: {}", itemId, newQuantity);

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> {
                    log.error("CRUD ERROR: Không tìm thấy bản ghi giỏ hàng với ID: {}", itemId);
                    return new IllegalArgumentException("Bản ghi giỏ hàng không tồn tại!");
                });

        if (newQuantity <= 0) {
            log.warn("CRUD WARN: Số lượng sửa bằng 0 hoặc âm ({}) đối với ID: {}. Tiến hành xóa bản ghi.", newQuantity, itemId);
            cartItemRepository.delete(item);
            return null;
        }

        item.setQuantity(newQuantity);
        log.info("CRUD: Cập nhật số lượng thành công cho bản ghi ID: {}", itemId);
        return cartItemRepository.save(item);
    }

    @Transactional
    public void deleteCartItem(Long itemId) {
        log.info("CRUD GIỎ HÀNG: Tiến hành xóa bản ghi ID: {} khỏi hệ thống", itemId);
        cartItemRepository.deleteById(itemId);
    }

    @Transactional
    public void clearCart(String userId) {
        log.info("CRUD GIỎ HÀNG: Tiến hành xóa sạch (Clear) toàn bộ giỏ hàng của User: {}", userId);
        cartItemRepository.deleteByUserId(userId);
    }
}