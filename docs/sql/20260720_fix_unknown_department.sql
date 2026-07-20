-- ============================================================
-- AssetRepairSystem - 修复资产未知部门
-- 日期：2026-07-20
-- 说明：为 department 为 NULL 的资产补充部门归属
-- ============================================================

USE asset_repair_db;

-- IN_STOCK 在库资产：按业务归属分配部门
UPDATE asset SET department = '信息部' WHERE id = 1;   -- PC-202607-001 Dell 台式机 (IT部门备机)
UPDATE asset SET department = '信息部' WHERE id = 2;   -- PC-202607-002 Lenovo 台式机 (IT部门备机)
UPDATE asset SET department = '研发部' WHERE id = 3;   -- NB-202607-001 ThinkPad (研发部开发用)
UPDATE asset SET department = '财务部' WHERE id = 4;   -- MON-202607-001 Dell 4K显示器 (财务部)
UPDATE asset SET department = '人事部' WHERE id = 5;   -- KB-202607-001 无线键盘 (人事部办公)
UPDATE asset SET department = '信息部' WHERE id = 17;  -- MOUSE-202607-002 鼠标备用
UPDATE asset SET department = '信息部' WHERE id = 18;  -- KB-202607-004 Cherry 键盘备用
UPDATE asset SET department = '研发部' WHERE id = 19;  -- NB-202607-006 HP 笔记本 (研发部)
UPDATE asset SET department = '财务部' WHERE id = 20;  -- MON-202607-007 Dell 4K显示器 (财务部)

-- SCRAPPED 已报废资产：补充原始归属部门
UPDATE asset SET department = '研发部' WHERE id = 16;  -- PC-201912-020 老旧台式机(已报废)
