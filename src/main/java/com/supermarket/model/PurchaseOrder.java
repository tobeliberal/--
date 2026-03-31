package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class PurchaseOrder {
    private Integer purchaseId;      // 入库单ID，主键
    private String orderNumber;      // 订单编号
    private Integer supplierId;      // 供应商ID，外键
    private Integer userId;          // 操作人ID，外键
    private Integer totalQuantity;   // 总数量
    private Double totalAmount;      // 总金额
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;         // 创建时间
    
    // 关联对象
    private Supplier supplier;       // 供应商信息
    private User user;               // 操作人信息
    private List<PurchaseItem> items; // 入库明细列表
}