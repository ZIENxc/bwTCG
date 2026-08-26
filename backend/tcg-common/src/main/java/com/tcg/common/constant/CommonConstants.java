package com.tcg.common.constant;

/**
 * 系统通用常量类
 * 定义系统中使用的通用常量
 *
 * @author TCG Team
 * @version 1.0.0
 */
public class CommonConstants {

    /**
     * 私有构造函数，禁止实例化
     */
    private CommonConstants() {
    }

    /**
     * 逻辑删除：未删除
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 逻辑删除：已删除
     */
    public static final Integer DELETED = 1;

    /**
     * 启用状态
     */
    public static final Integer STATUS_ENABLED = 1;

    /**
     * 禁用状态
     */
    public static final Integer STATUS_DISABLED = 0;

    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大分页大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 默认当前页码
     */
    public static final int DEFAULT_CURRENT_PAGE = 1;

    /**
     * 签到有效距离（米）
     */
    public static final double CHECKIN_DISTANCE_METERS = 500.0;

    /**
     * 签到时间窗口：活动开始前几小时
     */
    public static final int CHECKIN_BEFORE_HOURS = 1;

    /**
     * 活动退款时间窗口（开始前多少小时可以退款）
     */
    public static final int ACTIVITY_REFUND_HOURS = 48;

    /** 待支付报名的名额保留时间（分钟）。 */
    public static final int ENROLLMENT_PAYMENT_TIMEOUT_MINUTES = 15;

    /** 商城待支付订单的库存保留时间（分钟）。 */
    public static final int ORDER_PAYMENT_TIMEOUT_MINUTES = 30;

    /** 默认积分有效期（天），可通过 Spring 属性覆盖；小于等于 0 表示永久有效。 */
    public static final int DEFAULT_POINTS_EXPIRE_DAYS = 365;

    /**
     * 自提码有效期（天）
     */
    public static final int PICKUP_CODE_VALID_DAYS = 7;

    /**
     * 商品图片最大数量
     */
    public static final int MAX_PRODUCT_IMAGES = 6;

    /**
     * 商品单张图片最大大小（字节）
     */
    public static final long MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024L;

    /**
     * Redis Key前缀
     */
    public static final String REDIS_KEY_PREFIX = "tcg:";

    /**
     * Redis Key：活动详情缓存
     */
    public static final String REDIS_KEY_ACTIVITY = REDIS_KEY_PREFIX + "activity:";

    /**
     * Redis Key：商品详情缓存
     */
    public static final String REDIS_KEY_PRODUCT = REDIS_KEY_PREFIX + "product:";

    /**
     * Redis Key：积分排行榜缓存
     */
    public static final String REDIS_KEY_POINTS_RANK = REDIS_KEY_PREFIX + "points:rank:";

    /**
     * Redis Key：用户报名锁
     */
    public static final String REDIS_KEY_ENROLLMENT_LOCK = REDIS_KEY_PREFIX + "lock:enrollment:";

    /**
     * Redis Key：防重提交流
     */
    public static final String REDIS_KEY_DUPLICATE_SUBMIT = REDIS_KEY_PREFIX + "duplicate:";

    /** Redis Key：商家实时参赛动态码 */
    public static final String REDIS_KEY_MATCH_DYNAMIC_CODE = REDIS_KEY_PREFIX + "match:dynamic:";

    /** 用户参赛记录并发锁。 */
    public static final String REDIS_KEY_MATCH_RECORD_LOCK = REDIS_KEY_PREFIX + "lock:match:";

    /** 参赛动态码有效期（秒） */
    public static final long MATCH_DYNAMIC_CODE_TTL_SECONDS = 60L;
}
