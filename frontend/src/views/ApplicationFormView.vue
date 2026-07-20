<template>
  <div class="application-form-view">
    <div class="page-header">
      <h3 class="page-title">提交领用申请</h3>
    </div>

    <div class="form-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="120px"
        label-position="top"
        @submit.prevent
      >
        <el-form-item label="品牌需求" prop="brandRequested">
          <el-input
            v-model="form.brandRequested"
            placeholder="请输入所需品牌，如 Dell、Lenovo"
            maxlength="100"
            show-word-limit
          />
          <div class="form-tip">请填写期望的品牌名称</div>
        </el-form-item>

        <el-form-item label="规格需求" prop="specRequested">
          <el-input
            v-model="form.specRequested"
            type="textarea"
            :rows="4"
            placeholder="请输入详细规格要求，如 CPU、内存、硬盘等配置信息"
            maxlength="500"
            show-word-limit
          />
          <div class="form-tip">请填写具体的配置规格要求，越详细越好</div>
        </el-form-item>

        <el-form-item label="申请理由" prop="reason">
          <el-input
            v-model="form.reason"
            type="textarea"
            :rows="3"
            placeholder="请简要说明申请原因（可选）"
            maxlength="300"
            show-word-limit
          />
        </el-form-item>

        <!-- 审批人选择 — 普通员工选本部门领导，部门领导选IT管理员，信息部成员自动通过 -->
        <el-form-item v-if="!autoApprove" label="审批人" prop="approverId">
          <el-select
            v-model="form.approverId"
            placeholder="请选择审批人"
            style="width: 100%"
            :loading="loadingApprovers"
          >
            <el-option
              v-for="approver in approverOptions"
              :key="approver.id"
              :label="`${approver.realName} (${approver.department})`"
              :value="approver.id"
            />
          </el-select>
          <div class="form-tip">
            普通员工请选择本部门领导审批；部门领导请选择信息部IT管理员审批
          </div>
        </el-form-item>

        <el-form-item v-if="autoApprove">
          <el-alert
            title="信息部成员申请资产无需审批，提交后将自动通过并进入执行状态"
            type="info"
            :closable="false"
            show-icon
          />
        </el-form-item>

        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              提交申请
            </el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { createApplication } from '@/api/application'
import { getActiveUsers } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import type { ApplicationCreateForm } from '@/types/application'
import type { UserInfo } from '@/types/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const loadingApprovers = ref(false)
const approverOptions = ref<UserInfo[]>([])

// IT部门成员（信息部）无需审批，自动通过
const isITDepartment = computed(() => userStore.userInfo?.department === '信息部')
const autoApprove = computed(() => userStore.isITAdmin || isITDepartment.value)

const form = reactive<ApplicationCreateForm>({
  brandRequested: '',
  specRequested: '',
  reason: '',
  approverId: undefined,
})

const formRules = computed<FormRules>(() => {
  const rules: FormRules = {
    brandRequested: [
      { required: true, message: '请输入品牌需求', trigger: 'blur' },
      { max: 100, message: '品牌需求不超过 100 个字符', trigger: 'blur' },
    ],
    specRequested: [
      { required: true, message: '请输入规格需求', trigger: 'blur' },
      { max: 500, message: '规格需求不超过 500 个字符', trigger: 'blur' },
    ],
    reason: [
      { max: 300, message: '申请理由不超过 300 个字符', trigger: 'blur' },
    ],
  }
  // 非信息部成员必须选择审批人
  if (!autoApprove.value) {
    rules.approverId = [
      { required: true, message: '请选择审批人', trigger: ['change', 'blur'] },
    ]
  }
  return rules
})

async function loadApprovers() {
  if (autoApprove.value) return // 信息部成员无需选择审批人
  loadingApprovers.value = true
  try {
    const res = await getActiveUsers()
    const users = res.data || []
    if (userStore.isDeptLeader) {
      // 部门领导只能选择IT管理员作为审批人
      approverOptions.value = users.filter((u: UserInfo) => u.role === 'IT_ADMIN')
    } else {
      // 普通员工只能选择本部门的部门领导
      const userDept = userStore.userInfo?.department
      approverOptions.value = users.filter(
        (u: UserInfo) => u.role === 'DEPT_LEADER' && u.department === userDept
      )
    }
  } catch {
    // Error handled by axios interceptor
  } finally {
    loadingApprovers.value = false
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createApplication({
      brandRequested: form.brandRequested.trim(),
      specRequested: form.specRequested.trim(),
      reason: form.reason.trim(),
      approverId: form.approverId,
    })
    ElMessage.success('申请已提交，等待审批')
    router.push('/applications')
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.push('/applications')
}

onMounted(() => {
  loadApprovers()
})
</script>

<style scoped>
.application-form-view {
  max-width: 720px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.form-card {
  background-color: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  padding: 32px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.4;
}

.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 8px;
}
</style>
