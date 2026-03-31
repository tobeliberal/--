package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Product {
    private Integer productId;       // 商品ID，主键
    private String productName;      // 商品名称
    private Integer categoryId;      // 类别ID，外键
    private Integer supplierId;      // 供应商ID，外键
    private String rfidTag;          // RFID标签
    private Double price;            // 售价
    private Double cost;             // 成本价
    private String specification;    // 规格
    private String description;      // 描述
    private Integer status;          // 状态 0:下架 1:上架
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;         // 创建时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;         // 更新时间
    
    // 关联对象
    private Category category;       // 商品类别
    private Supplier supplier;       // 供应商
    private Integer stock;           // 当前库存（可从inventory表关联查询）
}