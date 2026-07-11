package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.Category;
import com.yuanhaoran.mapper.CategoryMapper;
import com.yuanhaoran.service.CategoryService;
import com.yuanhaoran.utils.RedisUtils;
import com.yuanhaoran.vo.CategoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 */
@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisUtils redisUtils;

    private static final String CACHE_CATEGORY_TREE = "category:tree";
    private static final String CACHE_CATEGORY_LIST = "category:list";
    private static final long CACHE_EXPIRE_SECONDS = 3600;

    @Override
    public List<CategoryVO> getCategoryTree() {
        // 尝试从缓存获取
        try {
            Object cached = redisUtils.get(CACHE_CATEGORY_TREE);
            if (cached instanceof List) {
                return (List<CategoryVO>) cached;
            }
        } catch (Exception e) {
            log.warn("读取分类缓存失败: {}", e.getMessage());
        }

        // 获取所有分类
        List<Category> categories = categoryMapper.selectCategoryTree();
        // 返回所有分类，作为一级分类使用
        List<CategoryVO> result = categories.stream()
                .map(category -> {
                    CategoryVO categoryVO = new CategoryVO();
                    BeanUtils.copyProperties(category, categoryVO);
                    categoryVO.setChildren(new ArrayList<>()); // 没有子分类
                    return categoryVO;
                })
                .collect(Collectors.toList());

        // 写入缓存
        try {
            redisUtils.set(CACHE_CATEGORY_TREE, result, CACHE_EXPIRE_SECONDS);
        } catch (Exception e) {
            log.warn("写入分类缓存失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    public List<Category> getFirstLevelCategories() {
        // 尝试从缓存获取
        try {
            Object cached = redisUtils.get(CACHE_CATEGORY_LIST);
            if (cached instanceof List) {
                return (List<Category>) cached;
            }
        } catch (Exception e) {
            log.warn("读取分类列表缓存失败: {}", e.getMessage());
        }

        // 返回所有分类，作为一级分类使用
        List<Category> result = categoryMapper.selectList(null);

        // 写入缓存
        try {
            redisUtils.set(CACHE_CATEGORY_LIST, result, CACHE_EXPIRE_SECONDS);
        } catch (Exception e) {
            log.warn("写入分类列表缓存失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    public List<Category> getSubCategories(Long parentId) {
        // 现在只有一级分类，没有子分类
        return new ArrayList<>();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Category addCategory(Category category) {
        // 设置创建时间和更新时间
        category.setCreateTime(new Date());
        category.setUpdateTime(new Date());
        // 设置分类级别和父级ID都为0，确保所有分类都是一级分类
        category.setLevel(1);
        category.setParentId(0L);
        // 保存分类
        save(category);
        evictCategoryCache();
        return category;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Category updateCategory(Category category) {
        // 检查分类是否存在
        Category existingCategory = getById(category.getId());
        Assert.notNull(existingCategory, "分类不存在");
        // 设置更新时间
        category.setUpdateTime(new Date());
        // 设置分类级别和父级ID都为0，确保所有分类都是一级分类
        category.setLevel(1);
        category.setParentId(0L);
        // 更新分类
        updateById(category);
        evictCategoryCache();
        return category;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        // 检查分类是否存在
        Category category = getById(id);
        Assert.notNull(category, "分类不存在");
        // 删除分类
        boolean result = removeById(id);
        if (result) {
            evictCategoryCache();
        }
        return result;
    }

    /**
     * 清除分类缓存
     */
    private void evictCategoryCache() {
        try {
            redisUtils.delete(CACHE_CATEGORY_TREE, CACHE_CATEGORY_LIST);
        } catch (Exception e) {
            log.warn("清除分类缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 构建分类树
     * @param categories 分类列表
     * @return 分类树
     */
    private List<CategoryVO> buildCategoryTree(List<Category> categories) {
        // 将分类转换为VO
        List<CategoryVO> categoryVOs = categories.stream().map(category -> {
            CategoryVO categoryVO = new CategoryVO();
            BeanUtils.copyProperties(category, categoryVO);
            categoryVO.setChildren(new ArrayList<>());
            return categoryVO;
        }).collect(Collectors.toList());

        // 构建分类树
        Map<Long, CategoryVO> categoryMap = categoryVOs.stream().collect(Collectors.toMap(CategoryVO::getId, categoryVO -> categoryVO));
        List<CategoryVO> rootCategories = new ArrayList<>();

        for (CategoryVO categoryVO : categoryVOs) {
            Long parentId = categoryVO.getParentId();
            if (parentId == 0) {
                // 一级分类
                rootCategories.add(categoryVO);
            } else {
                // 子分类
                CategoryVO parentCategory = categoryMap.get(parentId);
                if (parentCategory != null) {
                    parentCategory.getChildren().add(categoryVO);
                }
            }
        }

        return rootCategories;
    }

}