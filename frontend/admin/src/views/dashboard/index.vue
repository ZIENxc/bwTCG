<!--
  数据概览页：统计卡片 + 近 7 天报名/销售趋势
-->
<template>
  <div class="app-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col v-for="card in statCards" :key="card.key" :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="24"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ card.value }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势区 -->
    <el-row :gutter="20" class="mt-16">
      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">近 7 天报名趋势</div>
          </template>
          <div class="trend-list">
            <div v-for="item in enrollmentTrend" :key="item.date" class="trend-item">
              <span class="trend-date">{{ item.date }}</span>
              <div class="trend-bar-wrapper">
                <div
                  class="trend-bar"
                  :style="{ width: barWidth(item.value, maxEnrollment) }"
                ></div>
              </div>
              <span class="trend-value">{{ item.value }}</span>
            </div>
            <el-empty v-if="!enrollmentTrend.length" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">近 7 天销售额（元）</div>
          </template>
          <div class="trend-list">
            <div v-for="item in salesTrend" :key="item.date" class="trend-item">
              <span class="trend-date">{{ item.date }}</span>
              <div class="trend-bar-wrapper">
                <div
                  class="trend-bar sales"
                  :style="{ width: barWidth(item.value, maxSales) }"
                ></div>
              </div>
              <span class="trend-value">{{ formatPrice(item.value) }}</span>
            </div>
            <el-empty v-if="!salesTrend.length" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Calendar, List, Goods, Trophy } from '@element-plus/icons-vue'
import {
  getDashboardStats,
  getEnrollmentTrend,
  getSalesTrend,
  type DashboardStats,
  type TrendPoint
} from '@/api/dashboard'
import { formatPrice } from '@/utils/format'

const stats = ref<DashboardStats | null>(null)
const enrollmentTrend = ref<TrendPoint[]>([])
const salesTrend = ref<TrendPoint[]>([])

// 统计卡片配置
const statCards = computed(() => [
  {
    key: 'todayEnrollments',
    label: '今日报名',
    value: stats.value?.todayEnrollments ?? '-',
    icon: Calendar,
    color: 'rgba(230, 162, 60, 0.2)'
  },
  {
    key: 'pendingShipOrders',
    label: '待发货订单',
    value: stats.value?.pendingShipOrders ?? '-',
    icon: List,
    color: 'rgba(245, 108, 108, 0.2)'
  },
  {
    key: 'weekActivities',
    label: '本周活动',
    value: stats.value?.weekActivities ?? '-',
    icon: Trophy,
    color: 'rgba(103, 194, 58, 0.2)'
  },
  {
    key: 'todaySales',
    label: '今日销售额（元）',
    value: stats.value ? formatPrice(stats.value.todaySales) : '-',
    icon: Goods,
    color: 'rgba(64, 158, 255, 0.2)'
  }
])

const maxEnrollment = computed(() => Math.max(1, ...enrollmentTrend.value.map((i) => i.value)))
const maxSales = computed(() => Math.max(1, ...salesTrend.value.map((i) => i.value)))

// 计算柱状条宽度百分比
function barWidth(value: number, max: number): string {
  return `${Math.round((value / max) * 100)}%`
}

// 拉取概览数据
async function loadData(): Promise<void> {
  try {
    const [s, et, st] = await Promise.all([
      getDashboardStats(),
      getEnrollmentTrend(),
      getSalesTrend()
    ])
    stats.value = s
    enrollmentTrend.value = et
    salesTrend.value = st
  } catch {
    // 接口异常由拦截器统一提示
  }
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.stat-row {
  margin-bottom: 4px;
}

.stat-card {
  .stat-card-body {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: $radius-md;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $color-accent;
    flex-shrink: 0;
  }
}

.trend-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.trend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
}

.trend-date {
  width: 90px;
  color: $color-text-secondary;
  flex-shrink: 0;
}

.trend-bar-wrapper {
  flex: 1;
  height: 18px;
  background-color: $color-bg-hover;
  border-radius: $radius-sm;
  overflow: hidden;
}

.trend-bar {
  height: 100%;
  background: linear-gradient(90deg, $color-accent, $color-accent-hover);
  border-radius: $radius-sm;
  transition: width 0.5s ease;

  &.sales {
    background: linear-gradient(90deg, #409eff, #66b1ff);
  }
}

.trend-value {
  width: 70px;
  text-align: right;
  color: $color-text-primary;
  font-weight: 600;
}
</style>
