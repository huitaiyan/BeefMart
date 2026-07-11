package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.Category;
import com.yuanhaoran.vo.CategoryVO;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 获取分类树
     * @return 分类树
     */
    List<CategoryVO> getCategoryTree();

    /**
     * 获取一级分类列表
     * @return 一级分类列表
     */
    List<Category> getFirstLevelCategories();

    /**
     * 根据父分类ID获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<Category> getSubCategories(Long parentId);

    /**
     * 添加分类
     * @param category 分类信息
     * @return 添加结果
     */
    Category addCategory(Category category);

    /**
     * 更新分类
     * @param category 分类信息
     * @return 更新结果
     */
    Category updateCategory(Category category);

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    boolean deleteCategory(Long id);

}