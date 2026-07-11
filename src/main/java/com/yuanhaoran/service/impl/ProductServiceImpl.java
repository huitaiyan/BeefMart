package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.entity.ProductSku;
import com.yuanhaoran.mapper.CategoryMapper;
import com.yuanhaoran.mapper.ProductMapper;
import com.yuanhaoran.mapper.ProductSkuMapper;
import com.yuanhaoran.entity.Category;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.vo.ProductSkuVO;
import com.yuanhaoran.vo.ProductVO;
import com.yuanhaoran.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Autowired
    private RedisUtils redisUtils;

    // 缓存 Key 前缀
    private static final String CACHE_PRODUCT_DETAIL = "product:detail:";
    private static final String CACHE_PRODUCT_HOT = "product:hot:";
    private static final String CACHE_PRODUCT_LIST = "product:list:";
    private static final long CACHE_EXPIRE_SECONDS = 3600; // 1小时

    // 商品状态常量
    private static final Integer PRODUCT_STATUS_OFF_SHELF = 0; // 下架
    private static final Integer PRODUCT_STATUS_ON_SHELF = 1;  // 上架

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return 商品详情VO
     */
    @Override
    public ProductVO getProductDetail(Long id) {
        Assert.notNull(id, "商品ID不能为空");

        // 尝试从缓存获取
        String cacheKey = CACHE_PRODUCT_DETAIL + id;
        try {
            Object cached = redisUtils.get(cacheKey);
            if (cached instanceof ProductVO) {
                return (ProductVO) cached;
            }
        } catch (Exception e) {
            log.warn("读取商品缓存失败，将查询数据库: {}", e.getMessage());
        }
        
        // 查询商品信息
        Product product = getById(id);
        Assert.notNull(product, "商品不存在");

        // 转换为VO
        ProductVO productVO = new ProductVO();
        BeanUtils.copyProperties(product, productVO);

        // 根据 categoryId 查询分类名称并回填
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                // 直接显示分类名称，不再区分级别
                productVO.setCategoryName(category.getName());
            }
        }

        // 查询商品规格
        List<ProductSku> skus = productSkuMapper.selectByProductId(id);
        if (skus != null && !skus.isEmpty()) {
            // 转换为VO
            List<ProductSkuVO> skuVOs = skus.stream()
                    .map(sku -> {
                        ProductSkuVO skuVO = new ProductSkuVO();
                        BeanUtils.copyProperties(sku, skuVO);
                        return skuVO;
                    })
                    .collect(Collectors.toList());
            productVO.setSkus(skuVOs);
        }

        // 写入缓存
        try {
            redisUtils.set(cacheKey, productVO, CACHE_EXPIRE_SECONDS);
        } catch (Exception e) {
            log.warn("写入商品缓存失败: {}", e.getMessage());
        }

        return productVO;
    }

    /**
     * 分页查询商品
     * @param page 当前页码
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param part 牛肉部位
     * @param grade 等级
     * @param sort 排序字段
     * @param order 排序方式
     * @param showAll 是否显示所有商品
     * @return 分页结果
     */
    @Override
    public IPage<ProductVO> getProductPage(Page<Product> page, Long categoryId, String keyword, String part, String grade, String sort, String order, boolean showAll) {
        // 先查总数，再查分页数据
        long total = productMapper.selectProductPageCount(categoryId, keyword, part, grade, showAll);
        long offset = (page.getCurrent() - 1) * page.getSize();
        IPage<Product> productPage = productMapper.selectProductPage(page, offset, categoryId, keyword, part, grade, sort, order, showAll);

        // 构建分页结果，转换为ProductVO
        IPage<ProductVO> resultPage = new Page<>();
        List<ProductVO> productVOList = productPage.getRecords().stream()
                .map(this::convertToProductVO)
                .collect(Collectors.toList());

        resultPage.setRecords(productVOList);
        resultPage.setTotal(total);
        resultPage.setSize(page.getSize());
        resultPage.setCurrent(page.getCurrent());
        resultPage.setPages((long) Math.ceil(total * 1.0 / page.getSize()));
        
        return resultPage;
    }

    /**
     * 根据分类ID查询商品
     * @param categoryId 分类ID
     * @return 商品列表
     */
    @Override
    public List<ProductVO> getProductsByCategoryId(Long categoryId) {
        Assert.notNull(categoryId, "分类ID不能为空");
        
        List<Product> products = productMapper.selectByCategoryId(categoryId);
        return convertToProductVOList(products);
    }

    /**
     * 根据关键词搜索商品
     * @param keyword 关键词
     * @return 商品列表
     */
    @Override
    public List<ProductVO> searchProducts(String keyword) {
        Assert.notNull(keyword, "关键词不能为空");
        
        List<Product> products = productMapper.selectByKeyword(keyword);
        return convertToProductVOList(products);
    }

    /**
     * 根据牛肉部位查询商品
     * @param part 牛肉部位
     * @return 商品列表
     */
    @Override
    public List<ProductVO> getProductsByPart(String part) {
        Assert.notNull(part, "牛肉部位不能为空");
        
        List<Product> products = productMapper.selectByPart(part);
        return convertToProductVOList(products);
    }

    /**
     * 根据等级查询商品
     * @param grade 等级
     * @return 商品列表
     */
    @Override
    public List<ProductVO> getProductsByGrade(String grade) {
        Assert.notNull(grade, "等级不能为空");
        
        List<Product> products = productMapper.selectByGrade(grade);
        return convertToProductVOList(products);
    }

    /**
     * 添加商品
     * @param product 商品信息
     * @return 商品详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO addProduct(Product product) {
        Assert.notNull(product, "商品信息不能为空");
        
        // 设置创建时间和更新时间
        Date now = new Date();
        product.setCreateTime(now);
        product.setUpdateTime(now);
        
        // 保存商品
        save(product);

        // 清除商品列表缓存
        evictProductListCache();

        // 返回商品详情
        return getProductDetail(product.getId());
    }

    /**
     * 更新商品
     * @param product 商品信息
     * @return 商品详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO updateProduct(Product product) {
        Assert.notNull(product, "商品信息不能为空");
        Assert.notNull(product.getId(), "商品ID不能为空");
        
        // 检查商品是否存在
        Product existingProduct = getById(product.getId());
        Assert.notNull(existingProduct, "商品不存在");

        // 设置更新时间
        product.setUpdateTime(new Date());
        
        // 更新商品
        updateById(product);

        // 清除该商品缓存和列表缓存
        evictProductCache(product.getId());

        // 返回商品详情
        return getProductDetail(product.getId());
    }

    /**
     * 删除商品
     * @param id 商品ID
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        Assert.notNull(id, "商品ID不能为空");
        
        // 检查商品是否存在
        Product product = getById(id);
        Assert.notNull(product, "商品不存在");

        // 删除商品规格
        productSkuMapper.deleteByProductId(id);
        
        // 删除商品
        boolean result = removeById(id);
        if (result) {
            evictProductCache(id);
        }
        return result;
    }

    /**
     * 保存商品（支持多规格）
     * @param product 商品信息
     * @param skus 规格列表
     * @return 商品详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO saveProductWithSkus(Product product, List<ProductSku> skus) {
        Assert.notNull(product, "商品信息不能为空");
        
        Date now = new Date();
        
        // 未选分类时给默认值，避免 DB 字段 category_id NOT NULL 报错（若已执行 migration 可改为允许 NULL）
        if (product.getCategoryId() == null) {
            List<Category> first = categoryMapper.selectList(
                    new QueryWrapper<Category>().orderByAsc("id").last("LIMIT 1"));
            if (!first.isEmpty()) {
                product.setCategoryId(first.get(0).getId());
            } else {
                product.setCategoryId(1L);
                log.warn("未找到任何分类，商品 category_id 使用默认值 1；建议执行 docs/migration-product-category-nullable.sql 或先创建分类");
            }
        }
        
        // 保存商品
        if (product.getId() == null) {
            // 新增商品
            product.setCreateTime(now);
            product.setUpdateTime(now);
            save(product);
        } else {
            // 更新商品
            product.setUpdateTime(now);
            updateById(product);
            
            // 删除旧规格
            productSkuMapper.deleteByProductId(product.getId());
        }
        
        // 保存新规格
        Assert.notEmpty(skus, "商品必须至少添加一种规格");
        // 检查规格库存总和是否超过商品总库存
        Integer totalStock = product.getStock();
        if (totalStock != null) {
            // 当只有一种规格时，将该规格的库存数设置为商品总库存数
            if (skus.size() == 1) {
                ProductSku sku = skus.get(0);
                sku.setStock(totalStock);
            } else {
                // 检查规格库存总和是否超过商品总库存
                int skuStockSum = 0;
                for (ProductSku sku : skus) {
                    if (sku.getStock() != null) {
                        skuStockSum += sku.getStock();
                    }
                }
                Assert.isTrue(skuStockSum <= totalStock, "所有规格的库存总和不能超过商品总库存");
            }
        }
        
        // 设置商品ID和时间
        for (ProductSku sku : skus) {
            sku.setProductId(product.getId());
            sku.setCreateTime(now);
            sku.setUpdateTime(now);
        }
        // 批量插入
        productSkuMapper.insertBatch(skus);
        
        // 清除商品缓存
        evictProductCache(product.getId());
        
        // 返回商品详情
        return getProductDetail(product.getId());
    }

    /**
     * 更新商品状态
     * @param id 商品ID
     * @param status 商品状态
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProductStatus(Long id, Integer status) {
        Assert.notNull(id, "商品ID不能为空");
        Assert.notNull(status, "商品状态不能为空");
        
        // 检查商品是否存在
        Product product = getById(id);
        Assert.notNull(product, "商品不存在");

        // 更新状态
        product.setStatus(status);
        product.setUpdateTime(new Date());
        boolean result = updateById(product);
        if (result) {
            evictProductCache(id);
        }
        return result;
    }

    /**
     * 锁定库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃）
     * @param quantity 数量
     * @return 是否锁定成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockStock(Long productId, Long skuId, Integer quantity) {
        // 直接操作商品总库存
        Product product = getById(productId);
        Assert.notNull(product, "商品不存在");
        
        // 检查库存
        if (product.getStock() < quantity) {
            return false;
        }
        
        // 更新库存
        product.setStock(product.getStock() - quantity);
        product.setUpdateTime(new Date());
        return updateById(product);
    }

    /**
     * 释放库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃）
     * @param quantity 数量
     * @return 是否释放成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Long productId, Long skuId, Integer quantity) {
        // 直接操作商品总库存
        Product product = getById(productId);
        Assert.notNull(product, "商品不存在");
        
        // 更新库存
        product.setStock(product.getStock() + quantity);
        product.setUpdateTime(new Date());
        return updateById(product);
    }

    /**
     * 扣除库存
     * @param productId 商品ID
     * @param skuId 规格ID（已废弃）
     * @param quantity 数量
     * @return 是否扣除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long productId, Long skuId, Integer quantity) {
        // 复用锁定库存的逻辑，因为都是扣减库存
        return lockStock(productId, skuId, quantity);
    }

    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    @Override
    public List<ProductVO> getHotProducts(Integer limit) {
        Assert.notNull(limit, "数量限制不能为空");
        
        List<Product> products = productMapper.selectHotProducts(limit);
        return convertToProductVOList(products);
    }

    /**
     * 获取推荐商品
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    @Override
    public List<ProductVO> getRecommendedProducts(Long userId, Integer limit) {
        Assert.notNull(userId, "用户ID不能为空");
        Assert.notNull(limit, "数量限制不能为空");
        
        List<Product> products = productMapper.selectRecommendedProducts(userId, limit);
        
        // 如果没有推荐结果，返回热门商品
        if (products == null || products.isEmpty()) {
            log.info("未找到推荐商品，返回热门商品");
            return getHotProducts(limit);
        }
        
        return convertToProductVOList(products);
    }

    /**
     * 根据ID列表获取商品
     * @param ids 商品ID列表
     * @return 商品列表
     */
    @Override
    public List<ProductVO> getProductsByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 一次性查询所有商品，提高性能
        List<Product> products = lambdaQuery()
                .in(Product::getId, ids)
                .eq(Product::getStatus, PRODUCT_STATUS_ON_SHELF) // 只获取上架商品
                .list();
        
        // 将商品转换为VO
        List<ProductVO> productVOs = convertToProductVOList(products);
        
        // 创建ID到商品VO的映射
        Map<Long, ProductVO> productMap = productVOs.stream()
                .collect(Collectors.toMap(ProductVO::getId, vo -> vo));
        
        // 严格按照ID列表顺序返回商品
        List<ProductVO> result = new ArrayList<>();
        for (Long id : ids) {
            ProductVO vo = productMap.get(id);
            if (vo != null) {
                result.add(vo);
            }
        }
        
        return result;
    }



    // ==================== 私有工具方法 ====================

    /**
     * 清除单个商品缓存
     */
    private void evictProductCache(Long productId) {
        try {
            redisUtils.delete(CACHE_PRODUCT_DETAIL + productId);
            evictProductListCache();
        } catch (Exception e) {
            log.warn("清除商品缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 清除商品列表缓存
     */
    private void evictProductListCache() {
        try {
            redisUtils.deleteByPrefix(CACHE_PRODUCT_LIST);
            redisUtils.deleteByPrefix(CACHE_PRODUCT_HOT);
        } catch (Exception e) {
            log.warn("清除商品列表缓存失败: {}", e.getMessage());
        }
    }
    
    /**
     * 将商品列表转换为VO列表
     * @param products 商品列表
     * @return VO列表
     */
    private List<ProductVO> convertToProductVOList(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }
        
        return products.stream()
                .map(this::convertToProductVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 将商品转换为VO
     * @param product 商品
     * @return 商品VO
     */
    private ProductVO convertToProductVO(Product product) {
        ProductVO productVO = new ProductVO();
        BeanUtils.copyProperties(product, productVO);
        
        // 根据 categoryId 查询分类名称并回填
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                // 直接显示分类名称，不再区分级别
                productVO.setCategoryName(category.getName());
            }
        }
        
        // 查询商品规格
        List<ProductSku> skus = productSkuMapper.selectByProductId(product.getId());
        if (skus != null && !skus.isEmpty()) {
            // 转换为VO
            List<ProductSkuVO> skuVOs = skus.stream()
                    .map(sku -> {
                        ProductSkuVO skuVO = new ProductSkuVO();
                        BeanUtils.copyProperties(sku, skuVO);
                        return skuVO;
                    })
                    .collect(Collectors.toList());
            productVO.setSkus(skuVOs);
        }
        
        return productVO;
    }
    

}