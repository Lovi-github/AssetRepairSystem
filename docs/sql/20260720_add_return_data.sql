-- ============================================================
-- AssetRepairSystem - 补充归还(RETURN)数据
-- 日期：2026-07-20
-- 说明：归还(RETURN) vs 回收(RECLAIM) 的区别：
--   RETURN  = 员工主动归还（换新设备、不再需要等），IT确认后资产变 IN_STOCK
--   RECLAIM = 系统被动触发（离职/出差>1年），资产标记 PENDING_RECLAIM，IT确认后变 IN_STOCK
-- ============================================================

USE asset_repair_db;

-- ============================================================
-- 归还类型的分配记录 (allocation_record) — 补充 4 条
-- ============================================================

INSERT INTO allocation_record (id, asset_id, user_id, type, operation_date, sign_image, handler_id, remark) VALUES

-- 员工主动归还：旧键盘换新
(10, 13, 8, 'RETURN', '2026-07-15', NULL, 1, '周丽归还旧 Magic Keyboard，已换新 Cherry 键盘'),

-- 员工主动归还：离职前主动交还（与回收不同，这是员工主动）
(11, 11, 5, 'RETURN', '2026-07-19', NULL, 2, '张三主动归还鼠标，配合离职流程'),

-- 部门领导主动归还旧显示器升级
(12, 10, 4, 'RETURN', '2026-07-05', NULL, 1, '刘芳主动归还旧 Samsung 显示器，升级 4K Dell'),

-- 员工主动归还笔记本电脑（转用台式机）
(13, 7, 6, 'RETURN', '2026-07-12', NULL, 2, '赵敏归还 Dell XPS 笔记本，转用台式机');

-- ============================================================
-- 同步补充变更记录 (change_history)
-- ============================================================

INSERT INTO change_history (id, asset_id, change_type, change_content, operator_id, operation_time) VALUES

(13, 13, 'RETURN', '员工 周丽（人事部）主动归还 Magic Keyboard，已更换 Cherry 键盘', 1, '2026-07-15 14:30:00'),
(14, 11, 'RETURN', '员工 张三（研发部）主动归还 Logitech MX Master 3S 鼠标', 2, '2026-07-19 10:00:00'),
(15, 10, 'RETURN', '刘芳（财务部领导）主动归还 Samsung S27A800UJU 显示器，升级 4K Dell', 1, '2026-07-05 16:00:00'),
(16,  7, 'RETURN', '员工 赵敏（研发部）主动归还 Dell XPS 15 笔记本，转用台式机', 2, '2026-07-12 11:00:00');

-- 更新已归还资产的状态为 IN_STOCK（归还后资产回库）
UPDATE asset SET status = 'IN_STOCK', current_user_id = NULL, assign_date = NULL, sign_status = NULL, sign_image = NULL WHERE id = 13;
UPDATE asset SET status = 'IN_STOCK', current_user_id = NULL, assign_date = NULL, sign_status = NULL, sign_image = NULL WHERE id = 11;
UPDATE asset SET status = 'IN_STOCK', current_user_id = NULL, assign_date = NULL, sign_status = NULL, sign_image = NULL WHERE id = 10;
