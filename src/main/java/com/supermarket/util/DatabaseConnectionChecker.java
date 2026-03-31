package com.supermarket.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 数据库连接检查器
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.supermarket")
public class DatabaseConnectionChecker implements CommandLineRunner {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public static void main(String[] args) {
        SpringApplication.run(DatabaseConnectionChecker.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        try {
            System.out.println("开始测试数据库连接...");
            
            // 测试数据库连接
            String databaseName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            System.out.println("✓ 数据库连接成功，当前数据库: " + databaseName);
            
            // 检查关键表是否存在
            String[] tables = {
                "users", "categories", "suppliers", 
                "products", "inventory", "sales_orders", 
                "sale_items", "purchase_orders", "purchase_items"
            };
            
            System.out.println("\n检查数据表存在性:");
            for (String table : tables) {
                Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'supermarketdb' AND TABLE_NAME = ?", 
                    Integer.class, table);
                System.out.println((count > 0 ? "✓" : "✗") + " 表 " + table + " " + (count > 0 ? "已存在" : "不存在"));
            }
            
            // 检查用户表数据
            Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
            System.out.println("\n✓ 用户表数据行数: " + userCount);
            
            // 查询管理员用户
            Integer adminCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'", Integer.class);
            System.out.println("✓ 管理员用户数量: " + adminCount);
            
            System.out.println("\n数据库连接和初始化检查完成！");
            
        } catch (Exception e) {
            System.err.println("\n✗ 数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}