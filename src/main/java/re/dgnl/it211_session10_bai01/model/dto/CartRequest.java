package re.dgnl.it211_session10_bai01.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartRequest {
    @NotBlank(message = "Mã người dùng (userId) không được để trống")
    private String userId;

    @NotBlank(message = "Mã sản phẩm (productId) không được để trống")
    private String productId;

    @NotNull(message = "Số lượng sản phẩm không được để trống")
    @Min(value = 1, message = "Số lượng sản phẩm thêm vào giỏ hàng phải từ 1 trở lên")
    private Integer quantity;
}