package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Order;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 */
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 根据用户ID查询订单列表
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> selectByUserId(Long userId);

    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order selectByOrderNo(String orderNo);
    
    /**
     * 根据订单号和用户ID查询订单
     * @param orderNo 订单号
     * @param userId 用户ID
     * @return 订单信息
     */
    Order selectByOrderNoAndUserId(String orderNo, Long userId);

    /**
     * 分页查询订单
     * @param page 分页对象
     * @param userId 用户ID
     * @param status 订单状态
     * @return 分页结果
     */
    IPage<Order> selectUserOrderPage(@Param("page") Page<Order> page, @Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 分页查询所有订单（管理员）
     * @param page 分页对象
     * @param status 订单状态
     * @param keyword 关键词
     * @return 分页结果
     */
    IPage<Order> selectAdminPage(@Param("page") Page<Order> page, @Param("status") Integer status, @Param("keyword") String keyword);

}