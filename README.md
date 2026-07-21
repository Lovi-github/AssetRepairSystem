# 企业资产管理系统 (AssetRepairSystem)

## 项目背景

本系统用于企业内部管理固定资产的全生命周期，包括：

- **资产入库** — 新资产登记、分类、编码
- **员工领用审批** — 资产申领、审批流程
- **资产报修维护** — 故障报修、维修跟踪
- **数据统计** — 资产状态、使用率等报表

## 技术栈

| 层级 | 技术 |
|------|------|
| **后端** | Spring Boot 4.0.7, Java 17, Maven, Spring Data JPA, H2 |
| **前端** | Vue 3, Vite, TypeScript, Element Plus, Vue Router, Pinia, Axios |
| **开发工具** | Git, VS Code |

## 项目结构

```
AssetRepairSystem/
├── frontend/                # Vue 3 前端项目
│   ├── src/
│   │   ├── api/             # API 请求封装 (Axios)
│   │   ├── router/          # Vue Router 路由配置
│   │   ├── stores/          # Pinia 状态管理
│   │   ├── views/           # 页面组件
│   │   ├── components/      # 通用组件
│   │   ├── types/           # TypeScript 类型定义
│   │   └── utils/           # 工具函数
│   └── ...
├── backend/                 # Spring Boot 后端项目
│   ├── src/main/java/com/assetrepair/system/
│   │   ├── config/          # 配置类 (WebMvc, Security 等)
│   │   ├── controller/      # 控制器
│   │   ├── service/         # 业务逻辑
│   │   ├── repository/      # 数据访问层 (JPA)
│   │   ├── entity/          # 实体类
│   │   └── dto/             # 数据传输对象
│   └── ...
└── doc/                     # 项目文档
```

## 文档导航

| 文档 | 说明 |
|------|------|
| [proposal.md](./docs/proposal.md) | **需求文档** — 功能清单、业务规则、用户角色、非功能性需求 |
| [CLAUDE.md](./docs/CLAUDE.md) | **工程规范** — 数据库规范、Git 提交规范、文档索引 |

## 文件存储配置

所有上传的图片和文件统一存放在：

```
D:\Pictures\coding_img\asset_repair_imgs
```

后端通过 `WebMvcConfig` 将此路径映射为 `/files/**` 虚拟路径，前端可直接通过 HTTP 访问上传的文件。

## 开发环境启动

### 后端
```bash
cd backend
./mvnw spring-boot:run
```

访问地址：`http://localhost:8080`
H2 控制台：`http://localhost:8080/h2-console`

### 前端
```bash
cd frontend
npm install
npm run dev
```

访问地址：`http://localhost:5173`

## 环境要求

- **Java** 17+
- **Node.js** 20+
- **Maven** 3.8+ (或使用项目内置的 mvnw)
