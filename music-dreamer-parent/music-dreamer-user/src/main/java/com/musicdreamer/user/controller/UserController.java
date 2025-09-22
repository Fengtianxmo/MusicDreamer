package com.musicdreamer.user.controller;

import com.musicdreamer.common.entity.User;
import com.musicdreamer.common.result.R;
import com.musicdreamer.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户控制器
 * 处理用户的登录、注册、信息获取和账户激活等请求
 */
@RestController
@RequestMapping("/api/user")
@Api(tags = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public R<String> login(@RequestParam String username, @RequestParam String password) {
        String token = userService.login(username, password);
        return R.success(token);
    }

    /**
     * 用户注册接口
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public R<Boolean> register(@Valid @RequestBody User user) {
        boolean result = userService.register(user);
        return R.success(result);
    }

    /**
     * 获取用户信息接口
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/info/{id}")
    @ApiOperation("获取用户信息")
    public R<User> getUserInfo(@PathVariable Long id) {
        User user = userService.getUserInfoById(id);
        return R.success(user);
    }

    /**
     * 获取当前登录用户信息接口
     * @return 当前登录用户信息
     */
    @GetMapping("/current")
    @ApiOperation("获取当前登录用户信息")
    public R<User> getCurrentUserInfo() {
        User user = userService.getCurrentUserInfo();
        return R.success(user);
    }

    /**
     * 用户账户激活接口
     * @param activationCode 激活码
     * @return 激活结果
     */
    @PostMapping("/activate")
    @ApiOperation("用户账户激活")
    public R<Boolean> activate(@RequestParam String activationCode) {
        boolean result = userService.activateAccount(activationCode);
        return R.success(result);
    }

    /**
     * 修改用户信息接口
     * @param user 用户信息
     * @return 修改结果
     */
    @PutMapping("/update")
    @ApiOperation("修改用户信息")
    public R<Boolean> updateUserInfo(@Valid @RequestBody User user) {
        boolean result = userService.updateUserInfo(user);
        return R.success(result);
    }

    /**
     * 修改用户密码接口
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @PutMapping("/password")
    @ApiOperation("修改用户密码")
    public R<Boolean> changePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        boolean result = userService.changePassword(oldPassword, newPassword);
        return R.success(result);
    }

    /**
     * 修改用户头像接口
     * @param avatar 头像URL
     * @return 修改结果
     */
    @PutMapping("/avatar")
    @ApiOperation("修改用户头像")
    public R<Boolean> updateAvatar(@RequestParam String avatar) {
        boolean result = userService.updateAvatar(avatar);
        return R.success(result);
    }
}