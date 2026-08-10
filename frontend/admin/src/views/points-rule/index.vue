<!--
  积分规则配置页：列表展示 + 行内编辑 + 启用/禁用
-->
<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>积分规则配置</span>
          <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="rules" border stripe>
        <el-table-column label="规则名称" prop="name" min-width="140" />
        <el-table-column label="规则类型" width="140">
          <template #default="{ row }">{{ typeText(row.type) }}</template>
        </el-table-column>
        <el-table-column label="获得积分" width="140" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.points"
              :min="0"
              :controls="false"
              size="small"
              @change="handleSave(row as PointsRule)"
            />
          </template>
        </el-table-column>
        <el-table-column label="每日上限" width="140" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.dailyLimit"
              :min="0"
              :controls="false"
              size="small"
              :disabled="!row.dailyLimit && row.dailyLimit !== 0"
              @change="handleSave(row as PointsRule)"
            />
          </template>
        </el-table-column>
        <el-table-column label="说明" prop="description" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              @change="handleToggle(row as PointsRule)"
            />
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.updatedAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getPointsRules, updatePointsRule, togglePointsRule, type PointsRule } from '@/api/points'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const rules = ref<PointsRule[]>([])

// 规则类型文案
const TYPE_TEXT: Record<string, string> = {
  sign_in: '每日签到',
  activity_join: '参与活动',
  activity_win: '活动获奖',
  consume: '消费积分',
  checkin: '核销签到'
}
function typeText(type: string): string {
  return TYPE_TEXT[type] || type
}

async function loadData(): Promise<void> {
  loading.value = true
  try {
    rules.value = await getPointsRules()
  } finally {
    loading.value = false
  }
}

// 保存单条规则（积分或上限变更）
async function handleSave(row: PointsRule): Promise<void> {
  try {
    await updatePointsRule(row.id, {
      type: row.type,
      name: row.name,
      description: row.description,
      points: row.points,
      dailyLimit: row.dailyLimit,
      enabled: row.enabled
    })
    ElMessage.success('已更新')
  } catch {
    loadData()
  }
}

// 启用/禁用切换
async function handleToggle(row: PointsRule): Promise<void> {
  try {
    await togglePointsRule(row.id, row.enabled)
    ElMessage.success(row.enabled ? '已启用' : '已禁用')
  } catch {
    row.enabled = !row.enabled
  }
}

onMounted(loadData)
</script>
