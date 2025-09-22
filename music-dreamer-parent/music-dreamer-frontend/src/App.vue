<template>
  <div id="app">
    <!-- 路由视图 -->
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './store/modules/user'
import { usePlayerStore } from './store/modules/player'

// 初始化store
const userStore = useUserStore()
const playerStore = usePlayerStore()

onMounted(() => {
  // 检查用户是否已登录
  const token = localStorage.getItem('token')
  if (token) {
    userStore.setToken(token)
    userStore.fetchUserInfo()
  }
})
</script>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: #333;
  background-color: #f8f8f8;
}

#app {
  min-height: 100vh;
}

/* 图标样式 - 简单的图标字体模拟 */
[class^="icon-"] {
  display: inline-block;
  width: 1em;
  height: 1em;
  vertical-align: middle;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
}

.icon-search::before {
  content: "🔍";
}

.icon-play::before {
  content: "▶";
}

.icon-pause::before {
  content: "⏸";
}

.icon-prev::before {
  content: "⏮";
}

.icon-next::before {
  content: "⏭";
}

.icon-volume::before {
  content: "🔊";
}

.icon-muted::before {
  content: "🔇";
}
</style>
