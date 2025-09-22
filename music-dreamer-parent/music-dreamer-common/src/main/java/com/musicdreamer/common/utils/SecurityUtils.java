package com.musicdreamer.common.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类
 * 用于处理安全相关的操作，如获取当前登录用户信息等
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户的ID
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                return Long.parseLong(userDetails.getUsername());
            }
        } catch (Exception e) {
            // 记录日志或处理异常
        }
        return null;
    }

    /**
     * 获取当前登录用户的用户名
     * @return 用户名
     */
    public static String getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                return userDetails.getUsername();
            }
        } catch (Exception e) {
            // 记录日志或处理异常
        }
        return null;
    }

    /**
     * 判断当前用户是否已登录
     * @return 是否已登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && !(authentication.getPrincipal() instanceof String);
    }

    /**
     * 用户详情接口
     * 用于封装用户认证信息
     */
    public interface UserDetails {
        /**
         * 获取用户名
         * @return 用户名
         */
        String getUsername();

        /**
         * 获取密码
         * @return 密码
         */
        String getPassword();

        /**
         * 判断账号是否已过期
         * @return 是否已过期
         */
        boolean isAccountNonExpired();

        /**
         * 判断账号是否已锁定
         * @return 是否已锁定
         */
        boolean isAccountNonLocked();

        /**
         * 判断凭证是否已过期
         * @return 是否已过期
         */
        boolean isCredentialsNonExpired();

        /**
         * 判断账号是否已启用
         * @return 是否已启用
         */
        boolean isEnabled();
    }
}