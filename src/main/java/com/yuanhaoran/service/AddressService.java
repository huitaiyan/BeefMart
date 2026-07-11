package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.Address;
import com.yuanhaoran.dto.AddressDTO;

import java.util.List;

/**
 * 地址服务接口
 */
public interface AddressService extends IService<Address> {

    /**
     * 添加地址
     * @param userId 用户ID
     * @param addressDTO 地址信息
     * @return 添加的地址
     */
    Address addAddress(Long userId, AddressDTO addressDTO);

    /**
     * 更新地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @param addressDTO 地址信息
     * @return 更新后的地址
     */
    Address updateAddress(Long userId, Long addressId, AddressDTO addressDTO);

    /**
     * 删除地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 是否删除成功
     */
    boolean deleteAddress(Long userId, Long addressId);

    /**
     * 获取用户的地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> getAddressList(Long userId);

    /**
     * 获取用户的默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    Address getDefaultAddress(Long userId);

    /**
     * 根据ID获取地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 地址信息
     */
    Address getAddressById(Long userId, Long addressId);

    /**
     * 设置默认地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 是否设置成功
     */
    boolean setDefaultAddress(Long userId, Long addressId);

}