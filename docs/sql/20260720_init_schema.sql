-- ============================================================
-- AssetRepairSystem - MySQL 8.0 建表脚本
-- 版本：v1.0
-- 日期：2026-07-20
-- 数据库：asset_repair_db
-- 字符集：utf8mb4 / 引擎：InnoDB
-- ============================================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS asset_repair_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE asset_repair_db;

-- ============================================================
-- 2. 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '用户唯一标识',
    username    VARCHAR(50)     NOT NULL                 COMMENT '登录账号',
    password    VARCHAR(255)    NOT NULL                 COMMENT 'BCrypt 加密密文',
    real_name   VARCHAR(50)     NOT NULL                 COMMENT '真实姓名',
    role        VARCHAR(20)     NOT NULL                 COMMENT '角色: EMPLOYEE / DEPT_LEADER / IT_ADMIN',
    department  VARCHAR(100)    DEFAULT NULL             COMMENT '所属部门',
    email       VARCHAR(100)    DEFAULT NULL             COMMENT '邮箱',
    phone       VARCHAR(20)     DEFAULT NULL             COMMENT '联系电话',
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE / RESIGNED',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (id),
    UNIQUE  KEY uk_username (username),
            KEY idx_department (department),
            KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================================
-- 3. 固定资产台账表
-- ============================================================
CREATE TABLE IF NOT EXISTS asset (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    asset_code          VARCHAR(30)     NOT NULL                 COMMENT '资产唯一编号 (如 PC-202607-001)',
    asset_type          VARCHAR(30)     NOT NULL                 COMMENT '资产类型: DESKTOP / LAPTOP / MONITOR / KEYBOARD / MOUSE',
    brand               VARCHAR(100)    NOT NULL                 COMMENT '品牌',
    model               VARCHAR(200)    NOT NULL                 COMMENT '型号',
    production_date     DATE            DEFAULT NULL             COMMENT '生产日期',
    warranty_end_date   DATE            DEFAULT NULL             COMMENT '保修截止日期',
    spec_cpu            VARCHAR(200)    DEFAULT NULL             COMMENT 'CPU 规格',
    spec_memory         VARCHAR(200)    DEFAULT NULL             COMMENT '内存规格',
    spec_disk           VARCHAR(200)    DEFAULT NULL             COMMENT '磁盘规格',
    spec_motherboard    VARCHAR(200)    DEFAULT NULL             COMMENT '主板规格',
    spec_gpu            VARCHAR(200)    DEFAULT NULL             COMMENT '显卡规格',
    department          VARCHAR(100)    DEFAULT NULL             COMMENT '资产归属部门',
    current_user_id     BIGINT          DEFAULT NULL             COMMENT '领用人 (FK → sys_user.id)',
    assign_date         DATE            DEFAULT NULL             COMMENT '领用日期',
    status              VARCHAR(20)     NOT NULL DEFAULT 'IN_STOCK' COMMENT '状态: IN_STOCK / ASSIGNED / PENDING_RECLAIM / SCRAPPED',
    sign_status         VARCHAR(10)     DEFAULT NULL             COMMENT '签字状态: SIGNED / UNSIGNED',
    sign_image          VARCHAR(500)    DEFAULT NULL             COMMENT '签字照片路径',
    registered_by       BIGINT          NOT NULL                 COMMENT '登记人 (FK → sys_user.id)',
    registered_date     DATE            NOT NULL                 COMMENT '登记日期',
    remark              VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (id),
    UNIQUE  KEY uk_asset_code (asset_code),
            KEY idx_asset_type (asset_type),
            KEY idx_status (status),
            KEY idx_department (department),
            KEY idx_current_user_id (current_user_id),
            KEY idx_brand (brand),
            KEY idx_model (model),
    CONSTRAINT fk_asset_current_user  FOREIGN KEY (current_user_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_asset_registered_by FOREIGN KEY (registered_by)   REFERENCES sys_user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固定资产台账表';

-- ============================================================
-- 4. 领用申请表
-- ============================================================
CREATE TABLE IF NOT EXISTS application (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    applicant_id        BIGINT          NOT NULL                 COMMENT '申请人 (FK → sys_user.id)',
    brand_requested     VARCHAR(100)    NOT NULL                 COMMENT '申请的品牌',
    spec_requested      VARCHAR(500)    NOT NULL                 COMMENT '大致规格需求',
    reason              VARCHAR(500)    DEFAULT NULL             COMMENT '申请原因',
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING / EXECUTING / COMPLETED / REJECTED',
    approver_id         BIGINT          DEFAULT NULL             COMMENT '审批人 (FK → sys_user.id)',
    approve_comment     VARCHAR(500)    DEFAULT NULL             COMMENT '审批意见',
    approve_date        DATETIME        DEFAULT NULL             COMMENT '审批时间',
    it_handler_id       BIGINT          DEFAULT NULL             COMMENT 'IT 执行人 (FK → sys_user.id)',
    execute_date        DATETIME        DEFAULT NULL             COMMENT '执行完成时间',
    resulted_asset_id   BIGINT          DEFAULT NULL             COMMENT '采购完成后关联的资产 (FK → asset.id)',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (id),
            KEY idx_applicant_id (applicant_id),
            KEY idx_status (status),
            KEY idx_approver_id (approver_id),
    CONSTRAINT fk_app_applicant       FOREIGN KEY (applicant_id)      REFERENCES sys_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_approver        FOREIGN KEY (approver_id)       REFERENCES sys_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_it_handler      FOREIGN KEY (it_handler_id)     REFERENCES sys_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_resulted_asset  FOREIGN KEY (resulted_asset_id) REFERENCES asset(id)     ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领用申请表';

-- ============================================================
-- 5. 发放归还记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS allocation_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    asset_id        BIGINT          NOT NULL                 COMMENT '关联资产 (FK → asset.id)',
    user_id         BIGINT          NOT NULL                 COMMENT '领用人/归还人 (FK → sys_user.id)',
    type            VARCHAR(10)     NOT NULL                 COMMENT '类型: ASSIGN / RETURN / RECLAIM',
    operation_date  DATE            NOT NULL                 COMMENT '操作日期',
    sign_image      VARCHAR(500)    DEFAULT NULL             COMMENT '签字照片（发放时上传）',
    handler_id      BIGINT          NOT NULL                 COMMENT 'IT 操作人 (FK → sys_user.id)',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
            KEY idx_asset_id (asset_id),
            KEY idx_user_id (user_id),
            KEY idx_type (type),
    CONSTRAINT fk_alloc_asset   FOREIGN KEY (asset_id)   REFERENCES asset(id)     ON DELETE RESTRICT,
    CONSTRAINT fk_alloc_user    FOREIGN KEY (user_id)    REFERENCES sys_user(id)  ON DELETE RESTRICT,
    CONSTRAINT fk_alloc_handler FOREIGN KEY (handler_id) REFERENCES sys_user(id)  ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发放归还记录表';

-- ============================================================
-- 6. 部件替换记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS replacement_record (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    asset_id            BIGINT          NOT NULL                 COMMENT '关联资产 (FK → asset.id)',
    old_component       VARCHAR(300)    NOT NULL                 COMMENT '旧部件描述（类型+品牌+型号+规格）',
    new_component       VARCHAR(300)    NOT NULL                 COMMENT '新部件描述',
    disposal            VARCHAR(20)     NOT NULL                 COMMENT '旧件处理: SCRAPPED / RECYCLED',
    inventory_item_id   BIGINT          DEFAULT NULL             COMMENT '回收入库后的库存项 (FK → inventory_item.id)',
    operator_id         BIGINT          NOT NULL                 COMMENT '操作人 (FK → sys_user.id)',
    operation_time      DATETIME        NOT NULL                 COMMENT '操作时间',
    remark              VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
            KEY idx_asset_id (asset_id),
            KEY idx_operator_id (operator_id),
    CONSTRAINT fk_repl_asset    FOREIGN KEY (asset_id)    REFERENCES asset(id)    ON DELETE RESTRICT,
    CONSTRAINT fk_repl_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部件替换记录表';

-- 注意: inventory_item_id 外键延迟添加，因为 inventory_item 表尚未创建

-- ============================================================
-- 7. 维修记录表（只追加，不更新不删除）
-- ============================================================
CREATE TABLE IF NOT EXISTS repair_record (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    asset_id            BIGINT          NOT NULL                 COMMENT '关联资产 (FK → asset.id)',
    fault_description   VARCHAR(1000)   NOT NULL                 COMMENT '故障描述',
    repair_content      VARCHAR(1000)   NOT NULL                 COMMENT '维修内容',
    replaced_parts      VARCHAR(500)    DEFAULT NULL             COMMENT '更换了哪些部件',
    repair_person       VARCHAR(50)     NOT NULL                 COMMENT '维修人',
    repair_date         DATE            NOT NULL                 COMMENT '维修日期',
    repair_result       VARCHAR(200)    NOT NULL                 COMMENT '维修结果',
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    PRIMARY KEY (id),
            KEY idx_asset_id (asset_id),
            KEY idx_repair_date (repair_date),
    CONSTRAINT fk_repair_asset FOREIGN KEY (asset_id) REFERENCES asset(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='维修记录表（不可修改/删除）';

-- ============================================================
-- 8. 零部件库存表
-- ============================================================
CREATE TABLE IF NOT EXISTS inventory_item (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    component_type  VARCHAR(30)     NOT NULL                 COMMENT '部件类型: KEYBOARD / MOUSE / MEMORY / DISK / MOTHERBOARD / CPU / GPU / OTHER',
    brand           VARCHAR(100)    NOT NULL                 COMMENT '品牌',
    model           VARCHAR(200)    NOT NULL                 COMMENT '型号',
    spec            VARCHAR(200)    NOT NULL                 COMMENT '规格描述',
    quantity        INT             NOT NULL DEFAULT 0       COMMENT '当前库存数量',
    source          VARCHAR(20)     NOT NULL                 COMMENT '来源: PURCHASED / RECYCLED',
    source_asset_id BIGINT          DEFAULT NULL             COMMENT '回收来源资产 (FK → asset.id)',
    registered_by   BIGINT          NOT NULL                 COMMENT '登记人 (FK → sys_user.id)',
    remark          VARCHAR(500)    DEFAULT NULL             COMMENT '备注',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    PRIMARY KEY (id),
            KEY idx_component_type (component_type),
            KEY idx_source (source),
            KEY idx_source_asset_id (source_asset_id),
    CONSTRAINT fk_inv_source_asset FOREIGN KEY (source_asset_id) REFERENCES asset(id)    ON DELETE SET NULL,
    CONSTRAINT fk_inv_registered_by FOREIGN KEY (registered_by)  REFERENCES sys_user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='零部件库存表';

-- 补上 replacement_record → inventory_item 的外键
ALTER TABLE replacement_record
    ADD CONSTRAINT fk_repl_inventory
    FOREIGN KEY (inventory_item_id) REFERENCES inventory_item(id) ON DELETE SET NULL;

-- ============================================================
-- 9. 变更记录表（只追加，AOP 自动生成，不可手动创建/删除）
-- ============================================================
CREATE TABLE IF NOT EXISTS change_history (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '物理主键',
    asset_id        BIGINT          NOT NULL                 COMMENT '关联资产 (FK → asset.id)',
    change_type     VARCHAR(20)     NOT NULL                 COMMENT '变更类型: STOCK_IN / ASSIGN / RETURN / REPLACEMENT / REPAIR / SCRAPPED / INFO_UPDATE',
    change_content  VARCHAR(1000)   NOT NULL                 COMMENT '变更内容（旧值 → 新值）',
    operator_id     BIGINT          NOT NULL                 COMMENT '操作人 (FK → sys_user.id)',
    operation_time  DATETIME        NOT NULL                 COMMENT '操作时间',
    PRIMARY KEY (id),
            KEY idx_asset_id (asset_id),
            KEY idx_change_type (change_type),
            KEY idx_operation_time (operation_time),
    CONSTRAINT fk_history_asset    FOREIGN KEY (asset_id)    REFERENCES asset(id)    ON DELETE RESTRICT,
    CONSTRAINT fk_history_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='变更记录表（AOP 自动生成，不可修改/删除）';
