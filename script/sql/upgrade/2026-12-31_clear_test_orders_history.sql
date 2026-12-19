SET NAMES utf8mb4;

START TRANSACTION;
DELETE FROM wms_receipt_order_detail;
DELETE FROM wms_receipt_order;
DELETE FROM wms_shipment_order_detail;
DELETE FROM wms_shipment_order;
DELETE FROM wms_movement_order_detail;
DELETE FROM wms_movement_order;
DELETE FROM wms_check_order_detail;
DELETE FROM wms_check_order;
DELETE FROM wms_check_diff_detail;
DELETE FROM wms_check_diff_order;
DELETE FROM wms_purchase_order_detail;
DELETE FROM wms_purchase_order;
DELETE FROM wms_return_order_detail;
DELETE FROM wms_return_order;
DELETE FROM wms_stock_diff_order;
DELETE FROM wms_receiving_task;
DELETE FROM wms_inventory_history;
DELETE FROM wms_inventory_detail;

-- 清理测试单据后释放遗留锁定数量及来源单引用
UPDATE wms_inventory SET locked_quantity = 0;
UPDATE wms_inventory SET purchase_order_id = NULL WHERE purchase_order_id IS NOT NULL;

-- 根据当前实际库存恢复货位状态：有库存为使用中(2)，无库存为空闲(1)
UPDATE inventory_location l
SET l.status = CASE
  WHEN EXISTS (
    SELECT 1 FROM wms_inventory i
    WHERE i.warehouse_id = l.warehouse_id
      AND i.stock_code = l.stock_code
      AND i.quantity > 0
  ) THEN 2
  ELSE 1
END;
COMMIT;

ALTER TABLE wms_receipt_order AUTO_INCREMENT = 1;
ALTER TABLE wms_receipt_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_shipment_order AUTO_INCREMENT = 1;
ALTER TABLE wms_shipment_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_movement_order AUTO_INCREMENT = 1;
ALTER TABLE wms_movement_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_check_order AUTO_INCREMENT = 1;
ALTER TABLE wms_check_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_check_diff_order AUTO_INCREMENT = 1;
ALTER TABLE wms_check_diff_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_purchase_order AUTO_INCREMENT = 1;
ALTER TABLE wms_purchase_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_return_order AUTO_INCREMENT = 1;
ALTER TABLE wms_return_order_detail AUTO_INCREMENT = 1;
ALTER TABLE wms_stock_diff_order AUTO_INCREMENT = 1;
ALTER TABLE wms_receiving_task AUTO_INCREMENT = 1;
ALTER TABLE wms_inventory_history AUTO_INCREMENT = 1;
ALTER TABLE wms_inventory_detail AUTO_INCREMENT = 1;
