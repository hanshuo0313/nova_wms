SET NAMES utf8mb4;

-- 商品规格长度单位改回 cm：历史数据由 m 转 cm
UPDATE `wms_item_sku`
SET `length` = ROUND(`length` * 100, 2),
    `width`  = ROUND(`width`  * 100, 2),
    `height` = ROUND(`height` * 100, 2);

-- 体积按 cm -> m³ 自动换算，并重建 spec（cm）
UPDATE `wms_item_sku`
SET `volume` = ROUND(`length` * `width` * `height` / 1000000, 6),
    `spec` = CONCAT(
        TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM CAST(`length` AS CHAR))), '*',
        TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM CAST(`width`  AS CHAR))), '*',
        TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM CAST(`height` AS CHAR)))
    );

-- 货位体积若为空，按长宽高(cm)换算为 m³
UPDATE `inventory_location`
SET `volume` = ROUND(`length` * `width` * `height` / 1000000, 4),
    `available_volume` = ROUND(`length` * `width` * `height` / 1000000, 4)
WHERE `volume` IS NULL AND `length` IS NOT NULL AND `width` IS NOT NULL AND `height` IS NOT NULL;
