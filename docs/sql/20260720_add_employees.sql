-- ============================================================
-- AssetRepairSystem - 补充员工数据
-- 日期：2026-07-20
-- 说明：确保每个部门都有领导+普通员工，丰富测试数据
-- 密码：均为 "123456" 的 BCrypt 密文
-- ============================================================

USE asset_repair_db;

-- ============================================================
-- 新增用户 (sys_user) — 10 条
-- 覆盖：人事部领导、信息部普通员工、财务部补充、研发部补充、市场部新建
-- ============================================================

INSERT INTO sys_user (id, username, password, real_name, role, department, email, phone, status) VALUES

-- 人事部：补充部门领导 + 普通员工
(9,  'huangli',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '黄丽',   'DEPT_LEADER','人事部', 'huangli@example.com',     '13800009999', 'ACTIVE'),
(10, 'wuyang',      '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '吴洋',   'EMPLOYEE',   '人事部', 'wuyang@example.com',      '13800010000', 'ACTIVE'),

-- 财务部：补充普通员工
(11, 'lina',        '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '李娜',   'EMPLOYEE',   '财务部', 'lina@example.com',        '13800010001', 'ACTIVE'),
(12, 'xupeng',      '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '徐鹏',   'EMPLOYEE',   '财务部', 'xupeng@example.com',      '13800010002', 'ACTIVE'),

-- 研发部：补充普通员工
(13, 'guoxiaoming', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '郭晓明', 'EMPLOYEE',   '研发部', 'guoxiaoming@example.com', '13800010003', 'ACTIVE'),
(14, 'mayun',       '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '马芸',   'EMPLOYEE',   '研发部', 'mayun@example.com',       '13800010004', 'ACTIVE'),

-- 信息部：补充普通员工（非IT管理员）
(15, 'zhengwei',    '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '郑伟',   'EMPLOYEE',   '信息部', 'zhengwei@example.com',    '13800010005', 'ACTIVE'),
(16, 'yangjie',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '杨洁',   'EMPLOYEE',   '信息部', 'yangjie@example.com',     '13800010006', 'ACTIVE'),

-- 市场部：新建部门（领导 + 普通员工）
(17, 'liuqiang',    '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '刘强',   'DEPT_LEADER','市场部', 'liuqiang@example.com',    '13800010007', 'ACTIVE'),
(18, 'dongmei',     '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa', '董梅',   'EMPLOYEE',   '市场部', 'dongmei@example.com',     '13800010008', 'ACTIVE');
