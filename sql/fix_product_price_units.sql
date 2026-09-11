-- 修正旧版初始化数据误将“元”直接写入按“分”计价字段的问题。
-- 仅匹配内置示例商品及其原始价格，可重复执行，不影响管理端后来创建的商品。
UPDATE `product`
SET `base_price` = CASE `id`
    WHEN 1 THEN 19900
    WHEN 2 THEN 5000
    WHEN 3 THEN 48800
    WHEN 4 THEN 3500
    WHEN 5 THEN 8800
END
WHERE (`id` = 1 AND `base_price` = 199)
   OR (`id` = 2 AND `base_price` = 50)
   OR (`id` = 3 AND `base_price` = 488)
   OR (`id` = 4 AND `base_price` = 35)
   OR (`id` = 5 AND `base_price` = 88);

UPDATE `product_spec`
SET `price` = CASE `sku_code`
    WHEN 'CARD-FLAME-A' THEN 19900
    WHEN 'CARD-FLAME-B' THEN 39900
    WHEN 'BOX-STD' THEN 48800
    WHEN 'BOX-DLX' THEN 68800
    WHEN 'SLEEVE-CLEAR' THEN 3500
    WHEN 'SLEEVE-BLACK' THEN 3500
    WHEN 'SLEEVE-COLOR' THEN 4500
END
WHERE (`sku_code` = 'CARD-FLAME-A' AND `price` = 199)
   OR (`sku_code` = 'CARD-FLAME-B' AND `price` = 399)
   OR (`sku_code` = 'BOX-STD' AND `price` = 488)
   OR (`sku_code` = 'BOX-DLX' AND `price` = 688)
   OR (`sku_code` = 'SLEEVE-CLEAR' AND `price` = 35)
   OR (`sku_code` = 'SLEEVE-BLACK' AND `price` = 35)
   OR (`sku_code` = 'SLEEVE-COLOR' AND `price` = 45);
