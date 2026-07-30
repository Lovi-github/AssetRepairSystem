# 仓库贡献指南

## 项目结构与模块组织

本项目是前后端分离的资产全生命周期管理系统。`frontend/` 为 Vue 3、TypeScript、Vite 前端：接口封装放在 `src/api/`，页面放在 `src/views/`，通用组件放在 `src/components/`，Pinia 状态放在 `src/stores/`，领域类型放在 `src/types/`。`backend/` 为 Java 17 Spring Boot 后端。每个业务功能均在 `com.assetrepair.system.<feature>` 下按 `controller`、`service`、`repository`、`entity`、`dto` 分层；测试目录需镜像该包结构，位于 `backend/src/test/java/`。需求、接口/数据库设计与 SQL 迁移脚本统一维护在 `docs/`，SQL 文件放在 `docs/sql/`。

## 构建、测试与本地开发命令

- `cd frontend && npm install && npm run dev`：启动 Vite，地址为 `http://localhost:5173`。
- `cd frontend && npm run build`：执行 `vue-tsc` 类型检查并构建至 `dist/`。
- `cd frontend && npx vue-tsc --noEmit`：前端开发过程中的优先校验方式。
- `cd backend && .\\mvnw.cmd spring-boot:run`：在 PowerShell/Windows 启动 8080 端口后端服务。
- `cd backend && .\\mvnw.cmd test`：运行后端测试；修改单个功能时优先执行定向测试，例如 `.\\mvnw.cmd test -Dtest="com.assetrepair.system.asset.**"`。

## 代码风格与命名约定

新增代码前先遵循相邻代码的既有模式。Java 使用四空格缩进、类名 PascalCase、成员 camelCase 和构造函数注入；DTO 使用 `AssetCreateRequest` 一类后缀，接口错误统一使用 `ApiResponse`/`BusinessException`。JPA 枚举必须使用 `@Enumerated(EnumType.STRING)`。Vue 组件和页面文件使用 PascalCase（如 `AssetTable.vue`、`AssetListView.vue`），TypeScript 变量和函数使用 camelCase。调用接口前先阅读 `frontend/src/api/request.ts`：调用方接收到的是 `ApiResponse` 包装对象，通常通过 `res.data` 获取业务数据。

## 测试与文档

后端使用 JUnit、Mockito、Spring MVC 测试与 H2 驱动的 JPA 测试。测试类命名为 `*Test`，重点覆盖权限、参数校验、服务层业务规则和 Repository 查询。Spring Boot 4 的测试注解应使用 `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` 和 `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`。接口或表结构变更时，必须同步更新 `docs/api.md` 或 `docs/database-design.md`，并追加带日期的更新日志。新增可执行迁移脚本命名为 `docs/sql/YYYYMMDD_description.sql`。

## 提交与拉取请求

提交格式为 `<emoji> <type>: <简短说明>`，例如 `🐛 fix: 修复审批可见范围` 或 `✨ feat: 新增资产导出`；每次提交只聚焦一个主题。PR 应说明面向用户的改动、已执行测试、关联 Issue/任务、文档或迁移影响；涉及前端视觉变更时附截图。禁止提交凭据、本地 `.env` 配置、生成的 `dist/`、`target/` 或上传文件。
