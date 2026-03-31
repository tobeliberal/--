package com.supermarket.model;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 销售订单实体类
 */
@Data
public class SalesOrder {
    
    /**
     * 订单ID
     */
    private Integer orderId;
    
    /**
     * 订单号
     */
    private String orderNumber;
    
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 支付方式：1-现金、2-支付宝、3-微信支付、4-银行卡
     */
    private Integer paymentMethod;
    
    /**
     * 支付状态：0-待支付、1-支付成功、2-支付失败
     */
    private Integer paymentStatus;
    
    /**
     * 订单创建时间
     */
    private Date createTime;
    
    /**
     * 销售商品列表
     */
    private List<SaleItem> saleItems;
}