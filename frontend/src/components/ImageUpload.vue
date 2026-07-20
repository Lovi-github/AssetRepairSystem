<template>
  <div class="image-upload">
    <el-upload
      ref="uploadRef"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="handleUpload"
      accept=".jpg,.jpeg,.png,.gif"
    >
      <template #default>
        <div class="upload-trigger">
          <img
            v-if="modelValue"
            :src="fullImageUrl"
            class="preview-img"
            @click.stop="previewVisible = true"
          />
          <div v-else class="upload-placeholder">
            <el-icon :size="24"><Plus /></el-icon>
            <span>上传图片</span>
          </div>
        </div>
      </template>
    </el-upload>
    <div v-if="modelValue" class="upload-actions">
      <el-button size="small" text type="primary" @click="previewVisible = true">预览</el-button>
      <el-button size="small" text type="danger" @click="handleRemove">删除</el-button>
    </div>
    <el-image-viewer
      v-if="previewVisible"
      :url-list="[fullImageUrl]"
      hide-on-click-modal
      @close="previewVisible = false"
    />
    <p v-if="errorText" class="upload-error">{{ errorText }}</p>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const props = defineProps<{
  modelValue: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const uploadRef = ref()
const previewVisible = ref(false)
const errorText = ref('')

const fullImageUrl = computed(() => {
  if (!props.modelValue) return ''
  if (props.modelValue.startsWith('http')) return props.modelValue
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return `${baseUrl}${props.modelValue}`
})

const maxSize = 20 * 1024 * 1024 // 20MB

function beforeUpload(file: File): boolean {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('仅支持 JPG/PNG/GIF 格式')
    return false
  }
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过 20MB')
    return false
  }
  errorText.value = ''
  return true
}

async function handleUpload(options: { file: File }): Promise<void> {
  try {
    const formData = new FormData()
    formData.append('file', options.file)
    const res = await request.post('/api/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    const uploadedUrl = (res as any).data?.url || (res as any).data || ''
    if (uploadedUrl) {
      emit('update:modelValue', uploadedUrl)
      ElMessage.success('上传成功')
    } else {
      errorText.value = '上传返回数据异常'
    }
  } catch {
    errorText.value = '上传失败，请重试'
  }
}

function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

.upload-trigger {
  display: inline-block;
  cursor: pointer;
}

.preview-img {
  max-width: 200px;
  max-height: 150px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  object-fit: contain;
  background: #fafafa;
}

.preview-img:hover {
  border-color: #409eff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 200px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  background-color: #fafafa;
  color: #909399;
  font-size: 13px;
  gap: 8px;
  transition: border-color 0.2s;
}

.upload-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}

.upload-actions {
  margin-top: 4px;
  display: flex;
  gap: 8px;
}

.upload-error {
  margin: 4px 0 0;
  font-size: 12px;
  color: #f56c6c;
}
</style>
