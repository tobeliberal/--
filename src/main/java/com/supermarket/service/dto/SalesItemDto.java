package com.supermarket.service.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 销售商品项数据传输对象
 */
@Data
public class SalesItemDto {
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 销售数量
     */
    private Integer quantity;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 小计金额
     */
    private BigDecimal subtotal;
    
    /**
     * 商品条码
     */
    private String barcode;
    
    /**
     * RFID标签
     */
    private String rfidTag;
}