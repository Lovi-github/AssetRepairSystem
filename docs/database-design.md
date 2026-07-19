# 数据库设计 (Database Design)

> 版本：v1.0  
> 更新日期：2026-07-20

---

## 一、设计说明

### 1.1 数据库选型

| 项目 | 说明 |
|------|------|
| **数据库** | MySQL 8.0 |
| **数据库名** | `asset_repair_db` |
| **连接信息** | `jdbc:mysql://localhost:3306/asset_repair_db`，用户 `root` |
| **方言** | MySQL8Dialect |
| **ORM** | Spring Data JPA + Hibernate |
| **建表策略** | 生产用 SQL 脚本（`docs/sql/`），开发阶段 `ddl-auto: update` 自动同步 |
| **字符集** | `utf8mb4`（支持 emoji 与特殊字符） |
| **排序规则** | `utf8mb4_unicode_ci` |
| **引擎** | InnoDB（支持事务与外键） |
| **命名规范** | 表名：`snake_case`，字段名：`snake_case`，主键：`id`（BIGINT AUTO_INCREMENT） |

### 1.2 设计原则

- **主键：** 所有表使用自增 `BIGINT` 作为物理主键，业务编号（如资产编号）作为唯一索引
- **审计字段：** 核心表统一包含 `created_at`、`updated_at`，由 JPA `@PrePersist` / `@PreUpdate` 自动填充
- **软删除：** 维修记录、变更记录不可物理删除，通过业务规则保证不可删
- **外键策略：** JPA `@ManyToOne` 关联实体对象，数据库层面由 Hibernate 自动生成外键；不做级联删除
- **冗余字段：** 变更记录中冗余存储操作人姓名，避免回表查询用户

---

## 二、ER 图（实体关系总览）

```
┌────────────────┐       ┌────────────────┐       ┌────────────────┐
│   sys_user     │       │    asset       │       │  application   │
│                │       │                │       │                │
│ id          PK │──┐    │ id          PK │──┐    │ id          PK │
│ username    UK │  │    │ asset_code  UK │  │    │ applicant_id FK│──→ sys_user
│ password       │  │    │ asset_type     │  │    │ brand_requested│
│ real_name      │  │    │ brand          │  │    │ spec_requested │
│ role           │  │    │ model          │  │    │ reason         │
│ department     │  │    │ spec_cpu       │  │    │ status         │
│ status         │  │    │ spec_memory    │  │    │ approver_id FK │──→ sys_user
│ created_at     │  │    │ spec_disk      │  │    │ it_handler_id FK│──→ sys_user
│ updated_at     │  │    │ spec_motherboard│ │    │ resulted_asset │──→ asset
└────────────────┘  │    │ spec_gpu       │  │    │ created_at     │
                    │    │ department     │  │    │ updated_at     │
                    │    │ current_user   │──┤    └────────────────┘
                    │    │ assign_date    │  │
                    │    │ status         │  │    ┌──────────────────────┐
                    │    │ sign_status    │  │    │ allocation_record    │
                    │    │ sign_image     │  │    │                      │
                    │    │ registered_by  │──┤    │ id          PK       │
                    │    │ registered_date│  │    │ asset_id    FK ───→  │──→ asset
                    │    │ created_at     │  │    │ user_id     FK ───→  │──→ sys_user
                    │    │ updated_at     │  │    │ type                 │
                    │    └────────────────┘  │    │ operation_date       │
                    │                        │    │ sign_image           │
                    │    ┌────────────────┐  │    │ handler_id  FK ───→  │──→ sys_user
                    │    │ replacement    │  │    │ remark               │
                    │    │ _record        │  │    │ created_at           │
                    │    │                │  │    └──────────────────────┘
                    │    │ id          PK │  │
                    │    │ asset_id    FK │──┤    ┌──────────────────────┐
                    │    │ old_component  │  │    │   repair_record      │
                    │    │ new_component  │  │    │                      │
                    │    │ disposal       │  │    │ id          PK       │
                    │    │ inventory_id FK│──┼───→│ inventory_item       │
                    │    │ operator_id FK │──┤    │ asset_id    FK ───→  │──→ asset
                    │    │ operation_time │  │    │ fault_description    │
                    │    │ remark         │  │    │ repair_content       │
                    │    └────────────────┘  │    │ replaced_parts       │
                    │                        │    │ repair_person        │
                    │    ┌────────────────┐  │    │ repair_date          │
                    │    │ inventory_item │  │    │ repair_result        │
                    │    │                │  │    │ created_at           │
                    │    │ id          PK │◄─┘    └──────────────────────┘
                    │    │ component_type │
                    │    │ brand          │       ┌──────────────────────┐
                    │    │ model          │       │   change_history     │
                    │    │ spec           │       │                      │
                    │    │ quantity       │       │ id          PK       │
                    │    │ source         │       │ asset_id    FK ───→  │──→ asset
                    │    │ source_asset_id│──→ asset                     │
                    │    │ registered_by  │──┐    │ change_type          │
                    │    │ created_at     │  │    │ change_content       │
                    │    │ updated_at     │  │    │ operator_id FK ───→  │──→ sys_user
                    │    └────────────────┘  │    │ operation_time       │
                    │                        │    └──────────────────────┘
                    └────────────────────────┘
                         (所有 FK 均指向 sys_user 或 asset)
```

---

## 三、表结构详情

### 3.1 用户表 `sys_user`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 用户唯一标识 |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | 登录账号 |
| `password` | VARCHAR(255) | NOT NULL | BCrypt 加密密文 |
| `real_name` | VARCHAR(50) | NOT NULL | 真实姓名 |
| `role` | VARCHAR(20) | NOT NULL | 角色：`EMPLOYEE` / `DEPT_LEADER` / `IT_ADMIN` |
| `department` | VARCHAR(100) | NULLABLE | 所属部门 |
| `email` | VARCHAR(100) | NULLABLE | 邮箱 |
| `phone` | VARCHAR(20) | NULLABLE | 联系电话 |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | 状态：`ACTIVE` / `RESIGNED` |
| `created_at` | DATETIME | NOT NULL | 注册时间 |
| `updated_at` | DATETIME | NOT NULL | 最后更新时间 |

> **索引：** `UNIQUE(username)`、`INDEX(department)`、`INDEX(status)`

---

### 3.2 固定资产台账表 `asset`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `asset_code` | VARCHAR(30) | NOT NULL, UNIQUE | 资产唯一编号，如 `PC-202607-001` |
| `asset_type` | VARCHAR(30) | NOT NULL | 资产类型：`DESKTOP` / `LAPTOP` / `MONITOR` / `KEYBOARD` / `MOUSE` |
| `brand` | VARCHAR(100) | NOT NULL | 品牌 |
| `model` | VARCHAR(200) | NOT NULL | 型号 |
| `production_date` | DATE | NULLABLE | 生产日期 |
| `warranty_end_date` | DATE | NULLABLE | 保修截止日期 |
| `spec_cpu` | VARCHAR(200) | NULLABLE | CPU 规格 |
| `spec_memory` | VARCHAR(200) | NULLABLE | 内存规格 |
| `spec_disk` | VARCHAR(200) | NULLABLE | 磁盘规格 |
| `spec_motherboard` | VARCHAR(200) | NULLABLE | 主板规格 |
| `spec_gpu` | VARCHAR(200) | NULLABLE | 显卡规格 |
| `department` | VARCHAR(100) | NULLABLE | 资产归属部门 |
| `current_user_id` | BIGINT | NULLABLE, FK → sys_user.id | 领用人 |
| `assign_date` | DATE | NULLABLE | 领用日期 |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'IN_STOCK' | 状态：`IN_STOCK` / `ASSIGNED` / `PENDING_RECLAIM` / `SCRAPPED` |
| `sign_status` | VARCHAR(10) | NULLABLE | 签字状态：`SIGNED` / `UNSIGNED` |
| `sign_image` | VARCHAR(500) | NULLABLE | 签字照片路径 |
| `registered_by` | BIGINT | NOT NULL, FK → sys_user.id | 登记人（IT 人员） |
| `registered_date` | DATE | NOT NULL | 登记日期 |
| `remark` | VARCHAR(500) | NULLABLE | 备注 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 最后更新时间 |

> **索引：** `UNIQUE(asset_code)`、`INDEX(asset_type)`、`INDEX(status)`、`INDEX(department)`、`INDEX(current_user_id)`、`INDEX(brand)`、`INDEX(model)`  
> **设计要点：** 规格字段（spec_*）为冗余存储，部件替换时同步更新对应字段，保证查询性能。

---

### 3.3 领用申请表 `application`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `applicant_id` | BIGINT | NOT NULL, FK → sys_user.id | 申请人 |
| `brand_requested` | VARCHAR(100) | NOT NULL | 申请的品牌 |
| `spec_requested` | VARCHAR(500) | NOT NULL | 大致规格需求 |
| `reason` | VARCHAR(500) | NULLABLE | 申请原因 |
| `status` | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | 状态：`PENDING` / `EXECUTING` / `COMPLETED` / `REJECTED` |
| `approver_id` | BIGINT | NULLABLE, FK → sys_user.id | 审批人 |
| `approve_comment` | VARCHAR(500) | NULLABLE | 审批意见 |
| `approve_date` | DATETIME | NULLABLE | 审批时间 |
| `it_handler_id` | BIGINT | NULLABLE, FK → sys_user.id | IT 执行人 |
| `execute_date` | DATETIME | NULLABLE | 执行完成时间 |
| `resulted_asset_id` | BIGINT | NULLABLE, FK → asset.id | 采购完成后关联的资产 |
| `created_at` | DATETIME | NOT NULL | 申请时间 |
| `updated_at` | DATETIME | NOT NULL | 最后更新时间 |

> **索引：** `INDEX(applicant_id)`、`INDEX(status)`、`INDEX(approver_id)`

---

### 3.4 发放归还记录表 `allocation_record`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `asset_id` | BIGINT | NOT NULL, FK → asset.id | 关联资产 |
| `user_id` | BIGINT | NOT NULL, FK → sys_user.id | 领用人/归还人 |
| `type` | VARCHAR(10) | NOT NULL | 类型：`ASSIGN` / `RETURN` / `RECLAIM` |
| `operation_date` | DATE | NOT NULL | 操作日期 |
| `sign_image` | VARCHAR(500) | NULLABLE | 签字照片（发放时上传） |
| `handler_id` | BIGINT | NOT NULL, FK → sys_user.id | IT 操作人 |
| `remark` | VARCHAR(500) | NULLABLE | 备注 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |

> **索引：** `INDEX(asset_id)`、`INDEX(user_id)`、`INDEX(type)`

---

### 3.5 部件替换记录表 `replacement_record`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `asset_id` | BIGINT | NOT NULL, FK → asset.id | 关联资产 |
| `old_component` | VARCHAR(300) | NOT NULL | 旧部件描述（类型+品牌+型号+规格） |
| `new_component` | VARCHAR(300) | NOT NULL | 新部件描述 |
| `disposal` | VARCHAR(20) | NOT NULL | 旧件处理：`SCRAPPED` / `RECYCLED` |
| `inventory_item_id` | BIGINT | NULLABLE, FK → inventory_item.id | 回收入库后的库存项（disposal=RECYCLED 时有值） |
| `operator_id` | BIGINT | NOT NULL, FK → sys_user.id | 操作人 |
| `operation_time` | DATETIME | NOT NULL | 操作时间 |
| `remark` | VARCHAR(500) | NULLABLE | 备注 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |

> **索引：** `INDEX(asset_id)`、`INDEX(operator_id)`

---

### 3.6 维修记录表 `repair_record`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `asset_id` | BIGINT | NOT NULL, FK → asset.id | 关联资产 |
| `fault_description` | VARCHAR(1000) | NOT NULL | 故障描述 |
| `repair_content` | VARCHAR(1000) | NOT NULL | 维修内容 |
| `replaced_parts` | VARCHAR(500) | NULLABLE | 更换了哪些部件 |
| `repair_person` | VARCHAR(50) | NOT NULL | 维修人 |
| `repair_date` | DATE | NOT NULL | 维修日期 |
| `repair_result` | VARCHAR(200) | NOT NULL | 维修结果 |
| `created_at` | DATETIME | NOT NULL | 记录创建时间 |

> **索引：** `INDEX(asset_id)`、`INDEX(repair_date)`  
> **设计要点：** 此表为只追加（append-only）日志表，无 `updated_at`，不允许删除和修改。

---

### 3.7 零部件库存表 `inventory_item`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `component_type` | VARCHAR(30) | NOT NULL | 部件类型：`KEYBOARD` / `MOUSE` / `MEMORY` / `DISK` / `MOTHERBOARD` / `CPU` / `GPU` / `OTHER` |
| `brand` | VARCHAR(100) | NOT NULL | 品牌 |
| `model` | VARCHAR(200) | NOT NULL | 型号 |
| `spec` | VARCHAR(200) | NOT NULL | 规格描述（如 "DDR4 16GB 3200MHz"） |
| `quantity` | INT | NOT NULL, DEFAULT 0 | 当前库存数量 |
| `source` | VARCHAR(20) | NOT NULL | 来源：`PURCHASED` / `RECYCLED` |
| `source_asset_id` | BIGINT | NULLABLE, FK → asset.id | 回收来源资产（source=RECYCLED 时有值） |
| `registered_by` | BIGINT | NOT NULL, FK → sys_user.id | 登记人 |
| `remark` | VARCHAR(500) | NULLABLE | 备注 |
| `created_at` | DATETIME | NOT NULL | 入库时间 |
| `updated_at` | DATETIME | NOT NULL | 最后更新时间 |

> **索引：** `INDEX(component_type)`、`INDEX(source)`、`INDEX(source_asset_id)`

---

### 3.8 变更记录表 `change_history`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 物理主键 |
| `asset_id` | BIGINT | NOT NULL, FK → asset.id | 关联资产 |
| `change_type` | VARCHAR(20) | NOT NULL | 变更类型：`STOCK_IN` / `ASSIGN` / `RETURN` / `REPLACEMENT` / `REPAIR` / `SCRAPPED` / `INFO_UPDATE` |
| `change_content` | VARCHAR(1000) | NOT NULL | 变更内容（旧值 → 新值） |
| `operator_id` | BIGINT | NOT NULL, FK → sys_user.id | 操作人 |
| `operation_time` | DATETIME | NOT NULL | 操作时间 |

> **索引：** `INDEX(asset_id)`、`INDEX(change_type)`、`INDEX(operation_time)`  
> **设计要点：** 此表为只追加（append-only）日志表，通过 AOP 切面 + `@LogChange` 注解自动生成。不可手动创建或删除。

---

## 四、枚举值汇总

| 枚举 | 值 | 说明 |
|------|---|------|
| **用户角色** `role` | `EMPLOYEE` | 普通员工 |
| | `DEPT_LEADER` | 部门领导 |
| | `IT_ADMIN` | IT 信息部管理员 |
| **用户状态** `status` | `ACTIVE` | 在职 |
| | `RESIGNED` | 已离职 |
| **资产类型** `asset_type` | `DESKTOP` / `LAPTOP` / `MONITOR` / `KEYBOARD` / `MOUSE` | 固定资产类型 |
| **资产状态** `asset.status` | `IN_STOCK` | 在库（可领用） |
| | `ASSIGNED` | 已领用 |
| | `PENDING_RECLAIM` | 待回收（离职/出差触发） |
| | `SCRAPPED` | 已报废 |
| **签字状态** `sign_status` | `SIGNED` / `UNSIGNED` | 发放时签字确认 |
| **申请状态** `application.status` | `PENDING` / `EXECUTING` / `COMPLETED` / `REJECTED` | 审批流程状态 |
| **发放类型** `allocation.type` | `ASSIGN` / `RETURN` / `RECLAIM` | 发放 / 归还 / 回收 |
| **旧件处理** `disposal` | `SCRAPPED` / `RECYCLED` | 报废 / 回收入库 |
| **部件类型** `component_type` | `KEYBOARD` / `MOUSE` / `MEMORY` / `DISK` / `MOTHERBOARD` / `CPU` / `GPU` / `OTHER` | 零部件分类 |
| **库存来源** `source` | `PURCHASED` / `RECYCLED` | 采购 / 旧件回收 |
| **变更类型** `change_type` | `STOCK_IN` / `ASSIGN` / `RETURN` / `REPLACEMENT` / `REPAIR` / `SCRAPPED` / `INFO_UPDATE` | 变更历史分类 |

---

## 五、更新日志

| 日期 | 变更说明 |
|------|----------|
| 2026-07-20 | 初始版本：8 张表结构设计（sys_user / asset / application / allocation_record / replacement_record / repair_record / inventory_item / change_history），含 ER 图与枚举值汇总 |
| 2026-07-20 | 数据库切换为 MySQL 8.0，更新字符集为 `utf8mb4`，引擎 InnoDB；生成配套 SQL 脚本 |
