package com.supermarket.mapper;

import com.supermarket.model.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {
    
    /**
     * 新增商品类别
     */
    @Insert("INSERT INTO categories(category_name, parent_id, description, status) VALUES(#{categoryName}, #{parentId}, #{description}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "categoryId")
    int insert(Category category);
    
    /**
     * 根据ID更新类别
     */
    @Update("UPDATE categories SET category_name = #{categoryName}, parent_id = #{parentId}, description = #{description}, status = #{status} WHERE category_id = #{categoryId}")
    int updateById(Category category);
    
    /**
     * 根据ID删除类别
     */
    @Delete("DELETE FROM categories WHERE category_id = #{categoryId}")
    int deleteById(Integer categoryId);
    
    /**
     * 根据ID查询类别
     */
    @Select("SELECT * FROM categories WHERE category_id = #{categoryId}")
    Category selectById(Integer categoryId);
    
    /**
     * 查询所有类别
     */
    @Select("SELECT * FROM categories")
    List<Category> selectAll();
    
    /**
     * 查询所有启用的类别
     */
    @Select("SELECT * FROM categories WHERE status = 1")
    List<Category> selectEnabled();
    
    /**
     * 查询一级类别
     */
    @Select("SELECT * FROM categories WHERE parent_id IS NULL")
    List<Category> selectFirstLevel();
    
    /**
     * 根据父类别ID查询子类别
     */
    @Select("SELECT * FROM categories WHERE parent_id = #{parentId}")
    List<Category> selectByParentId(Integer parentId);
    
    /**
     * 根据类别名称模糊查询
     */
    @Select("SELECT * FROM categories WHERE category_name LIKE CONCAT('%', #{categoryName}, '%')")
    List<Category> selectByName(String categoryName);
}