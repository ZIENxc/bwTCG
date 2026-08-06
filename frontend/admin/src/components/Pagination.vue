<!--
  通用分页组件：封装 el-pagination，统一暗色主题与回调
-->
<template>
  <div class="pagination-wrapper">
    <el-pagination
      v-model:current-page="innerPage"
      v-model:page-size="innerSize"
      :page-sizes="pageSizes"
      :total="total"
      :background="background"
      :layout="layout"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

/** 分页组件 Props 定义 */
const props = withDefaults(
  defineProps<{
    /** 当前页码 */
    page: number
    /** 每页条数 */
    size: number
    /** 总条数 */
    total: number
    /** 可选每页条数 */
    pageSizes?: number[]
    /** 是否显示背景 */
    background?: boolean
    /** 布局结构 */
    layout?: string
  }>(),
  {
    pageSizes: () => [10, 20, 50, 100],
    background: true,
    layout: 'total, sizes, prev, pager, next, jumper'
  }
)

/** 组件 Emits */
const emit = defineEmits<{
  (e: 'update:page', value: number): void
  (e: 'update:size', value: number): void
  (e: 'change', value: { page: number; size: number }): void
}>()

// 双向绑定页码
const innerPage = computed({
  get: () => props.page,
  set: (val: number) => emit('update:page', val)
})

// 双向绑定每页条数
const innerSize = computed({
  get: () => props.size,
  set: (val: number) => emit('update:size', val)
})

// 每页条数变化时回到第一页并触发查询
function handleSizeChange(size: number): void {
  emit('update:page', 1)
  emit('change', { page: 1, size })
}

function handleCurrentChange(page: number): void {
  emit('change', { page, size: props.size })
}
</script>

<style scoped lang="scss">
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
