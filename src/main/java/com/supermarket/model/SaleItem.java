package com.supermarket.model;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 销售商品项实体类
 */
@Data
public class SaleItem {
    
    /**
     * 销售商品项ID
     */
    private Integer itemId;
    
    /**
     * 订单ID
     */
    private Integer orderId;
    
    /**
     * 商品ID
     */
    private Integer productId;
    
    /**
     * 销售数量
     */
    private Integer quantity;
    
    /**
     * 销售单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}