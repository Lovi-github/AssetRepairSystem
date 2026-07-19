# 后端任务列表 (Backend Tasks)

> 版本：v1.0
> 生成日期：2026-07-20
> 依据文档：[proposal.md](../proposal.md)、[high-level-design.md](../high-level-design.md)、[api.md](../api.md)、[database-design.md](../database-design.md)

---

## 任务概览

| 阶段 | 模块 | 任务数 | 接口数 | 优先级 |
|------|------|--------|--------|--------|
| P0 | 项目基础 | 7 | — | P0（所有模块前置） |
| P1 | 公共组件 | 5 | — | P0（所有模块前置） |
| P2 | Auth 用户认证 | 7 | 4 | P0 |
| P3 | Asset 固定资产台账 | 7 | 5 | P0（核心） |
| P4 | Application 领用审批 | 6 | 5 | P1 |
| P5 | Allocation 发放归还 | 6 | 5 | P1 |
| P6 | Replacement 部件替换 | 5 | 2 | P1 |
| P7 | Repair 维修记录 | 5 | 3 | P1 |
| P8 | Inventory 零部件库存 | 5 | 4 | P1 |
| P9 | History 变更记录 | 5 | 1 | P1 |
| P10 | Search 检索查询 | 3 | 1 | P1 |
| P11 | 定时任务 | 2 | — | P2 |
| P12 | 测试 | 3 | — | P2 |

> **总计：66 个任务，28 个 API 接口**

---

## P0 项目基础

### B-001 初始化 Spring Boot 项目

- **描述：** 使用 Maven 创建 Spring Boot 4.0.x 项目，配置 `pom.xml`
- **产出：** `backend/pom.xml`、`backend/src/main/java/com/assetrepair/system/AssetRepairApplication.java`
- **关联：** —
- **状态：** ⬜ 待开始

### B-002 配置依赖

- **描述：** 在 `pom.xml` 中添加所有依赖：Spring Data JPA、MySQL Connector、H2 (test)、Validation、Lombok、Actuator、Spring Security / JWT
- **产出：** `pom.xml` 依赖块
- **关联：** B-001
- **状态：** ⬜ 待开始

### B-003 配置 application.yml

- **描述：** 配置 MySQL 数据源 (`asset_repair_db`)、JPA (`ddl-auto: update`)、文件上传大小限制 (20MB)、server 端口、静态资源映射
- **产出：** `backend/src/main/resources/application.yml`
- **关联：** B-001
- **状态：** ⬜ 待开始

### B-004 配置 application-test.yml

- **描述：** 配置 H2 内存数据库用于单元测试
- **产出：** `backend/src/test/resources/application-test.yml`
- **关联：** B-003
- **状态：** ⬜ 待开始

### B-005 创建包结构

- **描述：** 按模块创建完整包结构：`config/`、`common/`、`auth/`、`asset/`、`application/`、`allocation/`、`replacement/`、`repair/`、`inventory/`、`history/`、`search/`，每个业务模块含 `controller/`、`service/`、`repository/`、`entity/`、`dto/` 子包
- **产出：** 完整目录树
- **关联：** B-001
- **状态：** ⬜ 待开始

### B-006 配置 WebMvc

- **描述：** 实现 `WebMvcConfig`：CORS 跨域配置（允许 `localhost:5173`）、静态资源映射（`/files/**` → `D:/Pictures/coding_img/asset_repair_imgs/`）
- **产出：** `backend/.../config/WebMvcConfig.java`
- **关联：** B-005
- **状态：** ⬜ 待开始

### B-007 配置安全

- **描述：** 实现 `SecurityConfig`：配置 JWT 过滤器链、放行 `/api/auth/register` 和 `/api/auth/login`、其余接口需认证
- **产出：** `backend/.../config/SecurityConfig.java`、`JwtTokenProvider.java`、`JwtAuthenticationFilter.java`
- **关联：** B-005
- **状态：** ⬜ 待开始

---

## P1 公共组件

### B-008 统一响应体 ApiResponse

- **描述：** 创建 `ApiResponse<T>` 泛型类，包含 `code`、`message`、`data` 三个字段；提供静态工厂方法 `success()`、`error()`
- **产出：** `backend/.../common/ApiResponse.java`
- **关联：** —
- **状态：** ⬜ 待开始

### B-009 业务异常类

- **描述：** 创建 `BusinessException`（含 `code` 字段），用于业务逻辑中抛出可预见的异常（如"资产已有关联记录不可删除"）
- **产出：** `backend/.../common/BusinessException.java`
- **关联：** B-008
- **状态：** ⬜ 待开始

### B-010 全局异常处理器

- **描述：** 创建 `GlobalExceptionHandler`（`@RestControllerAdvice`）：拦截 `BusinessException`（返回对应 code）、`MethodArgumentNotValidException`（返回 400 + 校验失败字段）、`Exception`（兜底 500）
- **产出：** `backend/.../common/GlobalExceptionHandler.java`
- **关联：** B-008、B-009
- **状态：** ⬜ 待开始

### B-011 枚举类

- **描述：** 创建所有枚举类：`UserRole`（EMPLOYEE/DEPT_LEADER/IT_ADMIN）、`UserStatus`（ACTIVE/RESIGNED）、`AssetType`（DESKTOP/LAPTOP/MONITOR/KEYBOARD/MOUSE）、`AssetStatus`（IN_STOCK/ASSIGNED/PENDING_RECLAIM/SCRAPPED）、`SignStatus`（SIGNED/UNSIGNED）、`ApplicationStatus`（PENDING/EXECUTING/COMPLETED/REJECTED）、`AllocationType`（ASSIGN/RETURN/RECLAIM）、`DisposalType`（SCRAPPED/RECYCLED）、`ComponentType`（KEYBOARD/MOUSE/MEMORY/DISK/MOTHERBOARD/CPU/GPU/OTHER）、`InventorySource`（PURCHASED/RECYCLED）、`ChangeType`（STOCK_IN/ASSIGN/RETURN/REPLACEMENT/REPAIR/SCRAPPED/INFO_UPDATE）
- **产出：** 各枚举类文件，位于对应模块 `entity/` 或 `enums/` 包下
- **关联：** —
- **状态：** ⬜ 待开始

### B-012 工具类

- **描述：** 创建常用工具类：`DateUtils`（日期格式化/解析）、`AssetCodeGenerator`（资产编号生成：`{类型前缀}-{年月}-{三位序号}`，如 `PC-202607-001`）
- **产出：** `backend/.../common/util/DateUtils.java`、`AssetCodeGenerator.java`
- **关联：** —
- **状态：** ⬜ 待开始

---

## P2 Auth 用户认证

### B-013 创建 User 实体

- **描述：** 创建 `User` 实体，映射 `sys_user` 表：`id`、`username`、`password`、`realName`、`role`、`department`、`email`、`phone`、`status`、`createdAt`、`updatedAt`；使用 `@PrePersist`/`@PreUpdate` 自动填充审计字段
- **产出：** `backend/.../auth/entity/User.java`
- **关联：** B-011
- **状态：** ⬜ 待开始

### B-014 创建 UserRepository

- **描述：** 创建 `UserRepository` 继承 `JpaRepository<User, Long>`：`findByUsername(String username)`、`existsByUsername(String username)`、`findByDepartment(String department)`
- **产出：** `backend/.../auth/repository/UserRepository.java`
- **关联：** B-013
- **状态：** ⬜ 待开始

### B-015 创建 Auth DTOs

- **描述：** 创建请求/响应 DTO：`RegisterRequest`（含 `@NotBlank` 校验）、`LoginRequest`、`LoginResponse`（含 token + user 信息）、`UserInfo`（不含密码）
- **产出：** `backend/.../auth/dto/RegisterRequest.java`、`LoginRequest.java`、`LoginResponse.java`、`UserInfo.java`
- **关联：** B-013
- **状态：** ⬜ 待开始

### B-016 实现 AuthService

- **描述：** 实现业务逻辑：
  - `register(RegisterRequest)`: 校验 username 唯一、BCrypt 加密密码、role 只能为 EMPLOYEE 或 DEPT_LEADER
  - `login(LoginRequest)`: 校验账号密码、生成 JWT Token
  - `getCurrentUser(Long userId)`: 返回当前用户信息
  - `resign(Long userId)`: 将用户状态设为 RESIGNED、将其名下 ASSIGNED 状态的资产标记为 PENDING_RECLAIM、生成变更记录、返回回收资产数量
- **产出：** `backend/.../auth/service/AuthService.java`
- **关联：** B-014、B-015、B-007
- **状态：** ⬜ 待开始

### B-017 实现 AuthController

- **描述：** 实现 4 个 API 端点：
  - `POST /api/auth/register` (🔓)
  - `POST /api/auth/login` (🔓)
  - `GET /api/auth/me` (🔒)
  - `POST /api/auth/resign` (🔒)
- **产出：** `backend/.../auth/controller/AuthController.java`
- **关联：** B-016
- **状态：** ⬜ 待开始

### B-018 实现 JWT Token 工具

- **描述：** 实现 `JwtTokenProvider`：`generateToken(User)`、`validateToken(String)`、`getUserIdFromToken(String)`；配置 Token 有效期、密钥
- **产出：** `backend/.../config/JwtTokenProvider.java`
- **关联：** B-007
- **状态：** ⬜ 待开始

### B-019 实现认证拦截器

- **描述：** 实现 `JwtAuthenticationFilter`（`OncePerRequestFilter`）：从 Header 提取 Bearer Token、校验有效性、将 userId 存入 SecurityContext
- **产出：** `backend/.../config/JwtAuthenticationFilter.java`
- **关联：** B-018
- **状态：** ⬜ 待开始

---

## P3 Asset 固定资产台账（核心）

### B-020 创建 Asset 实体

- **描述：** 创建 `Asset` 实体，映射 `asset` 表：含所有台账字段（`assetCode`、`assetType`、`brand`、`model`、`specCpu`、`specMemory`、`specDisk`、`specMotherboard`、`specGpu`、`department`、`currentUser`(ManyToOne)、`status`、`signStatus`、`signImage`、`registeredBy`(ManyToOne) 等）；`@PrePersist` 自动填充审计字段
- **产出：** `backend/.../asset/entity/Asset.java`
- **关联：** B-011
- **状态：** ⬜ 待开始

### B-021 创建 AssetRepository

- **描述：** 创建 `AssetRepository` 继承 `JpaRepository<Asset, Long>` + `JpaSpecificationExecutor<Asset>`：
  - `findByAssetCode(String)` → `Optional<Asset>`
  - `findByCurrentUserId(Long userId)` → `List<Asset>`
  - `findByStatus(String status)` → `List<Asset>`
  - `countByAssetCodePrefix(String prefix)` → `long`
- **产出：** `backend/.../asset/repository/AssetRepository.java`
- **关联：** B-020
- **状态：** ⬜ 待开始

### B-022 创建 Asset DTOs

- **描述：** 创建 DTO：
  - `AssetCreateRequest`（含 `@NotBlank`/`@NotNull` 校验，不含 `assetCode`——后端自动生成）
  - `AssetUpdateRequest`
  - `AssetListResponse`（列表项精简字段）
  - `AssetDetailResponse`（详情全部字段 + `currentUser` 对象 + `registeredBy` 对象 + 关联 `repairRecords` 和 `changeHistories`）
- **产出：** `backend/.../asset/dto/AssetCreateRequest.java`、`AssetUpdateRequest.java`、`AssetListResponse.java`、`AssetDetailResponse.java`
- **关联：** B-020
- **状态：** ⬜ 待开始

### B-023 实现 AssetCodeGenerator

- **描述：** 资产编号自动生成逻辑：格式 `{类型前缀}-{年月}-{三位序号}`，如 `PC-202607-001`。类型前缀映射：DESKTOP→PC、LAPTOP→NB、MONITOR→MT、KEYBOARD→KB、MOUSE→MS。序号按类型独立递增，每次入库时查询 `countByAssetCodePrefix` 计算下一序号。
- **产出：** `backend/.../common/util/AssetCodeGenerator.java`
- **关联：** B-012、B-021
- **状态：** ⬜ 待开始

### B-024 实现 AssetService

- **描述：** 实现核心业务逻辑：
  - `list(keyword, assetType, status, department, warrantyExpiring, pageable)`: 多条件 Specification 动态查询 + 分页；权限过滤（普通员工仅返回 `currentUserId` 为自己的资产）
  - `getById(Long id)`: 详情查询，含关联的 `repairRecords`、`changeHistories`；权限校验
  - `create(AssetCreateRequest)`: 生成 `assetCode`、自动填充 `registeredBy` 和 `registeredDate`、初始状态 `IN_STOCK`、生成变更记录（类型 `STOCK_IN`）
  - `update(Long id, AssetUpdateRequest)`: 逐字段对比新旧值、生成变更记录（类型 `INFO_UPDATE`）
  - `delete(Long id)`: 校验是否有关联的领用/维修/替换记录，有则拒绝删除（返回 "该资产有关联记录，无法删除"）
- **产出：** `backend/.../asset/service/AssetService.java`
- **关联：** B-021、B-022、B-023
- **状态：** ⬜ 待开始

### B-025 实现 AssetController

- **描述：** 实现 5 个 API 端点：
  - `GET /api/assets` (🖥️ 👤) — 列表搜索 + 分页
  - `GET /api/assets/{id}` (🖥️ 👤) — 资产详情
  - `POST /api/assets` (🖥️) — 新增资产
  - `PUT /api/assets/{id}` (🖥️) — 编辑资产
  - `DELETE /api/assets/{id}` (🖥️) — 删除资产
- **产出：** `backend/.../asset/controller/AssetController.java`
- **关联：** B-024
- **状态：** ⬜ 待开始

### B-026 实现资产数据权限隔离

- **描述：** 在 AssetService 的 `list` 和 `getById` 方法中，根据当前登录用户角色过滤结果：IT_ADMIN 可查看全部资产；EMPLOYEE / DEPT_LEADER 仅能查看 `currentUserId == 自己` 的资产
- **产出：** AssetService 中的权限过滤逻辑
- **关联：** B-024
- **状态：** ⬜ 待开始

---

## P4 Application 领用申请与审批

### B-027 创建 Application 实体

- **描述：** 创建 `Application` 实体，映射 `application` 表：`id`、`applicant`(ManyToOne→User)、`brandRequested`、`specRequested`、`reason`、`status`、`approver`(ManyToOne→User)、`approveComment`、`approveDate`、`itHandler`(ManyToOne→User)、`executeDate`、`resultedAsset`(ManyToOne→Asset)、`createdAt`、`updatedAt`
- **产出：** `backend/.../application/entity/Application.java`
- **关联：** B-013、B-020
- **状态：** ⬜ 待开始

### B-028 创建 ApplicationRepository

- **描述：** 创建 `ApplicationRepository`：
  - `findByApplicantId(Long applicantId, Pageable)` → `Page<Application>`
  - `findByStatusAndApplicant_Department(String status, String department)` → 部门领导查看本部门待审批
  - `findByStatus(String status)` → 按状态查询
- **产出：** `backend/.../application/repository/ApplicationRepository.java`
- **关联：** B-027
- **状态：** ⬜ 待开始

### B-029 创建 Application DTOs

- **描述：** 创建 DTO：
  - `ApplicationCreateRequest`（`brandRequested`、`specRequested`、`reason`）
  - `ApproveRequest`（`approved` boolean、`comment`）
  - `ExecuteRequest`（`assetId` Long）
  - `ApplicationResponse`（完整申请信息 + 关联用户名和资产编号）
- **产出：** `backend/.../application/dto/ApplicationCreateRequest.java`、`ApproveRequest.java`、`ExecuteRequest.java`、`ApplicationResponse.java`
- **关联：** B-027
- **状态：** ⬜ 待开始

### B-030 实现 ApplicationService

- **描述：** 实现审批流业务逻辑：
  - `create(ApplicationCreateRequest)`: 提交申请、初始状态 `PENDING`、自动生成变更记录
  - `getMyApplications(Long userId, status, pageable)`: 查自己的申请列表
  - `getPendingByDept(Long leaderId)`: 查本部门员工的待审批申请（权限：仅部门领导可调用）
  - `approve(Long id, ApproveRequest)`: 状态校验（仅 `PENDING` 可审批）→ 通过→`EXECUTING`；驳回→`REJECTED`（驳回时 `comment` 必填）；记录审批人/审批时间；生成变更记录
  - `execute(Long id, ExecuteRequest)`: 状态校验（仅 `EXECUTING` 可执行）→ 关联资产 → `COMPLETED`；生成变更记录
- **产出：** `backend/.../application/service/ApplicationService.java`
- **关联：** B-028、B-029
- **状态：** ⬜ 待开始

### B-031 实现 ApplicationController

- **描述：** 实现 5 个 API 端点：
  - `POST /api/applications` (👤 👔) — 提交申请
  - `GET /api/applications/my` (👤 👔) — 我的申请列表
  - `GET /api/applications/pending` (👔) — 待审批列表
  - `PUT /api/applications/{id}/approve` (👔) — 审批
  - `PUT /api/applications/{id}/execute` (🖥️) — IT 执行完成
- **产出：** `backend/.../application/controller/ApplicationController.java`
- **关联：** B-030
- **状态：** ⬜ 待开始

### B-032 实现审批状态流转校验

- **描述：** 在 ApplicationService 中实现严格的状态机：`PENDING` → `EXECUTING` / `REJECTED`（审批）；`EXECUTING` → `COMPLETED`（执行）；`REJECTED` / `COMPLETED` 为终态不可操作；执行中不可撤回（需 IT 人员操作）
- **产出：** ApplicationService 中状态流转逻辑
- **关联：** B-030
- **状态：** ⬜ 待开始

---

## P5 Allocation 发放与归还管理

### B-033 创建 AllocationRecord 实体

- **描述：** 创建 `AllocationRecord` 实体，映射 `allocation_record` 表：`id`、`asset`(ManyToOne→Asset)、`user`(ManyToOne→User)、`type`、`operationDate`、`signImage`、`handler`(ManyToOne→User)、`remark`、`createdAt`
- **产出：** `backend/.../allocation/entity/AllocationRecord.java`
- **关联：** B-013、B-020
- **状态：** ⬜ 待开始

### B-034 创建 AllocationRecordRepository

- **描述：** 创建 `AllocationRecordRepository`：
  - `findByAssetId(Long assetId)` → `List<AllocationRecord>`（按 `operationDate` 倒序）
  - `findByType(String type)` → `List<AllocationRecord>`
- **产出：** `backend/.../allocation/repository/AllocationRecordRepository.java`
- **关联：** B-033
- **状态：** ⬜ 待开始

### B-035 创建 Allocation DTOs

- **描述：** 创建 DTO：
  - `AssignRequest`（`assetId`、`userId`、`assignDate`、`signImage`）
  - `ReturnRequest`（`assetId`、`returnDate`、`remark`）
  - `AllocationResponse`
- **产出：** `backend/.../allocation/dto/AssignRequest.java`、`ReturnRequest.java`、`AllocationResponse.java`
- **关联：** B-033
- **状态：** ⬜ 待开始

### B-036 实现 AllocationService

- **描述：** 实现发放归还业务逻辑：
  - `assign(AssignRequest)`: 校验资产状态为 `IN_STOCK` → 资产状态变为 `ASSIGNED`、签字状态 `SIGNED`、记录签字照片 → 创建分配记录（type=`ASSIGN`）→ 生成变更记录
  - `returnAsset(ReturnRequest)`: 校验资产状态为 `ASSIGNED` → 资产状态变为 `IN_STOCK`、签字状态清空 → 创建分配记录（type=`RETURN`）→ 生成变更记录
  - `getPendingReclaims()`: 查询所有 `PENDING_RECLAIM` 状态的资产 → 返回待回收列表
  - `confirmReclaim(Long assetId)`: 资产 `PENDING_RECLAIM` → `IN_STOCK` → 创建分配记录（type=`RECLAIM`）→ 生成变更记录
  - `getHistory(Long assetId)`: 返回该资产的所有分配记录
- **产出：** `backend/.../allocation/service/AllocationService.java`
- **关联：** B-034、B-035
- **状态：** ⬜ 待开始

### B-037 实现 AllocationController

- **描述：** 实现 5 个 API 端点：
  - `POST /api/allocations/assign` (🖥️) — 资产发放
  - `POST /api/allocations/return` (🖥️) — 资产归还
  - `GET /api/allocations/pending` (🖥️) — 待回收列表
  - `PUT /api/allocations/{id}/confirm-reclaim` (🖥️) — 确认回收
  - `GET /api/allocations/history/{assetId}` (🖥️) — 分配历史
- **产出：** `backend/.../allocation/controller/AllocationController.java`
- **关联：** B-036
- **状态：** ⬜ 待开始

### B-038 实现签字照片上传

- **描述：** 在 AllocationController 或独立 FileController 中实现文件上传接口：限制大小 20MB、仅允许图片类型（jpg/png/gif）、存储至 `D:/Pictures/coding_img/asset_repair_imgs/signatures/`、返回访问路径
- **产出：** `backend/.../controller/FileController.java`（或集成在 AllocationController）
- **关联：** B-006
- **状态：** ⬜ 待开始

---

## P6 Replacement 部件替换

### B-039 创建 ReplacementRecord 实体

- **描述：** 创建 `ReplacementRecord` 实体，映射 `replacement_record` 表：`id`、`asset`(ManyToOne→Asset)、`oldComponent`、`newComponent`、`disposal`、`inventoryItem`(ManyToOne→InventoryItem, nullable)、`operator`(ManyToOne→User)、`operationTime`、`remark`、`createdAt`
- **产出：** `backend/.../replacement/entity/ReplacementRecord.java`
- **关联：** B-013、B-020
- **状态：** ⬜ 待开始

### B-040 创建 ReplacementRecordRepository

- **描述：** 创建 `ReplacementRecordRepository`：
  - `findByAssetIdOrderByOperationTimeDesc(Long assetId)` → `List<ReplacementRecord>`
- **产出：** `backend/.../replacement/repository/ReplacementRecordRepository.java`
- **关联：** B-039
- **状态：** ⬜ 待开始

### B-041 创建 Replacement DTOs

- **描述：** 创建 DTO：
  - `ReplacementCreateRequest`（`assetId`、`oldComponent`、`newComponent`、`disposal`、`remark`）
  - `ReplacementResponse`
- **产出：** `backend/.../replacement/dto/ReplacementCreateRequest.java`、`ReplacementResponse.java`
- **关联：** B-039
- **状态：** ⬜ 待开始

### B-042 实现 ReplacementService

- **描述：** 实现部件替换业务逻辑：
  - `create(ReplacementCreateRequest)`:
    1. 解析 `oldComponent`/`newComponent`，识别部件类型
    2. 更新 `asset` 表对应规格字段（如替换内存→更新 `specMemory`）
    3. 若 `disposal=RECYCLED`，自动在 `inventory_item` 新增一条（`source=RECYCLED`、`sourceAssetId=当前资产ID`、`quantity=1`）
    4. 创建替换记录
    5. 生成变更记录（类型 `REPLACEMENT`）
  - `getByAssetId(Long assetId)`: 返回资产的所有替换历史
- **产出：** `backend/.../replacement/service/ReplacementService.java`
- **关联：** B-040、B-041
- **状态：** ⬜ 待开始

### B-043 实现 ReplacementController

- **描述：** 实现 2 个 API 端点：
  - `POST /api/replacements` (🖥️) — 执行部件替换
  - `GET /api/replacements/{assetId}` (🖥️) — 资产替换历史
- **产出：** `backend/.../replacement/controller/ReplacementController.java`
- **关联：** B-042
- **状态：** ⬜ 待开始

---

## P7 Repair 维修记录

### B-044 创建 RepairRecord 实体

- **描述：** 创建 `RepairRecord` 实体，映射 `repair_record` 表：`id`、`asset`(ManyToOne→Asset)、`faultDescription`、`repairContent`、`replacedParts`、`repairPerson`、`repairDate`、`repairResult`、`createdAt`。**注意：** 此表为只追加（append-only），无 `updatedAt` 字段，JPA 层面不提供 update/delete 方法
- **产出：** `backend/.../repair/entity/RepairRecord.java`
- **关联：** B-020
- **状态：** ⬜ 待开始

### B-045 创建 RepairRecordRepository

- **描述：** 创建 `RepairRecordRepository`（仅提供查询和插入，不暴露 delete）：
  - `findByAssetIdOrderByRepairDateDesc(Long assetId)` → `List<RepairRecord>`
  - `findAll(Specification, Pageable)` → `Page<RepairRecord>`（用于维修记录列表分页搜索）
- **产出：** `backend/.../repair/repository/RepairRecordRepository.java`
- **关联：** B-044
- **状态：** ⬜ 待开始

### B-046 创建 Repair DTOs

- **描述：** 创建 DTO：
  - `RepairCreateRequest`（`assetId`、`faultDescription`、`repairContent`、`replacedParts`、`repairPerson`、`repairDate`、`repairResult`）
  - `RepairResponse`（只读，不含更新方法）
- **产出：** `backend/.../repair/dto/RepairCreateRequest.java`、`RepairResponse.java`
- **关联：** B-044
- **状态：** ⬜ 待开始

### B-047 实现 RepairService

- **描述：** 实现维修记录业务逻辑：
  - `create(RepairCreateRequest)`: 创建维修记录 + 生成变更记录（类型 `REPAIR`）
  - `list(assetCode, repairPerson, dateRange, pageable)`: 多条件分页查询
  - `getByAssetId(Long assetId)`: 某资产的维修历史；普通员工可查看自己名下资产
  - **不可修改、不可删除**（业务保证）
- **产出：** `backend/.../repair/service/RepairService.java`
- **关联：** B-045、B-046
- **状态：** ⬜ 待开始

### B-048 实现 RepairController

- **描述：** 实现 3 个 API 端点：
  - `POST /api/repairs` (🖥️) — 创建维修记录
  - `GET /api/repairs/list` (🖥️) — 维修记录列表（支持筛选分页）
  - `GET /api/repairs/{assetId}` (🖥️ 👤) — 某资产的维修历史
- **产出：** `backend/.../repair/controller/RepairController.java`
- **关联：** B-047
- **状态：** ⬜ 待开始

---

## P8 Inventory 零部件库存

### B-049 创建 InventoryItem 实体

- **描述：** 创建 `InventoryItem` 实体，映射 `inventory_item` 表：`id`、`componentType`、`brand`、`model`、`spec`、`quantity`、`source`、`sourceAsset`(ManyToOne→Asset, nullable)、`registeredBy`(ManyToOne→User)、`remark`、`createdAt`、`updatedAt`
- **产出：** `backend/.../inventory/entity/InventoryItem.java`
- **关联：** B-013、B-020
- **状态：** ⬜ 待开始

### B-050 创建 InventoryItemRepository

- **描述：** 创建 `InventoryItemRepository`：
  - `findByComponentType(String componentType)` → `List<InventoryItem>`
  - `findBySource(String source)` → `List<InventoryItem>`
  - `findByBrandContainingOrModelContainingOrSpecContaining(String brand, String model, String spec)` → 模糊匹配
- **产出：** `backend/.../inventory/repository/InventoryItemRepository.java`
- **关联：** B-049
- **状态：** ⬜ 待开始

### B-051 创建 Inventory DTOs

- **描述：** 创建 DTO：
  - `InventoryCreateRequest`（`componentType`、`brand`、`model`、`spec`、`quantity`、`source`、`remark`）
  - `InventoryUpdateRequest`（可修改数量、规格等）
  - `InventoryResponse`
- **产出：** `backend/.../inventory/dto/InventoryCreateRequest.java`、`InventoryUpdateRequest.java`、`InventoryResponse.java`
- **关联：** B-049
- **状态：** ⬜ 待开始

### B-052 实现 InventoryService

- **描述：** 实现零部件库存业务逻辑：
  - `list(componentType, keyword, source, pageable)`: 模糊搜索 + 分页
  - `create(InventoryCreateRequest)`: 新购入零部件入库
  - `update(Long id, InventoryUpdateRequest)`: 更新库存数量和规格
  - `getTransactions(Long id)`: 查询该库存项的创建信息和所有扣减关联（关联的 replacement 记录）
  - `deductInventory(componentType, spec)`: 替换资产时自动扣减库存（内部方法，被 ReplacementService 调用）
  - `addRecycledItem(componentType, brand, model, spec, sourceAssetId)`: 回收旧件入库（内部方法）
- **产出：** `backend/.../inventory/service/InventoryService.java`
- **关联：** B-050、B-051
- **状态：** ⬜ 待开始

### B-053 实现 InventoryController

- **描述：** 实现 4 个 API 端点：
  - `GET /api/inventory` (🖥️) — 库存列表
  - `POST /api/inventory` (🖥️) — 零部件入库
  - `PUT /api/inventory/{id}` (🖥️) — 更新库存
  - `GET /api/inventory/{id}/transactions` (🖥️) — 库存出入库动态
- **产出：** `backend/.../inventory/controller/InventoryController.java`
- **关联：** B-052
- **状态：** ⬜ 待开始

---

## P9 History 变更记录

### B-054 创建 ChangeHistory 实体

- **描述：** 创建 `ChangeHistory` 实体，映射 `change_history` 表：`id`、`asset`(ManyToOne→Asset)、`changeType`、`changeContent`、`operator`(ManyToOne→User)、`operationTime`。**注意：** 此表为只追加（append-only），通过 AOP 自动生成，不可手动创建/修改/删除
- **产出：** `backend/.../history/entity/ChangeHistory.java`
- **关联：** B-013、B-020
- **状态：** ⬜ 待开始

### B-055 创建 ChangeHistoryRepository

- **描述：** 创建 `ChangeHistoryRepository`（只读，不提供 delete）：
  - `findByAssetIdOrderByOperationTimeDesc(Long assetId)` → `List<ChangeHistory>`
- **产出：** `backend/.../history/repository/ChangeHistoryRepository.java`
- **关联：** B-054
- **状态：** ⬜ 待开始

### B-056 实现 @LogChange 注解

- **描述：** 创建自定义注解 `@LogChange`：属性 `changeType()`（ChangeType 枚举）、`content()`（SpEL 表达式，支持方法参数引用）
- **产出：** `backend/.../history/annotation/LogChange.java`
- **关联：** B-054
- **状态：** ⬜ 待开始

### B-057 实现 HistoryAspect（AOP 切面）

- **描述：** 创建 `HistoryAspect`（`@Aspect`）：拦截所有标注 `@LogChange` 的 Service 方法，解析 SpEL 表达式获取 `changeContent`，自动填充 `assetId`、`operatorId`、`operationTime`，写入 `change_history` 表
- **产出：** `backend/.../history/aspect/HistoryAspect.java`
- **关联：** B-055、B-056
- **状态：** ⬜ 待开始

### B-058 实现 HistoryController

- **描述：** 实现 1 个 API 端点：
  - `GET /api/history/{assetId}` (🖥️ 👤) — 资产变更时间线（按 `operationTime` 倒序）
- **产出：** `backend/.../history/controller/HistoryController.java`、`backend/.../history/service/HistoryService.java`
- **关联：** B-055
- **状态：** ⬜ 待开始

---

## P10 Search 检索查询

### B-059 实现 SearchService

- **描述：** 实现多维度模糊搜索（基于 JPA Specification 动态查询）：
  - `searchAssets(keyword, minWarranty, registeredStart, registeredEnd, pageable)`:
    - `keyword` 模糊匹配：`assetCode`、`brand`、`model`、`specCpu`、`specMemory`、`specDisk`、`currentUser.realName`、`department`
    - 权限过滤：普通员工仅返回自己名下资产
    - 日期范围过滤：`warrantyEndDate >= minWarranty`、`registeredDate` 在范围内
    - 分页排序
- **产出：** `backend/.../search/service/SearchService.java`
- **关联：** B-021
- **状态：** ⬜ 待开始

### B-060 实现 SearchController

- **描述：** 实现 1 个 API 端点：
  - `GET /api/search/assets` (🖥️ 👤) — 全局资产搜索
- **产出：** `backend/.../search/controller/SearchController.java`
- **关联：** B-059
- **状态：** ⬜ 待开始

### B-061 实现 Specification 动态查询构建器

- **描述：** 创建 `AssetSpecification` 工具类：封装所有动态查询条件拼接逻辑（模糊匹配、精确筛选、日期范围），使 SearchService 和 AssetService 可复用
- **产出：** `backend/.../asset/repository/AssetSpecification.java`
- **关联：** B-021、B-059
- **状态：** ⬜ 待开始

---

## P11 定时任务

### B-062 实现长期出差自动回收定时任务

- **描述：** 使用 `@Scheduled` 实现定时任务（如每天凌晨 2:00 执行）：扫描 `assign_date` 距今超过 **365 天** 的 `ASSIGNED` 状态资产 → 自动标记为 `PENDING_RECLAIM` → 生成变更记录。启用 `@EnableScheduling`
- **产出：** `backend/.../config/SchedulingConfig.java`、`backend/.../task/AssetReclaimScheduler.java`
- **关联：** B-020
- **状态：** ⬜ 待开始

### B-063 实现保修到期提醒（可选增强）

- **描述：** 定时扫描 `warrantyEndDate` 在 30 天内的资产，记录日志或推送提醒（本期可简化为日志输出）
- **产出：** `backend/.../task/WarrantyExpiryScheduler.java`
- **关联：** B-020
- **状态：** ⬜ 待开始

---

## P12 测试

### B-064 编写 Service 层单元测试

- **描述：** 为核心 Service（AuthService、AssetService、ApplicationService、AllocationService）编写单元测试：Mock Repository，验证业务逻辑（状态流转、权限过滤、边界条件）；使用 H2 内存数据库
- **产出：** `backend/src/test/java/.../service/*Test.java`
- **关联：** B-016、B-024、B-030、B-036
- **状态：** ⬜ 待开始

### B-065 编写 Controller 层集成测试

- **描述：** 为主要 Controller 编写集成测试（`@SpringBootTest` + `@AutoConfigureMockMvc`）：测试请求参数校验、响应体结构、权限拦截
- **产出：** `backend/src/test/java/.../controller/*Test.java`
- **关联：** B-017、B-025、B-031、B-037
- **状态：** ⬜ 待开始

### B-066 编写 Repository 层数据测试

- **描述：** 验证自定义查询方法（`@Query`、Specification）的正确性；使用 `@DataJpaTest` + H2
- **产出：** `backend/src/test/java/.../repository/*Test.java`
- **关联：** B-014、B-021、B-028
- **状态：** ⬜ 待开始

---

## 任务依赖关系

```
P0 项目基础 (B-001~B-007)
  ├─→ P1 公共组件 (B-008~B-012)
  │     ├─→ P2 Auth (B-013~B-019) ────── 所有模块前置（提供认证和用户上下文）
  │     │     ├─→ P3 Asset (B-020~B-026)
  │     │     │     ├─→ P4 Application (B-027~B-032)
  │     │     │     ├─→ P5 Allocation (B-033~B-038)
  │     │     │     ├─→ P6 Replacement (B-039~B-043) ─→ P8 Inventory (B-049~B-053)
  │     │     │     ├─→ P7 Repair (B-044~B-048)
  │     │     │     ├─→ P9 History (B-054~B-058)
  │     │     │     └─→ P10 Search (B-059~B-061)
  │     │     └─→ P11 定时任务 (B-062~B-063)
  │     └─→ P12 测试 (B-064~B-066) ── 依赖所有业务模块
```

## 更新日志

| 日期 | 变更说明 |
|------|----------|
| 2026-07-20 | 初始版本：12 个阶段 66 个任务，覆盖 9 个后端模块 + 公共组件 + 定时任务 + 测试 |
