<!--
  图片上传组件：基于腾讯云 COS，支持单图/多图上传与预览
-->
<template>
  <div class="upload-component">
    <el-upload
      :action="''"
      :file-list="fileList"
      :list-type="listType"
      :limit="limit"
      :multiple="multiple"
      :before-upload="beforeUpload"
      :http-request="handleUpload"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      accept="image/*"
    >
      <template #default>
        <el-icon class="upload-icon"><Plus /></el-icon>
      </template>

      <template #tip>
        <div v-if="tip" class="upload-tip">{{ tip }}</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { UploadFile, UploadRequestOptions, UploadUserFile } from 'element-plus'
import { getCosCredential } from '@/api/settings'

/** Upload 组件 Props */
const props = withDefaults(
  defineProps<{
    /** 绑定的图片地址（单图） */
    modelValue?: string | string[]
    /** 最大上传数 */
    limit?: number
    /** 是否多图 */
    multiple?: boolean
    /** 文件列表展示类型 */
    listType?: 'picture-card' | 'picture' | 'text'
    /** 单文件最大体积（MB） */
    maxSize?: number
    /** 提示文字 */
    tip?: string
  }>(),
  {
    modelValue: () => [],
    limit: 1,
    multiple: false,
    listType: 'picture-card',
    maxSize: 5,
    tip: ''
  }
)

/** 组件 Emits */
const emit = defineEmits<{
  (e: 'update:modelValue', value: string | string[]): void
}>()

const fileList = ref<UploadUserFile[]>([])

// 同步外部 modelValue 到内部 fileList
watch(
  () => props.modelValue,
  (val) => {
    const urls = Array.isArray(val) ? val : val ? [val] : []
    const current = fileList.value.map((f) => f.url).filter(Boolean)
    // 仅在地址变化时重建列表，避免上传中重复渲染
    if (JSON.stringify(urls) !== JSON.stringify(current)) {
      fileList.value = urls.map((url) => ({ name: url.split('/').pop() || 'image', url }))
    }
  },
  { immediate: true }
)

// 上传前校验：类型与体积
function beforeUpload(file: File): boolean {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  const isLtMax = file.size / 1024 / 1024 < props.maxSize
  if (!isLtMax) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

// 超出数量限制
function handleExceed(): void {
  ElMessage.warning(`最多只能上传 ${props.limit} 张图片`)
}

/**
 * 自定义上传：通过腾讯云 COS SDK 上传
 * 此处使用后端下发的临时凭证直传 COS
 */
async function handleUpload(options: UploadRequestOptions): Promise<void> {
  const { file } = options
  try {
    const credential = await getCosCredential()
    // 动态引入 COS SDK，按需加载
    const Cos = (await import('cos-js-sdk-v5')).default
    const cos = new Cos({
      getAuthorization: (_options, callback) => {
        callback({
          TmpSecretId: credential.tmpSecretId,
          TmpSecretKey: credential.tmpSecretKey,
          SecurityToken: credential.sessionToken,
          ExpiredTime: credential.expiredTime
        })
      }
    })

    const bucket = import.meta.env.VITE_COS_BUCKET
    const region = import.meta.env.VITE_COS_REGION
    // 生成唯一对象键
    const key = `merchant/${Date.now()}_${file.name}`

    cos.putObject(
      {
        Bucket: bucket,
        Region: region,
        Key: key,
        Body: file
      },
      (err, data) => {
        if (err) {
          ElMessage.error('上传失败，请重试')
          return
        }
        // 拼接访问 URL
        const url = `https://${data.Location}`
        emitUrl(url)
      }
    )
  } catch (e) {
    ElMessage.error('获取上传凭证失败')
  }
}

// 将上传成功的 URL 同步给父组件
function emitUrl(url: string): void {
  if (props.multiple || props.limit > 1) {
    const arr = Array.isArray(props.modelValue) ? [...props.modelValue] : []
    arr.push(url)
    emit('update:modelValue', arr)
  } else {
    emit('update:modelValue', url)
  }
}

// 删除图片
function handleRemove(file: UploadFile): void {
  if (props.multiple || props.limit > 1) {
    const arr = Array.isArray(props.modelValue) ? [...props.modelValue] : []
    const idx = arr.indexOf(file.url || '')
    if (idx > -1) {
      arr.splice(idx, 1)
      emit('update:modelValue', arr)
    }
  } else {
    emit('update:modelValue', '')
  }
}
</script>

<style scoped lang="scss">
.upload-component {
  :deep(.el-upload-list--picture-card) {
    .el-upload-list__item {
      background-color: $color-bg-hover;
      border-color: $color-border;
    }
  }

  :deep(.el-upload--picture-card) {
    background-color: $color-bg-hover;
    border-color: $color-border;
    color: $color-text-secondary;

    &:hover {
      border-color: $color-accent;
      color: $color-accent;
    }
  }
}

.upload-icon {
  font-size: 28px;
}

.upload-tip {
  font-size: 12px;
  color: $color-text-secondary;
  margin-top: 6px;
}
</style>
