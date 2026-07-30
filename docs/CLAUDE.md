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
  | 💥     | `feat`     | 新功能    | 新增页面、接口、功能模块     |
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

## 8. 环境问题排查手册（Agent 编码常见坑）

> **目的：** 子 Agent 在编码和测试阶段反复遇到的环境相关问题汇总于此。每遇到一个新问题并解决后，追加到这个章节，避免后续 Agent 重复踩坑。

### 8.1 Spring Boot 4 测试注解包路径变更

Spring Boot 4.0.x 改变了测试注解的包路径，**必须使用新路径**，旧路径在 SB4 中不存在：

| 注解 | ❌ 旧路径 (SB 3.x) | ✅ 新路径 (SB 4.x) |
|------|-------------------|---------------------|
| `@WebMvcTest` | `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest` | `org.springframework.boot.**webmvc**.test.autoconfigure.WebMvcTest` |
| `@DataJpaTest` | `org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest` | `org.springframework.boot.**data.jpa**.test.autoconfigure.DataJpaTest` |

```java
// ✅ 正确导入（后端所有 Controller 测试必须）:
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

// ✅ 正确导入（后端所有 Repository 测试必须）:
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
```

### 8.2 Maven 全量测试 vs 模块测试隔离

**问题：** 运行 `mvn test` 全量测试时，其他模块的测试可能因 Lombok 生成的内部类不一致而失败（如 `@Builder` 生成的 `AssetBuilder` 类在跨模块 ClassLoader 中加载异常），导致整个构建中断。

**解决：** 验证单个模块时，**始终使用模块过滤**：
```bash
# ✅ 推荐 — 只跑当前模块测试
mvn test -f backend -Dtest="com.assetrepair.system.{module}.**"

# ⚠️ 保守 — 先 mvn compile 确认编译通过，再跑模块测试
mvn compile -f backend && mvn test -f backend -Dtest="com.assetrepair.system.{module}.**"

# ❌ 避免 — 全量测试容易因非本模块原因失败
mvn test -f backend
```

### 8.3 TypeScript 6 兼容性

TypeScript 6 中 `baseUrl` 已弃用，`vue-tsc -b` 模式会报错。在 `frontend/tsconfig.app.json` 中已添加：
```json
{
  "compilerOptions": {
    "ignoreDeprecations": "6.0"
  }
}
```
Agent 请勿删除此配置。新增 tsconfig 文件时也需同步添加。

### 8.4 JWT 当前用户获取模式（Controller 标准写法）

项目不使用 `@AuthenticationPrincipal` / `SecurityContextHolder`。所有 Controller 统一通过以下模式获取当前用户：

```java
@RestController
@RequestMapping("/api/xxx")
public class XxxController {

    private final XxxService xxxService;
    private final JwtTokenProvider jwtTokenProvider;

    // 构造函数注入
    public XxxController(XxxService xxxService, JwtTokenProvider jwtTokenProvider) {
        this.xxxService = xxxService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @GetMapping
    public ApiResponse<?> list(@RequestHeader("Authorization") String authorization) {
        // 标准模式：从 Header 提取 token → 解析 userId → 传入 Service
        String token = authorization.substring(7); // 去掉 "Bearer " 前缀
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        // ... 调用 service 方法，传入 userId
    }
}
```

> **关键点：** `authorization.substring(7)` 去掉 "Bearer " 前缀（7 个字符），然后 `jwtTokenProvider.getUserIdFromToken(token)` 返回 Long 类型的 userId。

### 8.5 前端 Axios 响应拦截器解包层级

`frontend/src/api/request.ts` 的响应拦截器行为会影响 API 模块的返回值类型。Agent **在编写前端代码前必须先阅读 `src/api/request.ts`** 确认：

- 当前实现：`response.data` 返回的是 `ApiResponse<T>` 整体对象（含 `code`/`message`/`data`）
- 调用方需要手动取 `res.data` 来获取业务数据
- Store 中 `login()` 需适配 `{ token, user }` 而非 `{ token, userInfo }`（后端 `/api/auth/login` 返回的 `data` 中字段名是 `user`）

```typescript
// ✅ 正确 — 注意后端字段名是 user 不是 userInfo
const responseData = res.data || res
token.value = responseData.token
userInfo.value = responseData.user || responseData.userInfo  // 兼容两种格式
```

### 8.6 H2 测试数据库与 MySQL 枚举差异

H2 不支持 MySQL 原生 `ENUM` 类型，但 JPA `@Enumerated(EnumType.STRING)` 会在两种数据库中都映射为 VARCHAR，对测试透明。

- ✅ 在 Entity 中始终使用 `@Enumerated(EnumType.STRING)` + `@Column(length = ...)`
- ⚠️ 直接在 SQL 中写 `enum('A','B','C')` 的 DDL 在 H2 中会失败，使用 JPA `ddl-auto: update` 自动建表即可避免此问题

### 8.7 跨模块实体依赖 — 先占位后完善

新开发的模块可能依赖尚未创建的实体（如 AssetService 需要 ChangeHistory、ReplacementService 需要 InventoryItem）。处理方法：

1. **先检查目标实体是否已存在**（Glob 搜索 `**/entity/{EntityName}.java`）
2. **若不存在**：在依赖模块中先创建一个**最小化实体**（只含基本字段 + @ManyToOne 关联），并创建对应的 Repository
3. **若存在**：直接 import 使用

```java
// 最小化占位实体示例（在依赖模块的 entity/ 包下）:
@Entity
@Table(name = "change_history")
@Data @NoArgsConstructor
public class ChangeHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, length = 20)
    private ChangeType changeType;
    
    @Column(name = "change_content", nullable = false, length = 1000)
    private String changeContent;
    
    @ManyToOne @JoinColumn(name = "operator_id", nullable = false)
    private User operator;
    
    @Column(name = "operation_time", nullable = false)
    private LocalDateTime operationTime;
}
```

### 8.8 前端构建 vs 类型检查 — 分阶段验证

在全部视图页面完成之前，`npm run build` 会因懒加载路由引用的视图文件不存在而失败：

```bash
# ✅ Phase 中期验证 — 仅类型检查（不触发文件解析）
cd frontend && npx vue-tsc --noEmit

# ⚠️ 全部视图完成后再跑 — 会检查所有 import 的文件是否存在
cd frontend && npm run build
```

> Agent 验证前端产出时，只需保证 `vue-tsc --noEmit` 零错误即可。`npm run build` 在全部 14 个视图完成后再统一验证。

### 8.9 CORS 跨域配置（SecurityConfig 必须项）

前端 (localhost:5173/5174) → 后端 (localhost:8080) 属跨域请求，**SecurityConfig 必须配置 CORS**，否则浏览器拦截所有请求：

```java
// SecurityConfig.java — 添加 CorsConfigurationSource Bean + .cors() 配置
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:5174"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}

// filterChain 中添加: .cors(cors -> cors.configurationSource(corsConfigurationSource()))
```

### 8.10 Hibernate 7.x 兼容性 (MySQL)

Spring Boot 4.0.7 捆绑 Hibernate 7.1.8，与旧版有两处不兼容：

| 问题 | 旧值 | 新值 |
|------|------|------|
| JDBC 编码 | `characterEncoding=utf8mb4` | `characterEncoding=UTF-8` |
| Dialect 类 | `org.hibernate.dialect.MySQL8Dialect` | `org.hibernate.dialect.MySQLDialect` |

`MySQL8Dialect` 在 Hibernate 7.x 中已移除，使用通用 `MySQLDialect` 即可自动检测版本。

### 8.11 验证后端是否启动

```bash
# 检查端口是否被监听
netstat -ano | grep ":8080" | grep "LISTENING"

# curl 测试（403=正常启动且有安全拦截，000=未启动）
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/actuator
```
