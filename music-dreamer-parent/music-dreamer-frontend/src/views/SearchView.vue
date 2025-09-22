<template>
  <div class="search-container">
    <div class="search-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item><a href="/">首页</a></el-breadcrumb-item>
        <el-breadcrumb-item>搜索</el-breadcrumb-item>
      </el-breadcrumb>
      
      <div class="search-input-wrapper">
        <el-input
          v-model="keyword"
          placeholder="搜索歌曲、歌手、歌单"
          prefix-icon="el-icon-search"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        />
        <el-button type="primary" @click="handleSearch" class="search-button">
          搜索
        </el-button>
      </div>
    </div>
    
    <div v-if="isSearching" class="loading-state">
      <el-empty description="搜索中..." />
    </div>
    
    <div v-else-if="!isSearching && hasSearched" class="search-results">
      <div class="search-tabs">
        <el-tabs v-model="activeTab" @tab-click="switchTab">
          <el-tab-pane label="全部" name="all"></el-tab-pane>
          <el-tab-pane label="歌曲" name="songs"></el-tab-pane>
          <el-tab-pane label="歌手" name="artists"></el-tab-pane>
          <el-tab-pane label="歌单" name="playlists"></el-tab-pane>
          <el-tab-pane label="专辑" name="albums"></el-tab-pane>
        </el-tabs>
      </div>
      
      <!-- 搜索结果内容 -->
      <div class="search-results-content">
        <!-- 全部结果 -->
        <div v-if="activeTab === 'all'">
          <!-- 歌曲结果 -->
          <div v-if="searchResults.songs && searchResults.songs.length > 0" class="result-section">
            <div class="section-title">
              <h3>歌曲</h3>
              <el-link @click="switchTabTo('songs')">查看全部</el-link>
            </div>
            <div class="songs-preview">
              <div 
                v-for="song in searchResults.songs.slice(0, 5)" 
                :key="song.id" 
                class="song-item" 
                @click="playSong(song)"
              >
                <img :src="song.cover || `https://picsum.photos/id/${song.id}/80/80`" alt="歌曲封面" class="song-cover">
                <div class="song-info">
                  <h4 class="song-name">{{ song.name }}</h4>
                  <p class="singer-name">{{ song.artistName }}</p>
                </div>
                <button class="play-btn" @click.stop="playSong(song)">
                  <i class="el-icon-play"></i>
                </button>
              </div>
            </div>
          </div>
          
          <!-- 歌手结果 -->
          <div v-if="searchResults.artists && searchResults.artists.length > 0" class="result-section">
            <div class="section-title">
              <h3>歌手</h3>
              <el-link @click="switchTabTo('artists')">查看全部</el-link>
            </div>
            <div class="artists-preview">
              <div 
                v-for="artist in searchResults.artists.slice(0, 4)" 
                :key="artist.id" 
                class="artist-item"
              >
                <img :src="artist.avatar || `https://picsum.photos/id/${artist.id + 50}/120/120`" alt="歌手头像" class="artist-avatar">
                <h4 class="artist-name">{{ artist.name }}</h4>
                <p class="artist-hot">{{ formatCount(artist.hotValue) }} 热度</p>
              </div>
            </div>
          </div>
          
          <!-- 歌单结果 -->
          <div v-if="searchResults.playlists && searchResults.playlists.length > 0" class="result-section">
            <div class="section-title">
              <h3>歌单</h3>
              <el-link @click="switchTabTo('playlists')">查看全部</el-link>
            </div>
            <div class="playlists-preview">
              <div 
                v-for="playlist in searchResults.playlists.slice(0, 4)" 
                :key="playlist.id" 
                class="playlist-item"
                @click="goToPlaylist(playlist.id)"
              >
                <div class="playlist-cover">
                  <img :src="playlist.cover || `https://picsum.photos/id/${playlist.id}/150/150`" alt="歌单封面" class="cover-img">
                  <div class="play-count">{{ formatCount(playlist.playCount) }}</div>
                </div>
                <h4 class="playlist-name">{{ playlist.name }}</h4>
              </div>
            </div>
          </div>
          
          <!-- 专辑结果 -->
          <div v-if="searchResults.albums && searchResults.albums.length > 0" class="result-section">
            <div class="section-title">
              <h3>专辑</h3>
              <el-link @click="switchTabTo('albums')">查看全部</el-link>
            </div>
            <div class="albums-preview">
              <div 
                v-for="album in searchResults.albums.slice(0, 4)" 
                :key="album.id" 
                class="album-item"
              >
                <img :src="album.cover || `https://picsum.photos/id/${album.id + 100}/150/150`" alt="专辑封面" class="album-cover">
                <h4 class="album-name">{{ album.name }}</h4>
                <p class="album-artist">{{ album.artistName }}</p>
              </div>
            </div>
          </div>
          
          <!-- 无结果提示 -->
          <div v-if="!hasAnyResults" class="no-results">
            <el-empty description="没有找到相关内容" />
          </div>
        </div>
        
        <!-- 歌曲结果 -->
        <div v-else-if="activeTab === 'songs'">
          <el-table 
            :data="searchResults.songs" 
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
                    icon="el-icon-plus" 
                    @click="addToMyPlaylist(scope.row)"
                    title="添加到我的播放列表"
                  ></el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          
          <div v-if="!searchResults.songs || searchResults.songs.length === 0" class="no-results">
            <el-empty description="没有找到相关歌曲" />
          </div>
        </div>
        
        <!-- 歌手结果 -->
        <div v-else-if="activeTab === 'artists'">
          <div class="artists-grid">
            <div 
              v-for="artist in searchResults.artists" 
              :key="artist.id" 
              class="artist-card"
            >
              <img :src="artist.avatar || `https://picsum.photos/id/${artist.id + 50}/200/200`" alt="歌手头像" class="artist-avatar">
              <h4 class="artist-name">{{ artist.name }}</h4>
              <p class="artist-hot">{{ formatCount(artist.hotValue) }} 热度</p>
            </div>
          </div>
          
          <div v-if="!searchResults.artists || searchResults.artists.length === 0" class="no-results">
            <el-empty description="没有找到相关歌手" />
          </div>
        </div>
        
        <!-- 歌单结果 -->
        <div v-else-if="activeTab === 'playlists'">
          <div class="playlists-grid">
            <div 
              v-for="playlist in searchResults.playlists" 
              :key="playlist.id" 
              class="playlist-card"
              @click="goToPlaylist(playlist.id)"
            >
              <div class="playlist-cover">
                <img :src="playlist.cover || `https://picsum.photos/id/${playlist.id}/200/200`" alt="歌单封面" class="cover-img">
                <div class="play-count">{{ formatCount(playlist.playCount) }}</div>
              </div>
              <h4 class="playlist-name">{{ playlist.name }}</h4>
              <p class="playlist-desc">{{ playlist.description }}</p>
            </div>
          </div>
          
          <div v-if="!searchResults.playlists || searchResults.playlists.length === 0" class="no-results">
            <el-empty description="没有找到相关歌单" />
          </div>
        </div>
        
        <!-- 专辑结果 -->
        <div v-else-if="activeTab === 'albums'">
          <div class="albums-grid">
            <div 
              v-for="album in searchResults.albums" 
              :key="album.id" 
              class="album-card"
            >
              <img :src="album.cover || `https://picsum.photos/id/${album.id + 100}/200/200`" alt="专辑封面" class="album-cover">
              <h4 class="album-name">{{ album.name }}</h4>
              <p class="album-artist">{{ album.artistName }}</p>
              <p class="album-date">{{ album.releaseDate }}</p>
            </div>
          </div>
          
          <div v-if="!searchResults.albums || searchResults.albums.length === 0" class="no-results">
            <el-empty description="没有找到相关专辑" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePlayerStore } from '../store/modules/player'
import axios from '../utils/axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const playerStore = usePlayerStore()

// 搜索关键词
const keyword = ref('')
// 搜索结果
const searchResults = ref({
  songs: [],
  artists: [],
  playlists: [],
  albums: []
})
// 当前激活的标签
const activeTab = ref('all')
// 是否正在搜索
const isSearching = ref(false)
// 是否已搜索
const hasSearched = ref(false)

// 检查是否有任何搜索结果
const hasAnyResults = computed(() => {
  return searchResults.value.songs.length > 0 || 
         searchResults.value.artists.length > 0 || 
         searchResults.value.playlists.length > 0 || 
         searchResults.value.albums.length > 0
})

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

// 处理搜索
const handleSearch = async () => {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  
  try {
    isSearching.value = true
    hasSearched.value = true
    
    // 执行搜索
    const response = await axios.get(`/search?keyword=${encodeURIComponent(keyword.value)}&type=all`)
    
    if (response.code === 200) {
      searchResults.value = response.data
    } else {
      // 使用模拟数据
      useMockData(keyword.value)
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请稍后重试')
    // 使用模拟数据
    useMockData(keyword.value)
  } finally {
    isSearching.value = false
  }
}

// 使用模拟数据
const useMockData = (keyword) => {
  // 模拟搜索结果
  const mockSongs = [
    { id: 1, name: `${keyword}测试歌曲1`, artistName: '测试歌手', albumName: '测试专辑', duration: 245, cover: 'https://picsum.photos/id/1/80/80', mv: true },
    { id: 2, name: `关于${keyword}的歌`, artistName: '测试歌手', albumName: '测试专辑', duration: 280, cover: 'https://picsum.photos/id/2/80/80' }
  ]
  
  const mockArtists = [
    { id: 1, name: `${keyword}歌手`, hotValue: 123456, avatar: 'https://picsum.photos/id/51/120/120' }
  ]
  
  const mockPlaylists = [
    { id: 1, name: `${keyword}精选`, description: `精选与${keyword}相关的歌曲`, playCount: 12345, cover: 'https://picsum.photos/id/1/150/150' },
    { id: 2, name: `关于${keyword}的歌单`, description: `关于${keyword}的热门歌曲集合`, playCount: 67890, cover: 'https://picsum.photos/id/2/150/150' }
  ]
  
  const mockAlbums = [
    { id: 1, name: `${keyword}专辑`, artistName: '测试歌手', releaseDate: '2023-01-01', cover: 'https://picsum.photos/id/101/150/150' }
  ]
  
  searchResults.value = {
    songs: mockSongs,
    artists: mockArtists,
    playlists: mockPlaylists,
    albums: mockAlbums
  }
}

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab.name
}

// 直接切换到指定标签
const switchTabTo = (tabName) => {
  activeTab.value = tabName
}

// 播放歌曲
const playSong = (song) => {
  playerStore.setCurrentSong(song)
  playerStore.setPlaylist([song, ...searchResults.value.songs.filter(item => item.id !== song.id)])
  playerStore.play()
}

// 添加到我的播放列表
const addToMyPlaylist = (song) => {
  try {
    if (!playerStore.playlist.some(item => item.id === song.id)) {
      playerStore.addToPlaylist(song)
    }
    ElMessage.success('已添加到播放列表')
  } catch (error) {
    console.error('添加到播放列表失败:', error)
    ElMessage.error('添加失败，请稍后重试')
  }
}

// 跳转到歌单详情
const goToPlaylist = (id) => {
  router.push(`/playlist/${id}`)
}

// 监听路由参数中的关键词
watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword && newKeyword !== keyword.value) {
    keyword.value = newKeyword
    handleSearch()
  }
})

// 页面加载时，如果有搜索关键词则自动搜索
onMounted(() => {
  const queryKeyword = route.query.keyword
  if (queryKeyword) {
    keyword.value = queryKeyword
    handleSearch()
  }
})
</script>

<style scoped>
.search-container {
  padding: 20px 40px;
}

.search-header {
  margin-bottom: 30px;
}

.search-input-wrapper {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.search-input {
  width: 400px;
}

.search-button {
  white-space: nowrap;
}

.loading-state,
.no-results {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

.search-results {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
}

.search-tabs {
  margin-bottom: 30px;
}

/* 全部结果样式 */
.result-section {
  margin-bottom: 30px;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title h3 {
  font-size: 18px;
  color: #333;
  font-weight: normal;
}

/* 歌曲预览 */
.songs-preview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.song-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #fafafa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.song-item:hover {
  background-color: #f0f0f0;
}

.song-cover {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  margin-right: 12px;
}

.song-info {
  flex: 1;
  min-width: 0;
}

.song-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.singer-name {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.play-btn {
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

.song-item:hover .play-btn {
  opacity: 1;
}

.play-btn:hover {
  background-color: #1890ff;
  color: white;
}

/* 歌手预览 */
.artists-preview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}

.artist-item {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.artist-item:hover {
  transform: translateY(-4px);
}

.artist-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  margin-bottom: 8px;
}

.artist-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.artist-hot {
  font-size: 12px;
  color: #999;
}

/* 歌单预览 */
.playlists-preview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.playlist-item {
  cursor: pointer;
  transition: all 0.3s;
}

.playlist-item:hover {
  transform: translateY(-4px);
}

.playlist-cover {
  position: relative;
  margin-bottom: 8px;
}

.cover-img {
  width: 100%;
  height: 150px;
  border-radius: 4px;
  object-fit: cover;
}

.play-count {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
}

.playlist-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 专辑预览 */
.albums-preview {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}

.album-item {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.album-item:hover {
  transform: translateY(-4px);
}

.album-cover {
  width: 120px;
  height: 120px;
  border-radius: 4px;
  margin-bottom: 8px;
}

.album-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.album-artist {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

/* 歌手网格 */
.artists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.artist-card {
  text-align: center;
  cursor: pointer;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
  transition: all 0.3s;
}

.artist-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.artist-card .artist-avatar {
  width: 120px;
  height: 120px;
}

/* 歌单网格 */
.playlists-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.playlist-card {
  cursor: pointer;
  transition: all 0.3s;
}

.playlist-card:hover {
  transform: translateY(-4px);
}

.playlist-card .playlist-cover {
  margin-bottom: 12px;
}

.playlist-card .cover-img {
  height: 200px;
}

.playlist-card .playlist-desc {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 专辑网格 */
.albums-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.album-card {
  text-align: center;
  cursor: pointer;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
  transition: all 0.3s;
}

.album-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.album-card .album-cover {
  width: 120px;
  height: 120px;
  margin-bottom: 12px;
}

.album-date {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-container {
    padding: 10px 20px;
  }
  
  .search-input {
    width: 100%;
  }
  
  .songs-preview,
  .playlists-preview,
  .albums-preview {
    grid-template-columns: 1fr;
  }
  
  .artists-preview {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .search-results {
    padding: 20px;
  }
  
  .song-table {
    font-size: 12px;
  }
  
  .el-table-column--mini {
    display: none;
  }
}
</style>