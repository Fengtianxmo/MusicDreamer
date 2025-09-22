import { defineStore } from 'pinia'

export const usePlayerStore = defineStore('player', {
  state: () => ({
    currentSong: null,
    playlist: [],
    isPlaying: false,
    currentTime: 0,
    volume: 80,
    isMuted: false,
    mode: 'sequence' // sequence, loop, random
  }),
  
  getters: {
    currentIndex: (state) => {
      if (!state.currentSong || state.playlist.length === 0) return -1
      return state.playlist.findIndex(song => song.id === state.currentSong.id)
    },
    totalTime: (state) => state.currentSong?.duration || 0,
    progress: (state) => {
      if (!state.currentSong || state.totalTime === 0) return 0
      return Math.min(100, (state.currentTime / state.totalTime) * 100)
    }
  },
  
  actions: {
    setCurrentSong(song) {
      this.currentSong = song
      this.currentTime = 0
    },
    
    setPlaylist(playlist) {
      this.playlist = playlist
    },
    
    addToPlaylist(song) {
      const exists = this.playlist.some(item => item.id === song.id)
      if (!exists) {
        this.playlist.push(song)
      }
    },
    
    removeFromPlaylist(songId) {
      const index = this.playlist.findIndex(song => song.id === songId)
      if (index !== -1) {
        this.playlist.splice(index, 1)
        // 如果删除的是当前播放歌曲，播放下一首
        if (this.currentSong && this.currentSong.id === songId) {
          this.playNext()
        }
      }
    },
    
    play() {
      this.isPlaying = true
    },
    
    pause() {
      this.isPlaying = false
    },
    
    togglePlay() {
      this.isPlaying = !this.isPlaying
    },
    
    setCurrentTime(time) {
      this.currentTime = Math.max(0, Math.min(time, this.totalTime))
    },
    
    setVolume(volume) {
      this.volume = Math.max(0, Math.min(100, volume))
      if (volume > 0) {
        this.isMuted = false
      }
    },
    
    toggleMute() {
      this.isMuted = !this.isMuted
    },
    
    setMode(mode) {
      this.mode = mode
    },
    
    playPrevious() {
      if (this.playlist.length === 0) return
      
      let index = this.currentIndex
      
      if (this.mode === 'random') {
        // 随机播放模式
        const randomIndex = Math.floor(Math.random() * this.playlist.length)
        this.setCurrentSong(this.playlist[randomIndex])
      } else {
        // 顺序播放和循环播放模式
        index = (index - 1 + this.playlist.length) % this.playlist.length
        this.setCurrentSong(this.playlist[index])
      }
      
      this.play()
    },
    
    playNext() {
      if (this.playlist.length === 0) return
      
      let index = this.currentIndex
      
      if (this.mode === 'random') {
        // 随机播放模式
        const randomIndex = Math.floor(Math.random() * this.playlist.length)
        this.setCurrentSong(this.playlist[randomIndex])
      } else {
        // 顺序播放和循环播放模式
        index = (index + 1) % this.playlist.length
        this.setCurrentSong(this.playlist[index])
      }
      
      this.play()
    },
    
    playSongAt(index) {
      if (index >= 0 && index < this.playlist.length) {
        this.setCurrentSong(this.playlist[index])
        this.play()
      }
    },
    
    clearPlaylist() {
      this.playlist = []
      this.currentSong = null
      this.isPlaying = false
    }
  }
})