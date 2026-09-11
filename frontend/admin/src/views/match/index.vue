<!--
  战绩录入页：选择活动 + 排名列表录入（前 N 名）
-->
<template>
  <div class="app-container">
    <el-card shadow="never" class="mb-16">
      <template #header>
        <div class="card-header">选择活动</div>
      </template>
      <el-select
        v-model="activityId"
        placeholder="请选择已结束的活动"
        filterable
        style="width: 360px"
        @change="handleActivityChange"
      >
        <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
      </el-select>
    </el-card>

    <el-card v-if="activityId" shadow="never">
      <template #header>
        <div class="card-header">
          <span>排名录入</span>
          <div>
            <el-button :icon="Plus" @click="addRank">添加排名</el-button>
            <el-button type="primary" :loading="submitting" :icon="Check" @click="handleSubmit">
              保存战绩
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="ranks" border>
        <el-table-column label="名次" width="120">
          <template #default="{ row }">
            <el-input-number v-model="row.rank" :min="1" :max="999" :controls="false" />
          </template>
        </el-table-column>
        <el-table-column label="选手昵称" min-width="160">
          <template #default="{ row }">
            <el-input v-model="row.nickname" placeholder="选手昵称" />
          </template>
        </el-table-column>
        <el-table-column label="用户ID" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.userId" :min="0" :controls="false" placeholder="可选" />
          </template>
        </el-table-column>
        <el-table-column label="获得积分" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.points" :min="0" :controls="false" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ $index }">
            <el-button
              type="danger"
              size="small"
              :icon="Delete"
              circle
              @click="removeRank($index)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-empty v-else description="请先选择活动" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete, Check } from '@element-plus/icons-vue'
import { getFinishedActivities, getMatchResult, saveMatchResult, type MatchRank } from '@/api/match'

const activities = ref<Array<{ id: number; title: string }>>([])
const activityId = ref<number | undefined>(undefined)
const ranks = ref<MatchRank[]>([])
const submitting = ref(false)

// 加载已结束活动
async function loadActivities(): Promise<void> {
  activities.value = await getFinishedActivities()
}

// 选择活动后加载已有战绩
async function handleActivityChange(val: number): Promise<void> {
  try {
    const record = await getMatchResult(val)
    ranks.value = record?.ranks?.length ? record.ranks : []
  } catch {
    ranks.value = []
  }
  if (!ranks.value.length) {
    addRank()
  }
}

function addRank(): void {
  ranks.value.push({
    rank: ranks.value.length + 1,
    userId: 0,
    nickname: '',
    points: 0
  })
}

function removeRank(index: number): void {
  ranks.value.splice(index, 1)
}

// 保存战绩
async function handleSubmit(): Promise<void> {
  if (!activityId.value) {
    ElMessage.warning('请选择活动')
    return
  }
  if (!ranks.value.length) {
    ElMessage.warning('请至少添加一条排名')
    return
  }
  // 校验必填项
  const invalid = ranks.value.some((r) => !r.nickname || !r.rank)
  if (invalid) {
    ElMessage.warning('请填写完整名次与昵称')
    return
  }
  submitting.value = true
  try {
    await saveMatchResult({ activityId: activityId.value, ranks: ranks.value })
    ElMessage.success('战绩已保存')
  } finally {
    submitting.value = false
  }
}

onMounted(loadActivities)
</script>
