package com.musicdreamer.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.musicdreamer.common.entity.User;

/**
 * 用户服务接口
 * 定义用户相关的业务方法
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return JWT令牌
     */
    String login(String username, String password);

    /**
     * 用户注册
     * @param user 用户信息
     * @return 是否注册成功
     */
    boolean register(User user);

    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserInfoById(Long id);

    /**
     * 获取当前登录用户信息
     * @return 当前登录用户信息
     */
    User getCurrentUserInfo();

    /**
     * 账户激活
     * @param activationCode 激活码
     * @return 是否激活成功
     */
    boolean activateAccount(String activationCode);

    /**
     * 修改用户信息
     * @param user 用户信息
     * @return 是否修改成功
     */
    boolean updateUserInfo(User user);

    /**
     * 修改用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否修改成功
     */
    boolean changePassword(String oldPassword, String newPassword);

    /**
     * 修改用户头像
     * @param avatar 头像URL
     * @return 是否修改成功
     */
    boolean updateAvatar(String avatar);

    /**
     * 重置用户密码
     * @param username 用户名
     * @param email 邮箱
     * @return 新密码
     */
    String resetPassword(String username, String email);

    /**
     * 发送激活邮件
     * @param email 邮箱
     * @param activationCode 激活码
     * @return 是否发送成功
     */
    boolean sendActivationEmail(String email, String activationCode);

    /**
     * 发送重置密码邮件
     * @param email 邮箱
     * @param newPassword 新密码
     * @return 是否发送成功
     */
    boolean sendResetPasswordEmail(String email, String newPassword);
}