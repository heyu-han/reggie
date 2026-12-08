package com.itheima.reggie.common;

/**
 * 统一响应状态码枚举
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    LOGIN_ERROR(4001, "用户名或密码错误"),
    ACCOUNT_LOCKED(4002, "账号已锁定，请稍后再试"),
    ACCOUNT_DISABLED(4003, "账号已禁用"),
    ERROR(500, "系统异常");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
