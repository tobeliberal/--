package com.supermarket.service.dto;

import lombok.Data;
import java.util.Map;

/**
 * 快速结账请求数据模型
 */
@Data
public class QuickCheckoutRequest {
    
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
    
    /**
     * 是否使用RFID快速扫描
     */
    private Boolean useRfidScan = true;
}