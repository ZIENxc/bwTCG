<!--
  主内容区：承载路由出口，带过渡动画
-->
<template>
  <div class="app-main">
    <router-view v-slot="{ Component }">
      <transition name="fade-transform" mode="out-in">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </transition>
    </router-view>
  </div>
</template>

<script setup lang="ts">
// 主内容区仅承载路由出口与过渡动画，无额外逻辑
</script>

<style scoped lang="scss">
.app-main {
  padding: 0;
  width: 100%;
  min-height: 100%;
}

// 路由切换过渡动画
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
