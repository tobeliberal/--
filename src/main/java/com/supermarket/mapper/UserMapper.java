package com.supermarket.mapper;

import com.supermarket.model.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    
    /**
     * 新增用户
     */
    @Insert("INSERT INTO users(username, password, real_name, role, status, email, phone, create_time, update_time) 
             VALUES(#{username}, #{password}, #{realName}, #{role}, #{status}, #{email}, #{phone}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(User user);
    
    /**
     * 更新用户信息
     */
    @Update("UPDATE users SET real_name = #{realName}, role = #{role}, status = #{status}, email = #{email}, phone = #{phone}, update_time = #{updateTime} 
             WHERE user_id = #{userId}")
    int updateById(User user);
    
    /**
     * 更新用户密码
     */
    @Update("UPDATE users SET password = #{password} WHERE user_id = #{userId}")
    int updatePassword(@Param("userId") Integer userId, @Param("password") String password);
    
    /**
     * 更新用户状态
     */
    @Update("UPDATE users SET status = #{status}, update_time = #{updateTime} WHERE user_id = #{userId}")
    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status, @Param("updateTime") java.util.Date updateTime);
    
    /**
     * 根据ID删除用户
     */
    @Delete("DELETE FROM users WHERE user_id = #{userId}")
    int deleteById(Integer userId);
    
    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM users WHERE user_id = #{userId}")
    User selectById(Integer userId);
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(String username);
    
    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    User selectByEmail(String email);
    
    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM users WHERE phone = #{phone}")
    User selectByPhone(String phone);
    
    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM users ORDER BY user_id ASC")
    List<User> selectAll();
    
    /**
     * 分页查询用户
     */
    @Select("SELECT * FROM users ORDER BY user_id ASC LIMIT #{offset}, #{limit}")
    List<User> selectByPage(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据角色查询用户
     */
    @Select("SELECT * FROM users WHERE role = #{role} ORDER BY user_id ASC")
    List<User> selectByRole(String role);
    
    /**
     * 根据状态查询用户
     */
    @Select("SELECT * FROM users WHERE status = #{status} ORDER BY user_id ASC")
    List<User> selectByStatus(Integer status);
    
    /**
     * 搜索用户
     */
    @Select({"<script>",
            "SELECT * FROM users WHERE 1=1",
            "<if test='keyword != null and keyword != ""'> AND (username LIKE CONCAT('%', #{keyword}, '%') OR real_name LIKE CONCAT('%', #{keyword}, '%') OR phone LIKE CONCAT('%', #{keyword}, '%') OR email LIKE CONCAT('%', #{keyword}, '%'))</if>",
            "<if test='role != null'> AND role = #{role}</if>",
            "<if test='status != null'> AND status = #{status}</if>",
            "ORDER BY user_id ASC",
            "</script>"})
    List<User> search(@Param("keyword") String keyword,
                     @Param("role") String role,
                     @Param("status") Integer status);
    
    /**
     * 查询用户总数
     */
    @Select("SELECT COUNT(*) FROM users")
    int count();
    
    /**
     * 统计指定条件的用户数量
     */
    @Select({"<script>",
            "SELECT COUNT(*) FROM users WHERE 1=1",
            "<if test='role != null'> AND role = #{role}</if>",
            "<if test='status != null'> AND status = #{status}</if>",
            "</script>"})
    int countByCondition(@Param("role") String role, @Param("status") Integer status);
    
    /**
     * 验证用户名是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE username = #{username} AND user_id != #{userId}")
    int countByUsername(@Param("username") String username, @Param("userId") Integer userId);
    
    /**
     * 验证邮箱是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE email = #{email} AND user_id != #{userId}")
    int countByEmail(@Param("email") String email, @Param("userId") Integer userId);
    
    /**
     * 验证手机号是否存在
     */
    @Select("SELECT COUNT(*) FROM users WHERE phone = #{phone} AND user_id != #{userId}")
    int countByPhone(@Param("phone") String phone, @Param("userId") Integer userId);
}