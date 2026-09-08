package com.tcg.user.controller;

import com.tcg.common.result.R;
import com.tcg.common.util.CosUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/** 统一图片上传接口，服务端负责保管 COS 凭证。 */
@RestController
@RequestMapping("/api/merchant/upload")
@RequiredArgsConstructor
public class UploadController {

    private final CosUtil cosUtil;

    @PostMapping
    public R<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(Map.of("url", cosUtil.uploadImage(file, "merchant")));
    }
}
