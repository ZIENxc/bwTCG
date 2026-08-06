<!--
  商品规格编辑器：动态增删规格行（名称/值/价格/库存/SKU）
-->
<template>
  <div class="spec-editor">
    <div class="spec-header">
      <span class="spec-title">商品规格</span>
      <el-button type="primary" size="small" :icon="Plus" @click="addSpec">添加规格</el-button>
    </div>

    <el-table :data="specs" border class="spec-table">
      <el-table-column label="规格名称" min-width="120">
        <template #default="{ row, $index }">
          <el-input v-model="row.name" placeholder="如：版本" @input="emitChange" />
        </template>
      </el-table-column>

      <el-table-column label="规格值" min-width="120">
        <template #default="{ row }">
          <el-input v-model="row.value" placeholder="如：简中首刷" @input="emitChange" />
        </template>
      </el-table-column>

      <el-table-column label="SKU编码" min-width="140">
        <template #default="{ row }">
          <el-input v-model="row.sku" placeholder="可选" @input="emitChange" />
        </template>
      </el-table-column>

      <el-table-column label="价格（元）" min-width="120">
        <template #default="{ row }">
          <el-input-number
            v-model="row.priceYuan"
            :min="0"
            :precision="2"
            :controls="false"
            @change="emitChange"
          />
        </template>
      </el-table-column>

      <el-table-column label="库存" min-width="100">
        <template #default="{ row }">
          <el-input-number v-model="row.stock" :min="0" :controls="false" @change="emitChange" />
        </template>
      </el-table-column>

      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ $index }">
          <el-button type="danger" size="small" :icon="Delete" circle @click="removeSpec($index)" />
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!specs.length" description="暂无规格，点击右上角添加" :image-size="60" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Plus, Delete } from '@element-plus/icons-vue'
import { yuanToFen, formatPrice } from '@/utils/format'
import type { ProductSpec } from '@/api/product'

/** 编辑器内部行结构：金额用元便于输入 */
interface SpecRow extends Omit<ProductSpec, 'price'> {
  priceYuan: number
}

/** Props 定义 */
const props = defineProps<{
  /** 规格列表（金额单位分） */
  modelValue?: ProductSpec[]
}>()

/** Emits */
const emit = defineEmits<{
  (e: 'update:modelValue', value: ProductSpec[]): void
}>()

const specs = ref<SpecRow[]>([])

// 同步外部数据到内部（分转元）
watch(
  () => props.modelValue,
  (val) => {
    specs.value = (val || []).map((s) => ({
      ...s,
      priceYuan: Number(formatPrice(s.price))
    }))
  },
  { immediate: true, deep: true }
)

// 添加一行空规格
function addSpec(): void {
  specs.value.push({
    name: '',
    value: '',
    sku: '',
    priceYuan: 0,
    stock: 0
  })
  emitChange()
}

// 删除指定行
function removeSpec(index: number): void {
  specs.value.splice(index, 1)
  emitChange()
}

// 变更时将元转回分并同步给父组件
function emitChange(): void {
  const result: ProductSpec[] = specs.value.map((row) => ({
    name: row.name,
    value: row.value,
    sku: row.sku,
    price: yuanToFen(row.priceYuan),
    stock: row.stock
  }))
  emit('update:modelValue', result)
}
</script>

<style scoped lang="scss">
.spec-editor {
  width: 100%;
}

.spec-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;

  .spec-title {
    font-size: 14px;
    font-weight: 600;
    color: $color-text-regular;
  }
}

.spec-table {
  :deep(.el-input-number) {
    width: 100%;
  }
}
</style>
