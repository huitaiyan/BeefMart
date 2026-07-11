package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品Mapper接口
 */
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 根据分类ID查询商品
     * @param categoryId 分类ID
     * @return 商品列表
     */
    List<Product> selectByCategoryId(Long categoryId);

    /**
     * 根据关键词搜索商品
     * @param keyword 关键词
     * @return 商品列表
     */
    List<Product> selectByKeyword(String keyword);

    /**
     * 分页查询商品
     * @param page 分页对象
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param part 牛肉部位
     * @param grade 等级
     * @param sort 排序字段
     * @param order 排序方式
     * @return 分页结果
     */
    long selectProductPageCount(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("part") String part, @Param("grade") String grade, @Param("showAll") boolean showAll);

    IPage<Product> selectProductPage(@Param("page") Page<Product> page, @Param("offset") long offset, @Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("part") String part, @Param("grade") String grade, @Param("sort") String sort, @Param("order") String order, @Param("showAll") boolean showAll);

    /**
     * 根据牛肉部位查询商品
     * @param part 牛肉部位
     * @return 商品列表
     */
    List<Product> selectByPart(String part);

    /**
     * 根据等级查询商品
     * @param grade 等级
     * @return 商品列表
     */
    List<Product> selectByGrade(String grade);

    /**
     * 获取热门商品（根据购买数量从高到低排序）
     * @param limit 数量限制
     * @return 热门商品列表
     */
    List<Product> selectHotProducts(@Param("limit") Integer limit);

    /**
     * 获取推荐商品（根据用户浏览历史的商品类型）
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<Product> selectRecommendedProducts(@Param("userId") Long userId, @Param("limit") Integer limit);

}