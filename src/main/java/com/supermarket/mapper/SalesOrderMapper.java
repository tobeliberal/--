package com.supermarket.mapper;

import com.supermarket.model.SalesOrder;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Date;
import java.util.Map;

@Mapper
public interface SalesOrderMapper {
    
    /**
     * 新增销售单
     */
    @Insert("INSERT INTO sales_orders(order_number, user_id, customer_name, customer_phone, total_amount, discount_amount, actual_amount, payment_method, payment_status, status, remark, create_time, update_time) 
             VALUES(#{orderNumber}, #{userId}, #{customerName}, #{customerPhone}, #{totalAmount}, #{discountAmount}, #{actualAmount}, #{paymentMethod}, #{paymentStatus}, #{status}, #{remark}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "orderId")
    int insert(SalesOrder salesOrder);
    
    /**
     * 更新销售单
     */
    @Update("UPDATE sales_orders SET customer_name = #{customerName}, customer_phone = #{customerPhone}, discount_amount = #{discountAmount}, actual_amount = #{actualAmount}, payment_method = #{paymentMethod}, payment_status = #{paymentStatus}, status = #{status}, remark = #{remark}, update_time = #{updateTime} 
             WHERE order_id = #{orderId}")
    int updateById(SalesOrder salesOrder);
    
    /**
     * 更新销售单状态
     */
    @Update("UPDATE sales_orders SET status = #{status}, update_time = #{updateTime} WHERE order_id = #{orderId}")
    int updateStatus(@Param("orderId") Integer orderId, @Param("status") String status, @Param("updateTime") Date updateTime);
    
    /**
     * 更新支付状态
     */
    @Update("UPDATE sales_orders SET payment_status = #{paymentStatus}, update_time = #{updateTime} WHERE order_id = #{orderId}")
    int updatePaymentStatus(@Param("orderId") Integer orderId, @Param("paymentStatus") String paymentStatus, @Param("updateTime") Date updateTime);
    
    /**
     * 根据ID删除销售单
     */
    @Delete("DELETE FROM sales_orders WHERE order_id = #{orderId}")
    int deleteById(Integer orderId);
    
    /**
     * 根据ID查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE order_id = #{orderId}")
    SalesOrder selectById(Integer orderId);
    
    /**
     * 根据订单号查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE order_number = #{orderNumber}")
    SalesOrder selectByOrderNumber(String orderNumber);
    
    /**
     * 查询所有销售单
     */
    @Select("SELECT * FROM sales_orders ORDER BY create_time DESC")
    List<SalesOrder> selectAll();
    
    /**
     * 分页查询销售单
     */
    @Select("SELECT * FROM sales_orders ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<SalesOrder> selectByPage(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据用户ID查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<SalesOrder> selectByUserId(Integer userId);
    
    /**
     * 根据支付方式查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE payment_method = #{paymentMethod} ORDER BY create_time DESC")
    List<SalesOrder> selectByPaymentMethod(String paymentMethod);
    
    /**
     * 根据支付状态查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE payment_status = #{paymentStatus} ORDER BY create_time DESC")
    List<SalesOrder> selectByPaymentStatus(String paymentStatus);
    
    /**
     * 根据状态查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE status = #{status} ORDER BY create_time DESC")
    List<SalesOrder> selectByStatus(String status);
    
    /**
     * 根据时间范围查询销售单
     */
    @Select("SELECT * FROM sales_orders WHERE create_time BETWEEN #{startTime} AND #{endTime} ORDER BY create_time DESC")
    List<SalesOrder> selectByDateRange(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
    
    /**
     * 高级搜索销售单
     */
    @Select({"<script>",
            "SELECT * FROM sales_orders WHERE 1=1",
            "<if test='orderNumber != null and orderNumber != ""'> AND order_number LIKE CONCAT('%', #{orderNumber}, '%')</if>",
            "<if test='userId != null'> AND user_id = #{userId}</if>",
            "<if test='customerName != null and customerName != ""'> AND customer_name LIKE CONCAT('%', #{customerName}, '%')</if>",
            "<if test='paymentMethod != null'> AND payment_method = #{paymentMethod}</if>",
            "<if test='paymentStatus != null'> AND payment_status = #{paymentStatus}</if>",
            "<if test='status != null'> AND status = #{status}</if>",
            "<if test='startTime != null'> AND create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND create_time <= #{endTime}</if>",
            "ORDER BY create_time DESC",
            "</script>"})
    List<SalesOrder> selectByCondition(@Param("orderNumber") String orderNumber,
                                     @Param("userId") Integer userId,
                                     @Param("customerName") String customerName,
                                     @Param("paymentMethod") String paymentMethod,
                                     @Param("paymentStatus") String paymentStatus,
                                     @Param("status") String status,
                                     @Param("startTime") Date startTime,
                                     @Param("endTime") Date endTime);
    
    /**
     * 查询销售单总数量
     */
    @Select("SELECT COUNT(*) FROM sales_orders")
    int count();
    
    /**
     * 统计指定条件的销售单数量
     */
    @Select({"<script>",
            "SELECT COUNT(*) FROM sales_orders WHERE 1=1",
            "<if test='userId != null'> AND user_id = #{userId}</if>",
            "<if test='paymentMethod != null'> AND payment_method = #{paymentMethod}</if>",
            "<if test='paymentStatus != null'> AND payment_status = #{paymentStatus}</if>",
            "<if test='status != null'> AND status = #{status}</if>",
            "<if test='startTime != null'> AND create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND create_time <= #{endTime}</if>",
            "</script>"})
    int countByCondition(@Param("userId") Integer userId,
                        @Param("paymentMethod") String paymentMethod,
                        @Param("paymentStatus") String paymentStatus,
                        @Param("status") String status,
                        @Param("startTime") Date startTime,
                        @Param("endTime") Date endTime);
    
    /**
     * 查询销售单详情（包含用户信息）
     */
    @Select("SELECT so.*, u.username, u.real_name 
             FROM sales_orders so 
             LEFT JOIN users u ON so.user_id = u.user_id
             WHERE so.order_id = #{orderId}")
    SalesOrder selectDetailById(Integer orderId);
    
    /**
     * 统计每日销售额
     */
    @Select("SELECT DATE(create_time) as date, SUM(actual_amount) as salesAmount, COUNT(*) as orderCount 
             FROM sales_orders 
             WHERE create_time BETWEEN #{startDate} AND #{endDate} 
             GROUP BY DATE(create_time) 
             ORDER BY date")
    List<Map<String, Object>> selectDailySales(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    /**
     * 统计各支付方式销售额
     */
    @Select("SELECT payment_method, SUM(actual_amount) as salesAmount, COUNT(*) as orderCount 
             FROM sales_orders 
             WHERE create_time BETWEEN #{startDate} AND #{endDate} 
             GROUP BY payment_method")
    List<Map<String, Object>> selectSalesByPaymentMethod(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}