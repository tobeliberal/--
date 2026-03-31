package com.supermarket.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class Category {
    private Integer categoryId;      // 类别ID，主键
    private String categoryName;     // 类别名称
    private Integer parentId;        // 父类别ID
    private String description;      // 类别描述
    private Integer status;          // 状态 0:禁用 1:启用
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;         // 创建时间
    
    // 父类别对象，用于级联查询
    private Category parentCategory;
}