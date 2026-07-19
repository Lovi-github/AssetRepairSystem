-- ============================================================
-- AssetRepairSystem - MySQL 8.0 测试数据
-- 版本：v1.0
-- 日期：2026-07-20
-- 数据库：asset_repair_db
-- 说明：密码均为 "123456" 经 BCrypt 加密后的密文
-- ============================================================

USE asset_repair_db;

-- ============================================================
-- 1. 用户数据 (sys_user)
-- BCrypt("123456") = $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh
-- （实际开发时由注册接口生成，此处仅示意；密码统一为 123456）
-- ============================================================

INSERT INTO sys_user (id, username, password, real_name, role, department, email, phone, status) VALUES
(1, 'lijianguo',  '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '李建国', 'IT_ADMIN',   '信息部', 'lijianguo@example.com',  '13800001111', 'ACTIVE'),
(2, 'chenxiaoming','$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '陈晓明', 'IT_ADMIN',   '信息部', 'chenxiaoming@example.com','13800002222', 'ACTIVE'),
(3, 'wanglei',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '王磊',   'DEPT_LEADER','研发部', 'wanglei@example.com',     '13800003333', 'ACTIVE'),
(4, 'liufang',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '刘芳',   'DEPT_LEADER','财务部', 'liufang@example.com',     '13800004444', 'ACTIVE'),
(5, 'zhangsan',    '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '张三',   'EMPLOYEE',   '研发部', 'zhangsan@example.com',    '13800005555', 'ACTIVE'),
(6, 'zhaomin',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '赵敏',   'EMPLOYEE',   '研发部', 'zhaomin@example.com',     '13800006666', 'ACTIVE'),
(7, 'sunwei',      '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '孙伟',   'EMPLOYEE',   '财务部', 'sunwei@example.com',      '13800007777', 'ACTIVE'),
(8, 'zhouli',      '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '周丽',   'EMPLOYEE',   '人事部', 'zhouli@example.com',      '13800008888', 'ACTIVE');

-- ============================================================
-- 2. 资产数据 (asset) — 20 条
-- 状态分布：IN_STOCK(5) / ASSIGNED(8) / PENDING_RECLAIM(2) / SCRAPPED(1)
-- 未分配资产不填 current_user_id
-- ============================================================

INSERT INTO asset (id, asset_code, asset_type, brand, model, production_date, warranty_end_date,
    spec_cpu, spec_memory, spec_disk, spec_motherboard, spec_gpu,
    department, current_user_id, assign_date, status, sign_status, sign_image,
    registered_by, registered_date, remark) VALUES

-- --- 在库资产 (IN_STOCK) ---
(1,  'PC-202607-001', 'DESKTOP',   'Dell',    'OptiPlex 7080',     '2026-05-01', '2029-05-01',
     'Intel i7-10700', 'DDR4 16GB 3200MHz', 'SSD 512GB', 'Dell OEM', '集成显卡',
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     1, '2026-07-01', '新采购待分配'),

(2,  'PC-202607-002', 'DESKTOP',   'Lenovo',  'ThinkCentre M80q',  '2026-06-15', '2029-06-15',
     'Intel i5-12400', 'DDR4 16GB 3200MHz', 'SSD 256GB', 'Lenovo OEM', '集成显卡',
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     2, '2026-07-05', NULL),

(3,  'NB-202607-001', 'LAPTOP',    'Lenovo',  'ThinkPad X1 Carbon','2026-04-10', '2028-04-10',
     'Intel i7-1365U', 'DDR5 16GB', 'SSD 512GB', 'Lenovo OEM', '集成显卡',
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     1, '2026-07-02', '轻薄本，适合出差使用'),

(4,  'MON-202607-001','MONITOR',   'Dell',    'U2723QE',           '2026-06-01', '2029-06-01',
     NULL, NULL, NULL, NULL, NULL,
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     2, '2026-07-10', '4K 显示器'),

(5,  'KB-202607-001', 'KEYBOARD',  'Logitech','MX Keys',           '2026-06-20', NULL,
     NULL, NULL, NULL, NULL, NULL,
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     1, '2026-07-15', '无线键盘'),

-- --- 已领用资产 (ASSIGNED) ---
(6,  'PC-202603-005', 'DESKTOP',   'HP',      'EliteDesk 800 G6',  '2026-01-10', '2029-01-10',
     'Intel i7-10700', 'DDR4 32GB 3200MHz', 'SSD 1TB', 'HP OEM', 'NVIDIA GTX 1660',
     '研发部', 5, '2026-03-15', 'ASSIGNED', 'SIGNED', '/files/signatures/sign_zhangsan_001.jpg',
     1, '2026-02-20', NULL),

(7,  'NB-202602-003', 'LAPTOP',    'Dell',    'XPS 15 9530',       '2026-02-01', '2028-02-01',
     'Intel i9-13900H', 'DDR5 32GB', 'SSD 1TB', 'Dell OEM', 'NVIDIA RTX 4070',
     '研发部', 6, '2026-04-01', 'ASSIGNED', 'SIGNED', '/files/signatures/sign_zhaomin_001.jpg',
     2, '2026-03-25', '开发用高配笔记本'),

(8,  'PC-202601-010', 'DESKTOP',   'Dell',    'OptiPlex 7080',     '2026-01-05', '2029-01-05',
     'Intel i5-10500', 'DDR4 16GB 2666MHz', 'SSD 512GB', 'Dell OEM', '集成显卡',
     '研发部', 3, '2026-02-01', 'ASSIGNED', 'SIGNED', NULL,
     1, '2026-01-05', '部门领导用机'),

(9,  'PC-202604-008', 'DESKTOP',   'Lenovo',  'ThinkCentre M80q',  '2026-04-01', '2029-04-01',
     'Intel i5-12400', 'DDR4 16GB 3200MHz', 'SSD 512GB', 'Lenovo OEM', '集成显卡',
     '财务部', 7, '2026-05-10', 'ASSIGNED', 'SIGNED', '/files/signatures/sign_sunwei_001.jpg',
     2, '2026-04-15', NULL),

(10, 'MON-202605-002','MONITOR',   'Samsung', 'S27A800UJU',        '2026-05-01', '2029-05-01',
     NULL, NULL, NULL, NULL, NULL,
     '财务部', 4, '2026-06-01', 'ASSIGNED', 'SIGNED', NULL,
     1, '2026-05-10', '部门领导显示器'),

(11, 'MOUSE-202605-001','MOUSE',   'Logitech','MX Master 3S',      '2026-05-15', NULL,
     NULL, NULL, NULL, NULL, NULL,
     '研发部', 5, '2026-06-01', 'ASSIGNED', 'SIGNED', NULL,
     2, '2026-05-20', NULL),

(12, 'NB-202605-005', 'LAPTOP',    'Apple',   'MacBook Pro 14',    '2026-05-10', '2028-05-10',
     'Apple M3 Pro', '统一内存 18GB', 'SSD 512GB', 'Apple OEM', '集成 18 核 GPU',
     '人事部', 8, '2026-06-15', 'ASSIGNED', 'SIGNED', '/files/signatures/sign_zhouli_001.jpg',
     1, '2026-05-25', NULL),

(13, 'KB-202606-003', 'KEYBOARD',  'Apple',   'Magic Keyboard',    '2026-06-01', NULL,
     NULL, NULL, NULL, NULL, NULL,
     '人事部', 8, '2026-06-15', 'ASSIGNED', 'SIGNED', NULL,
     2, '2026-06-10', '搭配 MacBook 使用'),

-- --- 待回收资产 (PENDING_RECLAIM) ---
(14, 'PC-202511-012', 'DESKTOP',   'HP',      'EliteDesk 800 G5',  '2025-08-01', '2028-08-01',
     'Intel i5-9500', 'DDR4 16GB 2666MHz', 'HDD 1TB', 'HP OEM', '集成显卡',
     '研发部', 5, '2025-11-01', 'PENDING_RECLAIM', 'SIGNED', NULL,
     1, '2025-10-20', '员工离职触发待回收'),

(15, 'NB-202509-007', 'LAPTOP',    'Lenovo',  'ThinkPad T14',      '2025-07-01', '2027-07-01',
     'Intel i5-1135G7', 'DDR4 16GB', 'SSD 256GB', 'Lenovo OEM', '集成显卡',
     '财务部', 7, '2025-09-01', 'PENDING_RECLAIM', 'SIGNED', NULL,
     2, '2025-08-25', '长期出差超1年触发'),

-- --- 已报废资产 (SCRAPPED) ---
(16, 'PC-201912-020', 'DESKTOP',   'Dell',    'OptiPlex 3060',     '2019-05-01', '2022-05-01',
     'Intel i3-8100', 'DDR4 8GB 2400MHz', 'HDD 500GB', 'Dell OEM', '集成显卡',
     NULL, NULL, NULL, 'SCRAPPED', NULL, NULL,
     1, '2019-06-01', '主板损坏，已报废'),

-- --- 额外在库资产 ---
(17, 'MOUSE-202607-002','MOUSE',   'Logitech','G Pro X Superlight','2026-07-01', NULL,
     NULL, NULL, NULL, NULL, NULL,
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     1, '2026-07-12', '办公用鼠标备用'),

(18, 'KB-202607-004', 'KEYBOARD',  'Cherry',  'MX Board 3.0S',    '2026-07-05', NULL,
     NULL, NULL, NULL, NULL, NULL,
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     2, '2026-07-12', NULL),

(19, 'NB-202607-006', 'LAPTOP',    'HP',      'EliteBook 840 G9',  '2026-07-08', '2028-07-08',
     'Intel i7-1265U', 'DDR5 16GB', 'SSD 512GB', 'HP OEM', '集成显卡',
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     1, '2026-07-15', '新采购'),

(20, 'MON-202607-007','MONITOR',   'Dell',    'S2722QC',           '2026-07-10', '2029-07-10',
     NULL, NULL, NULL, NULL, NULL,
     NULL, NULL, NULL, 'IN_STOCK', NULL, NULL,
     2, '2026-07-16', '4K USB-C 显示器');

-- ============================================================
-- 3. 领用申请数据 (application) — 6 条
-- ============================================================

INSERT INTO application (id, applicant_id, brand_requested, spec_requested, reason,
    status, approver_id, approve_comment, approve_date,
    it_handler_id, execute_date, resulted_asset_id) VALUES

-- 待审批
(1, 5, 'Dell',  '台式机, i7, 32G 内存, 1TB 固态', '新入职员工开发用机',
 'PENDING', NULL, NULL, NULL, NULL, NULL, NULL),

-- 已通过 → 执行中
(2, 6, 'Lenovo','笔记本, i7, 16G 内存, 512G 固态', '需要移动办公',
 'EXECUTING', 3, '同意，尽快采购', '2026-07-18 10:00:00',
 1, NULL, NULL),

-- 已完成
(3, 7, 'HP',    '台式机, i5, 16G 内存', '日常财务办公使用',
 'COMPLETED', 4, '通过', '2026-07-10 14:00:00',
 2, '2026-07-15 09:00:00', 9),

-- 已驳回
(4, 5, 'Apple', 'MacBook Pro, M3 Pro', '需要做 iOS 开发',
 'REJECTED', 3, '预算不足，先用现有台式机', '2026-07-05 16:30:00',
 NULL, NULL, NULL),

-- 已完成
(5, 8, 'Apple', 'MacBook Pro, M3, 16G 统一内存', '人事系统管理和设计工作',
 'COMPLETED', 4, '同意', '2026-05-20 11:00:00',
 1, '2026-06-10 09:00:00', 12),

-- 待审批
(6, 7, 'Samsung','27寸 4K 显示器', '财务数据报表需要大屏',
 'PENDING', NULL, NULL, NULL, NULL, NULL, NULL);

-- ============================================================
-- 4. 发放归还记录 (allocation_record) — 8 条
-- ============================================================

INSERT INTO allocation_record (id, asset_id, user_id, type, operation_date, sign_image, handler_id, remark) VALUES

-- 发放记录
(1, 6,  5, 'ASSIGN', '2026-03-15', '/files/signatures/sign_zhangsan_001.jpg', 1, '张三入职配备台式机'),
(2, 7,  6, 'ASSIGN', '2026-04-01', '/files/signatures/sign_zhaomin_001.jpg', 2, '赵敏开发用高配笔记本'),
(3, 8,  3, 'ASSIGN', '2026-02-01', NULL, 1, '研发部领导王磊用机'),
(4, 9,  7, 'ASSIGN', '2026-05-10', '/files/signatures/sign_sunwei_001.jpg', 2, '财务部孙伟用机'),
(5, 12, 8, 'ASSIGN', '2026-06-15', '/files/signatures/sign_zhouli_001.jpg', 1, '周丽人事工作用机'),

-- 回收记录（离职触发）
(6, 14, 5, 'RECLAIM', '2026-07-18', NULL, 1, '张三离职注销，资产自动回收中'),

-- 发放记录
(7, 11, 5, 'ASSIGN', '2026-06-01', NULL, 2, '配套鼠标发放'),

-- 归还记录（员工主动归还换新）
(8, 10, 4, 'RETURN', '2026-07-01', NULL, 1, '刘芳归还旧显示器，已换新');

-- ============================================================
-- 5. 维修记录 (repair_record) — 5 条
-- ============================================================

INSERT INTO repair_record (id, asset_id, fault_description, repair_content, replaced_parts, repair_person, repair_date, repair_result) VALUES

(1, 6, '开机无显示，风扇转但黑屏', '检测为内存接触不良，重新插拔后正常', NULL, '陈晓明', '2026-06-20', '已修复'),
(2, 8, '蓝屏频繁，错误代码 MEMORY_MANAGEMENT', '内存条故障，更换内存条', 'Kingston DDR4 16GB → Samsung DDR4 16GB', '李建国', '2026-05-15', '已修复，更换内存后正常'),
(3, 16,'主板电容鼓包，无法启动', '主板已停产，维修成本高于残值，建议报废', NULL, '外部维修商-宏达电脑', '2026-01-10', '无法修复，已报废处理'),
(4, 9, '系统运行缓慢，开机需5分钟', '清理灰尘，重装系统，加装SSD', 'HDD 1TB → SSD 512GB', '陈晓明', '2026-06-05', '已修复，速度正常'),
(5, 12,'键盘进水，部分按键失灵', '更换键盘模组', '内置键盘更换', '李建国', '2026-07-10', '已修复');

-- ============================================================
-- 6. 零部件库存 (inventory_item) — 7 条
-- ============================================================

INSERT INTO inventory_item (id, component_type, brand, model, spec, quantity, source, source_asset_id, registered_by, remark) VALUES

(1, 'MEMORY',     'Samsung',  'M393A4K40CB2',   'DDR4 32GB 3200MHz',               5,  'PURCHASED', NULL,  1, '批量采购内存条'),
(2, 'DISK',       'Samsung',  '870 EVO',        'SSD 1TB SATA',                    3,  'PURCHASED', NULL,  2, NULL),
(3, 'KEYBOARD',   'Logitech', 'MX Keys',        '无线蓝牙键盘',                      2,  'PURCHASED', NULL,  1, NULL),
(4, 'MOUSE',      'Logitech', 'MX Master 3S',   '无线蓝牙鼠标',                      2,  'PURCHASED', NULL,  2, NULL),
(5, 'MEMORY',     'Kingston', 'KVR26N19S8/16',  'DDR4 16GB 2666MHz',               1,  'RECYCLED',  6,     1, '从 PC-202603-005 替换下来的旧内存条，还能用'),
(6, 'DISK',       'Seagate',  'ST1000DM010',    'HDD 1TB 7200RPM',                 1,  'RECYCLED',  9,     2, '从 PC-202604-008 升级换下的旧HDD'),
(7, 'MOTHERBOARD','Dell',     'OptiPlex 7080',  'Dell OEM 主板',                    0,  'PURCHASED', NULL,  1, '已用完，待补货');

-- ============================================================
-- 7. 部件替换记录 (replacement_record) — 3 条
-- ============================================================

INSERT INTO replacement_record (id, asset_id, old_component, new_component, disposal, inventory_item_id, operator_id, operation_time, remark) VALUES

(1, 8, 'Kingston DDR4 16GB 2666MHz', 'Samsung DDR4 16GB 3200MHz', 'RECYCLED', 5, 1, '2026-05-15 14:00:00', '维修更换内存，旧件回收入库'),
(2, 9, 'Seagate HDD 1TB 7200RPM', 'Samsung SSD 1TB SATA', 'RECYCLED', 6, 2, '2026-06-05 10:30:00', '升级固态硬盘，旧HDD可回收'),
(3, 6, 'Dell 原装键盘', 'Logitech MX Keys 无线键盘', 'SCRAPPED', NULL, 1, '2026-07-01 09:00:00', '键盘损坏，直接报废');

-- ============================================================
-- 8. 变更记录 (change_history) — 12 条
-- ============================================================

INSERT INTO change_history (id, asset_id, change_type, change_content, operator_id, operation_time) VALUES

(1,  1,  'STOCK_IN',     '资产入库：PC-202607-001 (Dell OptiPlex 7080)，规格：i7-10700/16GB/512GB SSD',  1, '2026-07-01 09:00:00'),
(2,  6,  'STOCK_IN',     '资产入库：PC-202603-005 (HP EliteDesk 800 G6)',                               1, '2026-02-20 10:00:00'),
(3,  6,  'ASSIGN',       '发放给 张三（研发部），签收日期 2026-03-15，签字已确认',                          1, '2026-03-15 11:00:00'),
(4,  6,  'REPLACEMENT',  '键盘更换：Dell 原装键盘 → Logitech MX Keys 无线键盘',                           1, '2026-07-01 09:00:00'),
(5,  8,  'ASSIGN',       '发放给 王磊（研发部），签收日期 2026-02-01',                                     1, '2026-02-01 14:00:00'),
(6,  8,  'REPLACEMENT',  '内存更换：Kingston DDR4 16GB 2666MHz → Samsung DDR4 16GB 3200MHz',              1, '2026-05-15 14:00:00'),
(7,  9,  'ASSIGN',       '发放给 孙伟（财务部），签收日期 2026-05-10，签字已确认',                          2, '2026-05-10 09:30:00'),
(8,  9,  'REPLACEMENT',  '磁盘更换：Seagate HDD 1TB → Samsung SSD 1TB',                                  2, '2026-06-05 10:30:00'),
(9,  12, 'ASSIGN',       '发放给 周丽（人事部），签收日期 2026-06-15，签字已确认',                          1, '2026-06-15 10:00:00'),
(10, 14, 'ASSIGN',       '发放给 张三（研发部），签收日期 2025-11-01',                                     1, '2025-11-01 10:00:00'),
(11, 14, 'RECLAIM',      '员工 张三 离职注销，资产 PC-202511-012 自动标记为待回收',                        1, '2026-07-18 08:30:00'),
(12, 16, 'SCRAPPED',     '资产 PC-201912-020 主板损坏无法修复，报废处理',                                 1, '2026-01-10 16:00:00');
