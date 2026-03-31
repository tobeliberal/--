package com.supermarket.vo;

import lombok.Data;

/**
 * 库存预警展示对象
 */
@Data
public class InventoryAlertVO {
    private Integer inventoryId;     // 库存ID
    private Integer productId;       // 商品ID
    private String productName;      // 商品名称
    private String productCode;      // 商品编码
    private Integer currentQuantity; // 当前库存数量
    private Integer minQuantity;     // 最小库存阈值
    private Integer shortage;        // 缺货数量（最小阈值 - 当前库存）
    private String alertLevel;       // 预警级别（紧急、警告、提示）
}