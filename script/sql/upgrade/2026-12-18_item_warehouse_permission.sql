SET NAMES utf8mb4;
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark)
SELECT 2110,'商品仓库分配',121,3,'',NULL,NULL,0,0,'F','1','1','wms:item:warehouse','#','admin',NOW(),'物料仓库权限分配'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2110);
INSERT INTO sys_role_menu (role_id,menu_id)
SELECT rm.role_id,2110 FROM sys_role_menu rm WHERE rm.menu_id=1080
AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2110);