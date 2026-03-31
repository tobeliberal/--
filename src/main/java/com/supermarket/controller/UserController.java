package com.supermarket.controller;

import com.supermarket.model.User;
import com.supermarket.service.UserService;
import com.supermarket.util.JwtUtil;
import com.supermarket.vo.LoginRequest;
import com.supermarket.vo.LoginResult;
import com.supermarket.vo.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     * @param request 登录请求参数
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResult> login(@RequestBody LoginRequest request) {
        // 验证用户名和密码
        User user = userService.authenticate(request.getUsername(), request.getPassword());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResult.error("用户名或密码错误"));
        }

        // 生成JWT Token
        String token = JwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());

        // 返回登录结果
        LoginResult result = LoginResult.success("登录成功", token, user);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取用户信息接口
     * @param token JWT Token
     * @return 用户信息
     */
    @GetMapping("/userinfo")
    public ResponseEntity<UserInfo> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 解析Token获取用户ID
            String userId = JwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

            // 查询用户信息
            User user = userService.getUserById(userId);
            UserInfo userInfo = new UserInfo(user.getUserId(), user.getUsername(),
                    user.getRealName(), user.getRole());

            return ResponseEntity.ok(userInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}