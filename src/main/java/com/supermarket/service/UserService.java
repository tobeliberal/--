package com.supermarket.service;

import com.supermarket.mapper.UserMapper;
import com.supermarket.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户服务层
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户认证
     * @param username 用户名
     * @param password 密码
     * @return 认证成功返回用户对象，失败返回null
     */
    public User authenticate(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.selectByUsername(username);

        if (user == null) {
            return null;
        }

        // 验证密码（当前使用简单比较，实际应用中应使用加密存储）
        // TODO: 使用Spring Security进行密码加密验证
        if (!password.equals(user.getPassword())) {
            return null;
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            return null;
        }

        return user;
    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户对象
     */
    public User getUserById(String userId) {
        try {
            // 将String类型的userId转换为Integer类型
            return userMapper.selectById(Integer.parseInt(userId));
        } catch (NumberFormatException e) {
            // 处理转换异常
            return null;
        }
    }
}