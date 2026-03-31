package com.supermarket.model;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 销售商品项实体类
 */
@Data
public class SalesItem {
    
    /**
     * 销售商品项ID
     */
    private String salesItemId;
    
    /**
     * 订单ID
     */
    private String orderId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品条码
     */
    private String barcode;
    
    /**
     * RFID标签
     */
    private String rfidTag;
    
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
    
    /**
     * 商品单位
     */
    private String unit;
    
    /**
     * 商品类别
     */
    private String categoryId;
    
    /**
     * 商品类别名称
     */
    private String categoryName;
    
    /**
     * 备注
     */
    private String remark;
}