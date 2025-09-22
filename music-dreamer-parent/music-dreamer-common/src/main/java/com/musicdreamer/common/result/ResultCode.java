package com.musicdreamer.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结果码枚举类
 * 定义系统中使用的各种响应状态码和消息
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 成功状态码
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),

    // 失败状态码 - 通用错误
    ERROR(500, "操作失败"),
    SERVER_ERROR(5000, "服务器异常"),
    PARAM_ERROR(400, "参数错误"),
    VALIDATE_ERROR(4001, "数据校验失败"),
    NOT_FOUND(404, "请求资源不存在"),
    METHOD_NOT_ALLOWED(405, "不支持的请求方法"),
    REQUEST_TIMEOUT(408, "请求超时"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),

    // 失败状态码 - 认证授权错误
    UNAUTHORIZED(401, "未授权访问"),
    AUTHENTICATION_FAILED(4011, "认证失败"),
    TOKEN_INVALID(4012, "令牌无效"),
    TOKEN_EXPIRED(4013, "令牌已过期"),
    FORBIDDEN(403, "拒绝访问"),
    ACCESS_DENIED(4031, "权限不足"),

    // 失败状态码 - 用户相关错误
    USER_NOT_EXIST(4002, "用户不存在"),
    USER_EXISTED(4003, "用户已存在"),
    USERNAME_PASSWORD_ERROR(4004, "用户名或密码错误"),
    USER_DISABLED(4005, "用户已禁用"),

    // 失败状态码 - 歌曲相关错误
    SONG_NOT_EXIST(4006, "歌曲不存在"),
    SONG_EXISTED(4007, "歌曲已存在"),
    SONG_UPLOAD_FAILED(4008, "歌曲上传失败"),
    SONG_FROZEN(4009, "歌曲已冻结"),

    // 失败状态码 - 歌手相关错误
    SINGER_NOT_EXIST(4010, "歌手不存在"),
    SINGER_EXISTED(4011, "歌手已存在"),

    // 失败状态码 - 歌单相关错误
    PLAYLIST_NOT_EXIST(4012, "歌单不存在"),
    PLAYLIST_EXISTED(4013, "歌单已存在"),
    PLAYLIST_CREATION_FAILED(4014, "歌单创建失败"),

    // 失败状态码 - 收藏相关错误
    COLLECTION_FAILED(4015, "收藏失败"),
    ALREADY_COLLECTED(4016, "已经收藏过了"),
    NOT_COLLECTED(4017, "未收藏"),

    // 失败状态码 - 文件相关错误
    FILE_NOT_FOUND(4018, "文件不存在"),
    FILE_UPLOAD_FAILED(4019, "文件上传失败"),
    FILE_DOWNLOAD_FAILED(4020, "文件下载失败"),
    FILE_TYPE_NOT_ALLOWED(4021, "不支持的文件类型"),
    FILE_SIZE_EXCEEDED(4022, "文件大小超出限制"),

    // 失败状态码 - 消息相关错误
    MESSAGE_SEND_FAILED(4023, "消息发送失败"),
    MESSAGE_NOT_EXIST(4024, "消息不存在");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String message;
}