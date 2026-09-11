<!--
  签到核销页：核销码输入核销 + 报名名单手动核销 + 撤销
-->
<template>
  <div class="app-container">
    <!-- 核销操作区 -->
    <el-card shadow="never" class="mb-16">
      <template #header>
        <div class="card-header">核销签到</div>
      </template>
      <div class="checkin-bar">
        <el-select
          v-model="activityId"
          placeholder="选择活动"
          filterable
          style="width: 280px"
          @change="handleActivityChange"
        >
          <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
        </el-select>
        <el-input
          v-model="checkCode"
          placeholder="请输入/扫描核销码"
          style="width: 280px"
          clearable
          @keyup.enter="handleCheckinByCode"
        />
        <el-button
          type="primary"
          :icon="CircleCheck"
          :disabled="!activityId"
          @click="handleCheckinByCode"
        >
          核销
        </el-button>
        <el-tag
          v-if="lastResult"
          :type="lastResult.success ? 'success' : 'danger'"
          class="result-tag"
        >
          {{ lastResult.message }}
        </el-tag>
      </div>
      <el-alert
        v-if="stats"
        class="stats-alert"
        type="info"
        :closable="false"
        :title="`报名 ${stats.total} 人，已签到 ${stats.checked} 人，签到率 ${stats.checkinRate}%`"
      />
    </el-card>

    <!-- 报名名单 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>报名名单</span>
          <el-select
            v-model="query.status"
            placeholder="全部状态"
            clearable
            style="width: 140px"
            @change="loadData"
          >
            <el-option label="已取消" :value="0" />
            <el-option label="已报名" :value="1" />
            <el-option label="已签到" :value="2" />
          </el-select>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column label="昵称" prop="nickname" min-width="120" />
        <el-table-column label="手机号" prop="phone" width="140" />
        <el-table-column label="核销码" prop="checkCode" width="140" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.enrollmentStatus)">{{
              statusText(row.enrollmentStatus)
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.enrolledAt) }}</template>
        </el-table-column>
        <el-table-column label="签到时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.checkedInAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.enrollmentStatus === EnrollmentStatus.REGISTERED"
              size="small"
              type="primary"
              :disabled="!activityId || row.paymentStatus !== 1"
              @click="handleCheckinById(row as Enrollment)"
              >手动核销</el-button
            >
            <el-button v-else size="small" type="warning" @click="handleRevoke(row as Enrollment)"
              >撤销</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        v-model:page="query.page"
        v-model:size="query.size"
        :total="total"
        @change="loadData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { getActivityList, type Activity } from '@/api/activity'
import {
  getEnrollmentList,
  checkinByCode,
  checkinById,
  revokeCheckin,
  getCheckinStats,
  EnrollmentStatus,
  type Enrollment,
  type EnrollmentQuery,
  type CheckinResult
} from '@/api/checkin'
import { ActivityStatus } from '@/api/activity'
import { formatDateTime } from '@/utils/format'
import Pagination from '@/components/Pagination.vue'

const activities = ref<Activity[]>([])
const activityId = ref<string | undefined>(undefined)
const checkCode = ref('')
const lastResult = ref<CheckinResult | null>(null)
const stats = ref<{
  total: number
  checked: number
  unchecked: number
  checkinRate: number
} | null>(null)

const loading = ref(false)
const tableData = ref<Enrollment[]>([])
const total = ref(0)
const query = reactive<EnrollmentQuery>({ activityId: '', page: 1, size: 10, status: undefined })

// 状态文案与标签类型
const STATUS_TEXT: Record<number, string> = { 0: '已取消', 1: '已报名', 2: '已签到' }
const STATUS_TYPE: Record<number, string> = { 0: 'info', 1: 'info', 2: 'success' }
function statusText(s: number): string {
  return STATUS_TEXT[s] || '未知'
}
function statusType(s: number): 'success' | 'warning' | 'info' | 'danger' {
  return (STATUS_TYPE[s] || 'info') as 'success' | 'warning' | 'info' | 'danger'
}

// 加载进行中/报名中的活动供选择
async function loadActivities(): Promise<void> {
  const res = await getActivityList({ page: 1, size: 100 })
  // 仅展示报名中或进行中的活动
  activities.value = res.records.filter(
    (activity) =>
      activity.status === ActivityStatus.ENROLLING || activity.status === ActivityStatus.ONGOING
  )
}

function handleActivityChange(val: string): void {
  query.activityId = val
  query.page = 1
  loadData()
  loadStats()
}

async function loadData(): Promise<void> {
  if (!activityId.value) return
  loading.value = true
  try {
    const res = await getEnrollmentList({ ...query, activityId: activityId.value })
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function loadStats(): Promise<void> {
  if (!activityId.value) return
  try {
    stats.value = await getCheckinStats(activityId.value)
  } catch {
    stats.value = null
  }
}

// 通过核销码核销
async function handleCheckinByCode(): Promise<void> {
  if (!activityId.value || !checkCode.value) {
    ElMessage.warning('请选择活动并输入核销码')
    return
  }
  try {
    const res = await checkinByCode(activityId.value, checkCode.value.trim())
    lastResult.value = res
    if (res.success) {
      ElMessage.success(res.message)
      checkCode.value = ''
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch {
    // 错误已统一提示
  }
}

// 手动核销单条
async function handleCheckinById(row: Enrollment): Promise<void> {
  try {
    const res = await checkinById(row.id)
    if (res.success) {
      ElMessage.success('核销成功')
      loadData()
      loadStats()
    } else {
      ElMessage.error(res.message)
    }
  } catch {
    // 错误已统一提示
  }
}

// 撤销核销
async function handleRevoke(row: Enrollment): Promise<void> {
  try {
    await ElMessageBox.confirm(`确定撤销「${row.nickname}」的签到记录吗？`, '提示', {
      type: 'warning'
    })
    await revokeCheckin(row.id)
    ElMessage.success('已撤销')
    loadData()
    loadStats()
  } catch {
    // 取消操作
  }
}

onMounted(loadActivities)
</script>

<style scoped lang="scss">
.checkin-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.result-tag {
  margin-left: 8px;
}

.stats-alert {
  margin-top: 12px;
}
</style>
