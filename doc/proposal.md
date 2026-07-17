# 企业资产管理系统 (AssetRepairSystem) 总览需求文档

> **文档版本**: v1.0  
> **创建日期**: 2026-07-17  
> **项目状态**: 骨架已搭建，进入详细设计阶段

---

## 目录

- [项目概述](#项目概述)
- [第一部分：前端需求](#第一部分前端需求)
  - [1. 总体架构](#1-总体架构)
  - [2. 用户与权限模块 (RBAC)](#2-用户与权限模块-rbac)
  - [3. 资产库存模块](#3-资产库存模块)
  - [4. 领用审批流模块（核心亮点）](#4-领用审批流模块核心亮点)
  - [5. 报修与维护模块](#5-报修与维护模块)
  - [6. 后台 Home 数据统计](#6-后台-home-数据统计)
  - [7. 文件上传规范](#7-文件上传规范)
- [第二部分：后端需求](#第二部分后端需求)
  - [1. 总体架构](#1-总体架构-1)
  - [2. 用户与权限模块 (RBAC)](#2-用户与权限模块-rbac-1)
  - [3. 资产库存模块](#3-资产库存模块-1)
  - [4. 领用审批流模块（核心亮点）](#4-领用审批流模块核心亮点-1)
  - [5. 报修与维护模块](#5-报修与维护模块-1)
  - [6. 后台数据统计](#6-后台数据统计)
  - [7. WebSocket 实时推送](#7-websocket-实时推送)
  - [8. 文件存储模块](#8-文件存储模块)
  - [9. 数据初始化](#9-数据初始化)
  - [10. 错误处理与基础实体](#10-错误处理与基础实体)
- [实施优先级](#实施优先级)

---

## 项目概述

### 项目背景

本系统用于企业内部管理固定资产（电脑、显示器、桌椅、打印机等）的**全生命周期**，涵盖资产入库、员工领用审批、资产报修维护以及数据统计分析四大核心业务。

### 技术栈总览

| 层级 | 技术 | 版本 |
|------|------|------|
| **后端框架** | Spring Boot | 4.0.0 |
| **后端语言** | Java | 21 |
| **构建工具** | Maven | 3.8+ |
| **ORM** | Spring Data JPA / Hibernate | — |
| **数据库** | H2（开发环境，file 模式） | — |
| **安全认证** | Spring Security + JWT (jjwt) | 0.12.6 |
| **实时通信** | Spring WebSocket + STOMP + SockJS | — |
| **Excel** | EasyExcel (Alibaba) | 4.0.3 |
| **前端框架** | Vue 3 + TypeScript | 3.5 / 6.0 |
| **构建工具** | Vite | 8.1 |
| **UI 库** | Element Plus | 2.14 |
| **状态管理** | Pinia | 4.0 |
| **路由** | Vue Router | 4.6 |
| **HTTP 客户端** | Axios | 1.18 |
| **实时通信** | sockjs-client + @stomp/stompjs | — |

### 角色定义

| 角色 | 标识 | 权限边界 |
|------|------|---------|
| **普通员工** (Employee) | `EMPLOYEE` | 查看资产、提交领用申请、报告故障；仅能查看自己的申请和报修记录 |
| **部门经理** (Manager) | `MANAGER` | 继承 Employee 权限 + 审批本部门下属的领用申请、查看部门数据统计 |
| **资产管理员** (Admin) | `ADMIN` | 全权管理：资产 CRUD、用户管理、确认发放、维修处理、全局数据统计 |

---

# 第一部分：前端需求

## 1. 总体架构

### 1.1 目录结构规划

```
frontend/src/
├── api/
│   ├── request.ts              # Axios 实例 + 拦截器 ✅ 已创建
│   ├── auth.ts                 # 登录/用户 API
│   ├── asset.ts                # 资产 CRUD API
│   ├── application.ts          # 领用审批 API
│   ├── repair.ts               # 报修 API
│   ├── dashboard.ts            # 统计 API
│   └── file.ts                 # 文件上传 API
├── stores/
│   ├── auth.ts                 # 认证状态（token, userInfo）
│   └── notification.ts         # WebSocket 通知状态
├── types/
│   ├── user.ts                 # 用户类型定义
│   ├── asset.ts                # 资产类型定义
│   ├── application.ts          # 申请单类型定义
│   └── repair.ts               # 报修单类型定义
├── views/
│   ├── LoginView.vue           # 登录页（新增）
│   ├── HomeView.vue            # 首页仪表盘（重写）
│   ├── AssetListView.vue       # 资产列表（重写）
│   ├── ApplicationListView.vue # 领用审批列表（新增）
│   ├── RepairListView.vue      # 报修列表（重写）
│   ├── UserManageView.vue      # 用户管理（新增，Admin）
│   └── StatisticsView.vue      # 数据统计（重写）
├── components/
│   ├── AssetFormDialog.vue     # 资产新增/编辑对话框
│   ├── AssetDetailDialog.vue   # 资产详情对话框
│   ├── AssetImportDialog.vue   # Excel 批量导入对话框
│   ├── ApplicationForm.vue     # 领用申请表单对话框
│   ├── ApplicationDetail.vue   # 领用申请详情 + 审批时间线
│   ├── RepairForm.vue          # 报修表单对话框
│   ├── RepairDetail.vue        # 报修详情 + 处理时间线
│   └── FileUpload.vue          # 通用文件上传组件
├── router/
│   └── index.ts                # 路由配置 + 守卫
├── utils/
│   └── stomp.ts                # STOMP WebSocket 客户端工具
├── App.vue                     # 根组件（布局 + 用户信息）
├── main.ts                     # 入口（Pinia + Router + Element Plus）
└── style.css                   # 全局样式
```

### 1.2 路由表

| 路径 | 名称 | 组件 | Meta | 访问权限 |
|------|------|------|------|---------|
| `/login` | Login | LoginView | `{ title: '登录', anonymous: true }` | 公开 |
| `/` | Home | HomeView | `{ title: '首页' }` | 全部已登录用户 |
| `/assets` | AssetList | AssetListView | `{ title: '资产管理' }` | 全部已登录（Admin 可 CRUD，其余仅查看） |
| `/applications` | Applications | ApplicationListView | `{ title: '领用管理' }` | 全部已登录用户 |
| `/repairs` | RepairList | RepairListView | `{ title: '报修管理' }` | 全部已登录用户 |
| `/statistics` | Statistics | StatisticsView | `{ title: '数据统计' }` | Admin / Manager |
| `/users` | UserManage | UserManageView | `{ title: '用户管理' }` | Admin 仅 |

### 1.3 路由守卫逻辑

```typescript
// router.beforeEach 逻辑:
// 1. 未登录访问非 /login → redirect to /login
// 2. 已登录访问 /login → redirect to /
// 3. /users 且 role !== 'ADMIN' → redirect to / + 提示"权限不足"
// 4. /statistics 且 role === 'EMPLOYEE' → redirect to /
```

### 1.4 Axios 请求拦截器增强

在现有 `api/request.ts` 的请求拦截器中增加：

- 从 `localStorage` 读取 JWT token
- 设置 `Authorization: Bearer <token>` 请求头
- 响应拦截器中新增：收到 401 状态码时，自动清除 token 并跳转到 `/login`

---

## 2. 用户与权限模块 (RBAC)

### 2.1 登录页 (LoginView.vue) — 新增

| 状态 | UI 表现 |
|------|---------|
| **初始** | `el-card` 居中显示登录表单，包含用户名、密码两个 `el-input`，登录按钮 |
| **加载中** | 登录按钮显示 loading 旋转动画，input 禁用 |
| **登录失败** | `el-message` 红色提示错误信息（如"用户名或密码错误"），表单不清空 |
| **登录成功** | 存储 token 到 localStorage，调用 `fetchUserInfo()` 获取用户信息，跳转首页 |

### 2.2 用户管理页 (UserManageView.vue) — 新增（仅 Admin）

- **搜索区**: 用户名/姓名模糊搜索 + 角色筛选 `el-select` + 搜索/重置按钮
- **用户表格**: 列 = 用户名、姓名、角色（`el-tag` 颜色区分）、部门、状态（启用/禁用 `el-switch`）、创建时间、操作（编辑/重置密码）
- **新增/编辑对话框**: `el-form` 含 username、realName、password（新增时必填）、email、phone、role (`el-select`: 员工/经理/管理员)、departmentId (`el-tree-select`)

### 2.3 Pinia Auth Store

```typescript
// stores/auth.ts
interface AuthState {
  token: string | null;
  user: UserInfo | null;
  isAuthenticated: boolean;
}

// Actions:
// - login(username, password): POST /api/auth/login → 存储 token + user
// - logout(): 清除 token/user → 跳转 /login → 断开 WebSocket
// - fetchUserInfo(): GET /api/auth/me → 更新 user
// - hasRole(role): 检查当前用户角色
```

### 2.4 头部导航用户信息

在 `App.vue` 的 `el-header` 右侧展示：
- 当前用户姓名 + 角色标签（`el-tag`: Admin=红色, Manager=橙色, Employee=蓝色）
- "退出登录"按钮

---

## 3. 资产库存模块

### 3.1 资产列表页 (AssetListView.vue) — 完全重写

#### 3.1.1 顶部操作栏

- **搜索**: `el-input` 模糊搜索（名称 / 型号 / SN码），带搜索按钮
- **状态筛选**: `el-select`（全部 / 闲置 / 使用中 / 维修中 / 报废）
- **分类筛选**: `el-select`（动态加载分类列表）
- **新增资产** 按钮（仅 Admin 可见）
- **导入 Excel** 按钮（仅 Admin 可见）
- **导出 Excel** 按钮（仅 Admin 可见）

#### 3.1.2 资产表格

| 列 | 说明 |
|------|------|
| 资产名称 | 可点击跳转详情 |
| 型号 | 文本 |
| SN码 | 文本 |
| 分类 | `el-tag` |
| 状态 | `el-tag` 颜色映射: 闲置=灰, 使用中=蓝, 维修中=橙, 报废=红 |
| 购置日期 | 格式化日期 |
| 价值 | 货币格式 |
| 存放位置 | 文本 |
| 操作 | 「查看」（全员）「编辑」「删除」（仅 Admin） |

#### 3.1.3 分页

使用 `el-pagination`，后端分页（默认每页 10 条，可选 20/50/100）。

#### 3.1.4 资产表单对话框 (AssetFormDialog.vue)

| 字段 | 组件 | 校验 |
|------|------|------|
| 资产名称 | `el-input` | **必填**, 最大 100 字符 |
| 型号 | `el-input` | 最大 100 字符 |
| SN 序列号 | `el-input` | **必填**, 唯一 |
| 分类 | `el-select` (动态加载) | **必填** |
| 状态 | `el-select` (闲置/使用中/维修中/报废) | **必填** |
| 购置日期 | `el-date-picker` | — |
| 价值 | `el-input-number` (精度 2) | min=0 |
| 存放位置 | `el-input` | 最大 200 字符 |
| 图片 | `el-upload` (多图) | — |
| 备注 | `el-input type="textarea"` | 最大 500 字符 |

#### 3.1.5 资产详情对话框 (AssetDetailDialog.vue)

只读展示所有字段，图片支持 `el-image-viewer` 预览。

#### 3.1.6 Excel 导入对话框 (AssetImportDialog.vue)

1. 引导文字："请按照模板格式填写数据，第一行为表头，从第二行开始填写"
2. 「下载模板」按钮 → `GET /api/assets/export/template`
3. `el-upload` 组件 → `POST /api/assets/import`
4. 上传完成后弹窗展示导入结果：
   - 成功导入: **X** 条
   - 导入失败: **X** 条
   - 错误详情: `el-table` 展示（行号、错误原因）

#### 3.1.7 页面状态定义

| 状态 | UI 表现 |
|------|---------|
| 加载中 | `el-table` 的 `v-loading` 遮罩 |
| 空数据 | `el-empty` 组件 + "暂无资产数据" |
| 网络错误 | `el-message` 错误提示 + 「重试」按钮 |
| 搜索结果为空 | 表格区域显示 "未找到匹配的资产" |

---

## 4. 领用审批流模块（核心亮点）

### 4.1 领用审批列表页 (ApplicationListView.vue) — 新增

#### 4.1.1 顶部操作栏

- **"新建领用申请"** 按钮（Employee 可见）
- **状态筛选**: `el-select`（全部 / 待审批 / 已通过 / 已拒绝 / 待确认 / 已发放）
- **角色选项卡**: `el-tabs`（我的申请 / 需要我审批的），根据角色自动切换默认选项卡
  - Employee: 仅显示"我的申请"
  - Manager: 默认显示"需要我审批的"
  - Admin: 默认显示"全部申请"

#### 4.1.2 申请表格

| 列 | 说明 |
|------|------|
| 申请编号 | 自动生成（如 APPLY-20260717-001） |
| 资产名称 | 文本 |
| 申请人 | 姓名 |
| 申请时间 | 格式化日期时间 |
| 状态 | `el-tag`: 待审批=warning, 已通过=success, 已拒绝=danger, 待确认=primary, 已发放=success |
| 操作 | 按角色和状态动态显示（见下表） |

#### 4.1.3 操作按钮权限矩阵

| 角色 | 状态 | 可用操作 |
|------|------|---------|
| Employee | 全部 | 「查看详情」 |
| Manager | 待审批 | 「通过」「拒绝」 |
| Manager | 其他状态 | 「查看详情」 |
| Admin | 已通过 | 「确认发放」 |
| Admin | 全部 | 「查看详情」 |

#### 4.1.4 新建申请对话框 (ApplicationForm.vue)

| 字段 | 组件 | 说明 |
|------|------|------|
| 选择资产 | `el-select` | 仅显示状态为"闲置"的资产，可按名称/SN 搜索 |
| 申请说明 | `el-input type="textarea"` | 最大 500 字符 |
| 附件 | `el-upload` | 可选，支持图片/PDF |

#### 4.1.5 申请详情对话框 (ApplicationDetail.vue)

- **基本信息区**: 申请编号、资产名称/型号/SN、申请人、申请时间、申请说明、附件列表
- **审批时间线** (`el-timeline`):

```
● 提交申请     — 张三（申请人）  2026-07-17 09:00
● 部门经理审批  — 李四（IT部经理） 2026-07-17 10:30  意见：同意发放
● 资产管理员确认 — 王五（管理员）  2026-07-17 11:00
● 已发放       — 王五（管理员）  2026-07-17 14:00
```

### 4.2 WebSocket 实时推送

#### 4.2.1 STOMP 客户端工具 (utils/stomp.ts)

- 使用 `@stomp/stompjs` + `sockjs-client`
- 连接端点: `http://localhost:8080/ws`
- 支持自动重连（断线后 5 秒重试）
- 登录成功后建立连接，退出登录时断开

#### 4.2.2 订阅频道

| 频道 | 订阅者 | 推送时机 |
|------|--------|---------|
| `/topic/applications/admin` | Admin | 新申请提交、新报修提交 |
| `/topic/applications/manager/{userId}` | Manager | 下属提交新申请（待审批） |
| `/topic/applications/employee/{userId}` | Employee | 自己的申请状态变更（通过/拒绝/发放） |

#### 4.2.3 通知展示

收到 WebSocket 消息后，使用 `el-notification` 弹出桌面通知：

- **标题**: "新的领用申请" / "申请已审批" / "资产已发放"
- **内容**: "张三申请了 MacBook Pro 2024"
- **行为**: 点击通知跳转到对应申请详情页

---

## 5. 报修与维护模块

### 5.1 报修列表页 (RepairListView.vue) — 完全重写

#### 5.1.1 顶部操作栏

- **"报告故障"** 按钮（所有角色可用）
- **状态筛选**: `el-select`（全部 / 待处理 / 维修中 / 已修复 / 已报废）
- **搜索**: `el-input` 模糊搜索（资产名称 / 故障描述）

#### 5.1.2 报修表格

| 列 | 说明 |
|------|------|
| 报修编号 | 自动生成 |
| 资产名称 | 文本 |
| 报告人 | 姓名 |
| 故障描述 | 文本（过长截断 + tooltip） |
| 状态 | `el-tag`: 待处理=danger, 维修中=warning, 已修复=success, 已报废=info |
| 紧急程度 | `el-tag`: 紧急=red, 普通=default |
| 报告时间 | 格式化日期时间 |
| 操作 | 按角色和状态动态显示 |

#### 5.1.3 操作按钮权限矩阵

| 角色 | 状态 | 可用操作 |
|------|------|---------|
| Employee | 全部 | 「查看详情」 |
| Admin | 待处理 | 「接单维修」「直接报废」 |
| Admin | 维修中 | 「维修完成」「报废」 |
| Admin | 已修复/已报废 | 「查看详情」 |

#### 5.1.4 报告故障对话框 (RepairForm.vue)

| 字段 | 组件 | 校验 |
|------|------|------|
| 选择资产 | `el-select` (可搜索) | **必填** |
| 故障描述 | `el-input type="textarea"` | **必填**, 最大 500 字符 |
| 故障图片 | `el-upload` (多图) | 可选 |
| 紧急程度 | `el-radio-group` (普通/紧急) | **必填** |

#### 5.1.5 报修详情对话框 (RepairDetail.vue)

- **基本信息**: 报修编号、资产信息、报告人、故障描述、紧急程度、故障图片、报告时间
- **处理时间线** (`el-timeline`):

```
● 故障报告  — 张三（员工）    2026-07-17 09:00
● 接单维修  — 王五（管理员）   2026-07-17 09:15
● 维修完成  — 王五（管理员）   2026-07-17 16:00  处理说明：更换了显示屏面板
```

---

## 6. 后台 Home 数据统计

### 6.1 首页仪表盘 (HomeView.vue) — 完全重写

#### 6.1.1 顶部统计卡片行

```
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│   资产总数    │ │   已领用      │ │   待维修      │ │   已报废      │
│     150      │ │     80       │ │     15       │ │     15       │
│   台         │ │   台         │ │   台         │ │   台         │
└──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘
```

使用 `el-row :gutter="20"` + 4 个 `el-col :span="6"` + `el-card shadow="hover"`。数字大号加粗品牌蓝色，标签灰色小字。

#### 6.1.2 资产状态分布

使用 `el-card` 包裹，标题"资产状态分布"，内部为 `el-progress` 列表（每条一行）：

| 状态 | 进度条颜色 | 展示格式 |
|------|-----------|---------|
| 闲置 | `#909399` | 闲置: **40** 台 |
| 使用中 | `#409eff` | 使用中: **80** 台 |
| 维修中 | `#e6a23c` | 维修中: **15** 台 |
| 已报废 | `#f56c6c` | 已报废: **15** 台 |

进度条百分比基于各状态数量 / 总数量计算。

#### 6.1.3 最近领用审批

`el-card` + `el-table`（显示最近 5 条），列：编号、资产、申请人、状态（`el-tag`）、时间。底部「查看全部 →」链接跳转至 `/applications`。

#### 6.1.4 最近报修记录

`el-card` + `el-table`（显示最近 5 条），列：编号、资产、报告人、状态（`el-tag`）、时间。底部「查看全部 →」链接跳转至 `/repairs`。

#### 6.1.5 自动刷新

- `onMounted` 时调用 `GET /api/dashboard/stats`
- 设置 60 秒定时器自动刷新数据
- 收到 WebSocket 状态变更消息时也立即刷新
- `onUnmounted` 时清除定时器

---

## 7. 文件上传规范

### 7.1 通用文件上传组件 (FileUpload.vue)

- 基于 `el-upload` 封装
- 上传地址: `/api/files/upload`
- 支持属性: `:limit`（最大文件数）、`:accept`（文件类型）、`:maxSize`（单文件最大尺寸）
- 上传成功后保存返回的 `{ fileName, url }`，emit 给父组件
- 图片类型自动缩略图预览，其他类型显示文件图标 + 文件名
- 支持删除已上传文件（调 DELETE `/api/files/{filename}`）

### 7.2 文件访问方式

后端返回的 `imageUrl` 为相对路径格式（如 `/files/abc123.jpg`），前端直接用于 `<img :src="imageUrl">` 或 `<a :href="fileUrl">` 下载。

---

# 第二部分：后端需求

## 1. 总体架构

### 1.1 新增 Maven 依赖

在 `pom.xml` 中增加以下依赖：

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Spring WebSocket -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>

<!-- EasyExcel -->
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>easyexcel</artifactId>
    <version>4.0.3</version>
</dependency>
```

### 1.2 后端包结构规划

```
com.assetrepair.system/
├── AssetRepairSystemApplication.java    ✅ 已存在
├── config/
│   ├── WebMvcConfig.java                ✅ 已存在
│   ├── SecurityConfig.java              🆕
│   ├── WebSocketConfig.java             🆕
│   └── JwtAuthFilter.java               🆕
├── entity/
│   ├── BaseEntity.java                  🆕
│   ├── User.java                        🆕
│   ├── Department.java                  🆕
│   ├── Category.java                    🆕
│   ├── Asset.java                       🆕
│   ├── AssetApplication.java            🆕
│   ├── ApprovalRecord.java              🆕
│   └── RepairRecord.java                🆕
├── enums/
│   ├── RoleEnum.java                    🆕 (EMPLOYEE, MANAGER, ADMIN)
│   ├── AssetStatusEnum.java             🆕 (IDLE, IN_USE, IN_REPAIR, DISPOSED)
│   ├── ApplicationStatusEnum.java       🆕 (PENDING, APPROVED, REJECTED, CONFIRMED, ISSUED)
│   └── RepairStatusEnum.java            🆕 (REPORTED, IN_REPAIR, REPAIRED, DISPOSED)
├── repository/                          🆕 (7个 JPA Repository)
├── service/                             🆕 (8个 Service)
├── controller/                          🆕 (8个 Controller)
├── dto/                                 🆕 (9个 DTO)
├── listener/
│   └── AssetExcelListener.java          🆕
├── handler/
│   └── GlobalExceptionHandler.java      🆕
└── util/
    └── JwtUtil.java                     🆕
```

### 1.3 统一响应格式

所有 API 返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

分页接口 `data` 结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [ ... ],
    "totalElements": 150,
    "totalPages": 15,
    "page": 0,
    "size": 10
  }
}
```

---

## 2. 用户与权限模块 (RBAC)

### 2.1 实体字段定义

#### Department 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `name` | VARCHAR(100) | NOT NULL, UNIQUE | 部门名称 |
| `parent_id` | BIGINT | FK → department.id, NULLABLE | 上级部门（自引用树） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

#### User 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | 登录名 |
| `password` | VARCHAR(255) | NOT NULL | BCrypt 加密后 |
| `real_name` | VARCHAR(50) | NOT NULL | 真实姓名 |
| `email` | VARCHAR(100) | NULLABLE | 邮箱 |
| `phone` | VARCHAR(20) | NULLABLE | 手机号 |
| `role` | VARCHAR(20) | NOT NULL | EMPLOYEE / MANAGER / ADMIN |
| `department_id` | BIGINT | FK → department.id | 所属部门 |
| `enabled` | BOOLEAN | NOT NULL, DEFAULT TRUE | 是否启用 |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

### 2.2 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `POST` | `/api/auth/login` | 公开 | 登录，返回 JWT token + 用户信息 |
| `POST` | `/api/auth/register` | ADMIN | 注册新用户 |
| `GET` | `/api/auth/me` | 已登录 | 获取当前登录用户信息 |
| `GET` | `/api/users` | ADMIN | 分页查询用户列表 |
| `GET` | `/api/users/{id}` | ADMIN/本人 | 查询用户详情 |
| `PUT` | `/api/users/{id}` | ADMIN | 更新用户信息 |
| `DELETE` | `/api/users/{id}` | ADMIN | 禁用/删除用户 |
| `GET` | `/api/departments` | 已登录 | 获取部门列表/树 |
| `POST` | `/api/departments` | ADMIN | 创建部门 |
| `PUT` | `/api/departments/{id}` | ADMIN | 更新部门 |

### 2.3 JWT 安全配置

#### application.yml 补充配置

```yaml
app:
  jwt:
    secret: <256-bit-random-key>    # 生产环境使用安全随机密钥
    expiration: 86400000            # 24 小时 (毫秒)
```

#### JwtUtil.java

- 签名算法: **HMAC-SHA256**
- 核心方法:
  - `generateToken(userId, role)` → 生成 JWT
  - `validateToken(token)` → 验证有效性
  - `getUserIdFromToken(token)` → 提取 userId
  - `getRoleFromToken(token)` → 提取 role

#### SecurityConfig.java

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/login").permitAll()
            .requestMatchers("/ws/**", "/files/**", "/h2-console/**").permitAll()
            .requestMatchers("/api/users/**", "/api/departments/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
}
```

#### JwtAuthFilter.java (OncePerRequestFilter)

1. 从请求头 `Authorization: Bearer <token>` 提取 token
2. 调用 `JwtUtil.validateToken()` 验证
3. 从 token 提取 userId/role，查询用户，构建 `UsernamePasswordAuthenticationToken`
4. 设置到 `SecurityContextHolder`
5. 无效 token → 返回 401

---

## 3. 资产库存模块

### 3.1 实体字段定义

#### Category 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 主键 |
| `name` | VARCHAR(50) | NOT NULL, UNIQUE | 分类名称 |
| `description` | VARCHAR(255) | NULLABLE | 分类描述 |
| `created_at` | DATETIME | NOT NULL | — |
| `updated_at` | DATETIME | NOT NULL | — |

#### Asset 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 主键 |
| `name` | VARCHAR(100) | NOT NULL | 资产名称 |
| `model` | VARCHAR(100) | NULLABLE | 型号 |
| `serial_number` | VARCHAR(100) | NOT NULL, UNIQUE | SN 序列号 |
| `category_id` | BIGINT | FK → category.id | 所属分类 |
| `status` | VARCHAR(20) | NOT NULL | IDLE / IN_USE / IN_REPAIR / DISPOSED |
| `purchase_date` | DATE | NULLABLE | 购置日期 |
| `value` | DECIMAL(10,2) | NULLABLE | 资产价值 |
| `location` | VARCHAR(200) | NULLABLE | 存放位置 |
| `description` | VARCHAR(500) | NULLABLE | 备注描述 |
| `image_url` | VARCHAR(500) | NULLABLE | 图片 URL（多图以逗号分隔） |
| `created_by` | BIGINT | FK → user.id | 登记人 |
| `created_at` | DATETIME | NOT NULL | — |
| `updated_at` | DATETIME | NOT NULL | — |

### 3.2 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `GET` | `/api/assets` | 已登录 | 分页查询。参数: page, size, keyword, status, categoryId |
| `GET` | `/api/assets/{id}` | 已登录 | 查询资产详情 |
| `POST` | `/api/assets` | ADMIN | 新增资产 |
| `PUT` | `/api/assets/{id}` | ADMIN | 更新资产信息 |
| `DELETE` | `/api/assets/{id}` | ADMIN | 删除资产 |
| `POST` | `/api/assets/import` | ADMIN | Excel 批量导入 (multipart/form-data) |
| `GET` | `/api/assets/export` | ADMIN | Excel 导出 (根据当前查询条件) |
| `GET` | `/api/assets/export/template` | ADMIN | 下载导入模板 |
| `GET` | `/api/categories` | 已登录 | 获取全部分类列表 |
| `POST` | `/api/categories` | ADMIN | 新增分类 |
| `PUT` | `/api/categories/{id}` | ADMIN | 更新分类 |
| `DELETE` | `/api/categories/{id}` | ADMIN | 删除分类（若有关联资产则拒绝） |

### 3.3 Excel 导入导出规范

#### AssetExcelDTO（EasyExcel 映射）

```
@ExcelProperty("资产名称")    → name      (必填)
@ExcelProperty("型号")        → model
@ExcelProperty("SN码")        → serialNumber (必填, 唯一)
@ExcelProperty("分类名称")    → categoryName
@ExcelProperty("购置日期")    → purchaseDate
@ExcelProperty("价值")        → value
@ExcelProperty("存放位置")    → location
@ExcelProperty("备注描述")    → description
```

#### AssetExcelListener.java

- 继承 `AnalysisEventListener<AssetExcelDTO>`
- 每读取 100 条，批量保存到数据库
- 校验必填字段（name, serialNumber），记录错误行号和原因
- 校验 serialNumber 唯一性
- 读完后返回 `{ successCount, failCount, errors: [{row, reason}] }`

#### 导出逻辑

- 查询条件与列表页筛选条件一致
- 响应 Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 文件名: `assets_export_yyyyMMddHHmmss.xlsx`

### 3.4 资产状态变更约束

| 触发场景 | 变更前 | 变更后 | 执行者 |
|---------|--------|--------|--------|
| 手动修改 | 任意 | 任意 | Admin（通过编辑表单） |
| 领用发放 | IDLE | IN_USE | **系统自动**（ApplicationService.issue()） |
| 报修接单 | IDLE / IN_USE | IN_REPAIR | **系统自动**（RepairService.handle()） |
| 维修完成 | IN_REPAIR | IDLE | **系统自动**（RepairService.complete()） |
| 报修报废 | IN_REPAIR | DISPOSED | **系统自动**（RepairService.dispose()） |

---

## 4. 领用审批流模块（核心亮点）

### 4.1 状态机定义

```
                       ┌──────────────────────────────────────┐
                       │  (如果 Admin 发现无法发放，可打回)     │
                       │                                      │
                       v                                      │
  [PENDING] ──→ [APPROVED] ──→ [CONFIRMED] ──→ [ISSUED]     │
      │              │                                        │
      └──→ [REJECTED]  ←──────────────────────────────────────┘
```

### 4.2 实体字段定义

#### AssetApplication 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 主键 |
| `application_no` | VARCHAR(30) | NOT NULL, UNIQUE | 申请编号（APPLY-yyyyMMdd-序号） |
| `asset_id` | BIGINT | FK → asset.id, NOT NULL | 申请资产 |
| `applicant_id` | BIGINT | FK → user.id, NOT NULL | 申请人 |
| `approver_id` | BIGINT | FK → user.id, NULLABLE | 审批人 (Manager) |
| `status` | VARCHAR(20) | NOT NULL | PENDING / APPROVED / REJECTED / CONFIRMED / ISSUED |
| `description` | VARCHAR(500) | NULLABLE | 申请说明 |
| `reject_reason` | VARCHAR(500) | NULLABLE | 拒绝原因（REJECTED 时必填） |
| `apply_time` | DATETIME | NULLABLE | 提交时间 |
| `approve_time` | DATETIME | NULLABLE | 审批时间 |
| `confirm_time` | DATETIME | NULLABLE | 确认时间 |
| `issue_time` | DATETIME | NULLABLE | 发放时间 |
| `created_at` | DATETIME | NOT NULL | — |
| `updated_at` | DATETIME | NOT NULL | — |

#### ApprovalRecord 表（流程记录）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 主键 |
| `application_id` | BIGINT | FK → asset_application.id, NOT NULL | 关联申请单 |
| `operator_id` | BIGINT | FK → user.id, NOT NULL | 操作人 |
| `action` | VARCHAR(20) | NOT NULL | SUBMIT / APPROVE / REJECT / CONFIRM / ISSUE |
| `comment` | VARCHAR(500) | NULLABLE | 操作意见 |
| `operation_time` | DATETIME | NOT NULL | 操作时间 |

### 4.3 状态流转业务约束

| 流转 | 操作者 | 前提条件 | 副作用 |
|------|--------|---------|--------|
| → PENDING | Employee | 资产状态为 IDLE | 插入 ApprovalRecord (action=SUBMIT) |
| PENDING → APPROVED | Manager (同部门) | 无 | 插入 ApprovalRecord (action=APPROVE) |
| PENDING → REJECTED | Manager (同部门) | 必须填写 reject_reason | 插入 ApprovalRecord (action=REJECT) |
| APPROVED → CONFIRMED | Admin | 无 | 插入 ApprovalRecord (action=CONFIRM) |
| CONFIRMED → ISSUED | Admin | 无 | 插入 ApprovalRecord (action=ISSUE)，**自动将资产状态改为 IN_USE** |

### 4.4 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `POST` | `/api/applications` | EMPLOYEE | 提交领用申请 |
| `GET` | `/api/applications` | 已登录 | 分页查询（Employee 见自己，Manager 见部门下属，Admin 见全部） |
| `GET` | `/api/applications/{id}` | 已登录 | 查询详情（含审批记录列表） |
| `PUT` | `/api/applications/{id}/approve` | MANAGER | **审批通过** |
| `PUT` | `/api/applications/{id}/reject` | MANAGER | **审批拒绝**（需 reject_reason） |
| `PUT` | `/api/applications/{id}/confirm` | ADMIN | **确认待发放** |
| `PUT` | `/api/applications/{id}/issue` | ADMIN | **确认发放** + 改资产状态 |
| `GET` | `/api/applications/{id}/records` | 已登录 | 获取审批操作记录列表 |

### 4.5 Service 层权限检查

```java
// ApplicationService 中的关键检查逻辑:
// 1. create: 校验资产状态是否为 IDLE
// 2. approve/reject: 校验 operator.role == MANAGER && applicant.departmentId == operator.departmentId
// 3. confirm/issue: 校验 operator.role == ADMIN
// 4. 状态流转合法性: 使用状态机校验（如 PENDING 不可直接跳到 ISSUED）
```

---

## 5. 报修与维护模块

### 5.1 状态机定义

```
                       ┌──────────────────────────┐
                       │                          │
                       v                          │
[REPORTED] ──→ [IN_REPAIR] ──→ [REPAIRED]        │
    │               │                              │
    │               └──────→ [DISPOSED] ←──────────┘
    │                                      (无需修理)
    └──────────────────────────────────→ [DISPOSED]
```

### 5.2 实体字段定义

#### RepairRecord 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | BIGINT | PK | 主键 |
| `repair_no` | VARCHAR(30) | NOT NULL, UNIQUE | 报修编号（REPAIR-yyyyMMdd-序号） |
| `asset_id` | BIGINT | FK → asset.id, NOT NULL | 报修资产 |
| `reporter_id` | BIGINT | FK → user.id, NOT NULL | 报告人 |
| `handler_id` | BIGINT | FK → user.id, NULLABLE | 处理人 (Admin) |
| `status` | VARCHAR(20) | NOT NULL | REPORTED / IN_REPAIR / REPAIRED / DISPOSED |
| `description` | VARCHAR(500) | NOT NULL | 故障描述 |
| `result` | VARCHAR(500) | NULLABLE | 维修结果/处理说明 |
| `image_url` | VARCHAR(500) | NULLABLE | 故障图片 URL |
| `urgent` | BOOLEAN | DEFAULT FALSE | 是否紧急 |
| `report_time` | DATETIME | NULLABLE | 报告时间 |
| `handle_time` | DATETIME | NULLABLE | 接单时间 |
| `complete_time` | DATETIME | NULLABLE | 完成/报废时间 |
| `created_at` | DATETIME | NOT NULL | — |
| `updated_at` | DATETIME | NOT NULL | — |

### 5.3 状态流转约束

| 流转 | 操作者 | 副作用 |
|------|--------|--------|
| → REPORTED | 任意已登录用户 | **自动将资产状态改为 IN_REPAIR**（如果当前 IDLE 或 IN_USE） |
| REPORTED → IN_REPAIR | Admin | 记录 handler_id + handle_time |
| IN_REPAIR → REPAIRED | Admin | 记录 complete_time，**自动将资产状态改回 IDLE** |
| IN_REPAIR → DISPOSED | Admin | 记录 complete_time，**自动将资产状态改为 DISPOSED** |
| REPORTED → DISPOSED | Admin | 直接报废（无需维修），**资产状态 → DISPOSED** |

### 5.4 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `POST` | `/api/repairs` | 已登录 | 提交报修单 |
| `GET` | `/api/repairs` | 已登录 | 分页查询（Employee 见自己，Admin 见全部） |
| `GET` | `/api/repairs/{id}` | 已登录 | 查询报修详情 |
| `PUT` | `/api/repairs/{id}/handle` | ADMIN | 接单维修（→ IN_REPAIR） |
| `PUT` | `/api/repairs/{id}/complete` | ADMIN | 维修完成（→ REPAIRED，资产状态 → IDLE） |
| `PUT` | `/api/repairs/{id}/dispose` | ADMIN | 报废（→ DISPOSED，资产状态 → DISPOSED） |

---

## 6. 后台数据统计

### 6.1 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `GET` | `/api/dashboard/stats` | 已登录 | 获取首页仪表盘统计数据 |

### 6.2 响应体结构 (DashboardStatsDTO)

```json
{
  "totalAssets": 150,
  "inUseCount": 80,
  "idleCount": 40,
  "inRepairCount": 15,
  "disposedCount": 15,
  "categoryDistribution": [
    { "categoryName": "电脑", "count": 60 },
    { "categoryName": "显示器", "count": 40 },
    { "categoryName": "办公桌", "count": 30 },
    { "categoryName": "办公椅", "count": 20 }
  ],
  "recentApplications": [
    {
      "id": 1,
      "applicationNo": "APPLY-20260717-001",
      "assetName": "MacBook Pro 2024",
      "applicantName": "张三",
      "status": "PENDING",
      "applyTime": "2026-07-17T09:00:00"
    }
  ],
  "recentRepairs": [
    {
      "id": 1,
      "repairNo": "REPAIR-20260717-001",
      "assetName": "Dell U2723QE 显示器",
      "reporterName": "李四",
      "status": "REPORTED",
      "reportTime": "2026-07-17T08:30:00"
    }
  ],
  "approvalPendingCount": 5,
  "repairPendingCount": 3
}
```

### 6.3 数据查询逻辑 (DashboardService)

- `totalAssets`: `assetRepository.count()`
- `inUseCount / idleCount / inRepairCount / disposedCount`: `assetRepository.countByStatus(status)`
- `categoryDistribution`: 分组查询 `categoryId` + `COUNT(*)`
- `recentApplications`: `applicationRepository.findTop5ByOrderByCreatedAtDesc()`
- `recentRepairs`: `repairRepository.findTop5ByOrderByCreatedAtDesc()`
- `approvalPendingCount`: `applicationRepository.countByStatus(PENDING)`
- `repairPendingCount`: `repairRepository.countByStatus(REPORTED)`

---

## 7. WebSocket 实时推送

### 7.1 WebSocketConfig.java

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");   // 客户端订阅前缀
        registry.setApplicationDestinationPrefixes("/app");  // 服务端接收前缀
    }
}
```

### 7.2 推送频道与消息格式

| 频道 | 推送内容 | 触发时机 |
|------|---------|---------|
| `/topic/applications/admin` | 通知 Admin 有新申请/报修 | 新申请提交 / 新报修提交 |
| `/topic/applications/manager/{managerId}` | 通知 Manager 有待审批申请 | 下属提交申请 |
| `/topic/applications/employee/{userId}` | 通知申请人状态变更 | 审批通过/拒绝/确认/发放 |

**消息体格式**:

```json
{
  "type": "APPLICATION_STATUS_CHANGE",
  "applicationId": 1,
  "applicationNo": "APPLY-20260717-001",
  "assetName": "MacBook Pro 2024",
  "applicantName": "张三",
  "oldStatus": "PENDING",
  "newStatus": "APPROVED",
  "message": "您的领用申请已通过部门审批",
  "timestamp": "2026-07-17T10:30:00"
}
```

### 7.3 Service 层推送时机

在 `ApplicationService` 各状态变更方法**成功执行后**，调用 `SimpMessagingTemplate.convertAndSend()` 向对应频道推送消息。推送失败不影响主流程（try-catch 包裹）。

---

## 8. 文件存储模块

### 8.1 存储配置

> **文件统一存储路径**: `D:\Pictures\coding_img\asset_repair_imgs` ✅ 已配置
>
> **静态资源映射**: `/files/**` → `file:D:/Pictures/coding_img/asset_repair_imgs/` ✅ 已配置
>
> **前端访问方式**: `http://localhost:8080/files/{filename}`

### 8.2 API 端点

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| `POST` | `/api/files/upload` | 已登录 | 上传文件，返回 `{ fileName, originalName, url, size }` |
| `DELETE` | `/api/files/{filename}` | 已登录 | 删除文件 |

### 8.3 上传规范

- 文件名策略: `UUID` + 原始扩展名，防止重名冲突
- 支持格式白名单: `.jpg`, `.jpeg`, `.png`, `.gif`, `.bmp`, `.pdf`, `.doc`, `.docx`, `.xls`, `.xlsx`
- 单文件最大: 20MB（与 `spring.servlet.multipart.max-file-size` 一致）
- 需要校验文件类型（通过扩展名 + Magic Number）

---

## 9. 数据初始化

创建 `DataInitializer.java` 实现 `CommandLineRunner`，在**首次启动**时插入测试数据：

```java
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {
    // 仅在数据为空时执行（幂等）
}
```

### 初始化数据

1. **部门** (4 个): IT部、财务部、人事部、行政部
2. **用户** (3 个):
   - `admin` / `admin123` → ADMIN
   - `manager` / `manager123` → MANAGER, IT部
   - `employee` / `employee123` → EMPLOYEE, IT部
3. **资产分类** (5 个): 电脑、显示器、办公桌、办公椅、打印机
4. **示例资产** (~20 个): 各分类若干，不同状态覆盖
5. **示例申请记录** (2-3 条): 覆盖 PENDING / APPROVED 状态
6. **示例报修记录** (2-3 条): 覆盖 REPORTED / IN_REPAIR 状态

---

## 10. 错误处理与基础实体

### 10.1 全局异常处理 (GlobalExceptionHandler)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(...) → 400

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(...) → 401

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(...) → 403

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(...) → 404

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataConflict(...) → 409

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidState(...) → 400

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(...) → 500
}
```

### 10.2 基础实体 (BaseEntity)

```java
@MappedSuperclass
@Data
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

所有实体类继承 `BaseEntity`，自动获得 `id`、`createdAt`、`updatedAt` 字段和自动时间戳。

---

## 实施优先级

| 阶段 | 模块范围 | 依赖关系 |
|------|---------|---------|
| **Phase 1** 基础 | ① 用户与权限模块（JWT + RBAC）<br>② 资产库存模块（CRUD + 分类） | 无外部依赖 |
| **Phase 2** 核心 | ③ 领用审批流模块（状态机 + 流程记录）<br>④ 报修与维护模块（闭环流程）<br>⑤ WebSocket 实时推送<br>⑥ Excel 批量导入/导出 | 依赖 Phase 1 |
| **Phase 3** 增强 | ⑦ 后台仪表盘数据统计<br>⑧ 文件上传/存储集成 | 依赖 Phase 2 |

> **建议**: 按 Phase 1 → 2 → 3 的顺序迭代开发，每个 Phase 完成后前后端联调通过再进入下一阶段。Phase 1 是所有业务模块的底座，应优先保证质量。
