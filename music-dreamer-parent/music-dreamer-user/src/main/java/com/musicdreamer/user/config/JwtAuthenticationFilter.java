package com.musicdreamer.user.config;

import com.musicdreamer.common.utils.JwtUtils;
import com.musicdreamer.common.utils.SecurityUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT认证过滤器
 * 用于验证JWT令牌并设置用户认证信息
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // JWT令牌在请求头中的名称
    private static final String AUTHORIZATION_HEADER = "Authorization";
    // JWT令牌前缀
    private static final String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 从请求头中提取JWT令牌
            String jwt = extractJwtFromRequest(request);

            // 如果令牌存在且有效，设置用户认证信息
            if (jwt != null && JwtUtils.verifyToken(jwt) && !JwtUtils.isTokenExpired(jwt)) {
                Long userId = JwtUtils.getUserIdFromToken(jwt);
                String username = JwtUtils.getUsernameFromToken(jwt);

                // 创建UserDetails对象（实际项目中应该从数据库或缓存获取完整的用户信息和权限）
                UserDetails userDetails = createUserDetails(userId, username);

                // 创建认证令牌
                UsernamePasswordAuthenticationToken authenticationToken = 
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null, // 凭证设为null
                                null  // 权限列表设为null，可以根据实际情况设置
                        );

                // 设置认证详情
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 设置安全上下文
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        } catch (Exception e) {
            logger.error("JWT认证过滤器异常: {}", e.getMessage());
            // 如果认证失败，清除安全上下文
            SecurityContextHolder.clearContext();
        }

        // 继续过滤链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取JWT令牌
     * @param request HTTP请求
     * @return JWT令牌
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (bearerToken != null && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 创建UserDetails对象
     * @param userId 用户ID
     * @param username 用户名
     * @return UserDetails对象
     */
    private UserDetails createUserDetails(final Long userId, final String username) {
        // 实现SecurityUtils.UserDetails接口
        return new SecurityUtils.UserDetails() {
            @Override
            public String getUsername() {
                return userId.toString(); // 使用用户ID作为用户名
            }

            @Override
            public String getPassword() {
                return null; // 不需要密码
            }

            @Override
            public boolean isAccountNonExpired() {
                return true; // 账号永不过期
            }

            @Override
            public boolean isAccountNonLocked() {
                return true; // 账号永不锁定
            }

            @Override
            public boolean isCredentialsNonExpired() {
                return true; // 凭证永不过期
            }

            @Override
            public boolean isEnabled() {
                return true; // 账号总是启用
            }
        };
    }

    // 添加日志记录
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(JwtAuthenticationFilter.class);
}