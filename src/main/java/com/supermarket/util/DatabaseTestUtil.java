package com.supermarket.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库测试工具类
 */
public class DatabaseTestUtil {
    
    public static void main(String[] args) {
        System.out.println("开始测试数据库连接...");
        
        String url = "jdbc:mysql://localhost:3306/supermarketdb?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai";
        String username = "root";
        String password = "root";
        
        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL驱动加载成功");
            
            // 建立连接
            Connection connection = DriverManager.getConnection(url, username, password);
            System.out.println("数据库连接成功");
            
            // 测试数据库操作
            Statement statement = connection.createStatement();
            
            // 获取数据库名称
            ResultSet dbNameRs = statement.executeQuery("SELECT DATABASE()");
            if (dbNameRs.next()) {
                System.out.println("当前数据库: " + dbNameRs.getString(1));
            }
            
            // 检查表是否存在
            String[] tables = {
                "users", "categories", "suppliers", 
                "products", "inventory", "sales_orders", 
                "sale_items", "purchase_orders", "purchase_items"
            };
            
            for (String table : tables) {
                ResultSet rs = statement.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'supermarketdb' AND TABLE_NAME = '" + table + "'");
                rs.next();
                int count = rs.getInt(1);
                System.out.println("表 " + table + " 存在: " + (count > 0));
            }
            
            // 关闭资源
            statement.close();
            connection.close();
            
        } catch (Exception e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}