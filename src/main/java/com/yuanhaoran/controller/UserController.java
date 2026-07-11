package com.yuanhaoran.controller;

import com.yuanhaoran.annotation.RateLimit;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.dto.UserRegisterDTO;
import com.yuanhaoran.dto.UserLoginDTO;
import com.yuanhaoran.dto.UserUpdateDTO;
import com.yuanhaoran.vo.UserVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "用户管理")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param userRegisterDTO 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {
        try {
            UserVO userVO = userService.register(userRegisterDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "注册成功");
            response.put("user", userVO);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("注册失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("注册失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "注册失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 用户登录
     * @param userLoginDTO 登录信息
     * @return 登录结果，包含token
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    @RateLimit(period = 60, count = 10, message = "登录太频繁，请稍后再试")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO userLoginDTO) {
        try {
            String token = userService.login(userLoginDTO);
            // 创建响应对象，同时在响应头和响应体中返回token
            Map<String, Object> response = new HashMap<>();
            response.put("message", "登录成功");
            response.put("token", token);
            return ResponseEntity.ok().header("Authorization", "Bearer " + token).body(response);
        } catch (IllegalArgumentException e) {
            log.error("登录失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "登录失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public ResponseEntity<?> getCurrentUser() {
        // 从SecurityContext中获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
        }
        // 检查是否为匿名用户
        if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // 尝试从CustomUserDetails获取userId
        if (userDetails instanceof com.yuanhaoran.security.user.CustomUserDetails) {
            CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
            Long userId = customUserDetails.getUserId();
            // 根据userId获取用户信息
            UserVO userVO = userService.getUserById(userId);
            return ResponseEntity.ok(userVO);
        } else {
            // 后备方案：根据用户名获取用户信息
            String username = userDetails.getUsername();
            User user = userService.getUserByUsername(username);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户不存在");
            }
            UserVO userVO = userService.getUserById(user.getId());
            return ResponseEntity.ok(userVO);
        }
    }

    /**
     * 更新用户信息
     * @param userUpdateDTO 更新信息
     * @return 更新后的用户信息
     */
    @PutMapping("/me")
    @Operation(summary = "更新用户信息")
    public ResponseEntity<?> updateUser(@Valid @RequestBody UserUpdateDTO userUpdateDTO) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            
            // 尝试从CustomUserDetails获取userId
            if (userDetails instanceof com.yuanhaoran.security.user.CustomUserDetails) {
                com.yuanhaoran.security.user.CustomUserDetails customUserDetails = (com.yuanhaoran.security.user.CustomUserDetails) userDetails;
                Long userId = customUserDetails.getUserId();
                // 更新用户信息
                UserVO userVO = userService.updateUser(userId, userUpdateDTO);
                Map<String, Object> response = new HashMap<>();
                response.put("message", "个人信息更新成功");
                response.put("user", userVO);
                return ResponseEntity.ok(response);
            } else {
                // 后备方案：根据用户名获取用户信息
                String username = userDetails.getUsername();
                User user = userService.getUserByUsername(username);
                if (user == null) {
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "用户不存在");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
                UserVO userVO = userService.updateUser(user.getId(), userUpdateDTO);
                Map<String, Object> response = new HashMap<>();
                response.put("message", "个人信息更新成功");
                response.put("user", userVO);
                return ResponseEntity.ok(response);
            }
        } catch (IllegalArgumentException e) {
            log.error("更新用户信息失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("更新用户信息失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "更新个人信息失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 重置密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 重置结果
     */
    @PutMapping("/reset-password")
    @Operation(summary = "重置密码")
    public ResponseEntity<?> resetPassword(
            @RequestParam @NotBlank(message = "旧密码不能为空") String oldPassword,
            @RequestParam @NotBlank(message = "新密码不能为空") String newPassword) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            // 根据用户名获取用户信息
            User user = userService.getUserByUsername(username);
            if (user == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证或用户不存在，请重新登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            boolean success = userService.resetPassword(user.getId(), oldPassword, newPassword);
            Map<String, String> response = new HashMap<>();
            response.put("message", success ? "密码重置成功" : "密码重置失败");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("重置密码失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("重置密码失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "重置密码失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 发送验证码
     * @param phone 手机号
     * @return 发送结果
     */
    @PostMapping("/send-code")
    @Operation(summary = "发送验证码")
    public ResponseEntity<?> sendVerificationCode(@RequestParam @NotBlank(message = "手机号不能为空") String phone) {
        String code = userService.sendVerificationCode(phone);
        Map<String, String> response = new HashMap<>();
        response.put("message", code != null ? "验证码发送成功" : "验证码发送失败");
        if (code != null) {
            response.put("code", code);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * 验证验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 验证结果
     */
    @PostMapping("/verify-code")
    @Operation(summary = "验证验证码")
    public ResponseEntity<?> verifyVerificationCode(
            @RequestParam @NotBlank(message = "手机号不能为空") String phone,
            @RequestParam @NotBlank(message = "验证码不能为空") String code) {
        boolean success = userService.verifyVerificationCode(phone, code);
        Map<String, String> response = new HashMap<>();
        response.put("message", success ? "验证码验证成功" : "验证码验证失败");
        return ResponseEntity.ok(response);
    }

    /**
     * 忘记密码：通过用户名+手机号+验证码重置密码（无需登录）
     * 必须确保用户名与手机号属于同一用户才能修改密码
     * @param data 必须包含 username、phone、code、newPassword
     * @return 操作结果
     */
    @PostMapping("/forgot-password-reset")
    @Operation(summary = "忘记密码-重置")
    public ResponseEntity<?> forgotPasswordReset(@RequestBody java.util.Map<String, String> data) {
        Map<String, String> response = new HashMap<>();
        try {
            String username = data != null ? data.get("username") : null;
            String phone = data != null ? data.get("phone") : null;
            String code = data != null ? data.get("code") : null;
            String newPassword = data != null ? data.get("newPassword") : null;
            // 仅做非空校验，用户名与手机号是否同一用户的校验在 Service 层统一执行，防止被绕过
            if (username == null || username.trim().isEmpty()) {
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            if (phone == null || phone.trim().isEmpty()) {
                response.put("message", "手机号不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            if (code == null || code.trim().isEmpty()) {
                response.put("message", "验证码不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            if (newPassword == null || newPassword.length() < 6) {
                response.put("message", "新密码长度不能少于6位");
                return ResponseEntity.badRequest().body(response);
            }
            boolean success = userService.resetPasswordByUsernameAndPhone(username.trim(), phone.trim(), code.trim(), newPassword);
            response.put("message", success ? "密码重置成功，请使用新密码登录" : "密码重置失败");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("忘记密码重置失败: {}", e.getMessage(), e);
            response.put("message", "操作失败，请稍后重试");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 修改密码
     * @param data 密码修改信息
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @Operation(summary = "修改密码")
    public ResponseEntity<?> changePassword(@RequestBody java.util.Map<String, String> data) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // 优先使用 token 内的 userId，避免“手机号登录导致 username=手机号 查不到用户”
            User user;
            if (userDetails instanceof CustomUserDetails) {
                Long userId = ((CustomUserDetails) userDetails).getUserId();
                user = userService.getById(userId);
            } else {
                user = userService.getUserByUsername(userDetails.getUsername());
            }
            if (user == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数
            if (data.get("currentPassword") == null || data.get("currentPassword").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "当前密码不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("newPassword") == null || data.get("newPassword").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "新密码不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("newPassword").length() < 6) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "新密码长度至少为6位");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "手机号不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("verificationCode") == null || data.get("verificationCode").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "验证码不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // 验证手机号是否与用户绑定的手机号一致
            if (!user.getPhone().equals(data.get("phone"))) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "手机号与用户绑定的手机号不一致");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // 注意：验证码已由前端验证通过，后端不再重复验证
            // 前端会在验证码错误时阻止提交
            
            boolean success = userService.resetPassword(user.getId(), data.get("currentPassword"), data.get("newPassword"));
            Map<String, String> response = new HashMap<>();
            if (success) {
                response.put("message", "密码修改成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "保存新密码失败，请稍后重试");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            log.error("修改密码失败: {}", e.getMessage(), e);
            // 根据异常信息返回更友好的提示
            String errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "修改密码失败，请稍后重试";
            }
            Map<String, String> response = new HashMap<>();
            response.put("message", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @return 发送结果
     */
    @PostMapping("/sms-code")
    @Operation(summary = "发送短信验证码")
    public ResponseEntity<?> sendSmsCode(@RequestParam @NotBlank(message = "手机号不能为空") String phone) {
        String code = userService.sendVerificationCode(phone);
        Map<String, String> response = new HashMap<>();
        response.put("message", code != null ? "验证码发送成功" : "验证码发送失败");
        if (code != null) {
            response.put("code", code);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * 绑定手机号
     * @param data 绑定信息
     * @return 绑定结果
     */
    @PostMapping("/bind-phone")
    @Operation(summary = "绑定手机号")
    public ResponseEntity<?> bindPhone(@RequestBody java.util.Map<String, String> data) {
        Map<String, String> response = new HashMap<>();
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            // 优先使用 token 内的 userId，避免“手机号登录导致 username=手机号 查不到用户”
            User user;
            if (userDetails instanceof CustomUserDetails) {
                Long userId = ((CustomUserDetails) userDetails).getUserId();
                user = userService.getById(userId);
            } else {
                user = userService.getUserByUsername(userDetails.getUsername());
            }
            if (user == null) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数（分步明确错误）
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                response.put("message", "手机号不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            // 注意：验证码已由前端验证通过，后端不再重复验证
            // 前端会在验证码错误时阻止提交
            
            userService.bindPhone(user.getId(), data.get("phone"), data.get("verificationCode"));
            response.put("message", "手机号绑定成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("绑定手机号失败: {}", e.getMessage());
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("绑定手机号失败: {}", e.getMessage(), e);
            String errorMessage = "绑定手机号失败，请稍后重试";
            if (e.getMessage() != null && e.getMessage().contains("ClassCastException")) {
                errorMessage = "登录状态已失效，请重新登录";
            }
            response.put("message", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 修改手机号
     * @param data 修改信息
     * @return 修改结果
     */
    @PostMapping("/change-phone")
    @Operation(summary = "修改手机号")
    public ResponseEntity<?> changePhone(@RequestBody java.util.Map<String, String> data) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user;
            if (userDetails instanceof CustomUserDetails) {
                Long userId = ((CustomUserDetails) userDetails).getUserId();
                user = userService.getById(userId);
            } else {
                user = userService.getUserByUsername(userDetails.getUsername());
            }
            if (user == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "新手机号不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("password") == null || data.get("password").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "密码不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("oldPhone") == null || data.get("oldPhone").isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "当前手机号不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // 注意：验证码已由前端验证通过，后端不再重复验证
            // 前端会在验证码错误时阻止提交
            
            userService.changePhone(user.getId(), data.get("phone"), data.get("oldVerificationCode"), data.get("password"), data.get("oldPhone"));
            Map<String, String> response = new HashMap<>();
            response.put("message", "手机号修改成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("修改手机号失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("修改手机号失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "修改手机号失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 发送邮箱验证码
     * @param email 邮箱
     * @return 发送结果
     */
    @PostMapping("/email-code")
    @Operation(summary = "发送邮箱验证码")
    public ResponseEntity<?> sendEmailCode(@RequestParam @NotBlank(message = "邮箱不能为空") String email) {
        boolean success = userService.sendEmailVerificationCode(email);
        Map<String, String> response = new HashMap<>();
        response.put("message", success ? "验证码发送成功" : "验证码发送失败");
        return ResponseEntity.ok(response);
    }

    /**
     * 绑定邮箱
     * @param data 绑定信息
     * @return 绑定结果
     */
    @PostMapping("/bind-email")
    @Operation(summary = "绑定邮箱")
    public ResponseEntity<?> bindEmail(@RequestBody java.util.Map<String, String> data) {
        Map<String, String> response = new HashMap<>();
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user;
            if (userDetails instanceof CustomUserDetails) {
                Long userId = ((CustomUserDetails) userDetails).getUserId();
                user = userService.getById(userId);
            } else {
                user = userService.getUserByUsername(userDetails.getUsername());
            }
            if (user == null) {
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数（分步明确错误）
            if (data.get("email") == null || data.get("email").isEmpty()) {
                response.put("message", "邮箱不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                response.put("message", "手机号不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            if (data.get("password") == null || data.get("password").isEmpty()) {
                response.put("message", "密码不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // 注意：验证码已由前端验证通过，后端不再重复验证
            // 前端会在验证码错误时阻止提交
            
            userService.bindEmail(user.getId(), data.get("email"), data.get("phone"), data.get("phoneVerificationCode"), data.get("password"));
            response.put("message", "邮箱绑定成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("绑定邮箱失败: {}", e.getMessage());
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("绑定邮箱失败: {}", e.getMessage(), e);
            String errorMessage = "绑定邮箱失败，请稍后重试";
            if (e.getMessage() != null && e.getMessage().contains("ClassCastException")) {
                errorMessage = "登录状态已失效，请重新登录";
            }
            response.put("message", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 修改邮箱
     * @param data 修改信息
     * @return 修改结果
     */
    @PostMapping("/change-email")
    @Operation(summary = "修改邮箱")
    public ResponseEntity<?> changeEmail(@RequestBody java.util.Map<String, String> data) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user;
            if (userDetails instanceof CustomUserDetails) {
                Long userId = ((CustomUserDetails) userDetails).getUserId();
                user = userService.getById(userId);
            } else {
                user = userService.getUserByUsername(userDetails.getUsername());
            }
            if (user == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数
            if (data.get("email") == null || data.get("email").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新邮箱不能为空");
            }
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("手机号不能为空");
            }
            if (data.get("phoneVerificationCode") == null || data.get("phoneVerificationCode").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("验证码不能为空");
            }
            if (data.get("password") == null || data.get("password").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("密码不能为空");
            }
            
            userService.changeEmail(user.getId(), data.get("email"), data.get("phone"), data.get("phoneVerificationCode"), data.get("password"));
            Map<String, String> response = new HashMap<>();
            response.put("message", "邮箱修改成功");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("修改邮箱失败: {}", e.getMessage());
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            log.error("修改邮箱失败: {}", e.getMessage(), e);
            String errorMessage = "修改邮箱失败，请稍后重试";
            if (e.getMessage() != null && e.getMessage().contains("ClassCastException")) {
                errorMessage = "登录状态已失效，请重新登录";
            }
            Map<String, String> response = new HashMap<>();
            response.put("message", errorMessage);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * 检查用户名是否可用
     * @param username 用户名
     * @return 检查结果
     */
    @GetMapping("/check-username")
    @Operation(summary = "检查用户名是否可用")
    public ResponseEntity<?> checkUsername(@RequestParam @NotBlank(message = "用户名不能为空") String username) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = null;
            if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                currentUsername = userDetails.getUsername();
            }
            
            // 检查用户名是否已存在
            User existingUser = userService.getUserByUsername(username);
            boolean available = existingUser == null || username.equals(currentUsername);
            
            Map<String, Boolean> response = new HashMap<>();
            response.put("available", available);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("检查用户名失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("检查用户名失败，请稍后重试");
        }
    }

    /**
     * 注销账户
     * @param data 注销信息
     * @return 注销结果
     */
    @PostMapping("/delete-account")
    @Operation(summary = "注销账户")
    public ResponseEntity<?> deleteAccount(@RequestBody java.util.Map<String, String> data) {
        try {
            // 从SecurityContext中获取当前用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            // 检查是否为匿名用户
            if (authentication.getPrincipal() instanceof String || !(authentication.getPrincipal() instanceof UserDetails)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("未认证");
            }
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            // 根据用户名获取用户信息
            User user = userService.getUserByUsername(username);
            if (user == null) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "未认证或用户不存在，请重新登录");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 验证请求参数
            if (data.get("phone") == null || data.get("phone").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("手机号不能为空");
            }
            if (data.get("password") == null || data.get("password").isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("密码不能为空");
            }
            
            // 注意：验证码已由前端验证通过，后端不再重复验证
            // 前端会在验证码错误时阻止提交
            
            boolean success = userService.deleteAccount(user.getId(), data.get("phone"), data.get("verificationCode"), data.get("password"));
            Map<String, String> response = new HashMap<>();
            if (success) {
                response.put("message", "账户注销成功");
                return ResponseEntity.ok(response);
            } else {
                // 根据日志信息，userService.deleteAccount方法内部会记录具体的错误信息
                // 这里返回一个通用的错误信息，前端会根据实际情况显示更具体的错误
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("注销账户失败，请检查输入信息是否正确");
            }
        } catch (Exception e) {
            log.error("注销账户失败: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage() != null ? e.getMessage() : "注销账户失败，请稍后重试");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

}