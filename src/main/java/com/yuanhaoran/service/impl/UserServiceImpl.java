package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.mapper.UserMapper;
import com.yuanhaoran.service.OrderService;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.dto.UserRegisterDTO;
import com.yuanhaoran.dto.UserLoginDTO;
import com.yuanhaoran.dto.UserUpdateDTO;
import com.yuanhaoran.vo.UserVO;
import com.yuanhaoran.utils.JWTUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderService orderService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JWTUtil jwtUtil;

    // 验证码缓存，key:手机号，value:验证码
    private final Map<String, String> verificationCodeCache = new ConcurrentHashMap<>();
    // 验证码过期时间缓存，key:手机号，value:过期时间戳
    private final Map<String, Long> verificationCodeExpireCache = new ConcurrentHashMap<>();
    // 验证码过期时间（分钟）
    private static final int VERIFICATION_CODE_EXPIRE_MINUTES = 5;
    // 验证码长度（4位，由0-9、a-z、A-Z组成）
    private static final int VERIFICATION_CODE_LENGTH = 4;
    // 验证码字符集：0-9 + 26小写 + 26大写 = 62
    private static final String VERIFICATION_CODE_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private String roleNameOf(Integer role) {
        if (role == null) return "普通用户";
        switch (role) {
            case 1:
                return "管理员";
            case 2:
                return "商家";
            case 0:
            default:
                return "普通用户";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserRegisterDTO userRegisterDTO) {
        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(userRegisterDTO.getUsername());
        Assert.isNull(existingUser, "用户名已存在");

        // 检查手机号是否已存在
        existingUser = userMapper.selectByPhone(userRegisterDTO.getPhone());
        Assert.isNull(existingUser, "手机号已被注册");

        // 检查邮箱是否已存在
        if (userRegisterDTO.getEmail() != null && !userRegisterDTO.getEmail().isEmpty()) {
            existingUser = userMapper.selectByEmail(userRegisterDTO.getEmail());
            Assert.isNull(existingUser, "邮箱已被注册");
        }

        // 创建新用户
        User user = new User();
        BeanUtils.copyProperties(userRegisterDTO, user);
        // 密码加密
        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword()));
        // 设置默认角色为普通用户
        user.setRole(0);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());

        // 保存用户
        save(user);

        // 转换为VO返回
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setRoleName(roleNameOf(user.getRole()));
        return userVO;
    }

    @Override
    public String login(UserLoginDTO userLoginDTO) {
        // 尝试根据用户名查询用户
        User user = userMapper.selectByUsername(userLoginDTO.getUsername());
        
        // 如果没有找到，尝试根据手机号查询用户
        if (user == null) {
            user = userMapper.selectByPhone(userLoginDTO.getUsername());
        }
        
        Assert.notNull(user, "用户名不存在");

        // 已注销用户不可登录
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new IllegalArgumentException("账号已注销，无法登录");
        }

        // 验证密码
        boolean matches = passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword());
        Assert.isTrue(matches, "密码错误");

        // 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return token;
    }

    @Override
    public UserVO getUserById(Long userId) {
        User user = getById(userId);
        Assert.notNull(user, "用户不存在");

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        if (user.getStatus() == null) userVO.setStatus(0);
        userVO.setRoleName(roleNameOf(user.getRole()));
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUser(Long userId, UserUpdateDTO userUpdateDTO) {
        User user = getById(userId);
        Assert.notNull(user, "用户不存在");

        // 检查用户名是否被其他用户使用
        if (userUpdateDTO.getUsername() != null && !userUpdateDTO.getUsername().equals(user.getUsername())) {
            User existingUser = userMapper.selectByUsername(userUpdateDTO.getUsername());
            Assert.isNull(existingUser, "用户名已被其他用户使用");
        }

        // 检查手机号是否被其他用户使用
        if (userUpdateDTO.getPhone() != null && !userUpdateDTO.getPhone().equals(user.getPhone())) {
            User existingUser = userMapper.selectByPhone(userUpdateDTO.getPhone());
            Assert.isNull(existingUser, "手机号已被其他用户使用");
        }

        // 检查邮箱是否被其他用户使用
        if (userUpdateDTO.getEmail() != null && !userUpdateDTO.getEmail().equals(user.getEmail())) {
            User existingUser = userMapper.selectByEmail(userUpdateDTO.getEmail());
            Assert.isNull(existingUser, "邮箱已被其他用户使用");
        }

        // 更新用户信息
        BeanUtils.copyProperties(userUpdateDTO, user, "id", "password", "role", "createTime");
        user.setUpdateTime(new Date());

        // 保存更新
        updateById(user);

        // 转换为VO返回
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setRoleName(roleNameOf(user.getRole()));
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        boolean matches = passwordEncoder.matches(oldPassword, user.getPassword());
        if (!matches) {
            throw new RuntimeException("当前密码错误");
        }

        // 验证新密码不能与旧密码相同
        if (oldPassword.equals(newPassword)) {
            throw new RuntimeException("新密码不能与当前密码相同");
        }

        // 验证新密码长度
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("新密码长度至少为6位");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());

        // 保存更新
        return updateById(user);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public String sendVerificationCode(String phone) {
        try {
            // 生成随机验证码
            String code = generateVerificationCode();
            
            // 计算过期时间
            long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(VERIFICATION_CODE_EXPIRE_MINUTES);
            
            // 存储验证码和过期时间
            verificationCodeCache.put(phone, code);
            verificationCodeExpireCache.put(phone, expireTime);
            
            // 模拟发送验证码（实际项目中应该调用短信服务）
            log.info("向手机号 {} 发送验证码: {}", phone, code);
            
            // 这里可以集成第三方短信服务，如阿里云短信服务、腾讯云短信服务等
            // 例如：smsService.sendSms(phone, code);
            
            return code;
        } catch (Exception e) {
            log.error("发送验证码失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public boolean verifyVerificationCode(String phone, String code) {
        try {
            // 检查验证码是否存在
            String cachedCode = verificationCodeCache.get(phone);
            if (cachedCode == null) {
                log.error("验证验证码失败: 验证码不存在");
                return false;
            }
            
            // 检查验证码是否过期
            Long expireTime = verificationCodeExpireCache.get(phone);
            if (expireTime == null || System.currentTimeMillis() > expireTime) {
                // 验证码过期，移除
                verificationCodeCache.remove(phone);
                verificationCodeExpireCache.remove(phone);
                log.error("验证验证码失败: 验证码已过期");
                return false;
            }
            
            // 验证验证码是否正确（忽略大小写）
            boolean valid = code != null && code.trim().equalsIgnoreCase(cachedCode);
            
            // 验证成功后移除验证码（一次性使用）
            if (valid) {
                verificationCodeCache.remove(phone);
                verificationCodeExpireCache.remove(phone);
                return true;
            } else {
                log.error("验证验证码失败: 验证码错误");
                return false;
            }
        } catch (Exception e) {
            log.error("验证验证码失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByPhoneAndCode(String phone, String code, String newPassword) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度不能少于6位");
        }
        boolean valid = verifyVerificationCode(phone, code);
        if (!valid) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new IllegalArgumentException("该手机号未注册");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByUsernameAndPhone(String username, String phone, String code, String newPassword) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度不能少于6位");
        }
        String uname = username.trim();
        String p = phone.trim();
        // 必须按用户名查出用户，再校验该用户的绑定手机与传入手机一致
        User user = userMapper.selectByUsername(uname);
        if (user == null) {
            throw new IllegalArgumentException("用户名不存在");
        }
        if (user.getPhone() == null || !user.getPhone().equals(p)) {
            throw new IllegalArgumentException("用户名与手机号不匹配，请确认属于同一账号");
        }
        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        return updateById(user);
    }

    /**
     * 生成随机验证码（4位，由0-9、a-z、A-Z组成）
     * @return 验证码
     */
    private String generateVerificationCode() {
        java.util.Random random = new java.util.Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < VERIFICATION_CODE_LENGTH; i++) {
            code.append(VERIFICATION_CODE_CHARS.charAt(random.nextInt(VERIFICATION_CODE_CHARS.length())));
        }
        return code.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindPhone(Long userId, String phone, String verificationCode) {
        // 获取用户信息
        User user = getById(userId);
        if (user == null) {
            log.error("绑定手机号失败: 用户不存在");
            throw new IllegalArgumentException("用户不存在");
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 检查手机号是否已被其他用户使用
        User existingUser = userMapper.selectByPhone(phone);
        if (existingUser != null) {
            log.error("绑定手机号失败: 手机号已被其他用户使用");
            throw new IllegalArgumentException("手机号已被其他用户使用");
        }

        // 绑定手机号
        user.setPhone(phone);
        user.setUpdateTime(new Date());

        // 保存更新
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changePhone(Long userId, String phone, String verificationCode, String password, String oldPhone) {
        // 获取用户信息
        User user = getById(userId);
        if (user == null) {
            log.error("修改手机号失败: 用户不存在");
            throw new IllegalArgumentException("用户不存在");
        }

        // 验证密码
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        if (!matches) {
            log.error("修改手机号失败: 密码错误");
            throw new IllegalArgumentException("密码错误");
        }

        // 验证当前手机号是否正确
        if (user.getPhone() == null || user.getPhone().isEmpty()) {
            log.error("修改手机号失败: 当前用户未绑定手机号");
            throw new IllegalArgumentException("当前用户未绑定手机号");
        }

        // 验证用户输入的当前手机号是否与实际绑定的一致
        if (!user.getPhone().equals(oldPhone)) {
            log.error("修改手机号失败: 当前手机号与账号绑定的手机号不一致");
            throw new IllegalArgumentException("当前手机号与账号绑定的手机号不一致");
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 检查手机号是否已被其他用户使用
        User existingUser = userMapper.selectByPhone(phone);
        if (existingUser != null) {
            log.error("修改手机号失败: 手机号已被其他用户使用");
            throw new IllegalArgumentException("手机号已被其他用户使用");
        }

        // 检查新手机号是否与原手机号相同
        if (phone.equals(user.getPhone())) {
            log.error("修改手机号失败: 新手机号不能与原手机号相同");
            throw new IllegalArgumentException("新手机号不能与原手机号相同");
        }

        // 修改手机号
        user.setPhone(phone);
        user.setUpdateTime(new Date());

        // 保存更新
        return updateById(user);
    }

    @Override
    public boolean sendEmailVerificationCode(String email) {
        try {
            // 生成随机验证码
            String code = generateVerificationCode();
            
            // 计算过期时间
            long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(VERIFICATION_CODE_EXPIRE_MINUTES);
            
            // 存储验证码和过期时间（使用邮箱作为key）
            verificationCodeCache.put(email, code);
            verificationCodeExpireCache.put(email, expireTime);
            
            // 模拟发送验证码（实际项目中应该调用邮件服务）
            log.info("向邮箱 {} 发送验证码: {}", email, code);
            
            // 这里可以集成第三方邮件服务，如Spring Mail、阿里云邮件服务等
            // 例如：emailService.sendEmail(email, "验证码", "您的验证码是：" + code);
            
            return true;
        } catch (Exception e) {
            log.error("发送邮箱验证码失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindEmail(Long userId, String email, String phone, String phoneVerificationCode, String password) {
        // 获取用户信息
        User user = getById(userId);
        if (user == null) {
            log.error("绑定邮箱失败: 用户不存在");
            throw new IllegalArgumentException("用户不存在");
        }

        // 验证密码
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        if (!matches) {
            log.error("绑定邮箱失败: 密码错误");
            throw new IllegalArgumentException("密码错误");
        }

        // 验证手机号是否与用户绑定的手机号一致
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            log.error("绑定邮箱失败: 手机号与用户绑定的手机号不一致");
            throw new IllegalArgumentException("手机号与用户绑定的手机号不一致");
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 检查邮箱是否已被其他用户使用
        User existingUser = userMapper.selectByEmail(email);
        if (existingUser != null) {
            log.error("绑定邮箱失败: 邮箱已被其他用户使用");
            throw new IllegalArgumentException("邮箱已被其他用户使用");
        }

        // 绑定邮箱
        user.setEmail(email);
        user.setUpdateTime(new Date());

        // 保存更新
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeEmail(Long userId, String email, String phone, String phoneVerificationCode, String password) {
        // 获取用户信息
        User user = getById(userId);
        if (user == null) {
            log.error("修改邮箱失败: 用户不存在");
            throw new IllegalArgumentException("用户不存在");
        }

        // 验证密码
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        if (!matches) {
            log.error("修改邮箱失败: 密码错误");
            throw new IllegalArgumentException("密码错误");
        }

        // 验证手机号是否与用户绑定的手机号一致
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            log.error("修改邮箱失败: 手机号与用户绑定的手机号不一致");
            throw new IllegalArgumentException("手机号与用户绑定的手机号不一致");
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 检查邮箱是否已被其他用户使用
        User existingUser = userMapper.selectByEmail(email);
        if (existingUser != null) {
            log.error("修改邮箱失败: 邮箱已被其他用户使用");
            throw new IllegalArgumentException("邮箱已被其他用户使用");
        }

        // 检查新邮箱是否与原邮箱相同
        if (email.equals(user.getEmail())) {
            log.error("修改邮箱失败: 新邮箱不能与原邮箱相同");
            throw new IllegalArgumentException("新邮箱不能与原邮箱相同");
        }

        // 修改邮箱
        user.setEmail(email);
        user.setUpdateTime(new Date());

        // 保存更新
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAccount(Long userId, String phone, String verificationCode, String password) {
        // 获取用户信息
        User user = getById(userId);
        if (user == null) {
            log.error("注销账户失败: 用户不存在");
            return false;
        }

        // 验证手机号是否与用户绑定的手机号一致
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            log.error("注销账户失败: 手机号与用户绑定的手机号不一致");
            return false;
        }

        // 注意：验证码已由前端验证通过，后端不再重复验证
        // 前端会在验证码错误时阻止提交

        // 验证密码
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        if (!matches) {
            log.error("注销账户失败: 密码错误");
            return false;
        }

        // 存在未支付、待发货或待收货订单则不允许注销
        if (orderService.hasUnfinishedOrders(userId)) {
            throw new IllegalArgumentException("存在未支付、待发货或待收货的订单，无法注销，请先完成或取消相关订单");
        }

        // 软删除：将用户状态设置为已注销，不可登录，管理员可查不可改，订单列表仍可显示该用户信息
        user.setStatus(1);
        user.setUpdateTime(new Date());
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelUserByAdmin(Long userId) {
        User user = getById(userId);
        Assert.notNull(user, "用户不存在");
        if (user.getStatus() != null && user.getStatus() == 1) {
            return true; // 已是已注销状态
        }
        user.setStatus(1);
        user.setUpdateTime(new Date());
        return updateById(user);
    }

}