import { createApp } from 'vue'
import './style.css'
import App from './App.vue'

// 导入路由
import router from './router'

// 导入Pinia状态管理
import pinia from './store'

// 导入Element Plus及其样式
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 创建应用实例
const app = createApp(App)

// 配置Element Plus主题 - 使用全局CSS变量
import { ElMessage } from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 为Element Plus组件设置统一的主题色
// 主要通过CSS变量在style.css中控制
const elementPlusConfig = {
  locale: zhCn,
  // 全局配置
  size: 'default',
  // 配置消息提示组件
  ElMessage: {
    grouping: true
  }
}

// 使用插件
app.use(router)
app.use(pinia)
app.use(ElementPlus, elementPlusConfig)

// 挂载应用
app.mount('#app')
