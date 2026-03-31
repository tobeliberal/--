package com.supermarket.vo;

import lombok.Data;

/**
 * 基础返回结果类
 */
@Data
public class BaseResult {
    private String code;     // 状态码
    private String message;  // 消息
    private Object data;     // 数据
    
    /**
     * 成功响应
     */
    public static BaseResult success(Object data) {
        BaseResult result = new BaseResult();
        result.setCode("200");
        result.setMessage("success");
        result.setData(data);
        return result;
    }
    
    /**
     * 成功响应（带消息）
     */
    public static BaseResult success(String message) {
        BaseResult result = new BaseResult();
        result.setCode("200");
        result.setMessage(message);
        return result;
    }
    
    /**
     * 失败响应
     */
    public static BaseResult error(String message) {
        BaseResult result = new BaseResult();
        result.setCode("500");
        result.setMessage(message);
        return result;
    }
}