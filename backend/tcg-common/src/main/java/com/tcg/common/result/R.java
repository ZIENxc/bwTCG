package com.tcg.common.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应封装类
 * 所有Controller接口的统一返回格式
 *
 * @param <T> 数据类型
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class R<T> implements Serializable {

    /**
     * 响应码（200-成功，其他为失败）
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 私有构造函数，禁止直接创建
     */
    private R() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（无数据）
     *
     * @param <T> 数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok() {
        return build(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data) {
        return build(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 成功响应（带自定义消息和数据）
     *
     * @param message 自定义消息
     * @param data    响应数据
     * @param <T>     数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(String message, T data) {
        return build(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 失败响应（使用默认错误码）
     *
     * @param <T> 数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail() {
        return build(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMessage(), null);
    }

    /**
     * 失败响应（自定义消息）
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(String message) {
        return build(ResultCode.FAIL.getCode(), message, null);
    }

    /**
     * 失败响应（使用错误码枚举）
     *
     * @param resultCode 错误码枚举
     * @param <T>        数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(ResultCode resultCode) {
        return build(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 失败响应（自定义错误码和消息）
     *
     * @param code    错误码
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(Integer code, String message) {
        return build(code, message, null);
    }

    /**
     * 构建响应对象
     *
     * @param code    响应码
     * @param message 响应消息
     * @param data    响应数据
     * @param <T>     数据类型
     * @return 响应对象
     */
    private static <T> R<T> build(Integer code, String message, T data) {
        R<T> response = new R<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * 判断是否成功
     *
     * @return 是否成功
     */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }
}