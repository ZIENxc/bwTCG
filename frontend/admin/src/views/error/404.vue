<!--
  404 页面：路由未匹配时展示
-->
<template>
  <div class="not-found">
    <div class="content">
      <div class="code">404</div>
      <p class="desc">抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="router.push('/dashboard')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<style scoped lang="scss">
.not-found {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: $color-bg-primary;
}

.content {
  text-align: center;
}

.code {
  font-size: 120px;
  font-weight: 700;
  color: $color-accent;
  line-height: 1;
}

.desc {
  margin: 16px 0 24px;
  font-size: 16px;
  color: $color-text-secondary;
}
</style>
