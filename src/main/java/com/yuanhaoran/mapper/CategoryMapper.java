package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.Category;

import java.util.List;

/**
 * 商品分类Mapper接口
 */
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 根据父分类ID获取子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<Category> selectByParentId(Long parentId);

    /**
     * 获取所有一级分类
     * @return 一级分类列表
     */
    List<Category> selectFirstLevel();

    /**
     * 获取分类树
     * @return 分类树
     */
    List<Category> selectCategoryTree();

    /**
     * 根据分类级别获取分类
     * @return 分类列表
     */
    List<Category> selectByLevel(int level);

}