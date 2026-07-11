package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.vo.ProductVO;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService extends IService<Product> {

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return 商品详情
     */
    ProductVO getProductDetail(Long id);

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
    IPage<ProductVO> getProductPage(Page<Product> page, Long categoryId, String keyword, String part, String grade, String sort, String order, boolean showAll);

    /**
     * 根据分类ID查询商品
     * @param categoryId 分类ID
     * @return 商品列表
     */
    List<ProductVO> getProductsByCategoryId(Long categoryId);

    /**
     * 根据关键词搜索商品
     * @param keyword 关键词
     * @return 商品列表
     */
    List<ProductVO> searchProducts(String keyword);

    /**
     * 根据牛肉部位查询商品
     * @param part 牛肉部位
     * @return 商品列表
     */
    List<ProductVO> getProductsByPart(String part);

    /**
     * 根据等级查询商品
     * @param grade 等级
     * @return 商品列表
     */
    List<ProductVO> getProductsByGrade(String grade);
    
    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    List<ProductVO> getHotProducts(Integer limit);
    
    /**
     * 获取推荐商品
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    List<ProductVO> getRecommendedProducts(Long userId, Integer limit);

    /**
     * 添加商品
     * @param product 商品信息
     * @return 添加结果
     */
    ProductVO addProduct(Product product);

    /**
     * 更新商品
     * @param product 商品信息
     * @return 更新结果
     */
    ProductVO updateProduct(Product product);

    /**
     * 删除商品
     * @param id 商品ID
     * @return 删除结果
     */
    boolean deleteProduct(Long id);

    /**
     * 保存商品（支持多规格）
     * @param product 商品信息
     * @param skus 规格列表
     * @return 商品详情VO
     */
    ProductVO saveProductWithSkus(Product product, List<com.yuanhaoran.entity.ProductSku> skus);

    /**
     * 上下架商品
     * @param id 商品ID
     * @param status 状态：0-下架，1-上架
     * @return 操作结果
     */
    boolean updateProductStatus(Long id, Integer status);

    /**
     * 锁定库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃，不再使用）
     * @param quantity 数量
     * @return 是否锁定成功
     */
    boolean lockStock(Long productId, Long skuId, Integer quantity);

    /**
     * 释放库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃，不再使用）
     * @param quantity 数量
     * @return 是否释放成功
     */
    boolean releaseStock(Long productId, Long skuId, Integer quantity);

    /**
     * 扣减库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃，不再使用）
     * @param quantity 数量
     * @return 是否扣减成功
     */
    boolean deductStock(Long productId, Long skuId, Integer quantity);

    /**
     * 根据ID列表按顺序获取商品（用于首页推荐，仅返回上架商品）
     * @param ids 商品ID列表，顺序即展示顺序
     * @return 商品VO列表
     */
    List<ProductVO> getProductsByIds(List<Long> ids);

}