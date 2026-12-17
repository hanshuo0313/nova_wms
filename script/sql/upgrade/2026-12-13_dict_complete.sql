SET NAMES utf8mb4;

-- 补充 WMS 业务数据字典（幂等：按 dict_type / dict_value 判断）
INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '库区类型', 'wms_area_type', '0', '库区属性：良品区/不良品区', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_area_type');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '库存质检状态', 'wms_quality_status', '0', '库存物料质检状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_quality_status');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '入库收货状态', 'wms_receipt_receive_status', '0', '入库单收货流程状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_receipt_receive_status');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '入库质检状态', 'wms_receipt_qc_status', '0', '入库单质检流程状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_receipt_qc_status');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '收货任务状态', 'wms_receiving_task_status', '0', 'PAD 收货任务状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_receiving_task_status');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '退货类型', 'wms_return_type', '0', '退货单业务类型', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_return_type');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '库存变动类型', 'wms_inventory_detail_type', '0', '库存明细来源类型', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_inventory_detail_type');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '盘点差异状态', 'wms_check_diff_status', '0', '盘点差异单状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_check_diff_status');

INSERT INTO `sys_dict_type` (`dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`)
SELECT '库存差异状态', 'wms_stock_diff_status', '0', '库存差异单状态', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_type` = 'wms_stock_diff_status');

-- 字典数据
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '良品区', '1', 'wms_area_type', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_area_type' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '不良品区', '2', 'wms_area_type', '', 'danger', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_area_type' AND `dict_value` = '2');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '合格', '1', 'wms_quality_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_quality_status' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '不合格', '2', 'wms_quality_status', '', 'danger', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_quality_status' AND `dict_value` = '2');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 0, '待收货', '0', 'wms_receipt_receive_status', '', 'info', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_receive_status' AND `dict_value` = '0');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '待质检', '1', 'wms_receipt_receive_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_receive_status' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '待入库', '2', 'wms_receipt_receive_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_receive_status' AND `dict_value` = '2');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 3, '已入库', '3', 'wms_receipt_receive_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_receive_status' AND `dict_value` = '3');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 4, '已拒收', '4', 'wms_receipt_receive_status', '', 'danger', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_receive_status' AND `dict_value` = '4');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 0, '未质检', '0', 'wms_receipt_qc_status', '', 'info', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_qc_status' AND `dict_value` = '0');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '质检中', '1', 'wms_receipt_qc_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_qc_status' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '质检完成', '2', 'wms_receipt_qc_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receipt_qc_status' AND `dict_value` = '2');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 0, '待收货', '0', 'wms_receiving_task_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receiving_task_status' AND `dict_value` = '0');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '已收货', '1', 'wms_receiving_task_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_receiving_task_status' AND `dict_value` = '1');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '不良品退货', '1', 'wms_return_type', '', 'danger', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_return_type' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '其他退货', '2', 'wms_return_type', '', 'info', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_return_type' AND `dict_value` = '2');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '入库', '1', 'wms_inventory_detail_type', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_inventory_detail_type' AND `dict_value` = '1');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 2, '移库', '2', 'wms_inventory_detail_type', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_inventory_detail_type' AND `dict_value` = '2');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 3, '盘库', '3', 'wms_inventory_detail_type', '', 'info', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_inventory_detail_type' AND `dict_value` = '3');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 0, '待处理', '0', 'wms_check_diff_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_check_diff_status' AND `dict_value` = '0');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '已处理', '1', 'wms_check_diff_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_check_diff_status' AND `dict_value` = '1');

INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 0, '待处理', '0', 'wms_stock_diff_status', '', 'warning', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_stock_diff_status' AND `dict_value` = '0');
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `list_class`, `is_default`, `status`, `create_by`, `create_time`)
SELECT 1, '已处理', '1', 'wms_stock_diff_status', '', 'success', 'N', '0', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_type` = 'wms_stock_diff_status' AND `dict_value` = '1');
