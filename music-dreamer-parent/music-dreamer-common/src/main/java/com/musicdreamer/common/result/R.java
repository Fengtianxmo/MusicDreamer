package com.musicdreamer.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应结果类
 * 用于封装API返回的数据格式
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class R<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码：200表示成功，非200表示失败
     */
    private Integer code;

    /**
     * 响应消息：成功/失败的描述信息
     */
    private String message;

    /**
     * 响应数据：返回的具体业务数据
     */
    private T data;

    /**
     * 操作成功（带数据）
     * @param data 返回的数据
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> success(T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 操作成功（无数据）
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> success() {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 操作成功（自定义消息）
     * @param message 自定义消息
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> success(String message) {
        return new R<>(ResultCode.SUCCESS.getCode(), message, null);
    }

    /**
     * 操作成功（自定义消息和数据）
     * @param message 自定义消息
     * @param data 返回的数据
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> success(String message, T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 操作失败（使用预定义错误码）
     * @param resultCode 结果码枚举
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> error(ResultCode resultCode) {
        return new R<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 操作失败（自定义错误码和消息）
     * @param code 错误码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> error(Integer code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 操作失败（自定义错误消息）
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> error(String message) {
        return new R<>(ResultCode.ERROR.getCode(), message, null);
    }

    /**
     * 操作失败（默认错误）
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> error() {
        return new R<>(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMessage(), null);
    }
}