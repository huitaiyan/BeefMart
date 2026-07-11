package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.Address;
import com.yuanhaoran.mapper.AddressMapper;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.dto.AddressDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;

/**
 * 地址服务实现类
 */
@Slf4j
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address addAddress(Long userId, AddressDTO addressDTO) {
        // 创建地址
        Address address = new Address();
        // 手动映射字段
        address.setConsignee(addressDTO.getName());
        address.setPhone(addressDTO.getPhone());
        address.setProvince(addressDTO.getProvince());
        address.setCity(addressDTO.getCity());
        address.setDistrict(addressDTO.getDistrict());
        address.setDetailAddress(addressDTO.getDetail());
        // 处理isDefault字段，直接使用Integer值
        if (addressDTO.getIsDefault() != null) {
            address.setIsDefault(addressDTO.getIsDefault());
        } else {
            address.setIsDefault(0);
        }
        address.setUserId(userId);

        // 如果设置为默认地址，先将其他地址设置为非默认
        if (address.getIsDefault() == 1) {
            addressMapper.updateAllNonDefault(userId);
        }

        // 保存地址
        save(address);
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address updateAddress(Long userId, Long addressId, AddressDTO addressDTO) {
        // 查询地址
        Address address = getAddressById(userId, addressId);
        Assert.notNull(address, "地址不存在");

        // 手动映射字段
        address.setConsignee(addressDTO.getName());
        address.setPhone(addressDTO.getPhone());
        address.setProvince(addressDTO.getProvince());
        address.setCity(addressDTO.getCity());
        address.setDistrict(addressDTO.getDistrict());
        address.setDetailAddress(addressDTO.getDetail());
        // 处理isDefault字段，直接使用Integer值
        if (addressDTO.getIsDefault() != null) {
            address.setIsDefault(addressDTO.getIsDefault());
        }

        // 如果设置为默认地址，先将其他地址设置为非默认
        if (address.getIsDefault() == 1) {
            addressMapper.updateAllNonDefault(userId);
        }

        // 保存更新
        updateById(address);
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAddress(Long userId, Long addressId) {
        // 查询地址
        Address address = getAddressById(userId, addressId);
        Assert.notNull(address, "地址不存在");

        // 删除地址
        return removeById(addressId);
    }

    @Override
    public List<Address> getAddressList(Long userId) {
        return addressMapper.selectByUserId(userId);
    }

    @Override
    public Address getDefaultAddress(Long userId) {
        return addressMapper.selectDefaultByUserId(userId);
    }

    @Override
    public Address getAddressById(Long userId, Long addressId) {
        return addressMapper.selectById(addressId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefaultAddress(Long userId, Long addressId) {
        // 查询地址，同时验证用户所有权
        Address address = getAddressById(userId, addressId);
        Assert.notNull(address, "地址不存在");

        // 将其他地址设置为非默认
        addressMapper.updateAllNonDefault(userId);

        // 将当前地址设置为默认
        address.setIsDefault(1);
        return updateById(address);
    }

}