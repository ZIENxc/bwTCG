<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">实时参赛动态码</div>
      </template>

      <div class="code-toolbar">
        <el-select
          v-model="activityId"
          placeholder="选择进行中的活动"
          filterable
          style="width: 320px"
        >
          <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
        </el-select>
        <el-button type="primary" :loading="loading" :disabled="!activityId" @click="generateCode">
          生成 / 刷新动态码
        </el-button>
      </div>

      <div v-if="codeInfo" class="code-preview">
        <div class="qr-panel">
          <img v-if="codeInfo.qrCodeUrl" :src="codeInfo.qrCodeUrl" alt="动态码" />
          <div v-else class="qr-empty">生成中...</div>
        </div>
        <div class="code-info">
          <div class="info-title">{{ codeInfo.qrContent }}</div>
          <div class="info-sub">让参赛人员使用小程序扫描此二维码，记录本场参赛次数</div>
          <div class="info-expire">
            剩余有效 <text class="countdown">{{ countdown }} 秒</text>
          </div>
          <el-button class="refresh-btn" size="small" @click="generateCode">重新生成</el-button>
        </div>
      </div>

      <el-empty v-else description="请选择活动并生成动态码" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getFinishedActivities, getDynamicCode } from '@/api/match'

const activities = ref<Array<{ id: number; title: string }>>([])
const activityId = ref<number | undefined>(undefined)
const loading = ref(false)
const codeInfo = ref<{
  code: string
  qrContent: string
  qrCodeUrl: string
  expiresAt: number
} | null>(null)
const countdown = ref(0)
let timer: number | undefined

async function loadActivities(): Promise<void> {
  activities.value = await getFinishedActivities()
}

async function generateCode(): Promise<void> {
  if (!activityId.value) return
  loading.value = true
  try {
    codeInfo.value = await getDynamicCode(activityId.value)
    countdown.value = Math.max(0, Math.round((codeInfo.value.expiresAt - Date.now()) / 1000))
    if (timer) clearInterval(timer)
    timer = window.setInterval(() => {
      countdown.value = Math.max(
        0,
        Math.round(((codeInfo.value?.expiresAt || 0) - Date.now()) / 1000)
      )
      if (countdown.value <= 0) {
        if (timer) clearInterval(timer)
      }
    }, 1000)
    ElMessage.success('动态码已生成')
  } finally {
    loading.value = false
  }
}

onMounted(loadActivities)
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped lang="scss">
.code-toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.code-preview {
  display: flex;
  gap: 32px;
  align-items: center;
  margin-top: 28px;
}

.qr-panel {
  width: 260px;
  height: 260px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fff;

  img {
    width: 240px;
    height: 240px;
  }
}

.qr-empty {
  color: #909399;
}

.code-info {
  flex: 1;
}

.info-title {
  font-size: 18px;
  font-weight: 600;
}

.info-sub {
  margin-top: 8px;
  color: $color-text-secondary;
}

.info-expire {
  margin-top: 16px;
  font-size: 14px;
}

.countdown {
  color: #d4380d;
  font-weight: 600;
}

.refresh-btn {
  margin-top: 16px;
}
</style>
