<template>
  <el-dialog
    :model-value="visible"
    :title="`审批申请 #${application?.id}`"
    width="520px"
    :close-on-click-modal="false"
    destroy-on-close
    @close="handleClose"
  >
    <div v-if="application" class="approve-dialog">
      <!-- 申请摘要 -->
      <div class="summary-section">
        <h4 class="summary-title">申请信息</h4>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="申请人" :span="2">
            {{ application.applicant.realName }}
          </el-descriptions-item>
          <el-descriptions-item label="部门" :span="2">
            {{ application.applicant.department }}
          </el-descriptions-item>
          <el-descriptions-item label="品牌需求">
            {{ application.brandRequested }}
          </el-descriptions-item>
          <el-descriptions-item label="规格需求">
            {{ application.specRequested }}
          </el-descriptions-item>
          <el-descriptions-item label="申请理由" :span="2">
            {{ application.reason || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="申请时间" :span="2">
            {{ application.createdAt }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 审批操作 -->
      <div class="approve-section">
        <h4 class="summary-title">审批意见</h4>
        <el-radio-group v-model="approved" class="approve-radio-group">
          <el-radio :value="true" border>通过</el-radio>
          <el-radio :value="false" border>驳回</el-radio>
        </el-radio-group>

        <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="80px"
          class="approve-form"
        >
          <el-form-item label="审批意见" prop="comment">
            <el-input
              v-model="form.comment"
              type="textarea"
              :rows="3"
              :placeholder="approved ? '可选填写审批意见' : '请填写驳回原因（必填）'"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        确认提交
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { ApplicationItem } from '@/types/application'
import { approveApplication } from '@/api/application'

const props = defineProps<{
  visible: boolean
  application: ApplicationItem | null
  initialApproved: boolean
}>()

const emit = defineEmits<{
  close: []
  approved: []
}>()

const formRef = ref<FormInstance>()
const submitting = ref(false)
const approved = ref(true)
const form = ref({ comment: '' })

const formRules: FormRules = {
  comment: [
    {
      validator: (_rule: unknown, value: string, callback: (error?: Error) => void) => {
        if (!approved.value && !value.trim()) {
          callback(new Error('驳回时审批意见为必填'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

watch(
  () => props.visible,
  (val) => {
    if (val) {
      approved.value = props.initialApproved
      form.value.comment = ''
      formRef.value?.clearValidate()
    }
  },
)

watch(approved, () => {
  formRef.value?.clearValidate('comment')
})

function handleClose() {
  emit('close')
}

async function handleSubmit() {
  if (!props.application) return

  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await approveApplication(props.application.id, {
      approved: approved.value,
      comment: form.value.comment || undefined,
    })
    ElMessage.success(approved.value ? '申请已通过' : '申请已驳回')
    emit('approved')
    emit('close')
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.approve-dialog {
  padding: 0 4px;
}

.summary-section {
  margin-bottom: 20px;
}

.summary-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-left: 8px;
  border-left: 3px solid #409eff;
}

.approve-section {
  margin-bottom: 8px;
}

.approve-radio-group {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.approve-form {
  margin-top: 12px;
}
</style>
