<template>
  <div class="user-center-container">
    <div class="user-center-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item><a href="/">首页</a></el-breadcrumb-item>
        <el-breadcrumb-item>个人中心</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    
    <div v-if="!userStore.isAuthenticated" class="not-login">
      <el-empty description="请先登录" />
      <el-button type="primary" @click="goToLogin">立即登录</el-button>
    </div>
    
    <div v-else class="user-center-content">
      <!-- 用户信息卡片 -->
      <div class="user-info-card">
        <div class="user-basic-info">
          <div class="avatar-section">
            <img 
              :src="userStore.userInfo.avatar || 'https://picsum.photos/id/64/120/120'" 
              alt="用户头像" 
              class="user-avatar"
            >
            <div class="avatar-upload">
              <input type="file" id="avatar-upload" accept="image/*" style="display: none">
              <el-button type="text" @click="triggerAvatarUpload">更换头像</el-button>
            </div>
          </div>
          
          <div class="user-details">
            <div class="user-name-section">
              <h2 class="user-name">{{ userStore.userInfo.username }}</h2>
              <template v-if="!isEditing">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="startEditing"
                  class="edit-button"
                >
                  编辑资料
                </el-button>
              </template>
              <template v-else>
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="saveUserInfo"
                  class="save-button"
                >
                  保存
                </el-button>
                <el-button 
                  type="default" 
                  size="small" 
                  @click="cancelEditing"
                  class="cancel-button"
                >
                  取消
                </el-button>
              </template>
            </div>
            
            <div class="user-stats">
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo.followCount || 0 }}</span>
                <span class="stat-label">关注</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo.fansCount || 0 }}</span>
                <span class="stat-label">粉丝</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo.likedCount || 0 }}</span>
                <span class="stat-label">获赞</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.userInfo.playCount || 0 }}</span>
                <span class="stat-label">播放</span>
              </div>
            </div>
            
            <div class="user-description">
              <span v-if="!isEditing">{{ userStore.userInfo.description || '这个人很懒，什么都没有留下' }}</span>
              <el-input 
                v-else 
                v-model="editForm.description" 
                type="textarea" 
                placeholder="介绍一下自己吧"
                :rows="3"
                class="description-input"
              />
            </div>
          </div>
        </div>
      </div>
      
      <!-- 内容导航 -->
      <div class="content-tabs">
        <el-tabs v-model="activeTab" @tab-click="switchTab">
          <el-tab-pane label="我的歌单" name="playlists"></el-tab-pane>
          <el-tab-pane label="我喜欢的音乐" name="liked"></el-tab-pane>
          <el-tab-pane label="最近播放" name="recent"></el-tab-pane>
          <el-tab-pane label="设置" name="settings"></el-tab-pane>
        </el-tabs>
      </div>
      
      <!-- 内容区域 -->
      <div class="content-area">
        <!-- 我的歌单 -->
        <div v-if="activeTab === 'playlists'" class="playlists-section">
          <div class="section-header">
            <el-button type="primary" @click="createPlaylist" class="create-playlist-button">
              <i class="el-icon-plus"></i> 创建歌单
            </el-button>
          </div>
          
          <div class="playlists-grid">
            <div 
              v-for="playlist in myPlaylists" 
              :key="playlist.id" 
              class="playlist-card"
              @click="goToPlaylist(playlist.id)"
            >
              <div class="playlist-cover">
                <img :src="playlist.cover || `https://picsum.photos/id/${playlist.id + 200}/200/200`" alt="歌单封面" class="cover-img">
                <div class="playlist-count">{{ playlist.songCount }} 首</div>
                <div class="playlist-actions">
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-edit" 
                    @click.stop="editPlaylist(playlist)"
                    title="编辑歌单"
                  ></el-button>
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-delete" 
                    @click.stop="deletePlaylist(playlist.id)"
                    title="删除歌单"
                  ></el-button>
                </div>
              </div>
              <h4 class="playlist-name">{{ playlist.name }}</h4>
              <p class="playlist-desc">{{ playlist.description }}</p>
            </div>
          </div>
          
          <div v-if="!myPlaylists || myPlaylists.length === 0" class="no-content">
            <el-empty description="还没有创建歌单" />
            <el-button type="primary" @click="createPlaylist" style="margin-top: 16px;">
              <i class="el-icon-plus"></i> 创建歌单
            </el-button>
          </div>
        </div>
        
        <!-- 我喜欢的音乐 -->
        <div v-if="activeTab === 'liked'" class="liked-section">
          <el-table 
            :data="likedSongs" 
            style="width: 100%" 
            border 
            class="song-table"
          >
            <el-table-column label="序号" width="60" align="center">
              <template #default="scope">
                {{ scope.$index + 1 }}
              </template>
            </el-table-column>
            
            <el-table-column prop="name" label="歌曲名" min-width="200">
              <template #default="scope">
                <div class="song-name-cell">
                  <span class="song-name">{{ scope.row.name }}</span>
                  <el-tag v-if="scope.row.mv" size="small" type="info" class="mv-tag">MV</el-tag>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="artistName" label="歌手" width="180" align="center"></el-table-column>
            
            <el-table-column prop="albumName" label="专辑" width="180" align="center"></el-table-column>
            
            <el-table-column prop="duration" label="时长" width="80" align="center">
              <template #default="scope">
                {{ formatTime(scope.row.duration) }}
              </template>
            </el-table-column>
            
            <el-table-column label="操作" width="120" align="center">
              <template #default="scope">
                <div class="song-actions">
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-play" 
                    @click="playSong(scope.row)"
                    title="播放"
                  ></el-button>
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-heart" 
                    icon-class="liked-icon" 
                    @click="unlikeSong(scope.row.id)"
                    title="取消喜欢"
                  ></el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          
          <div v-if="!likedSongs || likedSongs.length === 0" class="no-content">
            <el-empty description="还没有喜欢的音乐" />
          </div>
        </div>
        
        <!-- 最近播放 -->
        <div v-if="activeTab === 'recent'" class="recent-section">
          <el-table 
            :data="recentlyPlayed" 
            style="width: 100%" 
            border 
            class="song-table"
          >
            <el-table-column label="序号" width="60" align="center">
              <template #default="scope">
                {{ scope.$index + 1 }}
              </template>
            </el-table-column>
            
            <el-table-column prop="name" label="歌曲名" min-width="200">
              <template #default="scope">
                <div class="song-name-cell">
                  <span class="song-name">{{ scope.row.name }}</span>
                  <el-tag v-if="scope.row.mv" size="small" type="info" class="mv-tag">MV</el-tag>
                </div>
              </template>
            </el-table-column>
            
            <el-table-column prop="artistName" label="歌手" width="180" align="center"></el-table-column>
            
            <el-table-column prop="albumName" label="专辑" width="180" align="center"></el-table-column>
            
            <el-table-column prop="duration" label="时长" width="80" align="center">
              <template #default="scope">
                {{ formatTime(scope.row.duration) }}
              </template>
            </el-table-column>
            
            <el-table-column prop="playedAt" label="播放时间" width="150" align="center">
              <template #default="scope">
                {{ formatDate(scope.row.playedAt) }}
              </template>
            </el-table-column>
            
            <el-table-column label="操作" width="120" align="center">
              <template #default="scope">
                <div class="song-actions">
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-play" 
                    @click="playSong(scope.row)"
                    title="播放"
                  ></el-button>
                  <el-button 
                    type="text" 
                    size="small" 
                    icon="el-icon-heart" 
                    @click="likeSong(scope.row)"
                    title="喜欢"
                  ></el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          
          <div v-if="!recentlyPlayed || recentlyPlayed.length === 0" class="no-content">
            <el-empty description="还没有播放记录" />
          </div>
        </div>
        
        <!-- 设置 -->
        <div v-if="activeTab === 'settings'" class="settings-section">
          <el-form 
            :model="settingsForm" 
            ref="settingsFormRef" 
            label-width="120px" 
            class="settings-form"
          >
            <el-form-item label="账号设置">
              <el-input v-model="settingsForm.username" placeholder="用户名" disabled />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="settingsForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            
            <el-form-item label="手机" prop="phone">
              <el-input v-model="settingsForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            
            <el-form-item label="修改密码">
              <el-button type="primary" @click="showChangePasswordDialog">修改密码</el-button>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
              <el-button @click="resetSettings">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    
    <!-- 创建歌单对话框 -->
    <el-dialog title="创建歌单" v-model="createPlaylistDialogVisible" width="400px">
      <el-form :model="createPlaylistForm" ref="createPlaylistFormRef" label-width="80px">
        <el-form-item label="歌单名称" prop="name" :rules="[{ required: true, message: '请输入歌单名称', trigger: 'blur' }]">
          <el-input v-model="createPlaylistForm.name" placeholder="请输入歌单名称" />
        </el-form-item>
        <el-form-item label="歌单描述" prop="description">
          <el-input v-model="createPlaylistForm.description" type="textarea" placeholder="请输入歌单描述" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createPlaylistDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmCreatePlaylist">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 修改密码对话框 -->
    <el-dialog title="修改密码" v-model="changePasswordDialogVisible" width="400px">
      <el-form :model="changePasswordForm" ref="changePasswordFormRef" label-width="120px">
        <el-form-item label="当前密码" prop="currentPassword" :rules="[{ required: true, message: '请输入当前密码', trigger: 'blur' }]">
          <el-input v-model="changePasswordForm.currentPassword" type="password" placeholder="请输入当前密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword" :rules="[
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' }
        ]">
          <el-input v-model="changePasswordForm.newPassword" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword" :rules="[
          { required: true, message: '请输入确认密码', trigger: 'blur' },
          {
            validator: validateConfirmPassword,
            trigger: 'blur'
          }
        ]">
          <el-input v-model="changePasswordForm.confirmPassword" type="password" placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="changePasswordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmChangePassword">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/modules/user'
import { usePlayerStore } from '../store/modules/player'
import axios from '../utils/axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const playerStore = usePlayerStore()

// 标签页状态
const activeTab = ref('playlists')
// 编辑状态
const isEditing = ref(false)
// 表单数据
const editForm = ref({})
const settingsForm = ref({})

// 数据列表
const myPlaylists = ref([])
const likedSongs = ref([])
const recentlyPlayed = ref([])

// 对话框状态
const createPlaylistDialogVisible = ref(false)
const changePasswordDialogVisible = ref(false)

// 表单引用
const settingsFormRef = ref(null)
const createPlaylistFormRef = ref(null)
const changePasswordFormRef = ref(null)

// 表单数据
const createPlaylistForm = ref({
  name: '',
  description: ''
})

const changePasswordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== changePasswordForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 格式化时间
const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = Math.floor(seconds % 60)
  return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (hours < 24) {
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return `${date.getFullYear()}-${date.getMonth() + 1}-${date.getDate()}`
  }
}

// 获取用户数据
const fetchUserData = async () => {
  if (!userStore.isAuthenticated) return
  
  try {
    // 这里应该是从后端获取数据的代码
    // const response = await axios.get('/user/data')
    
    // 使用模拟数据
    useMockUserData()
  } catch (error) {
    console.error('获取用户数据失败:', error)
    ElMessage.error('获取用户数据失败，请稍后重试')
    // 使用模拟数据
    useMockUserData()
  }
}

// 使用模拟数据
const useMockUserData = () => {
  // 模拟歌单数据
  myPlaylists.value = [
    {
      id: 1, 
      name: '我的最爱', 
      description: '我最喜欢的歌曲集合', 
      songCount: 12, 
      cover: 'https://picsum.photos/id/201/200/200'
    },
    {
      id: 2, 
      name: '健身音乐', 
      description: '健身时听的歌', 
      songCount: 8, 
      cover: 'https://picsum.photos/id/202/200/200'
    },
    {
      id: 3, 
      name: '学习音乐', 
      description: '学习时听的音乐', 
      songCount: 15, 
      cover: 'https://picsum.photos/id/203/200/200'
    }
  ]
  
  // 模拟喜欢的音乐
  likedSongs.value = [
    {
      id: 1, 
      name: '我喜欢的歌1', 
      artistName: '歌手A', 
      albumName: '专辑A', 
      duration: 245, 
      cover: 'https://picsum.photos/id/1/80/80', 
      mv: true
    },
    {
      id: 2, 
      name: '我喜欢的歌2', 
      artistName: '歌手B', 
      albumName: '专辑B', 
      duration: 280, 
      cover: 'https://picsum.photos/id/2/80/80'
    },
    {
      id: 3, 
      name: '我喜欢的歌3', 
      artistName: '歌手C', 
      albumName: '专辑C', 
      duration: 320, 
      cover: 'https://picsum.photos/id/3/80/80'
    }
  ]
  
  // 模拟最近播放
  const now = new Date()
  recentlyPlayed.value = [
    {
      id: 101, 
      name: '最近播放的歌1', 
      artistName: '歌手A', 
      albumName: '专辑A', 
      duration: 245, 
      cover: 'https://picsum.photos/id/101/80/80', 
      playedAt: new Date(now.getTime() - 1 * 60 * 60 * 1000).toISOString()
    },
    {
      id: 102, 
      name: '最近播放的歌2', 
      artistName: '歌手B', 
      albumName: '专辑B', 
      duration: 280, 
      cover: 'https://picsum.photos/id/102/80/80', 
      playedAt: new Date(now.getTime() - 3 * 60 * 60 * 1000).toISOString()
    },
    {
      id: 103, 
      name: '最近播放的歌3', 
      artistName: '歌手C', 
      albumName: '专辑C', 
      duration: 320, 
      cover: 'https://picsum.photos/id/103/80/80', 
      playedAt: new Date(now.getTime() - 24 * 60 * 60 * 1000).toISOString()
    }
  ]
  
  // 设置设置表单数据
  settingsForm.value = {
    username: userStore.userInfo.username,
    email: userStore.userInfo.email || '',
    phone: userStore.userInfo.phone || ''
  }
}

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab.name
}

// 编辑用户资料
const startEditing = () => {
  isEditing.value = true
  editForm.value = {
    description: userStore.userInfo.description || ''
  }
}

// 保存用户资料
const saveUserInfo = async () => {
  try {
    // 这里应该是保存到后端的代码
    // await axios.put('/user/profile', { description: editForm.value.description })
    
    // 更新本地状态
    userStore.updateUserInfo({
      description: editForm.value.description
    })
    
    isEditing.value = false
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存用户资料失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

// 取消编辑
const cancelEditing = () => {
  isEditing.value = false
  editForm.value = {}
}

// 触发头像上传
const triggerAvatarUpload = () => {
  document.getElementById('avatar-upload').click()
}

// 上传头像
const handleAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  try {
    // 这里应该是上传头像到后端的代码
    // const formData = new FormData()
    // formData.append('avatar', file)
    // const response = await axios.post('/user/avatar', formData)
    
    // 模拟上传成功
    const newAvatar = URL.createObjectURL(file)
    userStore.updateUserInfo({
      avatar: newAvatar
    })
    
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败，请稍后重试')
  }
}

// 监听文件上传
onMounted(() => {
  const fileInput = document.getElementById('avatar-upload')
  if (fileInput) {
    fileInput.addEventListener('change', handleAvatarUpload)
  }
})

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}

// 播放歌曲
const playSong = (song) => {
  playerStore.setCurrentSong(song)
  playerStore.play()
}

// 喜欢歌曲
const likeSong = async (song) => {
  try {
    // 这里应该是保存到后端的代码
    // await axios.post(`/user/like/${song.id}`)
    
    // 模拟添加到喜欢列表
    if (!likedSongs.value.some(item => item.id === song.id)) {
      likedSongs.value.push(song)
    }
    
    ElMessage.success('添加到我喜欢的音乐')
  } catch (error) {
    console.error('添加喜欢失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 取消喜欢歌曲
const unlikeSong = async (songId) => {
  try {
    // 这里应该是保存到后端的代码
    // await axios.delete(`/user/like/${songId}`)
    
    // 模拟从喜欢列表移除
    likedSongs.value = likedSongs.value.filter(item => item.id !== songId)
    
    ElMessage.success('已取消喜欢')
  } catch (error) {
    console.error('取消喜欢失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 创建歌单
const createPlaylist = () => {
  createPlaylistDialogVisible.value = true
  createPlaylistForm.value = {
    name: '',
    description: ''
  }
}

// 确认创建歌单
const confirmCreatePlaylist = async () => {
  try {
    if (!createPlaylistFormRef.value.validate()) {
      return
    }
    
    // 这里应该是保存到后端的代码
    // const response = await axios.post('/user/playlists', createPlaylistForm.value)
    
    // 模拟创建歌单
    const newPlaylist = {
      id: Date.now(),
      ...createPlaylistForm.value,
      songCount: 0,
      cover: `https://picsum.photos/id/${Date.now() % 100}/200/200`
    }
    
    myPlaylists.value.push(newPlaylist)
    createPlaylistDialogVisible.value = false
    ElMessage.success('歌单创建成功')
  } catch (error) {
    console.error('创建歌单失败:', error)
    ElMessage.error('创建失败，请稍后重试')
  }
}

// 编辑歌单
const editPlaylist = (playlist) => {
  // 这里可以实现编辑歌单的功能
  createPlaylistDialogVisible.value = true
  createPlaylistForm.value = {
    name: playlist.name,
    description: playlist.description
  }
}

// 删除歌单
const deletePlaylist = async (playlistId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个歌单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 这里应该是删除后端数据的代码
    // await axios.delete(`/user/playlists/${playlistId}`)
    
    // 模拟删除歌单
    myPlaylists.value = myPlaylists.value.filter(item => item.id !== playlistId)
    
    ElMessage.success('歌单删除成功')
  } catch (error) {
    if (error === 'cancel') {
      return
    }
    console.error('删除歌单失败:', error)
    ElMessage.error('删除失败，请稍后重试')
  }
}

// 跳转到歌单详情
const goToPlaylist = (playlistId) => {
  router.push(`/playlist/${playlistId}`)
}

// 显示修改密码对话框
const showChangePasswordDialog = () => {
  changePasswordDialogVisible.value = true
  changePasswordForm.value = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

// 确认修改密码
const confirmChangePassword = async () => {
  try {
    if (!changePasswordFormRef.value.validate()) {
      return
    }
    
    // 这里应该是保存到后端的代码
    // await axios.put('/user/password', changePasswordForm.value)
    
    changePasswordDialogVisible.value = false
    ElMessage.success('密码修改成功')
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改失败，请稍后重试')
  }
}

// 保存设置
const saveSettings = async () => {
  try {
    // 这里应该是保存到后端的代码
    // await axios.put('/user/settings', settingsForm.value)
    
    // 更新本地状态
    userStore.updateUserInfo({
      email: settingsForm.value.email,
      phone: settingsForm.value.phone
    })
    
    ElMessage.success('设置保存成功')
  } catch (error) {
    console.error('保存设置失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

// 重置设置
const resetSettings = () => {
  settingsForm.value = {
    username: userStore.userInfo.username,
    email: userStore.userInfo.email || '',
    phone: userStore.userInfo.phone || ''
  }
}

// 监听用户登录状态变化
watch(() => userStore.isAuthenticated, (newValue) => {
  if (newValue) {
    fetchUserData()
  }
})

// 页面加载时获取数据
onMounted(() => {
  if (userStore.isAuthenticated) {
    fetchUserData()
  }
})
</script>

<style scoped>
.user-center-container {
  padding: 20px 40px;
}

.user-center-header {
  margin-bottom: 30px;
}

.not-login {
  min-height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

.user-center-content {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

/* 用户信息卡片 */
.user-info-card {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #fafafa;
  border-radius: 8px;
}

.user-basic-info {
  display: flex;
  gap: 30px;
}

.avatar-section {
  flex-shrink: 0;
}

.user-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  border: 3px solid white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.avatar-upload {
  margin-top: 12px;
  text-align: center;
}

.user-details {
  flex: 1;
  min-width: 0;
}

.user-name-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.user-name {
  font-size: 24px;
  color: #333;
  margin: 0;
}

.user-stats {
  display: flex;
  gap: 30px;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 20px;
  color: #1890ff;
  font-weight: 500;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.user-description {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.description-input {
  margin-top: 8px;
}

/* 内容导航 */
.content-tabs {
  margin-bottom: 30px;
}

/* 内容区域 */
.content-area {
  min-height: 400px;
}

/* 我的歌单 */
.playlists-section {
  min-height: 400px;
}

.section-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
}

.create-playlist-button {
  background-color: #1890ff;
  color: white;
  border: none;
}

.create-playlist-button:hover {
  background-color: #40a9ff;
}

.playlists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.playlist-card {
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.playlist-card:hover {
  transform: translateY(-4px);
}

.playlist-cover {
  position: relative;
  margin-bottom: 12px;
  height: 200px;
}

.cover-img {
  width: 100%;
  height: 100%;
  border-radius: 4px;
  object-fit: cover;
}

.playlist-count {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.playlist-actions {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: rgba(0, 0, 0, 0.6);
  padding: 8px;
  border-radius: 20px;
  opacity: 0;
  transition: all 0.3s;
}

.playlist-card:hover .playlist-actions {
  opacity: 1;
}

.playlist-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.playlist-desc {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 歌曲表格 */
.song-table {
  font-size: 14px;
}

.song-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.mv-tag {
  font-size: 10px;
  height: 18px;
  line-height: 18px;
}

.song-actions {
  display: flex;
  gap: 8px;
}

.liked-icon {
  color: #ff4d4f;
}

/* 设置表单 */
.settings-section {
  padding: 20px 0;
}

.settings-form {
  max-width: 600px;
}

/* 无内容提示 */
.no-content {
  min-height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-center-container {
    padding: 10px 20px;
  }
  
  .user-center-content {
    padding: 20px;
  }
  
  .user-basic-info {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .user-name-section {
    flex-direction: column;
    gap: 12px;
  }
  
  .user-stats {
    justify-content: center;
    gap: 20px;
  }
  
  .playlists-grid {
    grid-template-columns: 1fr;
  }
  
  .song-table {
    font-size: 12px;
  }
  
  .el-table-column--mini {
    display: none;
  }
}
</style>