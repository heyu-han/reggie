package com.itheima.reggie.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器：统一把异常转换为 Result 格式返回
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 数据库唯一约束冲突
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public Result<String> handleSQLIntegrity(SQLIntegrityConstraintViolationException e) {
        log.error("数据库唯一约束冲突：{}", e.getMessage());
        if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
            String[] split = e.getMessage().split(" ");
            return Result.error(400, split[2] + "已存在");
        }
        return Result.error(400, "数据已存在");
    }

    /**
     * 自定义业务异常
     */
    @ExceptionHandler(CustomException.class)
    public Result<String> handleCustomException(CustomException e) {
        log.error("业务异常：{}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    /**
     * 其他所有异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统异常：", e);
        return Result.error(ResultCode.ERROR);
    }
}
