<!--
  顶部导航栏：折叠按钮 + 面包屑 + 用户下拉菜单
-->
<template>
  <div class="header">
    <div class="header-left">
      <!-- 侧边栏折叠按钮 -->
      <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
        <Fold v-if="!appStore.sidebarCollapsed" />
        <Expand v-else />
      </el-icon>

      <!-- 面包屑 -->
      <el-breadcrumb :separator-icon="ArrowRight" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ avatarText }}
          </el-avatar>
          <span class="user-name">{{
            userStore.userInfo?.shopName || userStore.userInfo?.username || '商家'
          }}</span>
          <el-icon><CaretBottom /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="settings">
              <el-icon><Setting /></el-icon>商家设置
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowRight,
  CaretBottom,
  Setting,
  SwitchButton,
  Fold,
  Expand
} from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const appStore = useAppStore()
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()

// 当前页面标题
const currentTitle = computed(() => (route.meta.title as string) || '')

// 头像首字
const avatarText = computed(() => {
  const name = userStore.userInfo?.shopName || userStore.userInfo?.username || '商'
  return name.charAt(0)
})

// 下拉菜单命令处理
async function handleCommand(command: string): Promise<void> {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch {
      // 用户取消，忽略
    }
  } else if (command === 'settings') {
    router.push('/settings')
  }
}
</script>

<style scoped lang="scss">
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background-color: $color-bg-card;
  border-bottom: 1px solid $color-border-light;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  color: $color-text-regular;
  cursor: pointer;
  transition: color $transition-base;

  &:hover {
    color: $color-accent;
  }
}

.breadcrumb {
  // 覆盖面包屑文字颜色适配暗色
  :deep(.el-breadcrumb__inner) {
    color: $color-text-regular;

    &.is-link:hover {
      color: $color-accent;
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: $color-text-regular;
  outline: none;

  &:hover {
    color: $color-accent;
  }
}

.user-avatar {
  background-color: $color-accent;
  color: #1a1a1a;
  font-weight: 700;
}

.user-name {
  font-size: 14px;
}
</style>
