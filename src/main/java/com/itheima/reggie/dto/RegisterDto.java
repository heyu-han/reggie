package com.itheima.reggie.dto;

import lombok.Data;

/**
 * 注册请求参数
 */
@Data
public class RegisterDto {

    private String phone;    // 手机号

    private String password; // 密码

    private String code;     // 验证码
}
