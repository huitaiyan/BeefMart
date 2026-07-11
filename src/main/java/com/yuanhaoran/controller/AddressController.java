package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.AddressService;
import com.yuanhaoran.dto.AddressDTO;
import com.yuanhaoran.entity.Address;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.util.List;

/**
 * 地址控制器
 */
@Slf4j
@RestController
@RequestMapping("/address")
@Tag(name = "地址管理")
@Validated
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 添加地址
     * @param addressDTO 地址信息
     * @return 添加的地址
     */
    @PostMapping
    @Operation(summary = "添加地址")
    public ResponseEntity<?> addAddress(@Valid @RequestBody AddressDTO addressDTO) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        Address address = addressService.addAddress(userId, addressDTO);
        return ResponseEntity.ok(address);
    }

    /**
     * 更新地址
     * @param addressId 地址ID
     * @param addressDTO 地址信息
     * @return 更新后的地址
     */
    @PutMapping("/{addressId}")
    @Operation(summary = "更新地址")
    public ResponseEntity<?> updateAddress(@PathVariable Long addressId, @Valid @RequestBody AddressDTO addressDTO) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        Address address = addressService.updateAddress(userId, addressId, addressDTO);
        return ResponseEntity.ok(address);
    }

    /**
     * 删除地址
     * @param addressId 地址ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{addressId}")
    @Operation(summary = "删除地址")
    public ResponseEntity<?> deleteAddress(@PathVariable Long addressId) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        boolean result = addressService.deleteAddress(userId, addressId);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取地址列表
     * @return 地址列表
     */
    @GetMapping
    @Operation(summary = "获取地址列表")
    public ResponseEntity<?> getAddressList() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        List<Address> addresses = addressService.getAddressList(userId);
        return ResponseEntity.ok(addresses);
    }

    /**
     * 获取默认地址
     * @return 默认地址
     */
    @GetMapping("/default")
    @Operation(summary = "获取默认地址")
    public ResponseEntity<?> getDefaultAddress() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        Address address = addressService.getDefaultAddress(userId);
        return ResponseEntity.ok(address);
    }

    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @return 是否设置成功
     */
    @PutMapping("/{addressId}/default")
    @Operation(summary = "设置默认地址")
    public ResponseEntity<?> setDefaultAddress(@PathVariable Long addressId) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        boolean result = addressService.setDefaultAddress(userId, addressId);
        return ResponseEntity.ok(result);
    }

}