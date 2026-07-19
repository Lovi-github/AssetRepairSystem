## 1. 项目概述

AssetRepairSystem 是企业 IT 信息部门的固定资产（电脑及周边设备）全生命周期管理系统，覆盖入库、领用审批、发放、部件替换、维修到归还回收的完整链路。

- **技术栈：** Spring Boot 4.0.7 + Java 17 / Vue 3 + TypeScript + Element Plus
- **核心用户：** IT 信息部资产管理员
- **详细需求：** 见 [proposal.md](./proposal.md)

## 2. 项目结构

```
frontend/                  # Vue 3 前端项目
backend/                   # Spring Boot 后端项目
docs/
├── sql/                   # 数据库变更 SQL 脚本
├── tasks/                 # 开发任务跟踪
├── proposal.md            # 需求文档
├── api.md                 # API 接口文档
├── database-design.md     # 数据库设计文档
├── high-level-design.md   # 高层设计文档
├── README.md              # 项目说明与启动指南
└── CLAUDE.md              # 本文件（项目规范与指引）
```

## 3. 文档索引

| 文档 | 说明 | 状态 |
|------|------|------|
| [proposal.md](./proposal.md) | 需求文档：项目简介、功能清单、业务规则、用户角色、非功能性需求 | ✅ 已完成 |
| [README.md](./README.md) | 项目说明：背景、技术栈、目录结构、启动方式 | ✅ 已完成 |
| [high-level-design.md](./high-level-design.md) | 概要设计：系统架构、技术栈确认、模块划分、关键业务流程图 | ✅ 已完成 |
| [database-design.md](./database-design.md) | 数据库设计：ER 图、表结构详情（8 张表）、枚举值汇总 | ✅ 已完成 |
| [api.md](./api.md) | API 接口文档：28 个接口（Auth/Asset/Application/Allocation/Replacement/Repair/Inventory/History/Search） | ✅ 已完成 |

## 4. 数据库规范

- 所有数据库变更必须生成**可执行的 SQL 脚本**，存放于 `docs/sql/` 目录。
- 脚本命名格式：`YYYYMMDD_功能描述.sql`（如 `20260719_add_user_table.sql`）。
- 执行 SQL 脚本时必须指定字符集，否则中文会插入失败：
  ```bash
  mysql -u root -proot --default-character-set=utf8mb4 < docs/sql/xxx.sql
  ```

## 5. 文档更新规范

### 5.1 接口/数据库变更同步

- 修改接口或数据库后，**必须**同步更新对应文档（`api.md` / `database-design.md`）。

### 5.2 `api.md` 更新日志

- 每次**新增接口**或**修改已有接口**（参数、路径、响应结构）后，必须在文件底部的「更新日志」表格中追加一条记录：
  - 日期（格式：`YYYY-MM-DD`）
  - 变更说明（具体改了什么，如"新增接口 POST /api/inventory/batch-import"）

### 5.3 `database-design.md` 更新日志

- 每次**新增表**、**修改字段**（增删字段、改类型/约束）、**新增或修改索引**后，必须在文件底部的「更新日志」表格中追加一条记录：
  - 日期（格式：`YYYY-MM-DD`）
  - 变更说明（具体改了什么，如"asset 表新增字段 `remark` VARCHAR(500)"）

### 5.4 更新日志示例

```markdown
## 更新日志

| 日期 | 变更说明 |
|------|----------|
| 2026-07-25 | asset 表新增字段 `remark` VARCHAR(500)，用于资产备注 |
| 2026-07-20 | 初始版本：8 张表结构设计 |
```

## 6. Git 提交规范

- 格式：`<emoji> <type>: <简短描述>`

- 类型对照表

  | Emoji | Type       | 说明      | 使用场景                     |
  | ----- | ---------- | --------- | ---------------------------- |
  | ✨     | `feat`     | 新功能    | 新增页面、接口、功能模块     |
  | 🐛     | `fix`      | 修复 Bug  | 修复逻辑错误、异常、样式问题 |
  | 📝     | `docs`     | 文档变更  | 需求文档、API 文档、注释更新 |
  | 🎨     | `style`    | 样式调整  | UI 美化、CSS 修改            |
  | ♻️     | `refactor` | 重构      | 代码结构优化，不改功能       |
  | ⚡     | `perf`     | 性能优化  | 查询优化、缓存、懒加载       |
  | 🥑     | `test`     | 测试      | 单元测试、集成测试           |
  | 🔧     | `chore`    | 构建/工具 | 依赖更新、配置修改、脚本     |
  | 🚀     | `deploy`   | 部署      | 打包、发布、环境配置         |

- 示例：

  ```bash
  git commit -m "✨ feat: 用户注册登录功能
  
  - 实现用户注册接口 /api/user/register
  - 实现用户登录接口 /api/user/login
  - 新增 sys_user 表和测试数据"
  ```

## 7. 图片存储规范

- 项目图片统一存放于：`D:\Pictures\coding_img\asset_repair_imgs/`
- 若未明确指定路径，默认使用上述目录。
