SET NAMES utf8mb4;

-- 统一业务单号字段长度为 20；单号结构：前缀3位 + yyyyMMddHHmmss（17位）
ALTER TABLE wms_receipt_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '入库单号';
ALTER TABLE wms_shipment_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '出库单号，系统自动生成';
ALTER TABLE wms_movement_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '移库单号';
ALTER TABLE wms_check_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '盘点单号';
ALTER TABLE wms_purchase_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '采购单号';
ALTER TABLE wms_return_order MODIFY COLUMN order_no varchar(20) DEFAULT NULL COMMENT '退货单号';
