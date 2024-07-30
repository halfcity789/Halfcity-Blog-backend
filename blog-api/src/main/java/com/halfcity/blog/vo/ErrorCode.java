package com.halfcity.blog.vo;

import lombok.Getter;

@Getter
public enum ErrorCode {

    PARAMS_ERROR(400, "非法参数"),
    USERNAME_PASSWD_NOT_RIGHT(400, "用户名或密码错误"),
    NO_PERMISSION(403, "无权访问"),
    SESSION_TIME_OUT(403, "会话超时"),
    NO_LOGIN(403, "未登录"),
    IP_IS_IN_BLACKLIST(403, "请求IP在黑名单中"),
    USER_IS_DISABLE(403, "用户未启用"),
    INVALID_TOKEN(403, "无效的token"),
    CONTENT_NOT_FOUND(404, "内容不存在"),
    UNKNOWN_ERROR(500, "系统异常"),
    UNSUPPORTED_REQUEST_TYPE(400, "不支持的方法"),
    IN_BLACK_IP_LIST(403, "无权访问");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 信息
     */
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
