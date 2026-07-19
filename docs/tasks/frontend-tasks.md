# 前端任务列表 (Frontend Tasks)

> 版本：v1.0
> 生成日期：2026-07-20
> 依据文档：[proposal.md](../proposal.md)、[high-level-design.md](../high-level-design.md)、[api.md](../api.md)

---

## 任务概览

| 阶段 | 模块 | 任务数 | 视图数 | 优先级 |
|------|------|--------|--------|--------|
| P0 | 项目脚手架 | 5 | — | P0（所有模块前置） |
| P1 | 公共基础设施 | 8 | — | P0 |
| P2 | 公共组件 | 5 | — | P0 |
| P3 | 登录/注册 | 3 | 2 | P0 |
| P4 | 首页工作台 | 2 | 1 | P1 |
| P5 | 资产台账管理 | 5 | 3 | P0（核心） |
| P6 | 领用申请与审批 | 4 | 2 | P1 |
| P7 | 发放与归还 | 2 | 1 | P1 |
| P8 | 部件替换 | 2 | 1 | P1 |
| P9 | 维修记录 | 3 | 2 | P1 |
| P10 | 零部件库存 | 2 | 1 | P1 |
| P11 | 统计看板 | 1 | 1 | P2 |
| P12 | 路由守卫与权限 | 2 | — | P1 |
| P13 | 集成联调 | 3 | — | P2 |

> **总计：47 个任务，14 个视图页面，5 个公共组件**

---

## P0 项目脚手架

### F-001 初始化 Vite + Vue 3 项目

- **描述：** 使用 Vite 创建 Vue 3 + TypeScript 项目模板；配置 `vite.config.ts`（开发代理 `/api` → `http://localhost:8080`）
- **产出：** `frontend/` 目录、`package.json`、`vite.config.ts`、`tsconfig.json`
- **关联：** —
- **状态：** ⬜ 待开始

### F-002 安装依赖

- **描述：** 安装所有依赖：`vue-router`、`pinia`、`axios`、`element-plus`、`@element-plus/icons-vue`
- **产出：** `package.json` dependencies 块
- **关联：** F-001
- **状态：** ⬜ 待开始

### F-003 配置 TypeScript

- **描述：** 配置 `tsconfig.json`：路径别名 `@/` → `src/`、strict mode、ESNext target
- **产出：** `tsconfig.json`、`tsconfig.app.json`、`tsconfig.node.json`
- **关联：** F-001
- **状态：** ⬜ 待开始

### F-004 创建目录结构

- **描述：** 创建前端完整目录结构：
  ```
  src/
  ├── api/           # API 请求封装
  ├── router/        # 路由配置
  ├── stores/        # Pinia 状态
  ├── views/         # 页面组件
  ├── components/    # 通用组件
  ├── types/         # TS 类型定义
  └── utils/         # 工具函数
  ```
- **产出：** 完整目录树
- **关联：** F-001
- **状态：** ⬜ 待开始

### F-005 引入 Element Plus

- **描述：** 按需或全量引入 Element Plus 组件库；配置中文语言包；在 `main.ts` 中注册
- **产出：** `src/main.ts`（含 Element Plus 注册）
- **关联：** F-002
- **状态：** ⬜ 待开始

---

## P1 公共基础设施

### F-006 封装 Axios 实例

- **描述：** 创建 `src/api/request.ts`：
  - `baseURL: '/api'`
  - 请求拦截器：自动注入 Bearer Token（从 Pinia user store 或 localStorage 读取）
  - 响应拦截器：统一处理错误（401 → 跳转登录；其他 → `ElMessage.error`）
  - 导出类型安全的 `get`/`post`/`put`/`delete` 方法
- **产出：** `src/api/request.ts`
- **关联：** F-002
- **状态：** ⬜ 待开始

### F-007 配置 Vue Router

- **描述：** 创建 `src/router/index.ts`：定义所有路由表（路径、组件懒加载、meta 中的权限角色）、创建 router 实例、导出
- **产出：** `src/router/index.ts`
- **关联：** F-002
- **状态：** ⬜ 待开始

### F-008 实现路由守卫

- **描述：** 在 router 中添加 `beforeEach` 守卫：未登录用户仅可访问 `/login` 和 `/register`；根据 `meta.roles` 校验用户角色，无权限跳转 403 页面
- **产出：** `src/router/index.ts`（路由守卫逻辑）
- **关联：** F-007
- **状态：** ⬜ 待开始

### F-009 创建 Pinia User Store

- **描述：** 创建 `src/stores/user.ts`：
  - State：`token`、`userInfo`（id, username, realName, role, department）
  - Actions：`login(credentials)` → 调用 API → 存 token 和 userInfo → 持久化到 localStorage；`logout()` → 清除状态 → 跳转登录页；`fetchUserInfo()` → 调用 `/api/auth/me`
  - Getters：`isLoggedIn`、`isITAdmin`、`isDeptLeader`、`isEmployee`
- **产出：** `src/stores/user.ts`
- **关联：** F-006
- **状态：** ⬜ 待开始

### F-010 创建 Pinia App Store

- **描述：** 创建 `src/stores/app.ts`：
  - State：`sidebarCollapsed`、`breadcrumbs`、`loading`
  - Actions：`toggleSidebar()`、`setBreadcrumbs()`
- **产出：** `src/stores/app.ts`
- **关联：** —
- **状态：** ⬜ 待开始

### F-011 定义 TypeScript 类型

- **描述：** 创建类型定义文件：
  - `src/types/common.ts`：`ApiResponse<T>`、`PageResponse<T>`、`PageParams`
  - `src/types/asset.ts`：`AssetType`、`AssetStatus`、`AssetListItem`、`AssetDetail`、`AssetCreateForm`、`AssetUpdateForm`
  - `src/types/application.ts`：`ApplicationStatus`、`ApplicationItem`、`ApplicationCreateForm`、`ApproveForm`
  - `src/types/user.ts`：`UserRole`、`UserInfo`
  - `src/types/allocation.ts`：`AllocationType`、`AllocationItem`、`AssignForm`、`ReturnForm`
  - `src/types/repair.ts`：`RepairItem`、`RepairCreateForm`
  - `src/types/inventory.ts`：`ComponentType`、`InventoryItem`、`InventoryCreateForm`
  - `src/types/history.ts`：`ChangeType`、`ChangeHistoryItem`
- **产出：** `src/types/*.ts`
- **关联：** —
- **状态：** ⬜ 待开始

### F-012 创建工具函数

- **描述：** 创建 `src/utils/format.ts`：`formatDate(date)`、`formatDateTime(date)`、`assetStatusLabel(status)`、`applicationStatusLabel(status)`、`roleLabel(role)`、`changeTypeLabel(changeType)`
- **产出：** `src/utils/format.ts`
- **关联：** —
- **状态：** ⬜ 待开始

### F-013 创建 API 接口层

- **描述：** 按模块创建 API 调用封装（每个文件导出函数，调用 `request.ts` 的 Axios 实例）：
  - `src/api/auth.ts`：`register()`、`login()`、`getCurrentUser()`、`resign()`
  - `src/api/asset.ts`：`getAssetList()`、`getAssetDetail()`、`createAsset()`、`updateAsset()`、`deleteAsset()`
  - `src/api/application.ts`：`createApplication()`、`getMyApplications()`、`getPendingApplications()`、`approveApplication()`、`executeApplication()`
  - `src/api/allocation.ts`：`assignAsset()`、`returnAsset()`、`getPendingReclaims()`、`confirmReclaim()`、`getAllocationHistory()`
  - `src/api/replacement.ts`：`createReplacement()`、`getReplacementHistory()`
  - `src/api/repair.ts`：`createRepair()`、`getRepairList()`、`getRepairHistory()`
  - `src/api/inventory.ts`：`getInventoryList()`、`createInventoryItem()`、`updateInventoryItem()`、`getInventoryTransactions()`
  - `src/api/history.ts`：`getChangeHistory()`
  - `src/api/search.ts`：`searchAssets()`
- **产出：** `src/api/*.ts` 共 9 个文件
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P2 公共组件

### F-014 实现 AppLayout 主布局

- **描述：** 创建 `src/components/AppLayout.vue`：
  - 左侧可折叠侧边栏（`el-menu`），根据用户角色动态显示菜单项：
    - 所有用户：首页工作台
    - IT 管理员：资产台账、领用审批、发放归还、部件替换、维修记录、零部件库存、统计看板
    - 部门领导：资产台账（仅自己）、领用申请（含待审批入口）
    - 普通员工：我的资产、提交申请
  - 顶部栏：系统标题、用户信息显示（头像/姓名/角色）、退出登录按钮
  - 内容区：`<router-view />`（含面包屑导航）
  - 响应式：侧边栏默认展开，支持折叠
- **产出：** `src/components/AppLayout.vue`
- **关联：** F-009、F-010
- **状态：** ⬜ 待开始

### F-015 实现 AssetTable 资产表格组件

- **描述：** 创建 `src/components/AssetTable.vue`（可复用的资产数据表格）：
  - Props：`data`（资产数组）、`loading`、`showActions`（是否显示操作列）
  - 列：资产编号、资产类型、品牌、型号、领用人、登记人、领用日期、保修截止日期、状态
  - 操作列：查看详情、编辑（IT）、删除（IT）
  - 支持排序（按列点击排序）
  - Emits：`view`、`edit`、`delete`
- **产出：** `src/components/AssetTable.vue`
- **关联：** —
- **状态：** ⬜ 待开始

### F-016 实现 SearchBar 搜索栏组件

- **描述：** 创建 `src/components/SearchBar.vue`：
  - 输入框 + 搜索按钮；防抖 300ms
  - Props：`placeholder`、`modelValue`
  - Emits：`update:modelValue`、`search`
  - 可选展开高级筛选：资产类型下拉、状态下拉、部门下拉、保修到期日范围
- **产出：** `src/components/SearchBar.vue`
- **关联：** —
- **状态：** ⬜ 待开始

### F-017 实现 HistoryTimeline 变更时间线组件

- **描述：** 创建 `src/components/HistoryTimeline.vue`：
  - 使用 `el-timeline` 展示变更历史
  - 每条显示：变更类型标签（颜色区分）、变更内容、操作人、操作时间
  - Props：`data`（ChangeHistoryItem[]）
- **产出：** `src/components/HistoryTimeline.vue`
- **关联：** F-011
- **状态：** ⬜ 待开始

### F-018 实现 StatusTag 状态标签组件

- **描述：** 创建 `src/components/StatusTag.vue`：根据状态值渲染不同颜色的 `el-tag`（资产状态：在库=绿色、已领用=蓝色、待回收=橙色、已报废=灰色；申请状态：待审批=橙色、执行中=蓝色、已完成=绿色、已驳回=红色）
- **产出：** `src/components/StatusTag.vue`
- **关联：** —
- **状态：** ⬜ 待开始

---

## P3 登录/注册

### F-019 实现 LoginView 登录页

- **描述：** 创建 `src/views/LoginView.vue`：
  - 居中卡片布局（`el-card`）
  - 表单：`username` + `password`（`el-input` + `el-form` 校验）
  - "登录"按钮：调用 `userStore.login()` → 成功后跳转首页
  - "注册"链接 → 跳转注册页
  - 浅色护眼背景（低饱和度色调）
  - 登录失败时 `ElMessage.error` 显示错误信息
- **产出：** `src/views/LoginView.vue`
- **关联：** F-009、F-013
- **状态：** ⬜ 待开始

### F-020 实现 RegisterView 注册页

- **描述：** 创建 `src/views/RegisterView.vue`：
  - 居中卡片布局
  - 表单：`username`、`password`、`confirmPassword`、`realName`、`role`（下拉：EMPLOYEE/DEPT_LEADER）、`department`、`email`、`phone`
  - 前端校验：密码一致性、必填项、用户名长度
  - "注册"按钮 → 调用 API → 成功后跳转登录页
  - "已有账号？登录"链接
- **产出：** `src/views/RegisterView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-021 实现 Auth API 模块

- **描述：** 在 `src/api/auth.ts` 中实现完整接口调用（已在 F-013 列出），确保类型安全、错误处理
- **产出：** `src/api/auth.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P4 首页工作台

### F-022 实现 HomeView 首页工作台

- **描述：** 创建 `src/views/HomeView.vue`：
  - 欢迎信息 + 当前日期
  - 统计卡片行（`el-row` + `el-card`）：资产总数、在库资产、已领用资产、待回收资产（调用 Asset API 统计）
  - IT 管理员额外显示：待审批申请数量（调用 Application API）、低库存零部件数量
  - 部门领导额外显示：本部门待审批申请数量（快捷入口跳转审批页）
  - 普通员工：我的资产摘要、我的申请状态
  - 使用 `el-skeleton` 加载占位
- **产出：** `src/views/HomeView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-023 实现统计卡片组件（可选）

- **描述：** 创建 `src/components/StatCard.vue`：带图标、数值、标签的统计卡片（如"资产总数 150"），可复用
- **产出：** `src/components/StatCard.vue`
- **关联：** —
- **状态：** ⬜ 待开始

---

## P5 资产台账管理（核心）

### F-024 实现 AssetListView 资产列表页

- **描述：** 创建 `src/views/AssetListView.vue`：
  - 顶部：`SearchBar`（关键词搜索 + 可展开的高级筛选：资产类型、状态、部门、保修到期）
  - 中间工具栏：筛选条件标签（可关闭）、"新增资产"按钮（IT 可见）、刷新按钮
  - 主体：`AssetTable` 组件 + `el-pagination`（后端分页）
  - 点击行或"详情"按钮 → 跳转 `AssetDetailView`
  - 分页参数通过 URL query 同步（`page`、`size`、`keyword`）
  - 空状态提示（`el-empty`）
- **产出：** `src/views/AssetListView.vue`
- **关联：** F-013、F-015、F-016
- **状态：** ⬜ 待开始

### F-025 实现 AssetDetailView 资产详情页

- **描述：** 创建 `src/views/AssetDetailView.vue`：
  - 面包屑：资产列表 → 资产详情
  - 台账信息卡片（`el-descriptions`）：全部规格字段、领用人、部门、签字状态、签字照片（`el-image` 预览）
  - 操作按钮（IT 可见）：编辑、发放/归还、部件替换、登记维修、删除
  - Tab 面板（`el-tabs`）：
    - "变更历史" Tab：`HistoryTimeline` 组件
    - "维修记录" Tab：维修列表表格
    - "分配记录" Tab：发放/归还/回收历史
  - 面包屑返回按钮
  - 加载状态（`v-loading`）
- **产出：** `src/views/AssetDetailView.vue`
- **关联：** F-013、F-017
- **状态：** ⬜ 待开始

### F-026 实现 AssetFormView 资产新增/编辑页

- **描述：** 创建 `src/views/AssetFormView.vue`（`/assets/new` 和 `/assets/:id/edit` 共用）：
  - 面包屑 + 标题（"新增资产" 或 "编辑资产"）
  - 表单（`el-form` + `el-form-item`）：`assetType`（下拉）、`brand`、`model`、`productionDate`（日期选择器）、`warrantyEndDate`、`specCpu`、`specMemory`、`specDisk`、`specMotherboard`、`specGpu`、`department`、`remark`
  - 前端校验：必填项标记（`required`）、日期合法性
  - 编辑模式：从 API 加载已有数据回填
  - 提交按钮 + 取消按钮（返回列表）
  - 提交成功 `ElMessage.success` → 跳转资产详情页
- **产出：** `src/views/AssetFormView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-027 实现 Asset API 模块

- **描述：** 在 `src/api/asset.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/asset.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

### F-028 实现文件上传组件（签字照片）

- **描述：** 创建 `src/components/ImageUpload.vue`：使用 `el-upload` 封装图片上传（限制 20MB、仅 jpg/png/gif）、预览、删除；自动调用文件上传接口并返回路径
- **产出：** `src/components/ImageUpload.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

---

## P6 领用申请与审批

### F-029 实现 ApplicationListView 申请列表页

- **描述：** 创建 `src/views/ApplicationListView.vue`：
  - Tab 切换：
    - "我的申请"（所有登录用户可见）：按状态筛选（全部 / 待审批 / 执行中 / 已完成 / 已驳回）；表格列：编号、申请品牌、规格需求、状态、申请时间、审批人；可点击查看详情
    - "待审批"（仅部门领导可见）：本部门员工待审批申请列表；每行含"通过"/"驳回"操作按钮；驳回时弹出对话框填写 `comment`（必填）
  - 顶部："提交申请"按钮（跳转 `ApplicationFormView`）
  - 分页支持
- **产出：** `src/views/ApplicationListView.vue`
- **关联：** F-009、F-013、F-018
- **状态：** ⬜ 待开始

### F-030 实现 ApplicationFormView 申请表单页

- **描述：** 创建 `src/views/ApplicationFormView.vue`：
  - 表单：`brandRequested`（品牌需求）、`specRequested`（`el-input type="textarea"`，大致规格描述）、`reason`（申请原因）
  - 前端校验：必填项
  - 提交按钮 → 调用 API → 成功跳转申请列表
  - 说明文字：提交后将由部门领导审批
- **产出：** `src/views/ApplicationFormView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-031 实现审批对话框组件

- **描述：** 创建 `src/components/ApproveDialog.vue`：
  - 弹出对话框（`el-dialog`）
  - 显示申请信息摘要
  - 操作：通过 / 驳回（`el-radio`）
  - 驳回时必填审批意见（`el-input type="textarea"`）
  - Props：`visible`、`application`
  - Emits：`close`、`approved`
- **产出：** `src/components/ApproveDialog.vue`
- **关联：** —
- **状态：** ⬜ 待开始

### F-032 实现 Application API 模块

- **描述：** 在 `src/api/application.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/application.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P7 发放与归还

### F-033 实现 AllocationView 发放归还页

- **描述：** 创建 `src/views/AllocationView.vue`：
  - Tab 切换：
    - "资产发放"：选择在库资产（搜索 + 下拉）、选择领用人（搜索员工）、领用日期（日期选择器）、上传签字照片（`ImageUpload` 组件）；提交按钮
    - "资产归还"：选择已领用资产（搜索 + 下拉）、归还日期、备注；提交按钮
    - "待回收列表"：表格展示 `PENDING_RECLAIM` 资产（资产编号、型号、原领用人、触发原因）；每行"确认回收"按钮
  - 所有操作成功后 `ElMessage.success` → 刷新列表
- **产出：** `src/views/AllocationView.vue`
- **关联：** F-013、F-028
- **状态：** ⬜ 待开始

### F-034 实现 Allocation API 模块

- **描述：** 在 `src/api/allocation.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/allocation.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P8 部件替换

### F-035 实现 ReplacementView 部件替换页

- **描述：** 创建 `src/views/ReplacementView.vue`：
  - 上部：搜索选择目标资产（`el-select` + 远程搜索 + 显示当前资产规格摘要）
  - 表单：选择替换部件类型（下拉：内存/磁盘/CPU/主板/显卡/键盘/鼠标等）、旧部件描述（`el-input`）、新部件描述（`el-input`）、旧件处理方式（`el-radio`：报废 / 回收入库）、备注
  - 若旧件回收入库则额外显示：部件类型、品牌、型号（用于入库登记）
  - 提交按钮 + 取消按钮
  - 底部：该资产的替换历史记录表格
- **产出：** `src/views/ReplacementView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-036 实现 Replacement API 模块

- **描述：** 在 `src/api/replacement.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/replacement.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P9 维修记录

### F-037 实现 RepairListView 维修记录列表页

- **描述：** 创建 `src/views/RepairListView.vue`：
  - 顶部筛选栏：按资产编号搜索、维修人搜索、维修日期范围（日期选择器）
  - "新增维修"按钮 → 弹出 `RepairFormView` 对话框
  - 表格列：资产编号、故障描述、维修内容、更换部件、维修人、维修日期、维修结果
  - 分页
  - 点击某行 → 跳转该资产的详情页（维修历史 Tab）
- **产出：** `src/views/RepairListView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-038 实现 RepairFormView 维修登记表单

- **描述：** 创建 `src/views/RepairFormView.vue`（对话框形式或独立页面）：
  - 选择资产（`el-select` + 远程搜索）
  - 表单：`faultDescription`（`el-input type="textarea"`）、`repairContent`（`el-input type="textarea"`）、`replacedParts`、`repairPerson`、`repairDate`（日期选择器）、`repairResult`
  - 提交按钮 → 成功后刷新列表
  - **提示：** 维修记录提交后不可修改或删除
- **产出：** `src/views/RepairFormView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-039 实现 Repair API 模块

- **描述：** 在 `src/api/repair.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/repair.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P10 零部件库存

### F-040 实现 InventoryView 零部件库存页

- **描述：** 创建 `src/views/InventoryView.vue`：
  - 顶部筛选：部件类型下拉、关键词搜索（品牌/型号/规格）、来源筛选（采购/回收）
  - "新购入零部件入库"按钮 → 弹出对话框
    - 表单：`componentType`、`brand`、`model`、`spec`、`quantity`、`source`（自动=PURCHASED）、`remark`
  - 表格列：部件类型、品牌、型号、规格、数量、来源、来源资产编号（回收件）、登记人、入库时间
  - 每行操作：编辑（修改数量和规格）
  - 点击某行 → 弹出库存动态对话框（`getInventoryTransactions`）
  - 分页
- **产出：** `src/views/InventoryView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

### F-041 实现 Inventory API 模块

- **描述：** 在 `src/api/inventory.ts` 中实现完整接口调用（已在 F-013 列出）
- **产出：** `src/api/inventory.ts`
- **关联：** F-006、F-011
- **状态：** ⬜ 待开始

---

## P11 统计看板

### F-042 实现 StatisticsView 统计看板

- **描述：** 创建 `src/views/StatisticsView.vue`：
  - 统计卡片行：资产总数、在库数量、已领用数量、本月新增、维修次数（调用各 API 聚合）
  - 图表区域（可选，使用 ECharts 或 Element Plus 内置图表）：
    - 资产类型分布（饼图）：台式机/笔记本/显示器/键盘/鼠标各占比
    - 部门资产分布（柱状图）
    - 月度领用趋势（折线图）
  - 低库存预警列表：`quantity < 3` 的零部件项
  - 使用 `el-skeleton` 加载状态
- **产出：** `src/views/StatisticsView.vue`
- **关联：** F-013
- **状态：** ⬜ 待开始

---

## P12 路由守卫与权限

### F-043 实现路由权限控制

- **描述：** 在路由 `meta` 中定义 `roles` 字段（如 `roles: ['IT_ADMIN']`）；路由守卫 `beforeEach` 中校验：未登录 → 重定向 `/login`；已登录但角色不匹配 → 重定向 403 或首页；登录后访问 `/login` → 重定向首页
- **产出：** `src/router/index.ts`（完整路由守卫）
- **关联：** F-007、F-008、F-009
- **状态：** ⬜ 待开始

### F-044 实现 403 无权限页面

- **描述：** 创建 `src/views/ForbiddenView.vue`：居中提示"您没有权限访问此页面"+ 返回首页按钮
- **产出：** `src/views/ForbiddenView.vue`
- **关联：** F-007
- **状态：** ⬜ 待开始

---

## P13 集成联调

### F-045 前后端接口联调

- **描述：** 逐一验证 28 个前端 API 调用与后端接口匹配：请求参数格式、响应数据结构、错误处理、Token 透传
- **产出：** 联调通过（无阻塞 Bug）
- **关联：** F-013、所有 API 模块
- **状态：** ⬜ 待开始

### F-046 UI/UX 细节打磨

- **描述：** 统一护眼配色（低饱和度色调）、表单间距统一、空状态提示（`el-empty`）、加载骨架屏（`el-skeleton`）、响应式适配（1366×768 最小兼容）、表格列宽优化、长文本截断省略
- **产出：** 所有视图的样式调整
- **关联：** 所有视图
- **状态：** ⬜ 待开始

### F-047 前端构建验证

- **描述：** 执行 `npm run build` 确保无 TypeScript 编译错误、无构建警告；验证生产构建产物体积合理
- **产出：** `frontend/dist/` 构建成功
- **关联：** 所有前端任务
- **状态：** ⬜ 待开始

---

## 任务依赖关系

```
P0 项目脚手架 (F-001~F-005)
  └─→ P1 公共基础设施 (F-006~F-013)
        ├─→ P2 公共组件 (F-014~F-018)
        │     └─→ 所有视图层任务 (P3~P11)
        ├─→ P3 登录/注册 (F-019~F-021) ─→ P12 路由守卫 (F-043~F-044)
        │                                       └─→ P4~P11 所有视图
        ├─→ P4 首页工作台 (F-022~F-023)
        ├─→ P5 资产台账管理 (F-024~F-028) ── 核心模块，P6~P9 依赖
        │     ├─→ P6 领用申请与审批 (F-029~F-032)
        │     ├─→ P7 发放与归还 (F-033~F-034)
        │     ├─→ P8 部件替换 (F-035~F-036)
        │     └─→ P9 维修记录 (F-037~F-039)
        ├─→ P10 零部件库存 (F-040~F-041)
        └─→ P11 统计看板 (F-042)

P3~P11 完成 → P13 集成联调 (F-045~F-047)
```

## 路由规划总表

| 路由路径 | 视图组件 | 权限 | 说明 |
|----------|----------|------|------|
| `/login` | `LoginView` | 🔓 | 登录页 |
| `/register` | `RegisterView` | 🔓 | 注册页 |
| `/` | `HomeView` | 🔒 | 首页工作台 |
| `/assets` | `AssetListView` | 🖥️ 👤 | 资产列表 |
| `/assets/new` | `AssetFormView` | 🖥️ | 新增资产 |
| `/assets/:id` | `AssetDetailView` | 🖥️ 👤 | 资产详情 |
| `/assets/:id/edit` | `AssetFormView` | 🖥️ | 编辑资产 |
| `/applications` | `ApplicationListView` | 👤 👔 | 申请列表（含待审批 Tab） |
| `/applications/new` | `ApplicationFormView` | 👤 👔 | 提交申请 |
| `/allocations` | `AllocationView` | 🖥️ | 发放与归还 |
| `/replacements` | `ReplacementView` | 🖥️ | 部件替换 |
| `/repairs` | `RepairListView` | 🖥️ | 维修记录列表 |
| `/repairs/new` | `RepairFormView` | 🖥️ | 新增维修 |
| `/inventory` | `InventoryView` | 🖥️ | 零部件库存 |
| `/statistics` | `StatisticsView` | 🖥️ | 统计看板 |
| `/403` | `ForbiddenView` | 🔒 | 无权限提示 |

> 共 16 条路由，14 个独立视图页面。

## 更新日志

| 日期 | 变更说明 |
|------|----------|
| 2026-07-20 | 初始版本：13 个阶段 47 个任务，覆盖 14 个视图页面、5 个公共组件、9 个 API 模块 |
