package com.supermarket.service;

import com.supermarket.model.Category;
import java.util.List;

/**
 * 商品类别业务逻辑层接口
 */
public interface CategoryService {
    
    /**
     * 新增商品类别
     * @param category 类别信息
     * @return 是否成功
     */
    boolean addCategory(Category category);
    
    /**
     * 更新商品类别
     * @param category 类别信息
     * @return 是否成功
     */
    boolean updateCategory(Category category);
    
    /**
     * 根据ID删除商品类别
     * @param categoryId 类别ID
     * @return 是否成功
     */
    boolean deleteCategory(Integer categoryId);
    
    /**
     * 根据ID查询商品类别
     * @param categoryId 类别ID
     * @return 类别信息
     */
    Category getCategoryById(Integer categoryId);
    
    /**
     * 根据名称查询商品类别
     * @param categoryName 类别名称
     * @return 类别信息
     */
    Category getCategoryByName(String categoryName);
    
    /**
     * 查询所有商品类别
     * @return 类别列表
     */
    List<Category> getAllCategories();
    
    /**
     * 查询一级商品类别（顶级类别）
     * @return 一级类别列表
     */
    List<Category> getTopCategories();
    
    /**
     * 查询子类别
     * @param parentId 父类别ID
     * @return 子类别列表
     */
    List<Category> getChildCategories(Integer parentId);
    
    /**
     * 查询类别树结构
     * @return 类别树
     */
    List<Category> getCategoryTree();
    
    /**
     * 检查类别是否存在
     * @param categoryName 类别名称
     * @param categoryId 类别ID（排除自身）
     * @return 是否存在
     */
    boolean existsCategory(String categoryName, Integer categoryId);
    
    /**
     * 检查类别下是否有子类别
     * @param categoryId 类别ID
     * @return 是否有子类别
     */
    boolean hasChildCategories(Integer categoryId);
    
    /**
     * 检查类别下是否有商品
     * @param categoryId 类别ID
     * @return 是否有商品
     */
    boolean hasProducts(Integer categoryId);
}