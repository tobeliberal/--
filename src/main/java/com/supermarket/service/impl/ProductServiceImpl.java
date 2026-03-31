package com.supermarket.service.impl;

import com.supermarket.mapper.ProductMapper;
import com.supermarket.mapper.CategoryMapper;
import com.supermarket.mapper.SupplierMapper;
import com.supermarket.mapper.InventoryMapper;
import com.supermarket.model.Product;
import com.supermarket.model.Inventory;
import com.supermarket.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 商品业务逻辑层实现
 */
@Service
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private SupplierMapper supplierMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Override
    @Transactional
    public boolean addProduct(Product product) {
        // 检查类别是否存在
        if (categoryMapper.selectById(product.getCategoryId()) == null) {
            return false;
        }
        
        // 检查供应商是否存在
        if (supplierMapper.selectById(product.getSupplierId()) == null) {
            return false;
        }
        
        // 检查RFID标签是否已存在
        if (product.getRfidTag() != null && !product.getRfidTag().isEmpty() && 
                existsRfidTag(product.getRfidTag(), null)) {
            return false;
        }
        
        // 检查条形码是否已存在
        if (product.getBarcode() != null && !product.getBarcode().isEmpty() && 
                existsBarcode(product.getBarcode(), null)) {
            return false;
        }
        
        // 检查商品名称是否已存在
        if (existsProductName(product.getProductName(), null)) {
            return false;
        }
        
        // 设置创建时间
        Date now = new Date();
        product.setCreateTime(now);
        product.setUpdateTime(now);
        product.setStatus(1); // 默认启用
        
        // 插入商品
        if (productMapper.insert(product) > 0) {
            // 为新增商品创建初始库存记录
            Inventory inventory = new Inventory();
            inventory.setProductId(product.getProductId());
            inventory.setQuantity(0);
            inventory.setMinQuantity(10); // 默认最小库存量
            inventory.setUpdateTime(now);
            inventoryMapper.insert(inventory);
            return true;
        }
        
        return false;
    }
    
    @Override
    @Transactional
    public boolean updateProduct(Product product) {
        // 检查商品是否存在
        Product existingProduct = productMapper.selectById(product.getProductId());
        if (existingProduct == null) {
            return false;
        }
        
        // 检查类别是否存在
        if (categoryMapper.selectById(product.getCategoryId()) == null) {
            return false;
        }
        
        // 检查供应商是否存在
        if (supplierMapper.selectById(product.getSupplierId()) == null) {
            return false;
        }
        
        // 检查RFID标签是否已存在（排除自身）
        if (product.getRfidTag() != null && !product.getRfidTag().isEmpty() && 
                existsRfidTag(product.getRfidTag(), product.getProductId())) {
            return false;
        }
        
        // 检查条形码是否已存在（排除自身）
        if (product.getBarcode() != null && !product.getBarcode().isEmpty() && 
                existsBarcode(product.getBarcode(), product.getProductId())) {
            return false;
        }
        
        // 检查商品名称是否已存在（排除自身）
        if (existsProductName(product.getProductName(), product.getProductId())) {
            return false;
        }
        
        // 设置更新时间
        product.setUpdateTime(new Date());
        
        return productMapper.updateById(product) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteProduct(Integer productId) {
        // 检查商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return false;
        }
        
        // 检查库存记录是否存在
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory != null) {
            // 检查是否有库存
            if (inventory.getQuantity() > 0) {
                return false;
            }
            // 删除库存记录
            inventoryMapper.deleteById(inventory.getInventoryId());
        }
        
        // 删除商品
        return productMapper.deleteById(productId) > 0;
    }
    
    @Override
    public Product getProductById(Integer productId) {
        return productMapper.selectById(productId);
    }
    
    @Override
    public Product getProductByRfidTag(String rfidTag) {
        return productMapper.selectByRfidTag(rfidTag);
    }
    
    @Override
    public Product getProductByBarcode(String barcode) {
        return productMapper.selectByBarcode(barcode);
    }
    
    @Override
    public Product getProductByName(String productName) {
        return productMapper.selectByName(productName);
    }
    
    @Override
    public List<Product> getAllProducts() {
        return productMapper.selectAll();
    }
    
    @Override
    public List<Product> getProductsByCategoryId(Integer categoryId) {
        return productMapper.selectByCategoryId(categoryId);
    }
    
    @Override
    public List<Product> getProductsBySupplierId(Integer supplierId) {
        return productMapper.selectBySupplierId(supplierId);
    }
    
    @Override
    public List<Product> getProductsByPage(Integer offset, Integer limit) {
        // 使用selectAll方法并手动进行分页处理
        List<Product> allProducts = productMapper.selectAll();
        
        // 验证参数
        if (offset < 0 || limit <= 0) {
            return allProducts;
        }
        
        // 计算起始索引
        int startIndex = Math.min(offset, allProducts.size());
        // 计算结束索引
        int endIndex = Math.min(startIndex + limit, allProducts.size());
        
        // 返回分页结果
        return allProducts.subList(startIndex, endIndex);
    }
    
    @Override
    public List<Product> searchProducts(String keyword) {
        // 使用selectAll方法并手动过滤
        List<Product> allProducts = productMapper.selectAll();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return allProducts;
        }
        
        String lowerKeyword = keyword.toLowerCase().trim();
        return allProducts.stream()
            .filter(product -> 
                product.getProductName().toLowerCase().contains(lowerKeyword) ||
                (product.getDescription() != null && product.getDescription().toLowerCase().contains(lowerKeyword))
            )
            .toList();
    }
    
    @Override
    public List<Product> advancedSearch(Integer categoryId, Integer supplierId, String keyword) {
        // 使用selectAll方法并手动过滤
        List<Product> allProducts = productMapper.selectAll();
        
        return allProducts.stream()
            .filter(product -> {
                // 按类别筛选
                if (categoryId != null && !categoryId.equals(product.getCategoryId())) {
                    return false;
                }
                
                // 按供应商筛选
                if (supplierId != null && !supplierId.equals(product.getSupplierId())) {
                    return false;
                }
                
                // 按关键词筛选
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String lowerKeyword = keyword.toLowerCase().trim();
                    return product.getProductName().toLowerCase().contains(lowerKeyword) ||
                           (product.getDescription() != null && product.getDescription().toLowerCase().contains(lowerKeyword));
                }
                
                return true;
            })
            .toList();
    }
    
    @Override
    public int getProductCount() {
        // 使用selectAll方法获取所有商品，然后返回数量
        return productMapper.selectAll().size();
    }
    
    @Override
    public int getProductCountByCategoryId(Integer categoryId) {
        // 使用selectByCategoryId方法并获取返回列表的大小
        return productMapper.selectByCategoryId(categoryId).size();
    }
    
    @Override
    public int getProductCountBySupplierId(Integer supplierId) {
        // 使用selectBySupplierId方法并获取返回列表的大小
        return productMapper.selectBySupplierId(supplierId).size();
    }
    
    @Override
    public boolean existsRfidTag(String rfidTag, Integer productId) {
        // 使用selectAll方法并手动检查是否存在指定的RFID标签
        return productMapper.selectAll().stream()
            .anyMatch(product -> rfidTag.equals(product.getRfidTag()) && 
                               (productId == null || !product.getProductId().equals(productId)));
    }
    
    @Override
    public boolean existsBarcode(String barcode, Integer productId) {
        // 使用selectAll方法并手动检查是否存在指定的条形码
        return productMapper.selectAll().stream()
            .anyMatch(product -> barcode.equals(product.getBarcode()) && 
                               (productId == null || !product.getProductId().equals(productId)));
    }
    
    @Override
    public boolean existsProductName(String productName, Integer productId) {
        // 使用selectAll方法并手动检查是否存在指定的商品名称
        return productMapper.selectAll().stream()
            .anyMatch(product -> productName.equals(product.getProductName()) && 
                               (productId == null || !product.getProductId().equals(productId)));
    }
    
    @Override
    @Transactional
    public boolean enableProduct(Integer productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return false;
        }
        
        product.setStatus(1);
        product.setUpdateTime(new Date());
        return productMapper.updateById(product) > 0;
    }
    
    @Override
    @Transactional
    public boolean disableProduct(Integer productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return false;
        }
        
        product.setStatus(0);
        product.setUpdateTime(new Date());
        return productMapper.updateById(product) > 0;
    }
}