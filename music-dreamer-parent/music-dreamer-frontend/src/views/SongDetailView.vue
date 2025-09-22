<template>
  <div class="song-detail-container">
    <div class="song-detail-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item><a href="/">首页</a></el-breadcrumb-item>
        <el-breadcrumb-item>歌曲详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    
    <div v-if="songDetail" class="song-detail-main">
      <div class="song-info-section">
        <div class="song-cover-large">
          <img :src="songDetail.cover || `https://picsum.photos/id/${songDetail.id}/400/400`" alt="歌曲封面">
        </div>
        
        <div class="song-info">
          <h1 class="song-title">{{ songDetail.name }}</h1>
          <div class="artist-info">
            <span class="artist-name">{{ songDetail.artistName }}</span>
            <span class="divider">·</span>
            <span class="album-name">{{ songDetail.albumName }}</span>
          </div>
          
          <div class="song-stats">
            <span class="play-count">播放: {{ formatCount(songDetail.playCount || 0) }}</span>
            <span class="divider">·</span>
            <span class="like-count">收藏: {{ formatCount(songDetail.likeCount || 0) }}</span>
          </div>
          
          <div class="song-actions">
            <el-button type="primary" size="large" @click="playSong" class="play-btn">
              <i class="el-icon-play"></i>
              播放
            </el-button>
            <el-button size="large" @click="addToPlaylist">
              <i class="el-icon-plus"></i>
              收藏
            </el-button>
            <el-button size="large" @click="shareSong">
              <i class="el-icon-share"></i>
              分享
            </el-button>
          </div>
          
          <div class="song-tags">
            <el-tag v-for="tag in songDetail.tags" :key="tag" size="small">{{ tag }}</el-tag>
          </div>
        </div>
      </div>
      
      <div class="lyrics-section">
        <div class="section-title">
          <h2>歌词</h2>
        </div>
        <div class="lyrics-container" ref="lyricsContainer">
          <div 
            v-for="(line, index) in lyrics" 
            :key="index" 
            class="lyrics-line" 
            :class="{ active: currentLineIndex === index }"
            @click="setCurrentTime(line.time)"
          >
            {{ line.text }}
          </div>
        </div>
      </div>
      
      <div class="related-songs-section">
        <div class="section-title">
          <h2>相关推荐</h2>
        </div>
        <div class="related-songs-list">
          <div 
            v-for="song in relatedSongs" 
            :key="song.id" 
            class="related-song-item"
            @click="playRelatedSong(song)"
          >
            <img :src="song.cover || `https://picsum.photos/id/${song.id}/80/80`" alt="歌曲封面" class="related-song-cover">
            <div class="related-song-info">
              <h3 class="related-song-name">{{ song.name }}</h3>
              <p class="related-song-artist">{{ song.artistName }}</p>
            </div>
            <button class="related-play-btn" @click.stop="playRelatedSong(song)">
              <i class="el-icon-play"></i>
            </button>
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
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute } from 'vue-router'
import { usePlayerStore } from '../store/modules/player'
import axios from '../utils/axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const playerStore = usePlayerStore()
const songDetail = ref(null)
const lyrics = ref([])
const currentLineIndex = ref(-1)
const lyricsContainer = ref(null)
const relatedSongs = ref([])

// 当前歌曲ID
const songId = computed(() => route.params.id)

// 格式化播放次数
const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

// 解析歌词
const parseLyrics = (lyricsText) => {
  const lyricLines = []
  const timeRegex = /\[(\d{2}):(\d{2}\.\d{2,3})\]/g
  let match
  
  while ((match = timeRegex.exec(lyricsText)) !== null) {
    const minutes = parseInt(match[1])
    const seconds = parseFloat(match[2])
    const time = minutes * 60 + seconds
    
    // 获取歌词文本
    const nextMatch = timeRegex.exec(lyricsText)
    const textStart = match.index + match[0].length
    const textEnd = nextMatch ? nextMatch.index : lyricsText.length
    const text = lyricsText.slice(textStart, textEnd).trim()
    
    if (text) {
      lyricLines.push({ time, text })
    }
  }
  
  // 按时间排序
  return lyricLines.sort((a, b) => a.time - b.time)
}

// 获取歌曲详情
const fetchSongDetail = async () => {
  try {
    const response = await axios.get(`/song/detail?id=${songId.value}`)
    if (response.code === 200) {
      songDetail.value = response.data
      
      // 解析歌词
      if (songDetail.value.lyrics) {
        lyrics.value = parseLyrics(songDetail.value.lyrics)
      } else {
        // 模拟歌词
        lyrics.value = [
          { time: 0, text: '（纯音乐，请欣赏）' }
        ]
      }
      
      // 获取相关推荐歌曲
      fetchRelatedSongs()
    }
  } catch (error) {
    console.error('获取歌曲详情失败:', error)
    ElMessage.error('获取歌曲详情失败')
    // 使用模拟数据
    useMockData()
  }
}

// 获取相关推荐歌曲
const fetchRelatedSongs = async () => {
  try {
    const response = await axios.get(`/song/related?id=${songId.value}&limit=6`)
    if (response.code === 200) {
      relatedSongs.value = response.data
    }
  } catch (error) {
    console.error('获取相关歌曲失败:', error)
    // 使用模拟数据
    relatedSongs.value = [
      { id: 2, name: '起风了', artistName: '买辣椒也用券', cover: 'https://picsum.photos/id/2/80/80' },
      { id: 3, name: '海底', artistName: '一支榴莲', cover: 'https://picsum.photos/id/3/80/80' },
      { id: 4, name: '孤勇者', artistName: '陈奕迅', cover: 'https://picsum.photos/id/4/80/80' },
      { id: 5, name: '一路向北', artistName: '周杰伦', cover: 'https://picsum.photos/id/5/80/80' },
      { id: 6, name: '晴天', artistName: '周杰伦', cover: 'https://picsum.photos/id/6/80/80' }
    ]
  }
}

// 使用模拟数据
const useMockData = () => {
  songDetail.value = {
    id: parseInt(songId.value),
    name: '测试歌曲',
    artistName: '测试歌手',
    albumName: '测试专辑',
    cover: `https://picsum.photos/id/${songId.value}/400/400`,
    playCount: 123456,
    likeCount: 7890,
    tags: ['流行', '测试'],
    lyrics: '[00:00.00]这是第一句歌词\n[00:05.00]这是第二句歌词\n[00:10.00]这是第三句歌词\n[00:15.00]这是第四句歌词\n[00:20.00]这是最后一句歌词'
  }
  
  lyrics.value = parseLyrics(songDetail.value.lyrics)
  
  relatedSongs.value = [
    { id: 2, name: '起风了', artistName: '买辣椒也用券', cover: 'https://picsum.photos/id/2/80/80' },
    { id: 3, name: '海底', artistName: '一支榴莲', cover: 'https://picsum.photos/id/3/80/80' },
    { id: 4, name: '孤勇者', artistName: '陈奕迅', cover: 'https://picsum.photos/id/4/80/80' },
    { id: 5, name: '一路向北', artistName: '周杰伦', cover: 'https://picsum.photos/id/5/80/80' },
    { id: 6, name: '晴天', artistName: '周杰伦', cover: 'https://picsum.photos/id/6/80/80' }
  ]
}

// 播放当前歌曲
const playSong = () => {
  if (songDetail.value) {
    playerStore.setCurrentSong(songDetail.value)
    playerStore.setPlaylist([songDetail.value, ...relatedSongs.value])
    playerStore.play()
  }
}

// 播放相关歌曲
const playRelatedSong = (song) => {
  playerStore.setCurrentSong(song)
  playerStore.setPlaylist([song, ...relatedSongs.value.filter(item => item.id !== song.id)])
  playerStore.play()
}

// 添加到播放列表
const addToPlaylist = () => {
  if (songDetail.value) {
    try {
      // 这里可以选择添加到现有播放列表或创建新的
      // 简单实现：添加到当前播放列表
      if (!playerStore.playlist.some(item => item.id === songDetail.value.id)) {
        playerStore.addToPlaylist(songDetail.value)
      }
      ElMessage.success('已添加到播放列表')
    } catch (error) {
      console.error('添加到播放列表失败:', error)
      ElMessage.error('添加失败，请稍后重试')
    }
  }
}

// 分享歌曲
const shareSong = () => {
  ElMessage.success('分享功能开发中...')
}

// 设置当前播放时间
const setCurrentTime = (time) => {
  // 这里需要与音频播放器交互，设置播放时间
  playerStore.setCurrentTime(time)
}

// 监听播放时间更新歌词高亮
watch(() => playerStore.currentTime, (newTime) => {
  if (lyrics.value.length === 0) return
  
  // 找到当前应该高亮的歌词行
  let currentIndex = -1
  for (let i = 0; i < lyrics.value.length; i++) {
    if (lyrics.value[i].time <= newTime) {
      currentIndex = i
    } else {
      break
    }
  }
  
  if (currentIndex !== currentLineIndex.value) {
    currentLineIndex.value = currentIndex
    
    // 滚动到当前歌词行
    if (lyricsContainer.value && currentIndex !== -1) {
      const lines = lyricsContainer.value.querySelectorAll('.lyrics-line')
      if (lines[currentIndex]) {
        const containerRect = lyricsContainer.value.getBoundingClientRect()
        const lineRect = lines[currentIndex].getBoundingClientRect()
        const scrollTop = lyricsContainer.value.scrollTop
        
        // 如果当前行不在可视区域中心，滚动到中心位置
        if (lineRect.top < containerRect.top + containerRect.height / 3 || 
            lineRect.bottom > containerRect.top + 2 * containerRect.height / 3) {
          lyricsContainer.value.scrollTo({
            top: scrollTop + lineRect.top - containerRect.top - containerRect.height / 2 + lineRect.height / 2,
            behavior: 'smooth'
          })
        }
      }
    }
  }
})

// 监听歌曲ID变化
watch(songId, () => {
  fetchSongDetail()
  currentLineIndex.value = -1
})

// 页面加载时获取歌曲详情
onMounted(() => {
  fetchSongDetail()
})
</script>

<style scoped>
.song-detail-container {
  padding: 20px 40px;
}

.song-detail-header {
  margin-bottom: 30px;
}

.song-detail-main {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

.song-info-section {
  display: flex;
  gap: 30px;
  margin-bottom: 40px;
}

.song-cover-large {
  width: 300px;
  height: 300px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.song-cover-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.song-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.song-title {
  font-size: 32px;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.4;
}

.artist-info {
  margin-bottom: 16px;
  font-size: 16px;
}

.artist-name {
  color: #333;
  font-weight: 500;
}

.divider {
  margin: 0 8px;
  color: #999;
}

.album-name {
  color: #999;
}

.song-stats {
  margin-bottom: 24px;
  color: #999;
  font-size: 14px;
}

.song-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.play-btn {
  background-color: #1890ff;
  border-color: #1890ff;
}

.play-btn:hover {
  background-color: #40a9ff;
  border-color: #40a9ff;
}

.song-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.lyrics-section {
  margin-bottom: 40px;
}

.section-title {
  margin-bottom: 20px;
}

.section-title h2 {
  font-size: 20px;
  color: #333;
  font-weight: normal;
}

.lyrics-container {
  max-height: 400px;
  overflow-y: auto;
  padding: 20px;
  background-color: #fafafa;
  border-radius: 4px;
  line-height: 2;
}

.lyrics-line {
  text-align: center;
  color: #666;
  font-size: 16px;
  cursor: pointer;
  padding: 4px 0;
  transition: all 0.3s;
}

.lyrics-line:hover {
  color: #1890ff;
}

.lyrics-line.active {
  color: #1890ff;
  font-size: 18px;
  font-weight: 500;
}

.related-songs-section {}

.related-songs-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.related-song-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #fafafa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.related-song-item:hover {
  background-color: #f0f0f0;
}

.related-song-cover {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  margin-right: 12px;
}

.related-song-info {
  flex: 1;
  min-width: 0;
}

.related-song-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-song-artist {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-play-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: rgba(24, 144, 255, 0.1);
  color: #1890ff;
  border: none;
  cursor: pointer;
  opacity: 0;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.related-song-item:hover .related-play-btn {
  opacity: 1;
}

.related-play-btn:hover {
  background-color: #1890ff;
  color: white;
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
  .song-detail-container {
    padding: 10px 20px;
  }
  
  .song-info-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .song-cover-large {
    width: 200px;
    height: 200px;
  }
  
  .song-title {
    font-size: 24px;
  }
  
  .song-actions {
    justify-content: center;
  }
  
  .related-songs-list {
    grid-template-columns: 1fr;
  }
}
</style>