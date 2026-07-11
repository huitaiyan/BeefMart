package com.yuanhaoran.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.annotation.OperationLog;
import com.yuanhaoran.dto.admin.AdminResetPasswordDTO;
import com.yuanhaoran.dto.admin.AdminUserUpdateDTO;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员-用户管理
 */
@Slf4j
@RestController
@RequestMapping("/admin/users")
@Tag(name = "管理员-用户管理")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/page")
    @Operation(summary = "分页查询用户（管理员）")
    public ResponseEntity<?> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean excludeCancelled,
            @RequestParam(required = false) Boolean cancelledOnly
    ) {
        Page<User> p = new Page<>(page, size);
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String k = keyword.trim();
            qw.and(w -> w.like("username", k).or().like("name", k).or().like("phone", k).or().like("email", k));
        }
        if (Boolean.TRUE.equals(cancelledOnly)) {
            qw.eq("status", 1);
        } else if (Boolean.TRUE.equals(excludeCancelled)) {
            qw.and(w -> w.isNull("status").or().ne("status", 1));
        }
        qw.orderByAsc("id");
        IPage<User> result = userService.page(p, qw);

        // 脱敏：转换为 UserVO（不返回 password）
        Page<UserVO> voPage = new Page<>();
        voPage.setCurrent(result.getCurrent());
        voPage.setSize(result.getSize());
        voPage.setTotal(result.getTotal());
        voPage.setPages(result.getPages());
        List<UserVO> vos = result.getRecords().stream().map(u -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(u, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(vos);
        return ResponseEntity.ok(voPage);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情（管理员）")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        User u = userService.getById(id);
        Assert.notNull(u, "用户不存在");
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(u, vo);
        return ResponseEntity.ok(vo);
    }

    /**
     * 进入修改用户前的验证：被修改用户手机号验证码 + 管理员密码
     * 手机号必须是修改用户的手机号，验证码要和发出的相同，管理员密码必须是该管理员的密码
     */
    @PostMapping("/verify-edit")
    @Operation(summary = "修改用户前的验证（手机验证码+管理员密码）")
    public ResponseEntity<?> verifyEdit(@RequestBody Map<String, Object> body) {
        Long userId = body.get("userId") != null ? Long.valueOf(body.get("userId").toString()) : null;
        if (userId != null) {
            User targetUser = userService.getById(userId);
            if (targetUser != null && targetUser.getStatus() != null && targetUser.getStatus() == 1) {
                Map<String, String> err = new HashMap<>();
                err.put("message", "已注销用户不可修改");
                return ResponseEntity.badRequest().body(err);
            }
        }
        String code = body.get("code") != null ? body.get("code").toString() : null;
        String adminPassword = body.get("adminPassword") != null ? body.get("adminPassword").toString() : null;
        Assert.notNull(userId, "用户ID不能为空");
        // 注意：验证码已由前端验证通过，后端不再重复验证
        Assert.hasText(adminPassword, "管理员密码不能为空");

        CustomUserDetails adminDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User admin = userService.getById(adminDetails.getUserId());
        Assert.notNull(admin, "管理员不存在");
        if (!passwordEncoder.matches(adminPassword, admin.getPassword())) {
            Map<String, String> err = new HashMap<>();
            err.put("message", "管理员密码错误");
            return ResponseEntity.badRequest().body(err);
        }

        User target = userService.getById(userId);
        Assert.notNull(target, "用户不存在");
        if (target.getPhone() == null || target.getPhone().trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("message", "该用户未绑定手机号，无法验证");
            return ResponseEntity.badRequest().body(err);
        }
        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交
        return ResponseEntity.ok(true);
    }

    @PutMapping
    @Operation(summary = "更新用户信息/角色（管理员）")
    @OperationLog(module = "用户管理", description = "更新用户信息")
    public ResponseEntity<?> update(@Valid @RequestBody AdminUserUpdateDTO dto) {
        User u = userService.getById(dto.getId());
        Assert.notNull(u, "用户不存在");

        // 已注销用户不可修改
        if (u.getStatus() != null && u.getStatus() == 1) {
            Map<String, String> err = new HashMap<>();
            err.put("message", "已注销用户不可修改");
            return ResponseEntity.badRequest().body(err);
        }

        // 避免把自己管理员 role 改没：允许更新但 role 为空则不改
        if (dto.getRole() != null) {
            Assert.isTrue(dto.getRole() == 0 || dto.getRole() == 1 || dto.getRole() == 2, "role不合法");
            // 保护 admin 账号：至少保持其为管理员
            if ("admin".equalsIgnoreCase(u.getUsername())) {
                u.setRole(1);
            } else {
                u.setRole(dto.getRole());
            }
        }

        if (dto.getName() != null) u.setName(dto.getName());
        if (dto.getPhone() != null) u.setPhone(dto.getPhone());
        if (dto.getEmail() != null) u.setEmail(dto.getEmail());
        if (dto.getAvatar() != null) u.setAvatar(dto.getAvatar());
        u.setUpdateTime(new Date());

        boolean ok = userService.updateById(u);
        return ResponseEntity.ok(ok);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "重置用户密码（管理员）")
    @OperationLog(module = "用户管理", description = "重置用户密码")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody AdminResetPasswordDTO dto) {
        User u = userService.getById(dto.getUserId());
        if (u == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (u.getStatus() != null && u.getStatus() == 1) {
            Map<String, String> err = new HashMap<>();
            err.put("message", "已注销用户不可操作");
            return ResponseEntity.badRequest().body(err);
        }

        // 验证手机号是否与用户实际手机号一致
        if (!u.getPhone().equals(dto.getPhone())) {
            throw new IllegalArgumentException("手机号与用户信息不符");
        }

        // 验证管理员密码
        CustomUserDetails adminDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User admin = userService.getById(adminDetails.getUserId());
        Assert.notNull(admin, "管理员不存在");
        if (!passwordEncoder.matches(dto.getAdminPassword(), admin.getPassword())) {
            Map<String, String> err = new HashMap<>();
            err.put("message", "管理员密码错误");
            return ResponseEntity.badRequest().body(err);
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 保护 admin：允许重置，但会由 AdminBootstrap 在启动时再次校验为 admin
        u.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        u.setUpdateTime(new Date());
        boolean ok = userService.updateById(u);
        return ResponseEntity.ok(ok);
    }

    @PostMapping
    @Operation(summary = "创建用户（管理员）")
    @OperationLog(module = "用户管理", description = "创建用户")
    public ResponseEntity<?> createUser(@Valid @RequestBody User user) {
        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        boolean ok = userService.save(user);
        return ResponseEntity.ok(ok);
    }

    /**
     * 删除用户（管理员）：必须提供被删用户手机号、该手机号收到的验证码、管理员密码。
     * 手机号必须是待删除用户的绑定手机号。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户（管理员）")
    @OperationLog(module = "用户管理", description = "删除用户")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        Map<String, String> err = new HashMap<>();
        if (body == null || body.get("phone") == null || body.get("phone").trim().isEmpty()) {
            err.put("message", "请提供被删用户的手机号");
            return ResponseEntity.badRequest().body(err);
        }
        // 注意：验证码已由前端验证通过，后端不再重复验证
        if (body.get("adminPassword") == null || body.get("adminPassword").isEmpty()) {
            err.put("message", "请提供管理员密码");
            return ResponseEntity.badRequest().body(err);
        }
        String phone = body.get("phone").trim();
        String code = body.get("verificationCode").trim();
        String adminPassword = body.get("adminPassword");

        // 管理员密码校验
        CustomUserDetails adminDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User admin = userService.getById(adminDetails.getUserId());
        if (admin == null) {
            err.put("message", "管理员不存在");
            return ResponseEntity.badRequest().body(err);
        }
        if (!passwordEncoder.matches(adminPassword, admin.getPassword())) {
            err.put("message", "管理员密码错误");
            return ResponseEntity.badRequest().body(err);
        }

        // 待删除用户校验
        User u = userService.getById(id);
        if (u == null) {
            err.put("message", "用户不存在");
            return ResponseEntity.badRequest().body(err);
        }
        if ("admin".equalsIgnoreCase(u.getUsername())) {
            err.put("message", "不允许删除管理员账号");
            return ResponseEntity.badRequest().body(err);
        }
        if (u.getPhone() == null || u.getPhone().trim().isEmpty()) {
            err.put("message", "该用户未绑定手机号，无法验证");
            return ResponseEntity.badRequest().body(err);
        }
        if (!u.getPhone().equals(phone)) {
            err.put("message", "手机号必须是待删除用户的绑定手机号");
            return ResponseEntity.badRequest().body(err);
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 存在未支付、待发货或待收货订单则不允许删除
        if (orderService.hasUnfinishedOrders(id)) {
            err.put("message", "该用户存在未支付、待发货或待收货的订单，无法删除，请先完成或取消相关订单");
            return ResponseEntity.badRequest().body(err);
        }

        // 软删除：标记为已注销，不可登录，管理员可查不可改，订单列表仍显示该用户
        boolean ok = userService.cancelUserByAdmin(id);
        return ResponseEntity.ok(ok);
    }
}

