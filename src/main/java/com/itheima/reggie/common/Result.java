package com.itheima.reggie.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果类：接口统一返回 {code, msg, data}
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;   // 状态码

    private String msg;     // 提示信息

    private T data;         // 数据

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMsg());
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode.getCode(), resultCode.getMsg());
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
