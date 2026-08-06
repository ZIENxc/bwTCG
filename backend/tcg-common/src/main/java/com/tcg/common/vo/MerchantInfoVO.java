package com.tcg.common.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 商家信息VO
 * 返回当前登录商家的基本信息
 *
 * @author TCG Team
 * @version 1.0.0
 */
@Data
public class MerchantInfoVO implements Serializable {

    /**
     * 商家ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 地址
     */
    private String address;
}
