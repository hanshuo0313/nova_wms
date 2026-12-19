SET NAMES utf8mb4;
-- 编辑页面 C 菜单（无可见入口，静态路由已覆盖）与 F 编辑按钮权限重复：保留 F 编辑按钮，删除 C 菜单
INSERT INTO sys_role_menu (role_id,menu_id) SELECT DISTINCT rm.role_id,2113 FROM sys_role_menu rm WHERE rm.menu_id=123 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2113);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT DISTINCT rm.role_id,2116 FROM sys_role_menu rm WHERE rm.menu_id=124 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2116);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT DISTINCT rm.role_id,2119 FROM sys_role_menu rm WHERE rm.menu_id=125 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2119);
INSERT INTO sys_role_menu (role_id,menu_id) SELECT DISTINCT rm.role_id,2122 FROM sys_role_menu rm WHERE rm.menu_id=126 AND NOT EXISTS (SELECT 1 FROM sys_role_menu x WHERE x.role_id=rm.role_id AND x.menu_id=2122);
DELETE FROM sys_role_menu WHERE menu_id IN (123,124,125,126);
DELETE FROM sys_menu WHERE menu_id IN (123,124,125,126);

-- F 查询按钮与 C 列表菜单权限重复：保留 C 列表菜单，删除多余 F 查询按钮
DELETE FROM sys_role_menu WHERE menu_id IN (1070,1073,1076,1079,2013,2020);
DELETE FROM sys_menu WHERE menu_id IN (1070,1073,1076,1079,2013,2020);