package com.supermarket.service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 结账请求数据模型
 */
@Data
public class CheckoutRequest {
    
    /**
     * 销售商品列表
     */
    private List<SalesItemDto> items;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 支付方式：cash(现金)、alipay(支付宝)、wechat(微信支付)、card(银行卡)
     */
    private String paymentMethod;
    
    /**
     * 支付信息（根据支付方式不同而不同）
     */
    private Map<String, Object> paymentInfo;
    
    /**
     * 收银员ID
     */
    private String cashierId;
    
    /**
     * 收银终端ID
     */
    private String terminalId;
}