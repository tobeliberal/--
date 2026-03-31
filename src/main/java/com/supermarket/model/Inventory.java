package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Inventory {
    private Integer inventoryId;     // 库存ID，主键
    private Integer productId;       // 商品ID，外键
    private Integer quantity;        // 当前库存数量
    private Integer minQuantity;     // 最小库存阈值
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;         // 更新时间
    
    // 关联对象
    private Product product;         // 关联的商品信息
}