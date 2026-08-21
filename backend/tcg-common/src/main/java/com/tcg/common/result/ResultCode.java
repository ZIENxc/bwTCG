package com.tcg.common.result;

import lombok.Getter;

/**
 * 统一响应码枚举
 * 定义系统中所有响应码和对应消息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Getter
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 通用失败
     */
    FAIL(500, "操作失败"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权或Token已过期"),

    /**
     * 无权限
     */
    FORBIDDEN(403, "无访问权限"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 请求方法不允许
     */
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    /**
     * 请求超时
     */
    REQUEST_TIMEOUT(408, "请求超时"),

    /**
     * 系统繁忙
     */
    SYSTEM_BUSY(429, "系统繁忙，请稍后重试"),

    /**
     * ---------- 用户模块错误码 (1000-1999) ----------
     */
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "用户已存在"),
    USER_DISABLED(1003, "用户已被禁用"),
    LOGIN_FAIL(1004, "登录失败，账号或密码错误"),
    WX_LOGIN_FAIL(1005, "微信登录失败"),

    /**
     * ---------- 活动模块错误码 (2000-2999) ----------
     */
    ACTIVITY_NOT_EXIST(2001, "活动不存在"),
    ACTIVITY_FULL(2002, "活动名额已满"),
    ACTIVITY_CANCELED(2003, "活动已取消"),
    ACTIVITY_ENDED(2004, "活动已结束"),
    ENROLLMENT_ALREADY_EXIST(2005, "您已报名此活动"),
    ENROLLMENT_NOT_EXIST(2006, "报名记录不存在"),
    CHECKIN_TIME_INVALID(2007, "不在签到时间窗口内"),
    CHECKIN_LOCATION_INVALID(2008, "签到位置超出有效范围"),
    CHECKIN_ALREADY_DONE(2009, "您已完成签到"),
    NOT_ENROLLED(2010, "您尚未报名此活动"),
    MATCH_COUNT_NOT_ENOUGH(2011, "比赛场次未达标，无法抽奖"),
    ALREADY_REGISTERED(2012, "您已报名本次抽奖，请勿重复报名"),
    NO_PRIZES(2013, "本活动暂未配置奖品"),
    PRIZE_NOT_EXIST(2014, "奖品不存在"),
    LOTTERY_ALREADY_DRAWN(2015, "本次抽奖已开奖"),
    NO_REGISTRATIONS(2016, "暂无用户报名，无法开奖"),

    /**
     * ---------- 商城模块错误码 (3000-3999) ----------
     */
    PRODUCT_NOT_EXIST(3001, "商品不存在"),
    PRODUCT_OFF_SHELF(3002, "商品已下架"),
    PRODUCT_STOCK_INSUFFICIENT(3003, "商品库存不足"),
    PRODUCT_SPEC_NOT_EXIST(3004, "商品规格不存在"),
    CART_ITEM_NOT_EXIST(3005, "购物车商品不存在"),
    ORDER_NOT_EXIST(3006, "订单不存在"),
    ORDER_CANCELED(3007, "订单已取消"),
    ORDER_PAID(3008, "订单已支付"),
    ORDER_NOT_PAID(3009, "订单未支付"),
    ORDER_NOT_SHIPPED(3010, "订单未发货"),
    ORDER_NOT_COMPLETED(3011, "订单未完成"),
    REFUND_NOT_ALLOWED(3012, "当前状态不允许退款"),
    REFUND_PROCESSING(3013, "退款申请处理中"),
    ADDRESS_NOT_EXIST(3014, "收货地址不存在"),
    PRODUCT_PURCHASE_LIMIT(3015, "超过商品限购数量"),

    /**
     * ---------- 支付模块错误码 (4000-4999) ----------
     */
    PAYMENT_FAIL(4001, "支付失败"),
    PAYMENT_NOTIFY_FAIL(4002, "支付回调处理失败"),
    PAYMENT_QUERY_FAIL(4003, "支付订单查询失败"),
    REFUND_FAIL(4004, "退款失败"),

    /**
     * ---------- 积分模块错误码 (5000-5999) ----------
     */
    POINTS_INSUFFICIENT(5001, "积分不足"),
    POINTS_DAILY_LIMIT(5002, "已达到每日积分上限"),
    EXCHANGE_PRODUCT_NOT_EXIST(5003, "兑换商品不存在"),
    EXCHANGE_STOCK_INSUFFICIENT(5004, "兑换商品库存不足"),
    EXCHANGE_FAIL(5005, "兑换失败"),

    /**
     * ---------- 文件上传错误码 (6000-6999) ----------
     */
    FILE_UPLOAD_FAIL(6001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORTED(6002, "不支持的文件类型"),
    FILE_SIZE_EXCEED(6003, "文件大小超出限制");

    /**
     * 响应码
     */
    private final Integer code;

    /**
     * 响应消息
     */
    private final String message;

    /**
     * 构造方法
     *
     * @param code    响应码
     * @param message 响应消息
     */
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
