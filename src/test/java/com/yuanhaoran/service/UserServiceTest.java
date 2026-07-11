package com.yuanhaoran.service;

import com.yuanhaoran.dto.UserLoginDTO;
import com.yuanhaoran.dto.UserRegisterDTO;
import com.yuanhaoran.dto.UserUpdateDTO;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.mapper.UserMapper;
import com.yuanhaoran.service.impl.UserServiceImpl;
import com.yuanhaoran.utils.JWTUtil;
import com.yuanhaoran.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserService 业务逻辑单元测试（Mock 方式）
 * 测试身份：普通用户（role=0）
 * 覆盖：注册、登录、获取用户、更新信息、密码重置、验证码、绑定/修改手机邮箱、注销
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 业务逻辑测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private OrderService orderService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JWTUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_ENCODED_PASSWORD = "$2a$10$encodedPassword";
    private static final String TEST_PHONE = "13800138000";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_TOKEN = "eyJhbGciOiJIUzI1NiJ9.testToken";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setUsername(TEST_USERNAME);
        testUser.setPassword(TEST_ENCODED_PASSWORD);
        testUser.setName("测试用户");
        testUser.setPhone(TEST_PHONE);
        testUser.setEmail(TEST_EMAIL);
        testUser.setRole(0);
        testUser.setStatus(0);
        testUser.setCreateTime(new Date());
        testUser.setUpdateTime(new Date());
    }

    // ======================== 注册测试 ========================

    @Nested
    @DisplayName("用户注册 (register)")
    class RegisterTests {

        @Test
        @DisplayName("正常注册 - 新用户注册成功")
        void shouldRegisterSuccessfully() {
            UserRegisterDTO dto = buildRegisterDTO();
            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(null);
            when(userMapper.selectByPhone(TEST_PHONE)).thenReturn(null);
            when(userMapper.selectByEmail(TEST_EMAIL)).thenReturn(null);
            when(passwordEncoder.encode(TEST_PASSWORD)).thenReturn(TEST_ENCODED_PASSWORD);
            when(userMapper.insert(any(User.class))).thenReturn(1);

            UserVO result = userService.register(dto);

            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertEquals("普通用户", result.getRoleName());
            verify(passwordEncoder).encode(TEST_PASSWORD);
        }

        @Test
        @DisplayName("用户名重复 - 应抛出异常")
        void shouldFailWhenUsernameDuplicate() {
            UserRegisterDTO dto = buildRegisterDTO();
            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(testUser);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.register(dto));
            assertEquals("用户名已存在", ex.getMessage());
        }

        @Test
        @DisplayName("手机号重复 - 应抛出异常")
        void shouldFailWhenPhoneDuplicate() {
            UserRegisterDTO dto = buildRegisterDTO();
            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(null);
            when(userMapper.selectByPhone(TEST_PHONE)).thenReturn(testUser);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.register(dto));
            assertEquals("手机号已被注册", ex.getMessage());
        }

        @Test
        @DisplayName("邮箱重复 - 应抛出异常")
        void shouldFailWhenEmailDuplicate() {
            UserRegisterDTO dto = buildRegisterDTO();
            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(null);
            when(userMapper.selectByPhone(TEST_PHONE)).thenReturn(null);
            when(userMapper.selectByEmail(TEST_EMAIL)).thenReturn(testUser);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.register(dto));
            assertEquals("邮箱已被注册", ex.getMessage());
        }
    }

    // ======================== 登录测试 ========================

    @Nested
    @DisplayName("用户登录 (login)")
    class LoginTests {

        @Test
        @DisplayName("用户名+密码正确 - 登录成功返回Token")
        void shouldLoginSuccessWithUsername() {
            UserLoginDTO dto = new UserLoginDTO();
            dto.setUsername(TEST_USERNAME);
            dto.setPassword(TEST_PASSWORD);

            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);
            when(jwtUtil.generateToken(TEST_USER_ID, TEST_USERNAME, 0)).thenReturn(TEST_TOKEN);

            String token = userService.login(dto);

            assertNotNull(token);
            assertEquals(TEST_TOKEN, token);
        }

        @Test
        @DisplayName("手机号登录 - 用户名不存在时尝试手机号匹配")
        void shouldLoginSuccessWithPhone() {
            UserLoginDTO dto = new UserLoginDTO();
            dto.setUsername(TEST_PHONE);
            dto.setPassword(TEST_PASSWORD);

            when(userMapper.selectByUsername(TEST_PHONE)).thenReturn(null);
            when(userMapper.selectByPhone(TEST_PHONE)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);
            when(jwtUtil.generateToken(TEST_USER_ID, TEST_USERNAME, 0)).thenReturn(TEST_TOKEN);

            String token = userService.login(dto);

            assertNotNull(token);
            assertEquals(TEST_TOKEN, token);
        }

        @Test
        @DisplayName("密码错误 - 应抛出异常")
        void shouldFailWhenPasswordWrong() {
            UserLoginDTO dto = new UserLoginDTO();
            dto.setUsername(TEST_USERNAME);
            dto.setPassword("wrongPassword");

            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(testUser);
            when(passwordEncoder.matches("wrongPassword", TEST_ENCODED_PASSWORD)).thenReturn(false);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.login(dto));
            assertEquals("密码错误", ex.getMessage());
        }

        @Test
        @DisplayName("用户不存在 - 应抛出异常")
        void shouldFailWhenUserNotFound() {
            UserLoginDTO dto = new UserLoginDTO();
            dto.setUsername("nonexistent");
            dto.setPassword(TEST_PASSWORD);

            when(userMapper.selectByUsername("nonexistent")).thenReturn(null);
            when(userMapper.selectByPhone("nonexistent")).thenReturn(null);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.login(dto));
            assertEquals("用户名不存在", ex.getMessage());
        }

        @Test
        @DisplayName("已注销用户 - 应抛出异常")
        void shouldFailWhenUserCancelled() {
            testUser.setStatus(1); // 已注销
            UserLoginDTO dto = new UserLoginDTO();
            dto.setUsername(TEST_USERNAME);
            dto.setPassword(TEST_PASSWORD);

            when(userMapper.selectByUsername(TEST_USERNAME)).thenReturn(testUser);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.login(dto));
            assertEquals("账号已注销，无法登录", ex.getMessage());
        }
    }

    // ======================== 密码重置测试 ========================

    @Nested
    @DisplayName("密码重置 (resetPassword)")
    class ResetPasswordTests {

        @Test
        @DisplayName("正常修改密码 - 新密码加密后更新")
        void shouldResetPasswordSuccessfully() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches("password123", TEST_ENCODED_PASSWORD)).thenReturn(true);
            when(passwordEncoder.encode("newPassword")).thenReturn("$2a$10$newEncoded");
            when(userMapper.updateById(any(User.class))).thenReturn(1);

            boolean result = userService.resetPassword(TEST_USER_ID, "password123", "newPassword");

            assertTrue(result);
            verify(passwordEncoder).encode("newPassword");
        }

        @Test
        @DisplayName("旧密码错误 - 应抛出异常")
        void shouldFailWhenOldPasswordWrong() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches("wrongOldPassword", TEST_ENCODED_PASSWORD)).thenReturn(false);

            Exception ex = assertThrows(RuntimeException.class,
                    () -> userService.resetPassword(TEST_USER_ID, "wrongOldPassword", "newPassword"));
            assertEquals("当前密码错误", ex.getMessage());
        }

        @Test
        @DisplayName("新密码与原密码相同 - 应抛出异常")
        void shouldFailWhenNewPasswordSameAsOld() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);

            Exception ex = assertThrows(RuntimeException.class,
                    () -> userService.resetPassword(TEST_USER_ID, TEST_PASSWORD, TEST_PASSWORD));
            assertEquals("新密码不能与当前密码相同", ex.getMessage());
        }

        @Test
        @DisplayName("新密码长度不足6位 - 应抛出异常")
        void shouldFailWhenNewPasswordTooShort() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);

            Exception ex = assertThrows(RuntimeException.class,
                    () -> userService.resetPassword(TEST_USER_ID, TEST_PASSWORD, "12345"));
            assertEquals("新密码长度至少为6位", ex.getMessage());
        }
    }

    // ======================== 更新用户信息测试 ========================

    @Nested
    @DisplayName("更新用户信息 (updateUser)")
    class UpdateUserTests {

        @Test
        @DisplayName("正常更新用户名和姓名")
        void shouldUpdateUserSuccessfully() {
            UserUpdateDTO dto = new UserUpdateDTO();
            dto.setUsername("newUsername");
            dto.setName("新名字");

            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(userMapper.selectByUsername("newUsername")).thenReturn(null);
            when(userMapper.updateById(any(User.class))).thenReturn(1);

            UserVO result = userService.updateUser(TEST_USER_ID, dto);

            assertNotNull(result);
            assertEquals("newUsername", result.getUsername());
        }

        @Test
        @DisplayName("更新用户名时与其他用户冲突 - 应抛出异常")
        void shouldFailWhenUsernameConflict() {
            User other = new User();
            other.setId(2L);
            other.setUsername("newUsername");

            UserUpdateDTO dto = new UserUpdateDTO();
            dto.setUsername("newUsername");

            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(userMapper.selectByUsername("newUsername")).thenReturn(other);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.updateUser(TEST_USER_ID, dto));
            assertEquals("用户名已被其他用户使用", ex.getMessage());
        }

        @Test
        @DisplayName("更新手机号时与其他用户冲突 - 应抛出异常")
        void shouldFailWhenPhoneConflict() {
            User other = new User();
            other.setId(2L);
            other.setPhone("13900139000");

            UserUpdateDTO dto = new UserUpdateDTO();
            dto.setPhone("13900139000");

            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(userMapper.selectByPhone("13900139000")).thenReturn(other);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.updateUser(TEST_USER_ID, dto));
            assertEquals("手机号已被其他用户使用", ex.getMessage());
        }
    }

    // ======================== 验证码测试 ========================

    @Nested
    @DisplayName("验证码功能")
    class VerificationCodeTests {

        @Test
        @DisplayName("发送验证码 - 返回4位验证码")
        void shouldSendVerificationCode() {
            String code = userService.sendVerificationCode(TEST_PHONE);

            assertNotNull(code);
            assertEquals(4, code.length());
        }

        @Test
        @DisplayName("验证码验证 - 正确验证码应通过")
        void shouldVerifyCorrectCode() {
            String code = userService.sendVerificationCode(TEST_PHONE);
            boolean valid = userService.verifyVerificationCode(TEST_PHONE, code);

            assertTrue(valid);
        }

        @Test
        @DisplayName("验证码验证 - 错误验证码应失败")
        void shouldRejectWrongCode() {
            userService.sendVerificationCode(TEST_PHONE);
            boolean valid = userService.verifyVerificationCode(TEST_PHONE, "XXXX");

            assertFalse(valid);
        }

        @Test
        @DisplayName("验证码一次性使用 - 验证后不能重复使用")
        void shouldBeOneTimeUse() {
            String code = userService.sendVerificationCode(TEST_PHONE);
            userService.verifyVerificationCode(TEST_PHONE, code);
            // 第二次验证应失败
            boolean valid = userService.verifyVerificationCode(TEST_PHONE, code);

            assertFalse(valid);
        }

        @Test
        @DisplayName("邮箱验证码发送 - 应返回成功")
        void shouldSendEmailCode() {
            boolean sent = userService.sendEmailVerificationCode(TEST_EMAIL);

            assertTrue(sent);
        }
    }

    // ======================== 账户注销测试 ========================

    @Nested
    @DisplayName("账户注销 (deleteAccount)")
    class DeleteAccountTests {

        @Test
        @DisplayName("正常注销 - 无未完成订单")
        void shouldDeleteAccountSuccessfully() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);
            when(orderService.hasUnfinishedOrders(TEST_USER_ID)).thenReturn(false);
            when(userMapper.updateById(any(User.class))).thenReturn(1);

            boolean result = userService.deleteAccount(TEST_USER_ID, TEST_PHONE, "1234", TEST_PASSWORD);

            assertTrue(result);
            assertEquals(Integer.valueOf(1), testUser.getStatus());
        }

        @Test
        @DisplayName("有未完成订单 - 应抛出异常")
        void shouldFailWhenUnfinishedOrdersExist() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches(TEST_PASSWORD, TEST_ENCODED_PASSWORD)).thenReturn(true);
            when(orderService.hasUnfinishedOrders(TEST_USER_ID)).thenReturn(true);

            Exception ex = assertThrows(IllegalArgumentException.class,
                    () -> userService.deleteAccount(TEST_USER_ID, TEST_PHONE, "1234", TEST_PASSWORD));
            assertTrue(ex.getMessage().contains("无法注销"));
        }

        @Test
        @DisplayName("密码错误 - 应返回false")
        void shouldFailWhenPasswordWrongForDeletion() {
            when(userMapper.selectById(TEST_USER_ID)).thenReturn(testUser);
            when(passwordEncoder.matches("wrongPwd", TEST_ENCODED_PASSWORD)).thenReturn(false);

            boolean result = userService.deleteAccount(TEST_USER_ID, TEST_PHONE, "1234", "wrongPwd");

            assertFalse(result);
        }
    }

    // ======================== 辅助方法 ========================

    private UserRegisterDTO buildRegisterDTO() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername(TEST_USERNAME);
        dto.setPassword(TEST_PASSWORD);
        dto.setName("测试用户");
        dto.setPhone(TEST_PHONE);
        dto.setEmail(TEST_EMAIL);
        dto.setVerificationCode("ABCD");
        return dto;
    }
}
