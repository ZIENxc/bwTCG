package com.tcg.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 商户可读取和修改的店铺资料，不包含账号、密码和逻辑删除字段。 */
@Data
public class MerchantShopDTO {
    @NotBlank(message = "店铺名称不能为空")
    @Size(max = 100, message = "店铺名称不能超过100个字符")
    private String shopName;
    @Size(max = 500, message = "店铺Logo地址不能超过500个字符")
    private String logo;
    @Size(max = 20, message = "联系电话不能超过20个字符")
    private String phone;
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;
    @Size(max = 500, message = "店铺地址不能超过500个字符")
    private String address;
    @Size(max = 1000, message = "店铺简介不能超过1000个字符")
    private String introduction;
    @Size(max = 100, message = "营业时间不能超过100个字符")
    private String businessHours;
    private Double latitude;
    private Double longitude;
}
