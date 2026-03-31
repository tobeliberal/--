package com.supermarket.vo;

import lombok.Data;
import java.util.Date;

/**
 * 库存展示对象
 */
@Data
public class InventoryVO {
    private Integer inventoryId;     // 库存ID
    private Integer productId;       // 商品ID
    private String productName;      // 商品名称
    private String productCode;      // 商品编码
    private String categoryName;     // 商品分类
    private Integer quantity;        // 当前库存数量
    private Integer minQuantity;     // 最小库存阈值
    private Boolean isLowStock;      // 是否低库存
    private Date updateTime;         // 更新时间
}