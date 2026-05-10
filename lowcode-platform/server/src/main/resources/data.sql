INSERT INTO sys_tenant (id, tenant_code, tenant_name, tenant_type, status, expire_time, max_apps, max_users, contact_name, contact_phone, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'DEFAULT', '默认租户', 'enterprise', TRUE, '2026-12-31 23:59:59', 100, 1000, '系统管理员', '13800138000', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE);

INSERT INTO sys_role (id, role_code, role_name, role_desc, role_type, data_scope, status, sort_order, tenant_id, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有系统所有权限', 'system', 'ALL', TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(2, 'TENANT_ADMIN', '租户管理员', '拥有租户内所有权限', 'system', 'TENANT', TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(3, 'APP_ADMIN', '应用管理员', '管理应用相关功能', 'business', 'APP', TRUE, 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(4, 'DEVELOPER', '开发者', '开发和发布应用', 'business', 'SELF', TRUE, 4, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(5, 'USER', '普通用户', '基本使用权限', 'business', 'SELF', TRUE, 5, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE);

INSERT INTO sys_user (id, username, password, nickname, real_name, email, phone, avatar, gender, status, user_type, dept_id, tenant_id, last_login_time, last_login_ip, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'admin', '$2a$10$O89pFauEY8eDSYrLNbJEGOzmH/Yrkycl6xz3nZBF2DbxGGIMfH7P2', '超级管理员', '系统管理员', 'admin@elcp.com', '13800138000', NULL, 'male', TRUE, 'system', NULL, 1, NULL, NULL, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES
(1, 1, 1);

INSERT INTO sys_menu (id, parent_id, menu_type, menu_name, menu_code, icon, path, component, permission, is_external, is_cache, is_hidden, status, sort_order, tenant_id, create_by, create_time, update_by, update_time, deleted) VALUES
(1, NULL, 'directory', '系统管理', 'system', 'SettingOutlined', '/system', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(2, 1, 'menu', '用户管理', 'system:user', 'UserOutlined', '/system/user', 'system/user/index', 'system:user:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(3, 1, 'menu', '角色管理', 'system:role', 'TeamOutlined', '/system/role', 'system/role/index', 'system:role:list', FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(4, 1, 'menu', '菜单管理', 'system:menu', 'MenuOutlined', '/system/menu', 'system/menu/index', 'system:menu:list', FALSE, FALSE, FALSE, TRUE, 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(5, 1, 'menu', '租户管理', 'system:tenant', 'BankOutlined', '/system/tenant', 'system/tenant/index', 'system:tenant:list', FALSE, FALSE, FALSE, TRUE, 4, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(6, NULL, 'directory', '应用管理', 'app', 'AppstoreOutlined', '/app', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(7, 6, 'menu', '应用列表', 'app:application', 'AppstoreAddOutlined', '/app/application', 'app/application/index', 'app:application:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(8, 6, 'menu', '页面管理', 'app:page', 'FileOutlined', '/app/page', 'app/page/index', 'app:page:list', FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(9, NULL, 'directory', '数据建模', 'data', 'DatabaseOutlined', '/data', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(10, 9, 'menu', '数据模型', 'data:model', 'TableOutlined', '/data/model', 'data/model/index', 'data:model:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(11, 9, 'menu', '数据源', 'data:source', 'CloudServerOutlined', '/data/source', 'data/source/index', 'data:source:list', FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(12, NULL, 'directory', '表单引擎', 'form', 'FormOutlined', '/form', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 4, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(13, 12, 'menu', '表单管理', 'form:schema', 'FormOutlined', '/form/schema', 'form/schema/index', 'form:schema:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(14, NULL, 'directory', '流程引擎', 'process', 'BranchesOutlined', '/process', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 5, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(15, 14, 'menu', '流程定义', 'process:definition', 'ApartmentOutlined', '/process/definition', 'process/definition/index', 'process:definition:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(16, 14, 'menu', '流程实例', 'process:instance', 'InteractionOutlined', '/process/instance', 'process/instance/index', 'process:instance:list', FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(17, 14, 'menu', '待办任务', 'process:task', 'CheckSquareOutlined', '/process/task', 'process/task/index', 'process:task:list', FALSE, FALSE, FALSE, TRUE, 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(18, NULL, 'directory', '报表管理', 'report', 'BarChartOutlined', '/report', NULL, NULL, FALSE, FALSE, FALSE, TRUE, 6, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(19, 18, 'menu', '仪表盘', 'report:dashboard', 'DashboardOutlined', '/report/dashboard', 'report/dashboard/index', 'report:dashboard:list', FALSE, FALSE, FALSE, TRUE, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE),
(20, 18, 'menu', '图表管理', 'report:chart', 'PieChartOutlined', '/report/chart', 'report/chart/index', 'report:chart:list', FALSE, FALSE, FALSE, TRUE, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, FALSE);

INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(1, 1, 1), (2, 1, 2), (3, 1, 3), (4, 1, 4), (5, 1, 5),
(6, 1, 6), (7, 1, 7), (8, 1, 8),
(9, 1, 9), (10, 1, 10), (11, 1, 11),
(12, 1, 12), (13, 1, 13),
(14, 1, 14), (15, 1, 15), (16, 1, 16), (17, 1, 17),
(18, 1, 18), (19, 1, 19), (20, 1, 20);
