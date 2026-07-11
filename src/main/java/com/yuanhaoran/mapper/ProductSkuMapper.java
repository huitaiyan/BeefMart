package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.ProductSku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品规格Mapper接口
 */
@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSku> {

    /**
     * 根据商品ID查询规格列表
     * @param productId 商品ID
     * @return 规格列表
     */
    List<ProductSku> selectByProductId(@Param("productId") Long productId);

    /**
     * 根据商品ID删除所有规格
     * @param productId 商品ID
     * @return 删除数量
     */
    int deleteByProductId(@Param("productId") Long productId);

    /**
     * 批量插入规格
     * @param skus 规格列表
     * @return 插入数量
     */
    int insertBatch(@Param("skus") List<ProductSku> skus);

}