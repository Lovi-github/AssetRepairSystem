# 领用申请指定审批人范围 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让信息部员工能在领用申请页审批指定给自己的待审批申请，并确保所有审批角色都不能查看或处理其他审批人的申请。

**Architecture:** 待审批范围统一为 `status=PENDING AND approver_id=currentUserId`。Repository 提供分页查询，Service 执行角色及指定审批人校验，Controller 返回前端既有表格可读取的 `Page`；前端只扩展审批页签的可见范围。

**Tech Stack:** Java 17、Spring Boot、Spring Data JPA、JUnit 5、Mockito、Vue 3、TypeScript、Pinia、Element Plus。

## Global Constraints

- 保持 API 路径：`GET /api/applications/pending` 与 `PUT /api/applications/{id}/approve`。
- 仅 `DEPT_LEADER`、`IT_ADMIN` 或部门为“信息部”的用户可审批，且必须为记录指定审批人。
- 待审批接口返回 `Page<ApplicationResponse>`，使用 `page`、`size` 参数并按 `createdAt` 倒序。
- 前端未配置自动化测试工具；以 `vue-tsc`、生产构建及登录后手工验证作为前端验证，后端权限规则以 JUnit 覆盖。

---

### Task 1: 后端指定审批人查询和授权

> **用户授权的测试策略：** 本任务先完成生产代码，再补充并运行回归测试；不要求 TDD 红灯阶段。

**Files:**
- Modify: `backend/src/main/java/com/assetrepair/system/application/repository/ApplicationRepository.java`
- Modify: `backend/src/main/java/com/assetrepair/system/application/service/ApplicationService.java`
- Modify: `backend/src/main/java/com/assetrepair/system/application/controller/ApplicationController.java`
- Modify: `backend/src/test/java/com/assetrepair/system/application/service/ApplicationServiceTest.java`
- Modify: `backend/src/test/java/com/assetrepair/system/application/controller/ApplicationControllerTest.java`

**Interfaces:**
- Consumes: `ApplicationStatus.PENDING`、`Pageable`、当前用户 ID。
- Produces: `Page<ApplicationResponse> getPendingByDept(Long userId, Pageable pageable)`；分页 `GET /api/applications/pending` 响应。

- [ ] **Step 1: 写服务层失败测试**

在 `ApplicationServiceTest` 中使用现有 `createEmployee` 创建部门为“信息部”的用户，新增以下测试。它们捕捉的生产错误分别是：查询未按审批人过滤、信息部员工被拒绝审批、非指定审批人越权审批。

```java
@Test
void testGetPendingByDept_ReturnsOnlyApplicationsAssignedToInfoEmployee() {
    User infoEmployee = createEmployee(3L, "信息部");
    Pageable pageable = PageRequest.of(0, 10);
    Application assigned = createApplication(1L, createEmployee(1L, "研发部"),
            ApplicationStatus.PENDING, infoEmployee, null, null);
    when(userRepository.findById(3L)).thenReturn(Optional.of(infoEmployee));
    when(applicationRepository.findByStatusAndApproverId(
            ApplicationStatus.PENDING, 3L, pageable)).thenReturn(new PageImpl<>(List.of(assigned)));

    Page<ApplicationResponse> result = applicationService.getPendingByDept(3L, pageable);

    assertEquals(1, result.getTotalElements());
    assertEquals(1L, result.getContent().get(0).getId());
    verify(applicationRepository).findByStatusAndApproverId(ApplicationStatus.PENDING, 3L, pageable);
}

@Test
void testApprove_InfoEmployeeAssignedAsApprover_Succeeds() {
    User infoEmployee = createEmployee(3L, "信息部");
    Application application = createApplication(1L, createEmployee(1L, "研发部"),
            ApplicationStatus.PENDING, infoEmployee, null, null);
    when(userRepository.findById(3L)).thenReturn(Optional.of(infoEmployee));
    when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
    when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

    ApplicationResponse result = applicationService.approve(1L,
            ApproveRequest.builder().approved(true).comment("同意").build(), 3L);

    assertEquals(ApplicationStatus.EXECUTING, result.getStatus());
    assertEquals(3L, result.getApprover().getId());
}

@Test
void testApprove_WhenCurrentUserIsNotAssignedApprover_ThrowsForbidden() {
    User infoEmployee = createEmployee(3L, "信息部");
    User assignedApprover = createITAdmin(4L);
    Application application = createApplication(1L, createEmployee(1L, "研发部"),
            ApplicationStatus.PENDING, assignedApprover, null, null);
    when(userRepository.findById(3L)).thenReturn(Optional.of(infoEmployee));
    when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

    BusinessException exception = assertThrows(BusinessException.class, () ->
            applicationService.approve(1L, ApproveRequest.builder().approved(true).build(), 3L));

    assertEquals(403, exception.getCode());
    verify(applicationRepository, never()).save(any(Application.class));
}
```

将原有部门领导审批成功、驳回、缺少驳回意见和非待审批状态测试里的申请审批人设为该领导，维持新规则下的原业务场景。

- [ ] **Step 2: 运行失败测试**

Run: `cd backend && .\mvnw.cmd test -Dtest="com.assetrepair.system.application.service.ApplicationServiceTest"`

Expected: FAIL，原因是不存在按审批人查询的方法或新方法签名，或信息部员工仍返回 403；不能因无关编译错误失败。

- [ ] **Step 3: 最小化实现 Repository、Service 和 Controller**

在 Repository 新增：

```java
Page<Application> findByStatusAndApproverId(
        ApplicationStatus status, Long approverId, Pageable pageable);
```

将 Service 待审批方法改为：

```java
public Page<ApplicationResponse> getPendingByDept(Long userId, Pageable pageable) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
    if (!canApproveApplications(user)) {
        return Page.empty(pageable);
    }
    return applicationRepository.findByStatusAndApproverId(
            ApplicationStatus.PENDING, userId, pageable).map(this::toResponse);
}

private boolean canApproveApplications(User user) {
    return user.getRole() == UserRole.DEPT_LEADER
            || user.getRole() == UserRole.IT_ADMIN
            || "信息部".equals(user.getDepartment());
}
```

在 `approve` 用 `canApproveApplications(approver)` 取代原角色判断，并在确认申请为 `PENDING` 后加入：

```java
if (application.getApprover() == null
        || !application.getApprover().getId().equals(approverId)) {
    throw new BusinessException(403, "无权限审批该申请");
}
```

将 Controller 方法改为接收 `page`、`size`，构造 `PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))` 并返回 `ApiResponse<Page<ApplicationResponse>>`。控制器测试 mock 新签名，断言 `$.data.content[0]` 与 `$.data.totalElements`。

- [ ] **Step 4: 运行后端定向测试**

Run: `cd backend && .\mvnw.cmd test -Dtest="com.assetrepair.system.application.service.ApplicationServiceTest,com.assetrepair.system.application.controller.ApplicationControllerTest"`

Expected: PASS；信息部员工能处理自己名下记录，不能处理其他审批人的记录，待审批返回分页对象。

- [ ] **Step 5: 提交后端改动**

```powershell
git add -- backend/src/main/java/com/assetrepair/system/application/repository/ApplicationRepository.java backend/src/main/java/com/assetrepair/system/application/service/ApplicationService.java backend/src/main/java/com/assetrepair/system/application/controller/ApplicationController.java backend/src/test/java/com/assetrepair/system/application/service/ApplicationServiceTest.java backend/src/test/java/com/assetrepair/system/application/controller/ApplicationControllerTest.java
git commit -m "🐛 fix: 限制领用审批人为本人"
```

### Task 2: 前端审批页签对信息部员工可见

**Files:**
- Modify: `frontend/src/stores/user.ts`
- Modify: `frontend/src/views/ApplicationListView.vue`

**Interfaces:**
- Consumes: `userInfo.department`、角色计算属性、Task 1 返回的 `Page<ApplicationResponse>`。
- Produces: `canApproveApplications: ComputedRef<boolean>`。

- [ ] **Step 1: 建立前端类型检查基线**

Run: `cd frontend && npx vue-tsc --noEmit`

Expected: PASS；项目未配置前端单元测试运行器，不新增测试框架。

- [ ] **Step 2: 实现审批入口条件**

在 `frontend/src/stores/user.ts` 增加并导出：

```ts
const isITDepartmentMember = computed(() => userInfo.value?.department === '信息部')
const canApproveApplications = computed(
  () => isDeptLeader.value || isITAdmin.value || isITDepartmentMember.value
)
```

将 `ApplicationListView.vue` 的：

```vue
<el-tab-pane v-if="userStore.isDeptLeader" label="待审批" name="pending">
```

替换为：

```vue
<el-tab-pane v-if="userStore.canApproveApplications" label="待审批" name="pending">
```

不修改 `fetchPendingApplications`，因为 Task 1 会让后端返回它已读取的 `content`、`totalElements` 分页格式。

- [ ] **Step 3: 类型检查、构建和手工验证**

Run: `cd frontend && npx vue-tsc --noEmit && npm run build`

Expected: 两个命令退出码为 0。

以信息部普通员工登录并打开“领用申请”，确认显示“待审批”页签、只出现审批人为该账号的 `PENDING` 记录，点击“通过”或“驳回”后列表刷新。切换另一审批人账号，确认第一账号的记录不出现。

- [ ] **Step 4: 提交前端改动**

```powershell
git add -- frontend/src/stores/user.ts frontend/src/views/ApplicationListView.vue
git commit -m "✨ feat: 信息部员工支持领用审批"
```

### Task 3: 接口文档和最终验证

**Files:**
- Modify: `docs/api.md`
- Verify only: `backend/src/test/java/com/assetrepair/system/application/**`
- Verify only: `frontend/src/stores/user.ts`
- Verify only: `frontend/src/views/ApplicationListView.vue`

**Interfaces:**
- Consumes: Task 1 的分页契约、Task 2 的可审批用户范围。
- Produces: 与代码一致的接口说明和验证证据。

- [ ] **Step 1: 更新 API 权限和分页说明**

将 2.3.3 标题改为“待审批列表（指定审批人）”，列出 `page`、`size` 参数并说明返回分页对象。将说明替换为：

```markdown
> 部门领导、IT 管理员和信息部员工可访问；仅返回 `PENDING` 且审批人是当前登录用户的申请。
```

在 2.3.4 状态变化说明后添加：

```markdown
> 仅申请记录中登记的审批人可执行通过或驳回操作。
```

接口汇总的待审批和审批权限均写为“指定审批人（部门领导 / IT 管理员 / 信息部员工）”。

- [ ] **Step 2: 添加更新日志与文档校验**

在更新日志首行新增：

```markdown
| 2026-07-29 | 领用待审批接口改为按指定审批人分页返回；信息部员工可审批分配给自己的申请。 |
```

Run: `git diff --check -- docs/api.md`

Expected: 退出码 0。

- [ ] **Step 3: 运行完整验证并提交文档**

Run: `cd backend && .\mvnw.cmd test`

Run: `cd frontend && npm run build`

Run: `git diff HEAD --check`

Expected: 三个命令均成功；不提交 `frontend/dist/` 或 `backend/target/`。

```powershell
git add -- docs/api.md
git commit -m "📝 docs: 更新领用审批权限说明"
```
