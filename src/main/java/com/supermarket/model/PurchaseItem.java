package com.supermarket.model;

import lombok.Data;

@Data
public class PurchaseItem {
    private Integer itemId;          // 明细ID，主键
    private Integer purchaseId;      // 入库单ID，外键
    private Integer productId;       // 商品ID，外键
    private Integer quantity;        // 入库数量
    private Double unitCost;         // 单价
    private Double subtotal;         // 小计金额
    
    // 关联对象
    private Product product;         // 商品信息
}