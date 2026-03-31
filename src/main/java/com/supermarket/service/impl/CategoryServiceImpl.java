package com.supermarket.service.impl;

import com.supermarket.mapper.CategoryMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.model.Category;
import com.supermarket.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/**
 * 商品类别业务逻辑层实现
 */
@Service
public class CategoryServiceImpl implements CategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    @Transactional
    public boolean addCategory(Category category) {
        // 检查类别名称是否已存在
        if (existsCategory(category.getCategoryName(), null)) {
            return false;
        }
        
        // 设置创建时间
        Date now = new Date();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        
        return categoryMapper.insert(category) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateCategory(Category category) {
        // 检查是否更新自身为父类别
        if (category.getParentId() != null && category.getParentId().equals(category.getCategoryId())) {
            return false;
        }
        
        // 检查类别名称是否已存在（排除自身）
        if (existsCategory(category.getCategoryName(), category.getCategoryId())) {
            return false;
        }
        
        // 设置更新时间
        category.setUpdateTime(new Date());
        
        return categoryMapper.updateById(category) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteCategory(Integer categoryId) {
        // 检查是否存在
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return false;
        }
        
        // 检查是否有子类别
        if (hasChildCategories(categoryId)) {
            return false;
        }
        
        // 检查是否有商品
        if (hasProducts(categoryId)) {
            return false;
        }
        
        return categoryMapper.deleteById(categoryId) > 0;
    }
    
    @Override
    public Category getCategoryById(Integer categoryId) {
        return categoryMapper.selectById(categoryId);
    }
    
    @Override
    public Category getCategoryByName(String categoryName) {
        return categoryMapper.selectByName(categoryName);
    }
    
    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectAll();
    }
    
    @Override
    public List<Category> getTopCategories() {
        return categoryMapper.selectByParentId(null);
    }
    
    @Override
    public List<Category> getChildCategories(Integer parentId) {
        return categoryMapper.selectByParentId(parentId);
    }
    
    @Override
    public List<Category> getCategoryTree() {
        // 获取所有类别
        List<Category> allCategories = getAllCategories();
        Map<Integer, Category> categoryMap = new HashMap<>();
        List<Category> rootCategories = new ArrayList<>();
        
        // 构建类别映射
        for (Category category : allCategories) {
            category.setChildren(new ArrayList<>());
            categoryMap.put(category.getCategoryId(), category);
        }
        
        // 构建树结构
        for (Category category : allCategories) {
            Integer parentId = category.getParentId();
            if (parentId == null || parentId == 0) {
                // 顶级类别
                rootCategories.add(category);
            } else {
                // 子类别
                Category parent = categoryMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(category);
                }
            }
        }
        
        return rootCategories;
    }
    
    @Override
    public boolean existsCategory(String categoryName, Integer categoryId) {
        return categoryMapper.countByName(categoryName, categoryId) > 0;
    }
    
    @Override
    public boolean hasChildCategories(Integer categoryId) {
        return categoryMapper.countByParentId(categoryId) > 0;
    }
    
    @Override
    public boolean hasProducts(Integer categoryId) {
        return productMapper.countByCategoryId(categoryId) > 0;
    }
}