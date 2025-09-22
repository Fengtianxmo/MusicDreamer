<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="logo">
        <h1>Music Dreamer</h1>
      </div>
      <nav class="nav">
        <ul>
          <li><a href="/" class="active">首页</a></li>
          <li><a href="#recommend">推荐</a></li>
          <li><a href="#rank">排行榜</a></li>
          <li><a href="#playlist">歌单</a></li>
          <li><a href="#singer">歌手</a></li>
        </ul>
      </nav>
      <div class="search-user">
        <div class="search-box">
          <input type="text" placeholder="搜索歌曲、歌手、歌单" @keyup.enter="handleSearch">
          <button @click="handleSearch"><i class="icon-search"></i></button>
        </div>
        <div v-if="!userStore.isAuthenticated" class="user-actions">
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
        </div>
        <div v-else class="user-info">
          <img :src="userStore.userInfo.avatar || defaultAvatar" alt="用户头像" class="avatar">
          <span>{{ userStore.userInfo.username }}</span>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 轮播图 -->
      <section class="carousel">
        <div class="carousel-inner">
          <div class="carousel-item active">
            <img src="https://picsum.photos/id/100/1200/400" alt="音乐推荐" class="carousel-img">
            <div class="carousel-caption">
              <h2>发现好音乐</h2>
              <p>每日为您推荐最热门的音乐</p>
            </div>
          </div>
          <div class="carousel-item">
            <img src="https://picsum.photos/id/101/1200/400" alt="热门歌单" class="carousel-img">
            <div class="carousel-caption">
              <h2>热门歌单</h2>
              <p>精选优质歌单，总有适合您的</p>
            </div>
          </div>
          <div class="carousel-item">
            <img src="https://picsum.photos/id/102/1200/400" alt="歌手推荐" class="carousel-img">
            <div class="carousel-caption">
              <h2>人气歌手</h2>
              <p>探索热门歌手的最新作品</p>
            </div>
          </div>
        </div>
        <div class="carousel-indicators">
          <span class="indicator active" @click="setActiveSlide(0)"></span>
          <span class="indicator" @click="setActiveSlide(1)"></span>
          <span class="indicator" @click="setActiveSlide(2)"></span>
        </div>
      </section>

      <!-- 每日推荐 -->
      <section id="recommend" class="recommend-section">
        <div class="section-header">
          <h2>每日推荐</h2>
          <a href="#" class="more-link">查看更多</a>
        </div>
        <div class="recommend-list">
          <div v-for="song in recommendSongs" :key="song.id" class="song-item" @click="playSong(song)">
            <img :src="song.cover || `https://picsum.photos/id/${song.id}/200/200`" alt="歌曲封面" class="song-cover">
            <div class="song-info">
              <h3 class="song-name">{{ song.name }}</h3>
              <p class="singer-name">{{ song.artistName }}</p>
            </div>
            <button class="play-btn" @click.stop="playSong(song)"><i class="icon-play"></i></button>
          </div>
        </div>
      </section>

      <!-- 热门排行榜 -->
      <section id="rank" class="rank-section">
        <div class="section-header">
          <h2>热门排行榜</h2>
          <a href="#" class="more-link">查看更多</a>
        </div>
        <div class="rank-container">
          <div v-for="(rankItem, index) in rankList" :key="index" class="rank-item">
            <div class="rank-header">
              <span class="rank-number">{{ index + 1 }}</span>
              <h3 class="rank-name">{{ rankItem.name }}</h3>
              <a href="#" class="listen-btn">播放</a>
            </div>
            <ul class="rank-songs">
              <li v-for="(song, songIndex) in rankItem.songs" :key="songIndex" class="rank-song-item">
                <span class="song-rank">{{ songIndex + 1 }}</span>
                <div class="song-detail">
                  <span class="song-title">{{ song.name }}</span>
                  <span class="song-artist">{{ song.artistName }}</span>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </section>

      <!-- 热门歌单 -->
      <section id="playlist" class="playlist-section">
        <div class="section-header">
          <h2>热门歌单</h2>
          <a href="#" class="more-link">查看更多</a>
        </div>
        <div class="playlist-grid">
          <div v-for="playlist in playlists" :key="playlist.id" class="playlist-card" @click="goToPlaylist(playlist.id)">
            <div class="playlist-cover">
              <img :src="playlist.cover || `https://picsum.photos/id/${playlist.id}/300/300`" alt="歌单封面" class="cover-img">
              <div class="play-count">{{ formatCount(playlist.playCount) }}</div>
            </div>
            <h3 class="playlist-name">{{ playlist.name }}</h3>
            <p class="playlist-desc">{{ playlist.description }}</p>
          </div>
        </div>
      </section>

      <!-- 热门歌手 -->
      <section id="singer" class="singer-section">
        <div class="section-header">
          <h2>热门歌手</h2>
          <a href="#" class="more-link">查看更多</a>
        </div>
        <div class="singer-list">
          <div v-for="singer in singers" :key="singer.id" class="singer-item">
            <img :src="singer.avatar || `https://picsum.photos/id/${singer.id + 50}/200/200`" alt="歌手头像" class="singer-avatar">
            <h3 class="singer-name">{{ singer.name }}</h3>
            <p class="singer-hot">{{ formatCount(singer.hotValue) }} 热度</p>
          </div>
        </div>
      </section>
    </main>

    <!-- 底部播放器 -->
    <footer class="player-footer" v-if="playerStore.currentSong">
      <div class="player-info">
        <img :src="playerStore.currentSong.cover || `https://picsum.photos/id/${playerStore.currentSong.id}/60/60`" alt="当前歌曲" class="current-song-img">
        <div class="song-detail">
          <h4 class="current-song-name">{{ playerStore.currentSong.name }}</h4>
          <p class="current-artist-name">{{ playerStore.currentSong.artistName }}</p>
        </div>
      </div>
      <div class="player-controls">
        <button class="control-btn" @click="playerStore.playPrevious"><i class="icon-prev"></i></button>
        <button class="play-btn" @click="playerStore.togglePlay">
          <i v-if="playerStore.isPlaying" class="icon-pause"></i>
          <i v-else class="icon-play"></i>
        </button>
        <button class="control-btn" @click="playerStore.playNext"><i class="icon-next"></i></button>
      </div>
      <div class="player-progress">
        <span class="current-time">{{ formatTime(playerStore.currentTime) }}</span>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: playerStore.progress + '%' }"></div>
        </div>
        <span class="total-time">{{ formatTime(playerStore.totalTime) }}</span>
      </div>
      <div class="player-volume">
        <button class="volume-btn" @click="playerStore.toggleMute"><i v-if="playerStore.isMuted" class="icon-muted"></i><i v-else class="icon-volume"></i></button>
        <div class="volume-bar">
          <div class="volume-fill" :style="{ width: playerStore.volume + '%' }"></div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/modules/user'
import { usePlayerStore } from '../store/modules/player'
import axios from '../utils/axios'

// 状态管理
const userStore = useUserStore()
const playerStore = usePlayerStore()
const router = useRouter()

// 默认头像
const defaultAvatar = 'https://picsum.photos/id/64/40/40'

// 模拟数据 - 推荐歌曲
const recommendSongs = ref([
  { id: 1, name: '夜曲', artistName: '周杰伦', cover: 'https://picsum.photos/id/1/200/200' },
  { id: 2, name: '起风了', artistName: '买辣椒也用券', cover: 'https://picsum.photos/id/2/200/200' },
  { id: 3, name: '海底', artistName: '一支榴莲', cover: 'https://picsum.photos/id/3/200/200' },
  { id: 4, name: '孤勇者', artistName: '陈奕迅', cover: 'https://picsum.photos/id/4/200/200' },
  { id: 5, name: '一路向北', artistName: '周杰伦', cover: 'https://picsum.photos/id/5/200/200' },
  { id: 6, name: '晴天', artistName: '周杰伦', cover: 'https://picsum.photos/id/6/200/200' }
])

// 模拟数据 - 排行榜
const rankList = ref([
  {
    id: 1, name: '飙升榜', songs: [
      { id: 1, name: '夜曲', artistName: '周杰伦' },
      { id: 2, name: '起风了', artistName: '买辣椒也用券' },
      { id: 3, name: '海底', artistName: '一支榴莲' }
    ]
  },
  {
    id: 2, name: '新歌榜', songs: [
      { id: 4, name: '孤勇者', artistName: '陈奕迅' },
      { id: 5, name: '一路向北', artistName: '周杰伦' },
      { id: 6, name: '晴天', artistName: '周杰伦' }
    ]
  }
])

// 模拟数据 - 歌单
const playlists = ref([
  { id: 1, name: '华语流行经典', description: '精选华语流行经典歌曲', playCount: 1250000 },
  { id: 2, name: '轻松下午茶', description: '适合下午茶时光的轻松音乐', playCount: 870000 },
  { id: 3, name: '怀旧金曲', description: '那些年我们一起听过的歌', playCount: 1530000 },
  { id: 4, name: '电音派对', description: '嗨翻全场的电音合集', playCount: 980000 },
  { id: 5, name: '民谣小调', description: '温暖治愈的民谣歌曲', playCount: 760000 },
  { id: 6, name: '影视金曲', description: '经典影视作品中的音乐', playCount: 1120000 }
])

// 模拟数据 - 歌手
const singers = ref([
  { id: 1, name: '周杰伦', hotValue: 9800000 },
  { id: 2, name: '陈奕迅', hotValue: 8700000 },
  { id: 3, name: '林俊杰', hotValue: 7600000 },
  { id: 4, name: 'Taylor Swift', hotValue: 9200000 },
  { id: 5, name: '李荣浩', hotValue: 6900000 },
  { id: 6, name: '薛之谦', hotValue: 6500000 }
])

// 轮播图相关
const currentSlide = ref(0)
const slides = ref([...document.querySelectorAll('.carousel-item')])
const indicators = ref([...document.querySelectorAll('.indicator')])

// 设置活动轮播图
const setActiveSlide = (index) => {
  currentSlide.value = index
  updateCarousel()
}

// 更新轮播图状态
const updateCarousel = () => {
  slides.value.forEach((slide, index) => {
    slide.classList.toggle('active', index === currentSlide.value)
  })
  indicators.value.forEach((indicator, index) => {
    indicator.classList.toggle('active', index === currentSlide.value)
  })
}

// 播放歌曲
const playSong = (song) => {
  // 设置当前歌曲
  playerStore.setCurrentSong(song)
  // 如果当前没有播放列表或当前歌曲不在播放列表中，创建包含当前歌曲的播放列表
  if (playerStore.playlist.length === 0 || !playerStore.playlist.some(item => item.id === song.id)) {
    playerStore.setPlaylist([song, ...recommendSongs.value.filter(item => item.id !== song.id)])
  }
  // 播放
  playerStore.play()
}

// 跳转到歌单详情
const goToPlaylist = (id) => {
  router.push(`/playlist/${id}`)
}

// 处理搜索
const handleSearch = () => {
  const searchInput = document.querySelector('.search-box input')
  const keyword = searchInput.value.trim()
  if (keyword) {
    router.push({ path: '/search', query: { keyword } })
  }
}

// 格式化播放次数
const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

// 格式化时间
const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = Math.floor(seconds % 60)
  return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`
}

// 生命周期钩子
onMounted(() => {
  // 初始化轮播图
  slides.value = [...document.querySelectorAll('.carousel-item')]
  indicators.value = [...document.querySelectorAll('.indicator')]
  
  // 自动轮播
  setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % 3
    updateCarousel()
  }, 5000)
  
  // 如果用户已登录，获取用户信息
  if (userStore.token) {
    userStore.fetchUserInfo()
  }
  
  // 这里可以添加实际数据获取的逻辑
  // fetchRecommendSongs()
  // fetchPlaylists()
  // fetchSingers()
})

// 获取推荐歌曲的方法（实际项目中使用）
const fetchRecommendSongs = async () => {
  try {
    const response = await axios.get('/song/recommend?limit=6')
    if (response.code === 200) {
      recommendSongs.value = response.data
    }
  } catch (error) {
    console.error('获取推荐歌曲失败:', error)
  }
}
</script>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 主页容器 - 使用登录界面相同的渐变背景 */
.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1DB954 0%, #191414 100%);
  background-size: 200% 200%;
  animation: gradientBG 15s ease infinite;
  position: relative;
  overflow: hidden;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  display: flex;
  flex-direction: column;
}

/* 背景动画效果（从登录页面继承） */
@keyframes gradientBG {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

/* 顶部导航栏 */
.header {
  background-color: rgba(25, 20, 20, 0.8);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0 40px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.logo h1 {
  color: #1DB954;
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(135deg, #1DB954, #16a34a);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.nav ul {
  display: flex;
  list-style: none;
}

.nav li {
  margin: 0 20px;
}

.nav a {
  text-decoration: none;
  color: rgba(255, 255, 255, 0.8);
  font-size: 16px;
  transition: color 0.3s;
  padding: 8px 0;
  position: relative;
}

.nav a:hover,
.nav a.active {
  color: #1DB954;
}

.nav a.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #1DB954;
}

.search-user {
  display: flex;
  align-items: center;
}

.search-box {
  position: relative;
  margin-right: 20px;
}

.search-box input {
  width: 200px;
  height: 36px;
  padding: 0 12px 0 36px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 18px;
  outline: none;
  transition: all 0.3s;
  background-color: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.search-box input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.search-box input:focus {
  width: 240px;
  border-color: #1DB954;
  background-color: rgba(255, 255, 255, 0.15);
  box-shadow: 0 0 0 2px rgba(29, 185, 84, 0.3);
}

.search-box button {
  position: absolute;
  left: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: color 0.3s;
}

.search-box button:hover {
  color: #1DB954;
}

.user-actions {
  display: flex;
  gap: 10px;
}

.user-actions a {
  text-decoration: none;
  color: rgba(255, 255, 255, 0.8);
  padding: 6px 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  transition: all 0.3s;
  background-color: rgba(255, 255, 255, 0.05);
}

.user-actions a:hover {
  color: #1DB954;
  border-color: #1DB954;
  background-color: rgba(29, 185, 84, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info span {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  cursor: pointer;
  border: 2px solid rgba(255, 255, 255, 0.2);
}

/* 主内容区 */
.main-content {
  flex: 1;
  padding: 20px 40px;
  position: relative;
  z-index: 1;
}

/* 轮播图 */
.carousel {
  position: relative;
  width: 100%;
  height: 400px;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 40px;
}

.carousel-inner {
  position: relative;
  width: 100%;
  height: 100%;
}

.carousel-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 0.5s;
}

.carousel-item.active {
  opacity: 1;
  z-index: 1;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  padding: 40px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: white;
}

.carousel-caption h2 {
  font-size: 32px;
  margin-bottom: 10px;
}

.carousel-caption p {
  font-size: 16px;
  opacity: 0.9;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  right: 20px;
  display: flex;
  gap: 8px;
  z-index: 2;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s;
}

.indicator.active {
  background-color: white;
  transform: scale(1.2);
}

/* 区域标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 24px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: normal;
}

.more-link {
  text-decoration: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
  transition: color 0.3s;
}

.more-link:hover {
  color: #1DB954;
}

/* 推荐歌曲 */
.recommend-list {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.song-item {
  background-color: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.song-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  background-color: rgba(255, 255, 255, 0.08);
}

.song-cover {
  width: 160px;
  height: 160px;
  border-radius: 4px;
  margin-bottom: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.song-info {
  text-align: left;
}

.song-name {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.singer-name {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.play-btn {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: rgba(29, 185, 84, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  opacity: 0;
  transition: all 0.3s;
}

.song-item:hover .play-btn {
  opacity: 1;
  transform: translateY(-4px);
}

/* 排行榜 */
.rank-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.rank-item {
  background-color: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 20px;
}

.rank-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.rank-number {
  font-size: 24px;
  font-weight: bold;
  color: #1DB954;
  margin-right: 12px;
}

.rank-name {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
  flex: 1;
}

.listen-btn {
  padding: 4px 12px;
  background-color: #1DB954;
  color: white;
  border-radius: 16px;
  text-decoration: none;
  font-size: 12px;
  transition: background-color 0.3s;
}

.listen-btn:hover {
  background-color: #16a34a;
}

.rank-songs {
  list-style: none;
}

.rank-song-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.song-rank {
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin-right: 12px;
}

.song-detail {
  flex: 1;
  overflow: hidden;
}

.song-title {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.song-artist {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 歌单 */
.playlist-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.playlist-card {
  background-color: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.playlist-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  background-color: rgba(255, 255, 255, 0.08);
}

.playlist-cover {
  position: relative;
  margin-bottom: 12px;
}

.cover-img {
  width: 100%;
  height: 200px;
  border-radius: 4px;
  object-fit: cover;
}

.play-count {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
}

.playlist-name {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.playlist-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 歌手 */
.singer-list {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.singer-item {
  text-align: center;
  cursor: pointer;
  padding: 16px;
  background-color: white;
  border-radius: 8px;
  transition: all 0.3s;
}

.singer-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.singer-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  margin-bottom: 12px;
}

.singer-name {
  font-size: 16px;
  color: #333;
  margin-bottom: 4px;
}

.singer-hot {
  font-size: 12px;
  color: #999;
}

/* 底部播放器 */
.player-footer {
  background-color: white;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
  padding: 12px 40px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.player-info {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 240px;
}

.current-song-img {
  width: 60px;
  height: 60px;
  border-radius: 4px;
}

.current-song-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.current-artist-name {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.player-controls {
  display: flex;
  align-items: center;
  gap: 20px;
}

.control-btn {
  background: none;
  border: none;
  font-size: 20px;
  color: #666;
  cursor: pointer;
  transition: color 0.3s;
}

.control-btn:hover {
  color: #1DB954;
}

.player-controls .play-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #1DB954;
  color: white;
  border: none;
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.3s;
}

.player-controls .play-btn:hover {
  background-color: #16a34a;
}

.player-progress {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-time,
.total-time {
  font-size: 12px;
  color: #999;
  width: 40px;
}

.progress-bar {
  flex: 1;
  height: 4px;
  background-color: #e8e8e8;
  border-radius: 2px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.progress-fill {
  height: 100%;
  background-color: #1DB954;
  border-radius: 2px;
  transition: width 0.1s;
}

.progress-bar:hover .progress-fill {
  background-color: #16a34a;
}

.player-volume {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 120px;
}

.volume-btn {
  background: none;
  border: none;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  transition: color 0.3s;
}

.volume-btn:hover {
  color: #1DB954;
}

.volume-bar {
  flex: 1;
  height: 4px;
  background-color: #e8e8e8;
  border-radius: 2px;
  overflow: hidden;
  cursor: pointer;
}

.volume-fill {
  height: 100%;
  background-color: #666;
  border-radius: 2px;
  transition: width 0.1s;
}

.volume-bar:hover .volume-fill {
  background-color: #1DB954;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .recommend-list,
  .singer-list {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .playlist-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 20px;
  }
  
  .nav {
    display: none;
  }
  
  .search-box input {
    width: 150px;
  }
  
  .main-content {
    padding: 20px;
  }
  
  .carousel {
    height: 200px;
  }
  
  .carousel-caption h2 {
    font-size: 20px;
  }
  
  .recommend-list,
  .singer-list {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .playlist-grid {
    grid-template-columns: 1fr;
  }
  
  .rank-container {
    grid-template-columns: 1fr;
  }
}
</style>