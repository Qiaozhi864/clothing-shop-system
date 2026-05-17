package com.clothing.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 全局统一返回结果类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private int code;       // 200成功，500失败
    private String msg;     // 响应信息
    private T data;         // 响应数据

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // 成功响应（无数据）
    public static Result success() {
        return new Result<>(200, "操作成功", null);
    }

    // 失败响应
    public static Result error(String msg) {
        return new Result<>(500, msg, null);
    }
}