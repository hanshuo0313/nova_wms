SET NAMES utf8mb4;
UPDATE sys_menu SET perms='wms:inventoryHistory:export' WHERE menu_id=2257;
UPDATE sys_menu SET menu_name='取消编辑', perms='wms:shipment:cancelEdit' WHERE menu_id=2295;