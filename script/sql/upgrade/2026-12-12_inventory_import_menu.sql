SET NAMES utf8mb4;

-- 初始库存导入菜单（库存统计 -> 初始库存导入）
INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query_param`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 2003,'初始库存导入',4,4,'import','wms/inventory/import',NULL,0,0,'C','1','1','wms:inventory:all','upload','admin',NOW(),'初始库存 Excel 导入'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 2003)
  AND NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `parent_id` = 4 AND `path` = 'import' AND `menu_type` = 'C');

-- 授权给所有角色
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.`role_id`, 2003 FROM `sys_role` r
WHERE NOT EXISTS (SELECT 1 FROM `sys_role_menu` rm WHERE rm.`role_id` = r.`role_id` AND rm.`menu_id` = 2003);
