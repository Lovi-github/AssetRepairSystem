<template>
  <div v-loading="pageLoading" class="asset-form-view">
    <el-card>
      <template #header>
        <span class="form-title">{{ isEditMode ? '编辑资产' : '新增资产' }}</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
        class="asset-form"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="资产类型" prop="assetType">
              <el-select v-model="form.assetType" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="opt in assetTypeOptions"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" placeholder="请输入品牌" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="form.model" placeholder="请输入型号" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产日期">
              <el-date-picker
                v-model="form.productionDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="保修截止">
              <el-date-picker
                v-model="form.warrantyEndDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门">
              <el-input v-model="form.department" placeholder="请输入部门" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">规格信息</el-divider>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="CPU">
              <el-input v-model="form.specCpu" placeholder="如: Intel i5-12400" maxlength="200" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="内存">
              <el-input v-model="form.specMemory" placeholder="如: 16GB DDR4" maxlength="200" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="硬盘">
              <el-input v-model="form.specDisk" placeholder="如: 512GB SSD" maxlength="200" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主板">
              <el-input v-model="form.specMotherboard" placeholder="主板型号" maxlength="200" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="显卡">
              <el-input v-model="form.specGpu" placeholder="显卡型号" maxlength="200" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAsset, updateAsset, getAssetDetail } from '@/api/asset'
import type { AssetForm } from '@/types/asset'
import type { FormInstance, FormRules } from 'element-plus'
import { assetTypeLabel } from '@/utils/format'

const router = useRouter()
const route = useRoute()

const isEditMode = computed(() => !!route.params.id)
const assetId = computed(() => route.params.id as string | undefined)

const formRef = ref<FormInstance>()
const pageLoading = ref(false)
const submitting = ref(false)

const initialForm: AssetForm = {
  assetType: '' as any,
  brand: '',
  model: '',
  productionDate: undefined,
  warrantyEndDate: undefined,
  specCpu: '',
  specMemory: '',
  specDisk: '',
  specMotherboard: '',
  specGpu: '',
  department: '',
  remark: '',
}

const form = reactive<AssetForm>({ ...initialForm })

const rules: FormRules = {
  assetType: [
    { required: true, message: '请选择资产类型', trigger: 'change' },
  ],
  brand: [
    { required: true, message: '请输入品牌', trigger: 'blur' },
    { max: 100, message: '品牌不超过 100 字符', trigger: 'blur' },
  ],
  model: [
    { required: true, message: '请输入型号', trigger: 'blur' },
    { max: 100, message: '型号不超过 100 字符', trigger: 'blur' },
  ],
}

const assetTypeOptions = ['DESKTOP', 'LAPTOP', 'MONITOR', 'KEYBOARD', 'MOUSE'].map((t) => ({
  value: t,
  label: assetTypeLabel(t),
}))

async function loadAssetForEdit() {
  if (!isEditMode.value || !assetId.value) return

  pageLoading.value = true
  try {
    const res = await getAssetDetail(Number(assetId.value))
    const detail = res.data as any
    // Map detail to form fields
    form.assetType = detail.assetType || ''
    form.brand = detail.brand || ''
    form.model = detail.model || ''
    form.productionDate = detail.productionDate || undefined
    form.warrantyEndDate = detail.warrantyEndDate || undefined
    form.specCpu = detail.specCpu || ''
    form.specMemory = detail.specMemory || ''
    form.specDisk = detail.specDisk || ''
    form.specMotherboard = detail.specMotherboard || ''
    form.specGpu = detail.specGpu || ''
    form.department = detail.department || ''
    form.remark = detail.remark || ''
  } catch {
    ElMessage.error('加载资产信息失败')
  } finally {
    pageLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEditMode.value && assetId.value) {
      await updateAsset(Number(assetId.value), form)
      ElMessage.success('资产更新成功')
      router.push(`/assets/${assetId.value}`)
    } else {
      const res = await createAsset(form)
      const newId = (res.data as any)?.id || (res.data as any)
      ElMessage.success('资产创建成功')
      if (newId) {
        router.push(`/assets/${newId}`)
      } else {
        router.push('/assets')
      }
    }
  } catch {
    // Error handled by axios interceptor
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  if (isEditMode.value && assetId.value) {
    router.push(`/assets/${assetId.value}`)
  } else {
    router.back()
  }
}

onMounted(() => {
  loadAssetForEdit()
})
</script>

<style scoped>
.asset-form-view {
  max-width: 960px;
  margin: 0 auto;
}

.form-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.asset-form {
  margin-top: 8px;
}

.el-divider {
  margin: 16px 0;
}

.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 8px;
}
</style>
