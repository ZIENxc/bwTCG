<!--
  根组件：启用 Element Plus 暗色主题，承载路由出口
-->
<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import zhCn from 'element-plus/es/locale/lang/zh-cn'
// 使用中文语言包，统一日期/分页等组件文案
</script>

<style>
/* 启用 Element Plus 暗色主题根变量 */
html.dark {
  --el-color-primary: #e6a23c;
}
</style>
