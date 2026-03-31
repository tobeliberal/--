package com.supermarket.vo;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;

/**
 * 库存更新请求对象
 */
@Data
public class UpdateInventoryRequest {
    @NotNull(message = "库存数量不能为空")
    @PositiveOrZero(message = "库存数量必须大于或等于0")
    private Integer quantity;        // 更新后的库存数量
    
    @PositiveOrZero(message = "最小库存阈值必须大于或等于0")
    private Integer minQuantity;     // 更新后的最小库存阈值（可选）
}