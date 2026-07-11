package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.Address;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 地址Mapper接口
 */
public interface AddressMapper extends BaseMapper<Address> {

    /**
     * 根据用户ID查询地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> selectByUserId(Long userId);

    /**
     * 根据用户ID查询默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    Address selectDefaultByUserId(Long userId);

    /**
     * 根据ID查询地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 地址信息
     */
    Address selectById(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 更新用户的所有地址为非默认
     * @param userId 用户ID
     * @return 更新结果
     */
    int updateAllNonDefault(Long userId);

}