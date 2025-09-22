import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import SongDetailView from '../views/SongDetailView.vue'
import PlaylistView from '../views/PlaylistView.vue'
import SearchView from '../views/SearchView.vue'
import UserCenterView from '../views/UserCenterView.vue'
import { useUserStore } from '../store/modules/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: HomeView,
    meta: {
      title: '音乐梦想家'
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: LoginView,
    meta: {
      title: '音乐梦想家 - 登录'
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: RegisterView,
    meta: {
      title: '音乐梦想家 - 注册'
    }
  },
  {
    path: '/song/:id',
    name: 'SongDetail',
    component: SongDetailView,
    meta: {
      title: '音乐梦想家 - 歌曲详情'
    }
  },
  {
    path: '/playlist/:id',
    name: 'Playlist',
    component: PlaylistView,
    meta: {
      title: '音乐梦想家 - 播放列表'
    }
  },
  {
    path: '/search',
    name: 'Search',
    component: SearchView,
    meta: {
      title: '音乐梦想家 - 搜索'
    }
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: UserCenterView,
    meta: {
      title: '音乐梦想家 - 用户中心',
      requiresAuth: true
    }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '音乐梦想家'
  
  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    const userStore = useUserStore()
    if (!userStore.isAuthenticated) {
      // 未登录，跳转到登录页
      next({ name: 'Login', query: { redirect: to.fullPath } })
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router