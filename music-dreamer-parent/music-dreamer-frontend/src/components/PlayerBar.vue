<template>
  <div class="player-bar" :class="{ 'player-bar-expanded': isExpanded }">
    <!-- 播放器主界面 -->
    <div v-if="!isExpanded" class="player-main">
      <!-- 当前播放歌曲信息 -->
      <div class="current-song-info">
        <img 
          :src="currentSong.cover || 'https://picsum.photos/id/64/80/80'" 
          alt="歌曲封面" 
          class="song-cover"
          @click="toggleExpand"
        >
        <div class="song-details" @click="toggleExpand">
          <h4 class="song-name" :title="currentSong.name">{{ currentSong.name || '暂无播放歌曲' }}</h4>
          <p class="artist-name" :title="currentSong.artistName">{{ currentSong.artistName || '' }}</p>
        </div>
        <div class="song-actions">
          <button 
            class="like-btn" 
            :class="{ 'liked': isCurrentSongLiked }" 
            @click="toggleLike"
            title="喜欢"
          >
            <i class="el-icon-heart"></i>
          </button>
          <button class="add-btn" @click="addToMyPlaylist" title="添加到播放列表">
            <i class="el-icon-plus"></i>
          </button>
        </div>
      </div>
      
      <!-- 播放控制 -->
      <div class="playback-controls">
        <button class="prev-btn" @click="playPrevious" title="上一首">
          <i class="el-icon-arrow-left"></i>
        </button>
        <button class="play-btn" @click="togglePlay" title="播放/暂停">
          <i v-if="isPlaying" class="el-icon-pause"></i>
          <i v-else class="el-icon-play"></i>
        </button>
        <button class="next-btn" @click="playNext" title="下一首">
          <i class="el-icon-arrow-right"></i>
        </button>
        
        <!-- 进度条 -->
        <div class="progress-container">
          <span class="current-time">{{ formatTime(currentTime) }}</span>
          <div class="progress-bar-wrapper">
            <div 
              class="progress-bar" 
              @click="updateProgress"
            >
              <div 
                class="progress-fill" 
                :style="{ width: `${progressPercentage}%` }"
              ></div>
              <div 
                class="progress-handle" 
                :style="{ left: `${progressPercentage}%` }"
                @mousedown="startDragHandle"
              ></div>
            </div>
          </div>
          <span class="total-time">{{ formatTime(totalTime) }}</span>
        </div>
      </div>
      
      <!-- 音量控制和其他选项 -->
      <div class="player-options">
        <button class="volume-btn" @click="toggleVolume" title="音量">
          <i v-if="volume === 0" class="el-icon-volume-off"></i>
          <i v-else-if="volume < 50" class="el-icon-volume-low"></i>
          <i v-else class="el-icon-volume-high"></i>
        </button>
        
        <div class="volume-slider-container" :class="{ 'volume-slider-visible': showVolumeSlider }">
          <div 
            class="volume-slider" 
            @click="updateVolume"
          >
            <div 
              class="volume-fill" 
              :style="{ height: `${volume}%` }"
            ></div>
            <div 
              class="volume-handle" 
              :style="{ bottom: `${volume}%` }"
              @mousedown="startDragVolumeHandle"
            ></div>
          </div>
        </div>
        
        <button class="mode-btn" @click="switchPlayMode" :title="getPlayModeTitle()">
          <i v-if="playMode === 'sequence'" class="el-icon-loop"></i>
          <i v-else-if="playMode === 'random'" class="el-icon-random"></i>
          <i v-else class="el-icon-refresh-left"></i>
        </button>
        
        <button class="playlist-btn" @click="toggleExpand" title="展开播放列表">
          <i class="el-icon-list"></i>
        </button>
      </div>
    </div>
    
    <!-- 展开的播放列表 -->
    <div v-else class="player-expanded">
      <div class="expanded-header">
        <h3 class="playlist-title">播放列表 ({{ playlist.length }})</h3>
        <button class="close-btn" @click="toggleExpand" title="收起">
          <i class="el-icon-close"></i>
        </button>
      </div>
      
      <div class="playlist-scroll-container">
        <div class="playlist-items">
          <div 
            v-for="(song, index) in playlist" 
            :key="song.id || index"
            class="playlist-item" 
            :class="{ 'active': index === currentIndex }"
            @click="playSongAtIndex(index)"
          >
            <div class="playlist-item-index">{{ index + 1 }}</div>
            <div class="playlist-item-info">
              <div class="playlist-item-name" :title="song.name">{{ song.name }}</div>
              <div class="playlist-item-artist" :title="song.artistName">{{ song.artistName }}</div>
            </div>
            <div class="playlist-item-actions">
              <button 
                class="playlist-item-like" 
                :class="{ 'liked': isSongLiked(song) }"
                @click.stop="toggleSongLike(song)"
                title="喜欢"
              >
                <i class="el-icon-heart"></i>
              </button>
              <button 
                class="playlist-item-delete" 
                @click.stop="removeFromPlaylist(index)"
                title="从播放列表移除"
              >
                <i class="el-icon-delete"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="expanded-footer">
        <button class="clear-btn" @click="clearPlaylist" title="清空播放列表">
          清空列表
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { usePlayerStore } from '../store/modules/player'
import { ElMessage } from 'element-plus'

const playerStore = usePlayerStore()

// 播放器状态
const isExpanded = ref(false)
const showVolumeSlider = ref(false)
const isDraggingHandle = ref(false)
const isDraggingVolumeHandle = ref(false)

// 计算属性 - 当前歌曲
const currentSong = computed(() => {
  return playerStore.currentSong || {}
})

// 计算属性 - 播放状态
const isPlaying = computed(() => {
  return playerStore.isPlaying
})

// 计算属性 - 播放列表
const playlist = computed(() => {
  return playerStore.playlist
})

// 计算属性 - 当前索引
const currentIndex = computed(() => {
  return playerStore.currentIndex
})

// 计算属性 - 当前时间
const currentTime = computed(() => {
  return playerStore.currentTime
})

// 计算属性 - 总时间
const totalTime = computed(() => {
  return playerStore.totalTime || 0
})

// 计算属性 - 进度百分比
const progressPercentage = computed(() => {
  if (totalTime.value === 0) return 0
  return Math.min((currentTime.value / totalTime.value) * 100, 100)
})

// 计算属性 - 音量
const volume = computed(() => {
  return playerStore.volume
})

// 计算属性 - 播放模式
const playMode = computed(() => {
  return playerStore.playMode
})

// 检查当前歌曲是否已喜欢
const isCurrentSongLiked = computed(() => {
  // 这里应该有判断逻辑，暂时返回false
  return false
})

// 判断指定歌曲是否已喜欢
const isSongLiked = (song) => {
  // 这里应该有判断逻辑，暂时返回false
  return false
}

// 格式化时间
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '0:00'
  
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = Math.floor(seconds % 60)
  return `${minutes}:${remainingSeconds < 10 ? '0' : ''}${remainingSeconds}`
}

// 获取播放模式标题
const getPlayModeTitle = () => {
  switch (playMode.value) {
    case 'sequence':
      return '顺序播放'
    case 'random':
      return '随机播放'
    case 'loop':
      return '单曲循环'
    default:
      return '顺序播放'
  }
}

// 切换播放/暂停
const togglePlay = () => {
  if (isPlaying.value) {
    playerStore.pause()
  } else {
    playerStore.play()
  }
}

// 播放上一首
const playPrevious = () => {
  playerStore.playPrevious()
}

// 播放下一首
const playNext = () => {
  playerStore.playNext()
}

// 在指定索引播放歌曲
const playSongAtIndex = (index) => {
  playerStore.setCurrentIndex(index)
  playerStore.play()
}

// 更新进度
const updateProgress = (event) => {
  if (isDraggingHandle.value) return
  
  const rect = event.currentTarget.getBoundingClientRect()
  const x = event.clientX - rect.left
  const percentage = (x / rect.width) * 100
  
  playerStore.setProgress(percentage)
}

// 开始拖动进度条
const startDragHandle = (event) => {
  event.preventDefault()
  isDraggingHandle.value = true
  
  const handleMouseMove = (moveEvent) => {
    const rect = document.querySelector('.progress-bar').getBoundingClientRect()
    const x = Math.max(0, Math.min(moveEvent.clientX - rect.left, rect.width))
    const percentage = (x / rect.width) * 100
    
    playerStore.setProgress(percentage)
  }
  
  const handleMouseUp = () => {
    isDraggingHandle.value = false
    document.removeEventListener('mousemove', handleMouseMove)
    document.removeEventListener('mouseup', handleMouseUp)
  }
  
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
}

// 更新音量
const updateVolume = (event) => {
  if (isDraggingVolumeHandle.value) return
  
  const rect = event.currentTarget.getBoundingClientRect()
  const y = rect.height - (event.clientY - rect.top)
  const percentage = Math.max(0, Math.min((y / rect.height) * 100, 100))
  
  playerStore.setVolume(percentage)
}

// 开始拖动音量条
const startDragVolumeHandle = (event) => {
  event.preventDefault()
  isDraggingVolumeHandle.value = true
  
  const handleMouseMove = (moveEvent) => {
    const rect = document.querySelector('.volume-slider').getBoundingClientRect()
    const y = Math.max(0, Math.min(rect.height - (moveEvent.clientY - rect.top), rect.height))
    const percentage = (y / rect.height) * 100
    
    playerStore.setVolume(percentage)
  }
  
  const handleMouseUp = () => {
    isDraggingVolumeHandle.value = false
    document.removeEventListener('mousemove', handleMouseMove)
    document.removeEventListener('mouseup', handleMouseUp)
  }
  
  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
}

// 切换音量显示
const toggleVolume = () => {
  showVolumeSlider.value = !showVolumeSlider.value
  
  // 点击其他地方关闭音量条
  if (showVolumeSlider.value) {
    setTimeout(() => {
      const handleClickOutside = () => {
        showVolumeSlider.value = false
        document.removeEventListener('click', handleClickOutside)
      }
      document.addEventListener('click', handleClickOutside)
    }, 0)
  }
}

// 切换播放模式
const switchPlayMode = () => {
  let newMode
  
  switch (playMode.value) {
    case 'sequence':
      newMode = 'random'
      ElMessage.success('随机播放')
      break
    case 'random':
      newMode = 'loop'
      ElMessage.success('单曲循环')
      break
    case 'loop':
    default:
      newMode = 'sequence'
      ElMessage.success('顺序播放')
      break
  }
  
  playerStore.setPlayMode(newMode)
}

// 切换展开/收起
const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

// 切换当前歌曲的喜欢状态
const toggleLike = () => {
  if (!currentSong.value.id) return
  
  try {
    // 这里应该有调用API的逻辑
    ElMessage.success(isCurrentSongLiked.value ? '已取消喜欢' : '已添加到我喜欢的音乐')
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 切换指定歌曲的喜欢状态
const toggleSongLike = (song) => {
  try {
    // 这里应该有调用API的逻辑
    ElMessage.success(isSongLiked(song) ? '已取消喜欢' : '已添加到我喜欢的音乐')
  } catch (error) {
    console.error('切换喜欢状态失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 添加到我的播放列表
const addToMyPlaylist = () => {
  if (!currentSong.value.id) return
  
  try {
    // 这里应该有调用API的逻辑
    ElMessage.success('已添加到我的播放列表')
  } catch (error) {
    console.error('添加到播放列表失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 从播放列表移除
const removeFromPlaylist = (index) => {
  try {
    playerStore.removeFromPlaylist(index)
    ElMessage.success('已从播放列表移除')
  } catch (error) {
    console.error('移除歌曲失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 清空播放列表
const clearPlaylist = () => {
  try {
    playerStore.clearPlaylist()
    ElMessage.success('播放列表已清空')
  } catch (error) {
    console.error('清空播放列表失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 监听键盘事件
const handleKeyDown = (event) => {
  // 空格播放/暂停
  if (event.code === 'Space' && event.target.tagName !== 'INPUT' && event.target.tagName !== 'TEXTAREA') {
    event.preventDefault()
    togglePlay()
  }
  
  // 左右箭头快进快退
  if (event.code === 'ArrowLeft' || event.code === 'ArrowRight') {
    event.preventDefault()
    const step = 5 // 5秒
    if (event.code === 'ArrowLeft') {
      playerStore.setProgress((currentTime.value - step) / totalTime.value * 100)
    } else {
      playerStore.setProgress((currentTime.value + step) / totalTime.value * 100)
    }
  }
}

// 组件挂载时添加事件监听
onMounted(() => {
  document.addEventListener('keydown', handleKeyDown)
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  document.removeEventListener('keydown', handleKeyDown)
})
</script>

<style scoped>
.player-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 80px;
  background-color: #2c3e50;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.2);
  z-index: 1000;
  transition: all 0.3s;
}

.player-bar-expanded {
  height: 400px;
}

/* 主播放器样式 */
.player-main {
  display: flex;
  align-items: center;
  width: 100%;
  height: 100%;
}

/* 当前播放歌曲信息 */
.current-song-info {
  display: flex;
  align-items: center;
  width: 250px;
  gap: 12px;
}

.song-cover {
  width: 56px;
  height: 56px;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s;
}

.song-cover:hover {
  transform: scale(1.05);
}

.song-details {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.song-name {
  font-size: 14px;
  color: white;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.artist-name {
  font-size: 12px;
  color: #999;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.song-actions {
  display: flex;
  gap: 12px;
}

.song-actions button {
  background: none;
  border: none;
  color: #999;
  font-size: 16px;
  cursor: pointer;
  transition: color 0.3s;
}

.song-actions button:hover {
  color: white;
}

.like-btn.liked {
  color: #ff4d4f;
}

/* 播放控制 */
.playback-controls {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
}

.playback-controls button {
  background: none;
  border: none;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.prev-btn,
.next-btn {
  font-size: 20px;
}

.prev-btn:hover,
.next-btn:hover {
  transform: scale(1.1);
}

.play-btn {
  font-size: 28px;
}

.play-btn:hover {
  transform: scale(1.1);
}

/* 进度条 */
.progress-container {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 400px;
}

.current-time,
.total-time {
  font-size: 12px;
  color: #999;
  min-width: 35px;
  text-align: center;
}

.progress-bar-wrapper {
  flex: 1;
  position: relative;
}

.progress-bar {
  height: 4px;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  cursor: pointer;
  position: relative;
  transition: background-color 0.3s;
}

.progress-bar:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.progress-fill {
  height: 100%;
  background-color: #1890ff;
  border-radius: 2px;
  position: absolute;
  top: 0;
  left: 0;
}

.progress-handle {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 12px;
  height: 12px;
  background-color: white;
  border-radius: 50%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  cursor: pointer;
  opacity: 0;
  transition: all 0.3s;
}

.progress-bar:hover .progress-handle {
  opacity: 1;
  transform: translate(-50%, -50%) scale(1.2);
}

/* 播放器选项 */
.player-options {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 200px;
}

.player-options button {
  background: none;
  border: none;
  color: #999;
  font-size: 18px;
  cursor: pointer;
  transition: color 0.3s;
}

.player-options button:hover {
  color: white;
}

/* 音量控制 */
.volume-slider-container {
  position: relative;
  opacity: 0;
  transition: opacity 0.3s;
}

.volume-slider-visible {
  opacity: 1;
}

.volume-slider {
  position: absolute;
  bottom: 60px;
  right: 0;
  width: 4px;
  height: 80px;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.volume-slider:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.volume-fill {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #1890ff;
  border-radius: 2px;
}

.volume-handle {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  width: 12px;
  height: 12px;
  background-color: white;
  border-radius: 50%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  cursor: pointer;
  opacity: 0;
  transition: all 0.3s;
}

.volume-slider:hover .volume-handle {
  opacity: 1;
  transform: translateX(-50%) scale(1.2);
}

/* 展开的播放列表 */
.player-expanded {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
}

.expanded-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.playlist-title {
  font-size: 16px;
  color: white;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  color: #999;
  font-size: 18px;
  cursor: pointer;
  transition: color 0.3s;
}

.close-btn:hover {
  color: white;
}

.playlist-scroll-container {
  flex: 1;
  overflow-y: auto;
  margin: 16px 0;
}

.playlist-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.playlist-item {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.playlist-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.playlist-item.active {
  background-color: rgba(24, 144, 255, 0.3);
}

.playlist-item-index {
  width: 30px;
  font-size: 12px;
  color: #999;
  text-align: center;
}

.playlist-item-info {
  flex: 1;
  min-width: 0;
}

.playlist-item-name {
  font-size: 14px;
  color: white;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.playlist-item-artist {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.playlist-item-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.playlist-item:hover .playlist-item-actions {
  opacity: 1;
}

.playlist-item-actions button {
  background: none;
  border: none;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.3s;
}

.playlist-item-actions button:hover {
  color: white;
}

.playlist-item-like.liked {
  color: #ff4d4f;
}

.expanded-footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.clear-btn {
  background: none;
  border: none;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.3s;
}

.clear-btn:hover {
  color: white;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .player-bar {
    padding: 0 10px;
  }
  
  .current-song-info {
    width: 200px;
    gap: 8px;
  }
  
  .song-cover {
    width: 48px;
    height: 48px;
  }
  
  .playback-controls {
    gap: 16px;
  }
  
  .progress-container {
    width: 200px;
    gap: 8px;
  }
  
  .player-options {
    gap: 12px;
    width: 150px;
  }
  
  .player-bar-expanded {
    height: 300px;
  }
  
  .playlist-item {
    padding: 6px 12px;
  }
  
  .playlist-item-index {
    width: 24px;
    font-size: 11px;
  }
  
  .playlist-item-name {
    font-size: 13px;
  }
  
  .playlist-item-artist {
    font-size: 11px;
  }
}

/* 滚动条样式 */
.playlist-scroll-container::-webkit-scrollbar {
  width: 6px;
}

.playlist-scroll-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.playlist-scroll-container::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.playlist-scroll-container::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}
</style>