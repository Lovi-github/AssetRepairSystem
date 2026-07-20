<template>
  <div v-loading="pageLoading" class="repair-form-view">
    <el-alert
      title="维修记录提交后不可修改或删除，请仔细核对信息。"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 20px"
    />

    <el-card>
      <template #header>
        <span class="form-title">新增维修记录</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
        class="repair-form"
      >
        <el-form-item label="资产" prop="assetId">
          <el-select
            v-model="form.assetId"
            filterable
            remote
            reserve-keyword
            placeholder="搜索资产编号或名称"
            :remote-method="remoteSearchAsset"
            :loading="assetLoading"
            style="width: 100%"
          >
            <el-option
              v-for="item in assetOptions"
              :key="item.id"
              :label="`${item.assetCode} - ${item.brand} ${item.model}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="故障描述" prop="faultDescription">
          <el-input
            v-model="form.faultDescription"
            type="textarea"
            :rows="3"
            placeholder="请详细描述故障现象"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="维修内容" prop="repairContent">
          <el-input
            v-model="form.repairContent"
            type="textarea"
            :rows="3"
            placeholder="请填写维修处理内容"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="更换部件" prop="replacedParts">
          <el-input
            v-model="form.replacedParts"
            placeholder="如更换了部件请填写，未更换留空"
            maxlength="200"
          />
        </el-form-item>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="维修人" prop="repairPerson">
              <el-input
                v-model="form.repairPerson"
                placeholder="请输入维修人员姓名"
                maxlength="50"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="维修日期" prop="repairDate">
              <el-date-picker
                v-model="form.repairDate"
                type="date"
                placeholder="选择维修日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="维修结果" prop="repairResult">
          <el-select v-model="form.repairResult" placeholder="请选择维修结果" style="width: 100%">
            <el-option label="已修复" value="已修复" />
            <el-option label="部分修复" value="部分修复" />
            <el-option label="无法修复" value="无法修复" />
            <el-option label="已报废处理" value="已报废处理" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              提交维修记录
            </el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createRepair } from '@/api/repair'
import { searchAssets } from '@/api/search'
import type { RepairCreateForm } from '@/types/repair'
import type { FormInstance, FormRules } from 'element-plus'

interface AssetOption {
  id: number
  assetCode: string
  brand: string
  model: string
}

const router = useRouter()

const formRef = ref<FormInstance>()
const pageLoading = ref(false)
const submitting = ref(false)
const assetLoading = ref(false)
const assetOptions = ref<AssetOption[]>([])

const form = reactive<RepairCreateForm>({
  assetId: undefined as unknown as number,
  faultDescription: '',
  repairContent: '',
  replacedParts: '',
  repairPerson: '',
  repairDate: '',
  repairResult: '',
})

const rules: FormRules = {
  assetId: [
    { required: true, message: '请选择资产', trigger: 'change' },
  ],
  faultDescription: [
    { required: true, message: '请输入故障描述', trigger: 'blur' },
    { max: 500, message: '故障描述不超过 500 字符', trigger: 'blur' },
  ],
  repairContent: [
    { required: true, message: '请输入维修内容', trigger: 'blur' },
    { max: 500, message: '维修内容不超过 500 字符', trigger: 'blur' },
  ],
  repairPerson: [
    { required: true, message: '请输入维修人', trigger: 'blur' },
    { max: 50, message: '维修人不超过 50 字符', trigger: 'blur' },
  ],
  repairDate: [
    { required: true, message: '请选择维修日期', trigger: 'change' },
  ],
  repairResult: [
    { required: true, message: '请选择维修结果', trigger: 'change' },
  ],
}

async function remoteSearchAsset(query: string) {
  if (!query) {
    assetOptions.value = []
    return
  }
  assetLoading.value = true
  try {
    const res = await searchAssets({ page: 0, size: 20, keyword: query })
    const pageData = res.data as { content: AssetOption[] }
    assetOptions.value = pageData.content || []
  } catch {
    assetOptions.value = []
  } finally {
    assetLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createRepair(form)
    ElMessage.success('维修记录提交成功')
    router.push('/repairs')
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.back()
}

onMounted(() => {
  remoteSearchAsset('')
})
</script>

<style scoped>
.repair-form-view {
  max-width: 800px;
  margin: 0 auto;
}

.form-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.repair-form {
  margin-top: 8px;
}

.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 8px;
}
</style>
