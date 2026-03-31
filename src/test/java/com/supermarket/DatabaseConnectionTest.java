package com.supermarket;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据库连接测试类
 */
@SpringBootTest
public class DatabaseConnectionTest {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Test
    public void testDatabaseConnection() {
        try {
            // 测试数据库连接
            String databaseName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            System.out.println("连接成功，当前数据库: " + databaseName);
            assertNotNull(databaseName);
            assertEquals("supermarketdb", databaseName);
        } catch (Exception e) {
            e.printStackTrace();
            fail("数据库连接失败: " + e.getMessage());
        }
    }
    
    @Test
    public void testTablesExist() {
        try {
            // 检查关键表是否存在
            String[] tables = {
                "users", "categories", "suppliers", 
                "products", "inventory", "sales_orders", 
                "sale_items", "purchase_orders", "purchase_items"
            };
            
            for (String table : tables) {
                Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'supermarketdb' AND TABLE_NAME = ?", 
                    Integer.class, table);
                System.out.println("表 " + table + " 存在: " + (count > 0));
                assertTrue(count > 0, "表 " + table + " 不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            fail("检查表存在性失败: " + e.getMessage());
        }
    }
    
    @Test
    public void testSampleData() {
        try {
            // 检查用户表是否有初始化数据
            Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
            System.out.println("用户表数据行数: " + userCount);
            assertTrue(userCount >= 3, "用户表缺少测试数据");
            
            // 检查是否有管理员用户
            Integer adminCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'", Integer.class);
            assertTrue(adminCount > 0, "缺少管理员用户");
            
        } catch (Exception e) {
            e.printStackTrace();
            fail("检查样本数据失败: " + e.getMessage());
        }
    }
}