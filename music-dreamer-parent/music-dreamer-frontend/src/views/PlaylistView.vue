<template>
  <div class="playlist-container">
    <div class="playlist-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item><a href="/">首页</a></el-breadcrumb-item>
        <el-breadcrumb-item>播放列表</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    
    <div v-if="playlistDetail" class="playlist-main">
      <div class="playlist-info-section">
        <div class="playlist-cover">
          <img :src="playlistDetail.cover || `https://picsum.photos/id/${playlistDetail.id}/300/300`" alt="歌单封面">
        </div>
        
        <div class="playlist-info">
          <h1 class="playlist-title">{{ playlistDetail.name }}</h1>
          <div class="playlist-meta">
            <img 
              :src="playlistDetail.creator.avatar || 'https://picsum.photos/id/64/40/40'" 
              alt="创建者头像" 
              class="creator-avatar"
            >
            <span class="creator-name">{{ playlistDetail.creator.name }}</span>
            <span class="create-time">创建于 {{ formatDate(playlistDetail.createTime) }}</span>
          </div>
          
          <div class="playlist-stats">
            <span class="play-count">播放: {{ formatCount(playlistDetail.playCount) }}</span>
            <span class="divider">·</span>
            <span class="collect-count">收藏: {{ formatCount(playlistDetail.collectCount) }}</span>
            <span class="divider">·</span>
            <span class="comment-count">评论: {{ formatCount(playlistDetail.commentCount) }}</span>
          </div>
          
          <div class="playlist-desc">
            <p>{{ playlistDetail.description }}</p>
          </div>
          
          <div class="playlist-actions">
            <el-button type="primary" size="large" @click="playAll">
              <i class="el-icon-play"></i>
              播放全部
            </el-button>
            <el-button size="large" @click="collectPlaylist">
              <i class="el-icon-star-off"></i>
              收藏
            </el-button>
            <el-button size="large" @click="sharePlaylist">
              <i class="el-icon-share"></i>
              分享
            </el-button>
          </div>
        </div>
      </div>
      
      <div class="song-list-section">
        <div class="section-header">
          <h2>歌曲列表</h2>
          <span class="song-count">(共 {{ playlistDetail.songs.length }} 首)</span>
        </div>
        
        <el-table 
          :data="playlistDetail.songs" 
          style="width: 100%" 
          border 
          class="song-table"
        >
          <el-table-column prop="index" label="序号" width="60" align="center">
            <template #default="scope">
              <div class="song-index">
                <span v-if="!isCurrentSong(scope.row)" class="index-number">{{ scope.row.index }}</span>
                <i v-else class="el-icon-play index-play-icon"></i>
              </div>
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
                  icon="el-icon-plus" 
                  @click="addToMyPlaylist(scope.row)"
                  title="添加到我的播放列表"
                ></el-button>
                <el-button 
                  type="text" 
                  size="small" 
                  icon="el-icon-download" 
                  title="下载"
                ></el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div class="related-playlists-section">
        <div class="section-header">
          <h2>相似歌单</h2>
        </div>
        <div class="related-playlists-grid">
          <div 
            v-for="playlist in relatedPlaylists" 
            :key="playlist.id" 
            class="related-playlist-card"
            @click="goToPlaylist(playlist.id)"
          >
            <div class="related-playlist-cover">
              <img :src="playlist.cover || `https://picsum.photos/id/${playlist.id}/200/200`" alt="歌单封面" class="cover-img">
              <div class="related-play-count">{{ formatCount(playlist.playCount) }}</div>
            </div>
            <h3 class="related-playlist-name">{{ playlist.name }}</h3>
            <p class="related-playlist-desc">{{ playlist.description }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="loading-state">
      <el-empty description="加载中..." />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePlayerStore } from '../store/modules/player'
import axios from '../utils/axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const playerStore = usePlayerStore()
const playlistDetail = ref(null)
const relatedPlaylists = ref([])

// 当前播放列表ID
const playlistId = computed(() => route.params.id)

// 格式化播放次数
const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

// 格式化日期
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
}

// 格式化时间
const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = Math.floor(seconds % 60)
  return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`
}

// 检查是否是当前播放的歌曲
const isCurrentSong = (song) => {
  return playerStore.currentSong && playerStore.currentSong.id === song.id
}

// 获取播放列表详情
const fetchPlaylistDetail = async () => {
  try {
    const response = await axios.get(`/playlist/detail?id=${playlistId.value}`)
    if (response.code === 200) {
      // 为歌曲添加序号
      const songsWithIndex = response.data.songs.map((song, index) => ({
        ...song,
        index: index + 1
      }))
      playlistDetail.value = {
        ...response.data,
        songs: songsWithIndex
      }
      
      // 获取相关歌单
      fetchRelatedPlaylists()
    }
  } catch (error) {
    console.error('获取播放列表详情失败:', error)
    ElMessage.error('获取播放列表详情失败')
    // 使用模拟数据
    useMockData()
  }
}

// 获取相关歌单
const fetchRelatedPlaylists = async () => {
  try {
    const response = await axios.get(`/playlist/related?id=${playlistId.value}&limit=4`)
    if (response.code === 200) {
      relatedPlaylists.value = response.data
    }
  } catch (error) {
    console.error('获取相关歌单失败:', error)
    // 使用模拟数据
    relatedPlaylists.value = [
      { id: 2, name: '轻松下午茶', description: '适合下午茶时光的轻松音乐', playCount: 870000, cover: 'https://picsum.photos/id/2/200/200' },
      { id: 3, name: '怀旧金曲', description: '那些年我们一起听过的歌', playCount: 1530000, cover: 'https://picsum.photos/id/3/200/200' },
      { id: 4, name: '电音派对', description: '嗨翻全场的电音合集', playCount: 980000, cover: 'https://picsum.photos/id/4/200/200' },
      { id: 5, name: '民谣小调', description: '温暖治愈的民谣歌曲', playCount: 760000, cover: 'https://picsum.photos/id/5/200/200' }
    ]
  }
}

// 使用模拟数据
const useMockData = () => {
  const mockSongs = [
    { id: 1, name: '夜曲', artistName: '周杰伦', albumName: '十一月的萧邦', duration: 245, index: 1, mv: true },
    { id: 2, name: '起风了', artistName: '买辣椒也用券', albumName: '起风了', duration: 280, index: 2 },
    { id: 3, name: '海底', artistName: '一支榴莲', albumName: '海底', duration: 260, index: 3 },
    { id: 4, name: '孤勇者', artistName: '陈奕迅', albumName: '孤勇者', duration: 200, index: 4, mv: true },
    { id: 5, name: '一路向北', artistName: '周杰伦', albumName: '十一月的萧邦', duration: 230, index: 5, mv: true },
    { id: 6, name: '晴天', artistName: '周杰伦', albumName: '叶惠美', duration: 250, index: 6, mv: true }
  ]
  
  playlistDetail.value = {
    id: parseInt(playlistId.value),
    name: '华语流行经典',
    creator: {
      id: 1001, name: '音乐小编', avatar: 'https://picsum.photos/id/64/40/40'
    },
    createTime: new Date().toISOString(),
    cover: `https://picsum.photos/id/${playlistId.value}/300/300`,
    playCount: 1250000,
    collectCount: 87654,
    commentCount: 12345,
    description: '精选华语流行经典歌曲，带你回味那些年的美好时光。包括周杰伦、陈奕迅、林俊杰等华语乐坛实力唱将的经典作品。',
    songs: mockSongs
  }
  
  relatedPlaylists.value = [
    { id: 2, name: '轻松下午茶', description: '适合下午茶时光的轻松音乐', playCount: 870000, cover: 'https://picsum.photos/id/2/200/200' },
    { id: 3, name: '怀旧金曲', description: '那些年我们一起听过的歌', playCount: 1530000, cover: 'https://picsum.photos/id/3/200/200' },
    { id: 4, name: '电音派对', description: '嗨翻全场的电音合集', playCount: 980000, cover: 'https://picsum.photos/id/4/200/200' },
    { id: 5, name: '民谣小调', description: '温暖治愈的民谣歌曲', playCount: 760000, cover: 'https://picsum.photos/id/5/200/200' }
  ]
}

// 播放全部歌曲
const playAll = () => {
  if (playlistDetail.value && playlistDetail.value.songs.length > 0) {
    playerStore.setPlaylist(playlistDetail.value.songs)
    playerStore.setCurrentSong(playlistDetail.value.songs[0])
    playerStore.play()
  }
}

// 播放单首歌曲
const playSong = (song) => {
  playerStore.setCurrentSong(song)
  playerStore.setPlaylist(playlistDetail.value.songs)
  playerStore.play()
}

// 添加到我的播放列表
const addToMyPlaylist = (song) => {
  try {
    // 这里可以选择添加到现有播放列表或创建新的
    // 简单实现：添加到当前播放列表
    if (!playerStore.playlist.some(item => item.id === song.id)) {
      playerStore.addToPlaylist(song)
    }
    ElMessage.success('已添加到播放列表')
  } catch (error) {
    console.error('添加到播放列表失败:', error)
    ElMessage.error('添加失败，请稍后重试')
  }
}

// 收藏歌单
const collectPlaylist = () => {
  ElMessage.success('歌单收藏成功')
}

// 分享歌单
const sharePlaylist = () => {
  ElMessage.success('分享功能开发中...')
}

// 跳转到其他歌单
const goToPlaylist = (id) => {
  router.push(`/playlist/${id}`)
}

// 页面加载时获取播放列表详情
onMounted(() => {
  fetchPlaylistDetail()
})

// 监听播放列表ID变化
import { watch } from 'vue'
watch(playlistId, () => {
  fetchPlaylistDetail()
})
</script>

<style scoped>
.playlist-container {
  padding: 20px 40px;
}

.playlist-header {
  margin-bottom: 30px;
}

.playlist-main {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

.playlist-info-section {
  display: flex;
  gap: 30px;
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #f0f0f0;
}

.playlist-cover {
  width: 200px;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.playlist-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.playlist-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.playlist-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.4;
}

.playlist-meta {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
}

.creator-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-right: 8px;
}

.creator-name {
  color: #333;
  margin-right: 16px;
}

.create-time {
  color: #999;
}

.playlist-stats {
  margin-bottom: 16px;
  color: #999;
  font-size: 14px;
}

.divider {
  margin: 0 8px;
  color: #999;
}

.playlist-desc {
  margin-bottom: 24px;
  color: #666;
  line-height: 1.6;
  font-size: 14px;
}

.playlist-actions {
  display: flex;
  gap: 16px;
}

.song-list-section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 20px;
  color: #333;
  font-weight: normal;
  margin-right: 12px;
}

.song-count {
  color: #999;
  font-size: 14px;
}

.song-table {
  font-size: 14px;
}

.song-index {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.index-play-icon {
  color: #1890ff;
  font-size: 12px;
}

.song-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.song-name {
  color: #333;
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

.related-playlists-section {}

.related-playlists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.related-playlist-card {
  cursor: pointer;
  transition: all 0.3s;
}

.related-playlist-card:hover {
  transform: translateY(-4px);
}

.related-playlist-cover {
  position: relative;
  margin-bottom: 8px;
}

.cover-img {
  width: 100%;
  height: 150px;
  border-radius: 4px;
  object-fit: cover;
}

.related-play-count {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.related-playlist-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-playlist-desc {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.loading-state {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .playlist-container {
    padding: 10px 20px;
  }
  
  .playlist-info-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .playlist-cover {
    width: 150px;
    height: 150px;
  }
  
  .playlist-title {
    font-size: 24px;
  }
  
  .playlist-actions {
    justify-content: center;
  }
  
  .related-playlists-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .song-table {
    font-size: 12px;
  }
  
  .el-table-column--mini {
    display: none;
  }
}
</style>