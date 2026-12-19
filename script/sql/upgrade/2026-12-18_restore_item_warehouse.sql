SET NAMES utf8mb4;
INSERT INTO wms_item_warehouse (sku_id,item_code,warehouse_id,warehouse_code,safty_stock,remark,create_uesr,create_time,update_user,update_time)
SELECT s.id,s.item_code,w.id,w.warehouse_code,CASE s.id WHEN 14 THEN 20 WHEN 15 THEN 25 WHEN 16 THEN 50 ELSE 0 END,'历史安全库存迁移','admin',NOW(),'admin',NOW()
FROM wms_basic_sku s JOIN wms_warehouse w
WHERE NOT EXISTS (SELECT 1 FROM wms_item_warehouse iw WHERE iw.sku_id=s.id AND iw.warehouse_id=w.id);