package com.supermarket.vo;

import com.supermarket.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录结果响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResult {

    /**
     * 状态码：success/fail
     */
    private String status;

    /**
     * 消息
     */
    private String message;

    /**
     * JWT Token
     */
    private String token;

    /**
     * 用户信息
     */
    private UserInfo userInfo;

    /**
     * 成功响应
     * @param message 成功消息
     * @param token JWT Token
     * @param user 用户对象
     * @return 登录结果
     */
    public static LoginResult success(String message, String token, User user) {
        UserInfo userInfo = new UserInfo(user.getUserId(), user.getUsername(), user.getRealName(), user.getRole());
        return new LoginResult("success", message, token, userInfo);
    }

    /**
     * 失败响应
     * @param message 失败消息
     * @return 登录结果
     */
    public static LoginResult error(String message) {
        return new LoginResult("fail", message, null, null);
    }
}