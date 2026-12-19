SET NAMES utf8mb4;

-- 入库单按钮权限
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2112,'入库单新增',2101,10,'',NULL,NULL,0,0,'F','1','1','wms:receipt:add','#','admin',NOW(),'入库单新建' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2112);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2113,'入库单编辑',2101,11,'',NULL,NULL,0,0,'F','1','1','wms:receipt:edit','#','admin',NOW(),'入库单编辑' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2113);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2114,'入库单删除',2101,12,'',NULL,NULL,0,0,'F','1','1','wms:receipt:remove','#','admin',NOW(),'入库单删除' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2114);

-- 出库单按钮权限
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2115,'出库单新增',2103,10,'',NULL,NULL,0,0,'F','1','1','wms:shipment:add','#','admin',NOW(),'出库单新建' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2115);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2116,'出库单编辑',2103,11,'',NULL,NULL,0,0,'F','1','1','wms:shipment:edit','#','admin',NOW(),'出库单编辑' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2116);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2117,'出库单删除',2103,12,'',NULL,NULL,0,0,'F','1','1','wms:shipment:remove','#','admin',NOW(),'出库单删除' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2117);

-- 移库单按钮权限
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2118,'移库单新增',2105,10,'',NULL,NULL,0,0,'F','1','1','wms:movement:add','#','admin',NOW(),'移库单新建' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2118);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2119,'移库单编辑',2105,11,'',NULL,NULL,0,0,'F','1','1','wms:movement:edit','#','admin',NOW(),'移库单编辑' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2119);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2120,'移库单删除',2105,12,'',NULL,NULL,0,0,'F','1','1','wms:movement:remove','#','admin',NOW(),'移库单删除' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2120);

-- 盘点单按钮权限
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2121,'盘点单新增',2107,10,'',NULL,NULL,0,0,'F','1','1','wms:check:add','#','admin',NOW(),'盘点单新建' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2121);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2122,'盘点单编辑',2107,11,'',NULL,NULL,0,0,'F','1','1','wms:check:edit','#','admin',NOW(),'盘点单编辑' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2122);
INSERT INTO sys_menu (menu_id,menu_name,parent_id,order_num,path,component,query_param,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time,remark) SELECT 2123,'盘点单删除',2107,12,'',NULL,NULL,0,0,'F','1','1','wms:check:remove','#','admin',NOW(),'盘点单删除' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id=2123);

-- 授权给拥有对应单据菜单的角色
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2112 FROM sys_role_menu rm WHERE rm.menu_id=2101 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2112);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2113 FROM sys_role_menu rm WHERE rm.menu_id=2101 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2113);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2114 FROM sys_role_menu rm WHERE rm.menu_id=2101 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2114);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2115 FROM sys_role_menu rm WHERE rm.menu_id=2103 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2115);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2116 FROM sys_role_menu rm WHERE rm.menu_id=2103 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2116);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2117 FROM sys_role_menu rm WHERE rm.menu_id=2103 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2117);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2118 FROM sys_role_menu rm WHERE rm.menu_id=2105 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2118);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2119 FROM sys_role_menu rm WHERE rm.menu_id=2105 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2119);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2120 FROM sys_role_menu rm WHERE rm.menu_id=2105 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2120);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2121 FROM sys_role_menu rm WHERE rm.menu_id=2107 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2121);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2122 FROM sys_role_menu rm WHERE rm.menu_id=2107 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2122);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT rm.role_id,2123 FROM sys_role_menu rm WHERE rm.menu_id=2107 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2123);
