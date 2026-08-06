<!--
  主布局组件：左侧边栏 + 顶部导航栏 + 主内容区
-->
<template>
  <div class="app-layout" :class="{ 'is-collapsed': appStore.sidebarCollapsed }">
    <!-- 侧边栏 -->
    <Sidebar class="app-sidebar" />

    <div class="app-main-wrapper">
      <!-- 顶部导航 -->
      <Header class="app-header" />

      <!-- 主内容区 -->
      <AppMain class="app-content" />
    </div>
  </div>
</template>

<script setup lang="ts">
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import AppMain from './components/AppMain.vue'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()
</script>

<style scoped lang="scss">
.app-layout {
  display: flex;
  height: 100vh;
  width: 100%;
  background-color: $color-bg-primary;
  overflow: hidden;
}

.app-sidebar {
  width: $sidebar-width;
  flex-shrink: 0;
  transition: width $transition-base;
}

.is-collapsed {
  .app-sidebar {
    width: $sidebar-collapsed-width;
  }
}

.app-main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.app-header {
  height: $header-height;
  flex-shrink: 0;
}

.app-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}
</style>
