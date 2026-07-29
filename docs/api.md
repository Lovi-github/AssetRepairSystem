# API 接口文档

> 版本：v1.0  
> 更新日期：2026-07-20

---

## 一、接口规范

### 1.1 基础信息

| 项目 | 说明 |
|------|------|
| **Base URL** | `http://{host}:8080/api` |
| **请求格式** | `application/json` |
| **响应格式** | `application/json` |
| **字符编码** | UTF-8 |
| **认证方式** | Token（Header: `Authorization: Bearer <token>`） |

### 1.2 统一响应体

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

| code | 含义 |
|------|------|
| 200 | 请求成功 |
| 400 | 参数校验失败 |
| 401 | 未登录 / Token 过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 1.3 分页响应格式

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "content": [],
    "totalElements": 150,
    "totalPages": 8,
    "number": 0,
    "size": 20
  }
}
```

分页查询参数：`?page=0&size=20&sort=createdAt,desc`

### 1.4 权限标识

各接口标注所需角色：

| 标记 | 角色 |
|------|------|
| 🔓 | 公开（无需登录） |
| 🔒 | 登录用户即可 |
| 👤 | 普通员工 |
| 👔 | 部门领导 |
| 🖥️ | IT 管理员 |

---

## 二、接口列表

### 2.1 用户认证（Auth）

#### 2.1.1 用户注册

```
POST /api/auth/register   🔓
```

**请求体：**

```json
{
  "username": "zhangsan",
  "password": "abc123",
  "realName": "张三",
  "role": "EMPLOYEE",
  "department": "研发部",
  "email": "zhangsan@example.com",
  "phone": "13800001111"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "realName": "张三",
    "role": "EMPLOYEE",
    "department": "研发部"
  }
}
```

> **约束：** `username` 唯一；`role` 只能选 `EMPLOYEE` 或 `DEPT_LEADER`；IT 账号由后端直接指定。

---

#### 2.1.2 用户登录

```
POST /api/auth/login   🔓
```

**请求体：**

```json
{
  "username": "zhangsan",
  "password": "abc123"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "user": {
      "id": 1,
      "username": "zhangsan",
      "realName": "张三",
      "role": "EMPLOYEE",
      "department": "研发部"
    }
  }
}
```

---

#### 2.1.3 获取当前用户信息

```
GET /api/auth/me   🔒
```

**响应：**

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "realName": "张三",
    "role": "EMPLOYEE",
    "department": "研发部",
    "email": "zhangsan@example.com",
    "phone": "13800001111",
    "status": "ACTIVE"
  }
}
```

---

#### 2.1.4 员工离职注销

```
POST /api/auth/resign   🔒
```

**请求体：** 无（当前登录用户自动注销）

**响应：**

```json
{
  "code": 200,
  "message": "离职注销已提交，名下资产已标记为待回收",
  "data": {
    "userId": 1,
    "status": "RESIGNED",
    "reclaimedAssetCount": 3
  }
}
```

> **业务规则：** 提交后用户状态变为 `RESIGNED`，其名下所有状态为 `ASSIGNED` 的资产自动标记为 `PENDING_RECLAIM`，并生成对应的变更记录。

---

### 2.2 固定资产台账（Asset）

#### 2.2.1 资产列表（搜索 + 分页）

```
GET /api/assets   🖥️ 👤
```

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `keyword` | String | 否 | 模糊搜索关键词（匹配资产编号、型号、品牌、规格、领用人姓名、部门） |
| `assetType` | String | 否 | 资产类型筛选 |
| `status` | String | 否 | 状态筛选 |
| `department` | String | 否 | 部门筛选 |
| `warrantyExpiring` | Boolean | 否 | 是否即将过保（默认 false） |
| `page` | int | 否 | 页码（从 0 开始，默认 0） |
| `size` | int | 否 | 每页条数（默认 20） |
| `sort` | String | 否 | 排序（如 `createdAt,desc`） |

**响应 `data.content` 数组元素：**

```json
{
  "id": 1,
  "assetCode": "PC-202607-001",
  "assetType": "DESKTOP",
  "brand": "Dell",
  "model": "OptiPlex 7080",
  "specCpu": "Intel i7-10700",
  "specMemory": "DDR4 16GB",
  "specDisk": "SSD 512GB",
  "currentUserName": "张三",
  "department": "研发部",
  "assignDate": "2026-07-15",
  "status": "ASSIGNED",
  "registeredByName": "李四",
  "registeredDate": "2026-06-01",
  "warrantyEndDate": "2029-06-01"
}
```

> **权限规则：** IT 管理员可查看所有资产；普通员工仅返回 `currentUserId` 为自己的资产。

---

#### 2.2.2 资产详情

```
GET /api/assets/{id}   🖥️ 👤
```

**响应：**

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "id": 1,
    "assetCode": "PC-202607-001",
    "assetType": "DESKTOP",
    "brand": "Dell",
    "model": "OptiPlex 7080",
    "productionDate": "2026-05-01",
    "warrantyEndDate": "2029-05-01",
    "specCpu": "Intel i7-10700",
    "specMemory": "DDR4 16GB 3200MHz",
    "specDisk": "Samsung SSD 512GB",
    "specMotherboard": "Dell OEM",
    "specGpu": "NVIDIA GTX 1660",
    "department": "研发部",
    "currentUser": { "id": 2, "realName": "张三", "department": "研发部" },
    "assignDate": "2026-07-15",
    "status": "ASSIGNED",
    "signStatus": "SIGNED",
    "signImage": "/files/signatures/sign_20260715_001.jpg",
    "registeredBy": { "id": 3, "realName": "李四" },
    "registeredDate": "2026-06-01",
    "remark": null,
    "repairRecords": [ ... ],
    "changeHistories": [ ... ]
  }
}
```

---

#### 2.2.3 新增资产

```
POST /api/assets   🖥️
```

**请求体：**

```json
{
  "assetType": "DESKTOP",
  "brand": "Dell",
  "model": "OptiPlex 7080",
  "productionDate": "2026-05-01",
  "warrantyEndDate": "2029-05-01",
  "specCpu": "Intel i7-10700",
  "specMemory": "DDR4 16GB 3200MHz",
  "specDisk": "Samsung SSD 512GB",
  "specMotherboard": "Dell OEM",
  "specGpu": "NVIDIA GTX 1660",
  "department": "研发部",
  "remark": ""
}
```

**响应：**

```json
{
  "code": 200,
  "message": "资产入库成功",
  "data": {
    "id": 1,
    "assetCode": "PC-202607-001",
    "status": "IN_STOCK"
  }
}
```

> **业务规则：** 资产编号由后端自动生成（格式：`{类型前缀}-{年月}-{序号}`，如 `PC-202607-001`）。登记人与登记日期自动填充当前登录用户与当前日期。生成变更记录（类型：`STOCK_IN`）。

---

#### 2.2.4 编辑资产

```
PUT /api/assets/{id}   🖥️
```

**请求体：** 同新增（所有字段可更新）

**响应：** 更新后的资产对象

> **业务规则：** 每次编辑自动对比新旧值，生成变更记录（类型：`INFO_UPDATE`）。

---

#### 2.2.5 删除资产

```
DELETE /api/assets/{id}   🖥️
```

**响应：**

```json
{
  "code": 200,
  "message": "删除成功"
}
```

> **约束：** 已有关联领用/维修/替换记录的资产不可删除（返回 400 提示"该资产有关联记录，无法删除"）。

---

### 2.3 领用申请与审批（Application）

#### 2.3.1 提交领用申请

```
POST /api/applications   👤 👔
```

**请求体：**

```json
{
  "brandRequested": "联想",
  "specRequested": "ThinkPad X1 Carbon, i7, 16G 内存, 512G 固态",
  "reason": "日常开发工作需要一台笔记本电脑"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "申请已提交，等待审批",
  "data": {
    "id": 1,
    "status": "PENDING",
    "createdAt": "2026-07-20T10:30:00"
  }
}
```

---

#### 2.3.2 我的申请列表

```
GET /api/applications/my   👤 👔
```

**查询参数：** `status`（可选筛选）、`page`、`size`

---

#### 2.3.3 待审批列表（指定审批人）

```
GET /api/applications/pending   👔 🖥️
```

**查询参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `page` | int | 否 | 页码（从 0 开始，默认 0） |
| `size` | int | 否 | 每页条数（默认 10） |

> 部门领导、IT 管理员和信息部员工可访问；仅返回 `PENDING` 且审批人是当前登录用户的申请。
>
> 响应为分页结果。

---

#### 2.3.4 审批申请

```
PUT /api/applications/{id}/approve   指定审批人（部门领导 / IT 管理员 / 信息部员工）
```

**请求体：**

```json
{
  "approved": true,
  "comment": "同意，请尽快采购"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `approved` | Boolean | true=通过, false=驳回 |
| `comment` | String | 审批意见（驳回时必填） |

**响应：**

```json
{
  "code": 200,
  "message": "审批通过",
  "data": {
    "id": 1,
    "status": "EXECUTING",
    "approverId": 5,
    "approveDate": "2026-07-20T14:00:00"
  }
}
```

> **状态变化：** 通过 → `EXECUTING`；驳回 → `REJECTED`
>
> 仅申请记录中登记的审批人可执行通过或驳回操作。

---

#### 2.3.5 IT 执行完成

```
PUT /api/applications/{id}/execute   🖥️
```

**请求体：**

```json
{
  "assetId": 10
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `assetId` | Long | 采购完成并入库后关联的资产 ID |

**响应：**

```json
{
  "code": 200,
  "message": "执行完成，资产已关联",
  "data": {
    "id": 1,
    "status": "COMPLETED",
    "resultedAssetId": 10,
    "executeDate": "2026-07-22T09:00:00"
  }
}
```

> **业务规则：** 仅在 `EXECUTING` 状态可执行；执行完成 → `COMPLETED`，流程结束。

---

### 2.4 发放与归还（Allocation）

#### 2.4.1 资产发放

```
POST /api/allocations/assign   🖥️
```

**请求体：**

```json
{
  "assetId": 1,
  "userId": 2,
  "assignDate": "2026-07-15",
  "signImage": "/files/signatures/sign_20260715_001.jpg"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "发放成功",
  "data": {
    "id": 1,
    "assetId": 1,
    "type": "ASSIGN",
    "operationDate": "2026-07-15"
  }
}
```

> **业务规则：** 发放后资产状态变为 `ASSIGNED`，签字状态变为 `SIGNED`。生成变更记录（类型：`ASSIGN`）。

---

#### 2.4.2 资产归还

```
POST /api/allocations/return   🖥️
```

**请求体：**

```json
{
  "assetId": 1,
  "returnDate": "2026-08-01",
  "remark": "员工主动归还"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "归还成功",
  "data": {
    "id": 2,
    "assetId": 1,
    "type": "RETURN",
    "operationDate": "2026-08-01"
  }
}
```

> **业务规则：** 归还后资产状态变为 `IN_STOCK`，签字状态清空。生成变更记录（类型：`RETURN`）。

---

#### 2.4.3 待回收资产列表

```
GET /api/allocations/pending   🖥️
```

> 查询所有状态为 `PENDING_RECLAIM` 的资产。

---

#### 2.4.4 IT 确认回收

```
PUT /api/allocations/{id}/confirm-reclaim   🖥️
```

**响应：**

```json
{
  "code": 200,
  "message": "回收确认完成",
  "data": {
    "assetId": 1,
    "status": "IN_STOCK",
    "operationDate": "2026-08-15"
  }
}
```

> **业务规则：** 资产状态由 `PENDING_RECLAIM` 恢复为 `IN_STOCK`，生成一条 `RECLAIM` 类型的分配记录和对应的变更记录。

---

#### 2.4.5 资产分配历史

```
GET /api/allocations/history/{assetId}   🖥️
```

> 返回该资产的所有发放、归还、回收记录。

---

### 2.5 部件替换（Replacement）

#### 2.5.1 执行部件替换

```
POST /api/replacements   🖥️
```

**请求体：**

```json
{
  "assetId": 1,
  "oldComponent": "Kingston DDR4 16GB 2666MHz",
  "newComponent": "Samsung DDR4 32GB 3200MHz",
  "disposal": "RECYCLED",
  "remark": "内存升级"
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `disposal` | String | `SCRAPPED` 报废 / `RECYCLED` 回收入库 |

**响应：**

```json
{
  "code": 200,
  "message": "部件替换成功",
  "data": {
    "id": 1,
    "assetId": 1,
    "newSpecMemory": "Samsung DDR4 32GB 3200MHz"
  }
}
```

> **业务规则：**
> - 自动更新 `asset` 表中对应规格字段（如替换内存 → 更新 `spec_memory`）
> - 若 `disposal=RECYCLED`，自动在 `inventory_item` 中新增一条回收件记录（`source=RECYCLED`，`source_asset_id=当前资产ID`，`quantity=1`）
> - 生成变更记录（类型：`REPLACEMENT`）

---

#### 2.5.2 资产替换历史

```
GET /api/replacements/{assetId}   🖥️
```

---

### 2.6 维修记录（Repair）

#### 2.6.1 创建维修记录

```
POST /api/repairs   🖥️
```

**请求体：**

```json
{
  "assetId": 1,
  "faultDescription": "开机蓝屏，报错 MEMORY_MANAGEMENT",
  "repairContent": "检测为内存条故障，更换内存条",
  "replacedParts": "Kingston DDR4 16GB → Samsung DDR4 16GB",
  "repairPerson": "王五",
  "repairDate": "2026-07-18",
  "repairResult": "已修复，系统正常运行"
}
```

**响应：**

```json
{
  "code": 200,
  "message": "维修记录已创建",
  "data": { "id": 1 }
}
```

> **业务规则：** 维修记录不可修改和删除。生成变更记录（类型：`REPAIR`）。

---

#### 2.6.2 维修记录列表

```
GET /api/repairs/list   🖥️
```

**查询参数：** `assetCode`（可选）、`repairPerson`（可选）、`repairDateStart`（可选）、`repairDateEnd`（可选）、`page`、`size`

---

#### 2.6.3 某资产的维修历史

```
GET /api/repairs/{assetId}   🖥️ 👤
```

> 普通员工只能查看自己名下资产的维修历史。

---

### 2.7 零部件库存（Inventory）

#### 2.7.1 库存列表

```
GET /api/inventory   🖥️
```

**查询参数：** `componentType`（可选）、`keyword`（模糊搜索品牌/型号/规格）、`source`（可选）、`page`、`size`

**响应元素：**

```json
{
  "id": 1,
  "componentType": "MEMORY",
  "brand": "Samsung",
  "model": "M393A4K40CB2",
  "spec": "DDR4 32GB 3200MHz",
  "quantity": 5,
  "source": "PURCHASED",
  "sourceAssetId": null,
  "registeredByName": "李四",
  "createdAt": "2026-06-01"
}
```

---

#### 2.7.2 零部件入库

```
POST /api/inventory   🖥️
```

**请求体：**

```json
{
  "componentType": "MEMORY",
  "brand": "Samsung",
  "model": "M393A4K40CB2",
  "spec": "DDR4 32GB 3200MHz",
  "quantity": 10,
  "source": "PURCHASED",
  "remark": "批量采购"
}
```

---

#### 2.7.3 更新库存

```
PUT /api/inventory/{id}   🖥️
```

**请求体：** 同入库（可修改数量、规格等）

---

#### 2.7.4 库存记录详情（含出入库动态）

```
GET /api/inventory/{id}/transactions   🖥️
```

> 返回该库存项的创建信息和所有扣减关联（关联的 replacement 记录）。

---

### 2.8 变更记录（History）

#### 2.8.1 资产变更时间线

```
GET /api/history/{assetId}   🖥️ 👤
```

**响应：**

```json
{
  "code": 200,
  "message": "ok",
  "data": [
    {
      "id": 1,
      "changeType": "STOCK_IN",
      "changeContent": "资产入库：PC-202607-001 (Dell OptiPlex 7080)",
      "operatorName": "李四",
      "operationTime": "2026-06-01T09:00:00"
    },
    {
      "id": 2,
      "changeType": "ASSIGN",
      "changeContent": "发放给 张三（研发部），签字已确认",
      "operatorName": "李四",
      "operationTime": "2026-07-15T10:00:00"
    }
  ]
}
```

> 按 `operationTime` 倒序排列。此接口为只读，数据由系统自动生成。

---

### 2.9 搜索（Search）

#### 2.9.1 全局资产搜索

```
GET /api/search/assets   🖥️ 👤
```

**查询参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `keyword` | String | 搜索关键词（匹配资产编号/型号/品牌/规格/领用人/部门） |
| `minWarranty` | String | 保修截止日期不早于（日期字符串） |
| `registeredStart` | String | 登记日期范围开始 |
| `registeredEnd` | String | 登记日期范围结束 |
| `page` | int | 页码 |
| `size` | int | 每页条数 |

> **权限规则：** 普通员工只能搜索到自己名下的资产。IT 管理员可全局搜索。

---

## 三、接口汇总

| 模块 | 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|------|
| Auth | POST | `/api/auth/register` | 🔓 | 用户注册 |
| Auth | POST | `/api/auth/login` | 🔓 | 用户登录 |
| Auth | GET | `/api/auth/me` | 🔒 | 当前用户信息 |
| Auth | POST | `/api/auth/resign` | 🔒 | 员工离职注销 |
| Asset | GET | `/api/assets` | 🖥️ 👤 | 资产列表（搜索+分页） |
| Asset | GET | `/api/assets/{id}` | 🖥️ 👤 | 资产详情 |
| Asset | POST | `/api/assets` | 🖥️ | 新增资产 |
| Asset | PUT | `/api/assets/{id}` | 🖥️ | 编辑资产 |
| Asset | DELETE | `/api/assets/{id}` | 🖥️ | 删除资产 |
| Application | POST | `/api/applications` | 👤 👔 | 提交领用申请 |
| Application | GET | `/api/applications/my` | 👤 👔 | 我的申请列表 |
| Application | GET | `/api/applications/pending` | 👔 🖥️ | 指定审批人（部门领导 / IT 管理员 / 信息部员工） |
| Application | PUT | `/api/applications/{id}/approve` | 👔 🖥️ | 指定审批人（部门领导 / IT 管理员 / 信息部员工） |
| Application | PUT | `/api/applications/{id}/execute` | 🖥️ | IT 执行完成 |
| Allocation | POST | `/api/allocations/assign` | 🖥️ | 资产发放 |
| Allocation | POST | `/api/allocations/return` | 🖥️ | 资产归还 |
| Allocation | GET | `/api/allocations/pending` | 🖥️ | 待回收列表 |
| Allocation | PUT | `/api/allocations/{id}/confirm-reclaim` | 🖥️ | 确认回收 |
| Allocation | GET | `/api/allocations/history/{assetId}` | 🖥️ | 分配历史 |
| Replacement | POST | `/api/replacements` | 🖥️ | 执行部件替换 |
| Replacement | GET | `/api/replacements/{assetId}` | 🖥️ | 资产替换历史 |
| Repair | POST | `/api/repairs` | 🖥️ | 创建维修记录 |
| Repair | GET | `/api/repairs/list` | 🖥️ | 维修记录列表 |
| Repair | GET | `/api/repairs/{assetId}` | 🖥️ 👤 | 资产维修历史 |
| Inventory | GET | `/api/inventory` | 🖥️ | 库存列表 |
| Inventory | POST | `/api/inventory` | 🖥️ | 零部件入库 |
| Inventory | PUT | `/api/inventory/{id}` | 🖥️ | 更新库存 |
| Inventory | GET | `/api/inventory/{id}/transactions` | 🖥️ | 库存出入库动态 |
| History | GET | `/api/history/{assetId}` | 🖥️ 👤 | 资产变更时间线 |
| Search | GET | `/api/search/assets` | 🖥️ 👤 | 全局资产搜索 |

**总计：28 个接口**

---

## 四、更新日志

| 日期 | 变更说明 |
|------|----------|
| 2026-07-29 | 领用待审批接口改为按指定审批人分页返回；信息部员工可审批分配给自己的申请。 |
| 2026-07-20 | 初始版本：4 模块 28 个接口（Auth 4 + Asset 5 + Application 5 + Allocation 5 + Replacement 2 + Repair 3 + Inventory 4 + History 1 + Search 1），含完整请求/响应示例与权限标注 |
