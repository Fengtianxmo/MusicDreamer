package com.musicdreamer.playlist.handler;

import com.musicdreamer.common.result.R;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理类
 * 统一处理播放列表模块的异常情况
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理运行时异常
     * @param e 异常对象
     * @return 错误响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public R<String> handleRuntimeException(RuntimeException e) {
        e.printStackTrace();
        return R.error("服务器运行时异常: " + e.getMessage());
    }

    /**
     * 处理所有异常
     * @param e 异常对象
     * @return 错误响应结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public R<String> handleException(Exception e) {
        e.printStackTrace();
        return R.error("服务器异常: " + e.getMessage());
    }
}