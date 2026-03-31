package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Supplier {
    private Integer supplierId;      // 供应商ID，主键
    private String supplierName;     // 供应商名称
    private String contactPerson;    // 联系人
    private String phone;            // 联系电话
    private String address;          // 地址
    private String email;            // 电子邮箱
    private Integer status;          // 状态 0:禁用 1:启用
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;         // 创建时间
}