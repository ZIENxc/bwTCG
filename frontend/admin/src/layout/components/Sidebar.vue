<!--
  侧边栏菜单：根据路由配置渲染菜单，黑色背景 + 金色高亮
-->
<template>
  <div class="sidebar">
    <!-- Logo 区域 -->
    <div class="logo">
      <img v-if="!appStore.sidebarCollapsed" src="" alt="" class="logo-img" />
      <span v-if="!appStore.sidebarCollapsed" class="logo-text">Blackwood</span>
      <span v-else class="logo-text-mini">B</span>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="menu-scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="#c0c0c0"
        active-text-color="#e6a23c"
        router
      >
        <template v-for="item in menuRoutes" :key="item.path">
          <el-menu-item :index="item.path">
            <el-icon v-if="item.meta?.icon">
              <component :is="item.meta.icon" />
            </el-icon>
            <template #title>{{ item.meta?.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, type RouteRecordRaw } from 'vue-router'
import router from '@/router'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()
const route = useRoute()

// 当前激活菜单：优先取 activeMenu（编辑页指向列表页）
const activeMenu = computed<string>(() => (route.meta.activeMenu as string) || route.path)

// 从路由表提取需要展示的菜单项（过滤掉 hidden 与登录页）
const menuRoutes = computed(() => {
  const rootRoute = router.options.routes.find((r) => r.path === '/')
  if (!rootRoute || !rootRoute.children) return []
  return rootRoute.children
    .filter((r: RouteRecordRaw) => !r.meta?.hidden)
    .map((r: RouteRecordRaw) => ({
      path: `/${r.path}`,
      meta: r.meta
    }))
})
</script>

<style scoped lang="scss">
.sidebar {
  height: 100%;
  background-color: $color-bg-primary;
  display: flex;
  flex-direction: column;
  border-right: 1px solid $color-border-light;
}

.logo {
  height: $header-height;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid $color-border-light;
  flex-shrink: 0;

  .logo-img {
    width: 32px;
    height: 32px;
    display: none; // 占位，可替换为真实 logo
  }

  .logo-text {
    font-size: 20px;
    font-weight: 700;
    color: $color-accent;
    letter-spacing: 1px;
  }

  .logo-text-mini {
    font-size: 22px;
    font-weight: 700;
    color: $color-accent;
  }
}

.menu-scroll {
  flex: 1;
}

// 覆盖 Element Plus 菜单样式
:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item) {
  &:hover {
    background-color: $color-bg-hover !important;
  }

  &.is-active {
    background-color: rgba(230, 162, 60, 0.12) !important;
    border-right: 3px solid $color-accent;
  }
}
</style>
