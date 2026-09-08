package com.tcg.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商家实体类
 * 对应数据库表：merchant
 * 系统只有一个商家，此表存储商家配置信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchant")
public class Merchant extends BaseEntity {

    /**
     * 店铺名称
     */
    @TableField("name")
    private String name;

    /**
     * 店铺地址
     */
    @TableField("address")
    private String address;

    /**
     * 纬度
     */
    @TableField("latitude")
    private Double latitude;

    /**
     * 经度
     */
    @TableField("longitude")
    private Double longitude;

    /**
     * 联系电话
     */
    @TableField("phone")
    private String phone;

    @TableField("logo")
    private String logo;

    @TableField("email")
    private String email;

    @TableField("introduction")
    private String introduction;

    @TableField("business_hours")
    private String businessHours;

    /**
     * 登录账号
     */
    @TableField("username")
    private String username;

    /**
     * 登录密码（BCrypt加密）
     */
    @TableField("password")
    private String password;
}
