package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Integer userId;          // 用户ID，主键
    private String username;         // 用户名
    private String password;         // 密码
    private String realName;         // 真实姓名
    private String role;             // 角色：ADMIN, CASHIER, STOREKEEPER
    private Integer status;          // 状态：0-禁用 1-启用
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;         // 创建时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;         // 更新时间
}