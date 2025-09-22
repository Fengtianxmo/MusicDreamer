package com.musicdreamer.user.handler;

import com.musicdreamer.common.result.R;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理类
 * 用于统一处理用户模块的异常情况
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理所有运行时异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public R<String> handleRuntimeException(RuntimeException e) {
        // 记录异常日志
        e.printStackTrace();
        // 返回异常信息
        return R.error(e.getMessage());
    }

    /**
     * 处理认证异常
     * @param e 认证异常对象
     * @return 响应结果
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseBody
    public R<String> handleAuthenticationException(AuthenticationException e) {
        // 记录异常日志
        e.printStackTrace();
        // 根据不同的认证异常类型返回相应的错误信息
        if (e instanceof BadCredentialsException) {
            return R.error("用户名或密码错误");
        }
        // 其他认证异常返回通用错误信息
        return R.error("认证失败，请重新登录");
    }

    /**
     * 处理所有异常
     * @param e 异常对象
     * @return 响应结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public R<String> handleException(Exception e) {
        // 记录异常日志
        e.printStackTrace();
        // 返回通用错误信息
        return R.error("服务器内部错误，请稍后再试");
    }
}