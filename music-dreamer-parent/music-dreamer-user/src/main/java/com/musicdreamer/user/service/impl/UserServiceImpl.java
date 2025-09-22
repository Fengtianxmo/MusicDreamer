package com.musicdreamer.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.musicdreamer.common.entity.User;
import com.musicdreamer.common.result.ResultCode;
import com.musicdreamer.common.utils.JwtUtils;
import com.musicdreamer.common.utils.SecurityUtils;
import com.musicdreamer.user.mapper.UserMapper;
import com.musicdreamer.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return JWT令牌
     */
    @Override
    public String login(String username, String password) {
        // 根据用户名查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);

        // 检查用户是否存在
        if (user == null) {
            throw new RuntimeException(ResultCode.USER_NOT_EXIST.getMessage());
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException(ResultCode.USER_DISABLED.getMessage() + "，请先激活账户");
        } else if (user.getStatus() == 2) {
            throw new RuntimeException(ResultCode.USER_DISABLED.getMessage());
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException(ResultCode.USERNAME_PASSWORD_ERROR.getMessage());
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成JWT令牌
        return JwtUtils.generateToken(user.getId(), user.getUsername());
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 是否注册成功
     */
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new RuntimeException(ResultCode.USER_EXISTED.getMessage());
        }

        // 检查邮箱是否已存在
        queryWrapper.clear();
        queryWrapper.eq("email", user.getEmail());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new RuntimeException("该邮箱已被注册");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置用户状态为未激活
        user.setStatus(0);

        // 生成激活码
        String activationCode = UUID.randomUUID().toString().replaceAll("-", "");
        user.setActivationCode(activationCode);
        // 设置激活码过期时间为24小时后
        user.setActivationExpireTime(LocalDateTime.now().plusDays(1));

        // 保存用户信息
        int result = userMapper.insert(user);

        // 发送激活邮件
        sendActivationEmail(user.getEmail(), activationCode);

        return result > 0;
    }

    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 用户信息
     */
    @Override
    public User getUserInfoById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException(ResultCode.USER_NOT_EXIST.getMessage());
        }
        // 避免返回密码等敏感信息
        user.setPassword(null);
        return user;
    }

    /**
     * 获取当前登录用户信息
     * @return 当前登录用户信息
     */
    @Override
    public User getCurrentUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new RuntimeException(ResultCode.UNAUTHORIZED.getMessage());
        }
        return getUserInfoById(userId);
    }

    /**
     * 账户激活
     * @param activationCode 激活码
     * @return 是否激活成功
     */
    @Override
    public boolean activateAccount(String activationCode) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activation_code", activationCode);
        queryWrapper.eq("status", 0); // 只激活未激活的账户
        queryWrapper.ge("activation_expire_time", LocalDateTime.now()); // 激活码未过期

        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("激活码无效或已过期");
        }

        // 激活账户
        user.setStatus(1);
        user.setActivationCode(null);
        user.setActivationExpireTime(null);

        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改用户信息
     * @param user 用户信息
     * @return 是否修改成功
     */
    @Override
    public boolean updateUserInfo(User user) {
        // 获取当前登录用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException(ResultCode.UNAUTHORIZED.getMessage());
        }

        // 只能修改自己的信息
        user.setId(currentUserId);

        // 不允许修改密码和状态等敏感字段
        User existingUser = userMapper.selectById(currentUserId);
        user.setPassword(existingUser.getPassword());
        user.setStatus(existingUser.getStatus());
        user.setType(existingUser.getType());

        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否修改成功
     */
    @Override
    public boolean changePassword(String oldPassword, String newPassword) {
        // 获取当前登录用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException(ResultCode.UNAUTHORIZED.getMessage());
        }

        // 查询当前用户信息
        User user = userMapper.selectById(currentUserId);

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }

        // 加密新密码并更新
        user.setPassword(passwordEncoder.encode(newPassword));

        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改用户头像
     * @param avatar 头像URL
     * @return 是否修改成功
     */
    @Override
    public boolean updateAvatar(String avatar) {
        // 获取当前登录用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException(ResultCode.UNAUTHORIZED.getMessage());
        }

        // 更新用户头像
        User user = new User();
        user.setId(currentUserId);
        user.setAvatar(avatar);

        return userMapper.updateById(user) > 0;
    }

    /**
     * 重置用户密码
     * @param username 用户名
     * @param email 邮箱
     * @return 新密码
     */
    @Override
    public String resetPassword(String username, String email) {
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        queryWrapper.eq("email", email);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new RuntimeException("用户名或邮箱不正确");
        }

        // 生成随机密码
        String newPassword = UUID.randomUUID().toString().substring(0, 8);

        // 加密新密码并更新
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        // 发送重置密码邮件
        sendResetPasswordEmail(email, newPassword);

        return newPassword;
    }

    /**
     * 发送激活邮件
     * @param email 邮箱
     * @param activationCode 激活码
     * @return 是否发送成功
     */
    @Override
    public boolean sendActivationEmail(String email, String activationCode) {
        // 实际项目中需要使用邮件服务发送激活邮件
        // 这里简化处理，返回成功
        System.out.println("向邮箱" + email + "发送激活邮件，激活码：" + activationCode);
        return true;
    }

    /**
     * 发送重置密码邮件
     * @param email 邮箱
     * @param newPassword 新密码
     * @return 是否发送成功
     */
    @Override
    public boolean sendResetPasswordEmail(String email, String newPassword) {
        // 实际项目中需要使用邮件服务发送重置密码邮件
        // 这里简化处理，返回成功
        System.out.println("向邮箱" + email + "发送重置密码邮件，新密码：" + newPassword);
        return true;
    }
}