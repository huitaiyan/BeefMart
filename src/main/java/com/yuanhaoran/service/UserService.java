package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.dto.UserRegisterDTO;
import com.yuanhaoran.dto.UserLoginDTO;
import com.yuanhaoran.dto.UserUpdateDTO;
import com.yuanhaoran.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param userRegisterDTO 注册信息
     * @return 用户信息
     */
    UserVO register(UserRegisterDTO userRegisterDTO);

    /**
     * 用户登录
     * @param userLoginDTO 登录信息
     * @return 登录成功后的token
     */
    String login(UserLoginDTO userLoginDTO);

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long userId);

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param userUpdateDTO 更新信息
     * @return 更新后的用户信息
     */
    UserVO updateUser(Long userId, UserUpdateDTO userUpdateDTO);

    /**
     * 重置密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    boolean resetPassword(Long userId, String oldPassword, String newPassword);

    /**
     * 根据用户名获取用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 发送验证码
     * @param phone 手机号
     * @return 发送成功时返回验证码，失败返回 null（演示时前端可展示）
     */
    String sendVerificationCode(String phone);

    /**
     * 验证验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifyVerificationCode(String phone, String code);

    /**
     * 忘记密码：通过手机号+验证码重置密码（无需登录）
     * @param phone 手机号
     * @param code 短信验证码
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    boolean resetPasswordByPhoneAndCode(String phone, String code, String newPassword);

    /**
     * 忘记密码：通过用户名+手机号+验证码重置（必须用户名与手机号属于同一用户）
     * @param username 用户名
     * @param phone 手机号
     * @param code 短信验证码
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    boolean resetPasswordByUsernameAndPhone(String username, String phone, String code, String newPassword);

    /**
     * 绑定手机号
     * @param userId 用户ID
     * @param phone 手机号
     * @param verificationCode 验证码
     * @return 是否绑定成功
     */
    boolean bindPhone(Long userId, String phone, String verificationCode);

    /**
     * 修改手机号
     * @param userId 用户ID
     * @param phone 新手机号
     * @param verificationCode 验证码
     * @param password 密码（用于验证身份）
     * @param oldPhone 当前手机号（用于验证）
     * @return 是否修改成功
     */
    boolean changePhone(Long userId, String phone, String verificationCode, String password, String oldPhone);

    /**
     * 发送邮箱验证码
     * @param email 邮箱
     * @return 是否发送成功
     */
    boolean sendEmailVerificationCode(String email);

    /**
     * 绑定邮箱
     * @param userId 用户ID
     * @param email 邮箱
     * @param phone 手机号
     * @param phoneVerificationCode 手机验证码
     * @param password 密码（用于验证身份）
     * @return 是否绑定成功
     */
    boolean bindEmail(Long userId, String email, String phone, String phoneVerificationCode, String password);

    /**
     * 修改邮箱
     * @param userId 用户ID
     * @param email 新邮箱
     * @param phone 手机号
     * @param phoneVerificationCode 手机验证码
     * @param password 密码（用于验证身份）
     * @return 是否修改成功
     */
    boolean changeEmail(Long userId, String email, String phone, String phoneVerificationCode, String password);

    /**
     * 注销账户（软删除：设置 status=1，不可登录，管理员可查不可改）
     * @param userId 用户ID
     * @param phone 手机号
     * @param verificationCode 验证码
     * @param password 密码
     * @return 是否注销成功
     */
    boolean deleteAccount(Long userId, String phone, String verificationCode, String password);

    /**
     * 管理员将用户标记为已注销（软删除），该用户不可登录，管理员可查不可改
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean cancelUserByAdmin(Long userId);

}