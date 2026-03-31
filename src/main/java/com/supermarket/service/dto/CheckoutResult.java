package com.supermarket.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 结账结果数据模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResult {
    
    /**
     * 订单ID
     */
    private String orderId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 支付状态
     */
    private String paymentStatus;
    
    /**
     * 订单状态
     */
    private Integer orderStatus;
    
    /**
     * 结账时间
     */
    private Date checkoutTime;
    
    /**
     * 销售商品列表
     */
    private List<SalesItemDto> items;
    
    /**
     * 消息
     */
    private String message;
    
    /**
     * 成功构造方法
     */
    public CheckoutResult(String orderId, BigDecimal totalAmount, String message) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.message = message;
        this.paymentStatus = "SUCCESS";
        this.orderStatus = 1;
        this.checkoutTime = new Date();
    }
}