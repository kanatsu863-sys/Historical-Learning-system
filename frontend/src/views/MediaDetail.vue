<template>
  <div class="media-detail-container page-container">
    <el-card shadow="hover" class="media-detail-card">
      <template #header>
        <div class="detail-header">
          <h1>{{ media.title }}</h1>
          <div class="header-info">
            <span class="info-tag category-tag"><el-icon><Folder /></el-icon>{{ media.category }}</span>
            <span class="info-tag duration-tag"><el-icon><Clock /></el-icon>{{ formatDurationCN(media.duration) }}</span>
            <span class="info-tag date-tag"><el-icon><Calendar /></el-icon>{{ formatPublishDate(media.publishDate) }}</span>
          </div>
        </div>
      </template>
      
      <div class="media-player">
        <div v-if="media.mediaType === 'audio'" class="audio-player-container">
          <div v-if="!media.fileUrl" class="no-media">
            <el-icon class="player-icon"><VideoPlay /></el-icon>
            <p>正在加载音频...</p>
          </div>
          <div v-else class="audio-container">
            <div class="audio-player-wrapper">
              <div class="audio-cover-wrapper">
                <div class="audio-cover" v-if="media.coverUrl">
                  <img :src="media.coverUrl" alt="音频封面" class="cover-image" />
                  <div class="cover-overlay" :class="{ 'playing': isPlaying }"></div>
                </div>
                <div class="audio-cover" v-else>
                  <el-icon class="headset-icon"><Headset /></el-icon>
                  <div class="cover-overlay" :class="{ 'playing': isPlaying }"></div>
                </div>
                <div class="wave-animation" v-if="isPlaying">
                  <div class="wave-bar" v-for="n in 5" :key="n" :style="{ animationDelay: n * 0.1 + 's' }"></div>
                </div>
              </div>
              <div class="audio-controls">
                <div class="control-buttons">
                  <el-button @click="togglePlay" class="play-button" :class="{ 'playing': isPlaying }" :icon="isPlaying ? 'VideoPause' : 'VideoPlay'" circle size="large"></el-button>
                </div>
                <div class="progress-section">
                  <div class="progress-container">
                    <span class="time-display">{{ formatTime(currentTime) }}</span>
                    <div class="progress-bar" @click="seek">
                      <div class="progress-fill" :style="{ width: progress + '%' }"></div>
                      <div class="progress-thumb" :style="{ left: progress + '%' }" @mousedown="startDrag"></div>
                    </div>
                    <span class="time-display">{{ formatTime(duration) }}</span>
                  </div>
                </div>
              </div>
              <audio ref="audioPlayer" @timeupdate="updateProgress" @loadedmetadata="updateDuration" @ended="onEnded" style="display: none;">
                <source :src="decodeURI(media.fileUrl)" type="audio/mpeg">
                您的浏览器不支持音频播放
              </audio>
            </div>
          </div>
        </div>
        <div v-else class="player-container">
          <div v-if="!media.fileUrl" class="no-media">
            <el-icon class="player-icon"><VideoPlay /></el-icon>
            <p>正在加载视频...</p>
          </div>
          <div v-else class="video-container">
            <video ref="videoPlayer" class="media-player-element" controls>
              <source :src="getVideoUrl()" type="video/mp4">
              您的浏览器不支持视频播放
            </video>
          </div>
        </div>
      </div>

      <div class="action-bar">
        <div class="action-buttons">
          <el-button
            :class="['action-btn', 'like-btn', { 'is-active': isLiked }]"
            @click="toggleLike"
            :loading="likeLoading"
          >
            <el-icon><component :is="isLiked ? 'StarFilled' : 'Star'" /></el-icon>
            <span>{{ isLiked ? '已点赞' : '点赞' }} {{ likeCount }}</span>
          </el-button>
          <el-button
            :class="['action-btn', 'favorite-btn', { 'is-active': isFavorited }]"
            @click="toggleFavorite"
            :loading="favoriteLoading"
          >
            <el-icon><component :is="isFavorited ? 'CollectionTag' : 'Collection'" /></el-icon>
            <span>{{ isFavorited ? '已收藏' : '收藏' }} {{ favoriteCount }}</span>
          </el-button>
        </div>
      </div>
      
      <div class="detail-content">
        <div class="content-section">
          <h2>内容简介</h2>
          <p class="section-text">{{ media.description }}</p>
        </div>
        
        <div class="content-section">
          <h2>相关信息</h2>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="资源类型">{{ media.mediaType === 'video' ? '视频' : '音频' }}</el-descriptions-item>
            <el-descriptions-item label="时长">{{ formatDurationCN(media.duration) }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ media.category }}</el-descriptions-item>
            <el-descriptions-item label="观看次数">{{ media.views }}次</el-descriptions-item>
            <el-descriptions-item label="发布日期">{{ formatPublishDate(media.publishDate) }}</el-descriptions-item>
            <el-descriptions-item label="点赞数">{{ likeCount }}个</el-descriptions-item>
            <el-descriptions-item label="收藏数">{{ favoriteCount }}个</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="content-section">
          <h2>相关推荐</h2>
          <el-row :gutter="24" class="related-list">
            <el-col :xs="24" :sm="12" v-for="item in relatedMedia" :key="item.id">
              <el-card shadow="hover" class="related-card" @click="$router.push(`/media/${item.id}`)">
                <div class="related-thumbnail">
                  <img v-if="item.coverUrl" :src="item.coverUrl" alt="封面" class="cover-image">
                  <div v-else class="default-icon">
                    <el-icon v-if="item.mediaType === 'video'" class="related-icon"><VideoPlay /></el-icon>
                    <el-icon v-else class="related-icon"><Headset /></el-icon>
                  </div>
                  <span class="duration-badge">{{ formatDurationShort(item.duration) }}</span>
                </div>
                <h3>{{ item.title }}</h3>
                <el-button type="primary" size="small" class="detail-btn">查看详情</el-button>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </div>
      
      <div class="detail-footer">
        <el-button @click="$router.go(-1)" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>返回列表
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import { VideoPlay, VideoPause, Headset, Folder, Clock, Calendar, ArrowLeft, Star, StarFilled, Collection, CollectionTag } from '@element-plus/icons-vue'

export default {
  name: 'MediaDetail',
  components: {
    VideoPlay,
    VideoPause,
    Headset,
    Folder,
    Clock,
    Calendar,
    ArrowLeft,
    Star,
    StarFilled,
    Collection,
    CollectionTag
  },
  data() {
    return {
      media: {
        title: '',
        mediaType: 'video',
        duration: '00:00',
        category: '',
        publishDate: '',
        views: 0,
        likeCount: 0,
        favoriteCount: 0,
        description: '',
        fileUrl: ''
      },
      relatedMedia: [],
      loading: false,
      mediaId: '',
      isPlaying: false,
      currentTime: 0,
      duration: 0,
      progress: 0,
      isDragging: false,
      isLiked: false,
      isFavorited: false,
      likeCount: 0,
      favoriteCount: 0,
      likeLoading: false,
      favoriteLoading: false
    }
  },
  computed: {
    userId() {
      return parseInt(localStorage.getItem('userId')) || 0
    }
  },
  mounted() {
    this.mediaId = this.$route.params.id;
    this.getMediaDetail();
    this.getRelatedMedia();
    this.checkLikeStatus();
    this.checkFavoriteStatus();
  },
  methods: {
    async getMediaDetail() {
      this.loading = true;
      try {
        const response = await this.$axios.get(`/api/media/${this.mediaId}`);
        const mediaData = response.data;
        if (mediaData.fileUrl) {
          mediaData.fileUrl = mediaData.fileUrl.replace(/\\/g, '/');
        }
        if (mediaData.coverUrl) {
          mediaData.coverUrl = mediaData.coverUrl.replace(/\\/g, '/');
        }
        this.media = mediaData;
        this.likeCount = mediaData.likeCount || 0;
        this.favoriteCount = mediaData.favoriteCount || 0;
      } catch (error) {
        console.error('获取媒体资源详情失败:', error);
        this.$message.error('获取媒体资源详情失败');
      } finally {
        this.loading = false;
      }
    },
    async getRelatedMedia() {
      try {
        const response = await this.$axios.get('/api/media');
        const allMedia = response.data.map(item => ({
          id: item.id,
          title: item.title,
          mediaType: item.media_type || item.mediaType,
          fileUrl: (item.file_url || item.fileUrl || '').replace(/\\/g, '/'),
          coverUrl: (item.cover_url || item.coverUrl || '').replace(/\\/g, '/'),
          duration: item.duration,
          category: item.category,
          description: item.description
        }));
        this.relatedMedia = allMedia.filter(item => item.id !== parseInt(this.mediaId)).slice(0, 2);
      } catch (error) {
        console.error('获取相关媒体资源失败:', error);
        this.relatedMedia = [];
      }
    },
    getVideoUrl() {
      let videoUrl = this.media.fileUrl;
      if (videoUrl.includes('\\')) {
        videoUrl = videoUrl.replace(/\\/g, '/');
      }
      if (!videoUrl.startsWith('http')) {
        videoUrl = 'http://localhost:8080' + videoUrl;
      }
      return videoUrl;
    },
    togglePlay() {
      const audio = this.$refs.audioPlayer;
      if (audio) {
        if (this.isPlaying) {
          audio.pause();
        } else {
          audio.play();
        }
        this.isPlaying = !this.isPlaying;
      }
    },
    updateProgress() {
      if (!this.isDragging) {
        const audio = this.$refs.audioPlayer;
        if (audio) {
          this.currentTime = audio.currentTime;
          this.duration = audio.duration;
          this.progress = (this.currentTime / this.duration) * 100 || 0;
        }
      }
    },
    updateDuration() {
      const audio = this.$refs.audioPlayer;
      if (audio) {
        this.duration = audio.duration;
      }
    },
    seek(event) {
      if (!this.isDragging) {
        const audio = this.$refs.audioPlayer;
        if (audio) {
          const progressBar = event.currentTarget;
          const rect = progressBar.getBoundingClientRect();
          const offsetX = event.clientX - rect.left;
          const percentage = offsetX / rect.width;
          const newTime = percentage * this.duration;
          audio.currentTime = newTime;
          this.progress = percentage * 100;
        }
      }
    },
    startDrag(event) {
      this.isDragging = true;
      event.preventDefault();
      
      const onMouseMove = (moveEvent) => {
        if (this.isDragging) {
          const audio = this.$refs.audioPlayer;
          if (audio) {
            const progressBar = document.querySelector('.progress-bar');
            if (progressBar) {
              const rect = progressBar.getBoundingClientRect();
              let offsetX = moveEvent.clientX - rect.left;
              offsetX = Math.max(0, Math.min(offsetX, rect.width));
              const percentage = offsetX / rect.width;
              this.progress = percentage * 100;
            }
          }
        }
      };
      
      const onMouseUp = () => {
        if (this.isDragging) {
          const audio = this.$refs.audioPlayer;
          if (audio) {
            const newTime = (this.progress / 100) * this.duration;
            audio.currentTime = newTime;
          }
          this.isDragging = false;
        }
        document.removeEventListener('mousemove', onMouseMove);
        document.removeEventListener('mouseup', onMouseUp);
      };
      
      document.addEventListener('mousemove', onMouseMove);
      document.addEventListener('mouseup', onMouseUp);
    },
    onEnded() {
      this.isPlaying = false;
      this.currentTime = 0;
      this.progress = 0;
    },
    formatTime(seconds) {
      if (!seconds || isNaN(seconds)) return '00:00';
      const mins = Math.floor(seconds / 60);
      const secs = Math.floor(seconds % 60);
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    },
    formatDurationCN(duration) {
      if (!duration) return '未知';
      const totalSeconds = typeof duration === 'string' ? this.parseDurationToSeconds(duration) : parseInt(duration);
      if (isNaN(totalSeconds) || totalSeconds <= 0) return '未知';
      const mins = Math.floor(totalSeconds / 60);
      const secs = totalSeconds % 60;
      if (mins > 0) {
        return secs > 0 ? `${mins}分${secs}秒` : `${mins}分`;
      }
      return `${secs}秒`;
    },
    formatDurationShort(duration) {
      if (!duration) return '00:00';
      const totalSeconds = typeof duration === 'string' ? this.parseDurationToSeconds(duration) : parseInt(duration);
      if (isNaN(totalSeconds) || totalSeconds <= 0) return '00:00';
      const mins = Math.floor(totalSeconds / 60);
      const secs = totalSeconds % 60;
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    },
    parseDurationToSeconds(str) {
      if (!str) return 0;
      if (typeof str === 'number') return str;
      const parts = String(str).split(':');
      if (parts.length === 2) {
        return parseInt(parts[0]) * 60 + parseInt(parts[1]);
      }
      if (parts.length === 3) {
        return parseInt(parts[0]) * 3600 + parseInt(parts[1]) * 60 + parseInt(parts[2]);
      }
      return parseInt(str) || 0;
    },
    formatPublishDate(date) {
      if (!date) return this.getCurrentDate();
      const d = new Date(date);
      if (isNaN(d.getTime())) return this.getCurrentDate();
      const year = d.getFullYear();
      const month = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    getCurrentDate() {
      const now = new Date();
      const year = now.getFullYear();
      const month = String(now.getMonth() + 1).padStart(2, '0');
      const day = String(now.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    async checkLikeStatus() {
      if (!this.userId) return;
      try {
        const response = await this.$axios.get('/api/likes/check', {
          params: { userId: this.userId, targetId: this.mediaId, targetType: 'media' }
        });
        this.isLiked = response.data.isLiked;
      } catch (error) {
        console.error('检查点赞状态失败:', error);
      }
    },
    async checkFavoriteStatus() {
      if (!this.userId) return;
      try {
        const response = await this.$axios.get('/api/favorites/check', {
          params: { userId: this.userId, targetId: this.mediaId, targetType: 'media' }
        });
        this.isFavorited = response.data.isFavorited;
      } catch (error) {
        console.error('检查收藏状态失败:', error);
      }
    },
    async toggleLike() {
      if (!this.userId) {
        this.$message.warning('请先登录');
        return;
      }
      this.likeLoading = true;
      try {
        const response = await this.$axios.post('/api/likes/toggle', {
          userId: this.userId,
          targetId: parseInt(this.mediaId),
          targetType: 'media'
        });
        this.isLiked = response.data.isLiked;
        this.likeCount = response.data.likeCount;
      } catch (error) {
        console.error('点赞操作失败:', error);
        this.$message.error('点赞操作失败');
      } finally {
        this.likeLoading = false;
      }
    },
    async toggleFavorite() {
      if (!this.userId) {
        this.$message.warning('请先登录');
        return;
      }
      this.favoriteLoading = true;
      try {
        const response = await this.$axios.post('/api/favorites', {
          userId: this.userId,
          targetId: parseInt(this.mediaId),
          targetType: 'media'
        });
        this.isFavorited = response.data.isFavorited;
        this.favoriteCount = response.data.favoriteCount;
      } catch (error) {
        console.error('收藏操作失败:', error);
        this.$message.error('收藏操作失败');
      } finally {
        this.favoriteLoading = false;
      }
    }
  }
}
</script>

<style scoped>
.media-detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.media-detail-card {
  margin-bottom: 32px;
  border: none;
}

.detail-header {
  text-align: center;
}

.detail-header h1 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 28px;
  font-weight: 700;
}

.header-info {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

.info-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 14px;
  border-radius: 14px;
  font-size: 13px;
  font-weight: 500;
}

.category-tag {
  background: linear-gradient(135deg, #e8f7ef, #d4f5e0);
  color: #2a9842;
}

.duration-tag {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
}

.date-tag {
  background: linear-gradient(135deg, #f5f0e8, #f0e4d4);
  color: #986a2a;
}

.media-player {
  margin: 32px 0;
}

.audio-player-container {
  margin: 0;
  padding: 0;
  border-radius: 16px;
  overflow: hidden;
}

.player-container {
  min-height: 400px;
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  border-radius: 12px;
  overflow: hidden;
}

.no-media {
  text-align: center;
}

.player-icon {
  font-size: 64px;
  margin-bottom: 20px;
  color: #4b6cb7;
}

.media-player-element {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.video-container {
  width: 100%;
  height: 100%;
  min-height: 400px;
  background-color: #000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.audio-container {
  width: 100%;
  padding: 40px;
  background: linear-gradient(135deg, #f8f9fc, #f0f2f8);
  border-radius: 16px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30px;
  box-shadow: 0 4px 20px rgba(30, 60, 114, 0.1);
}

.audio-player-wrapper {
  width: 100%;
  max-width: 800px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30px;
}

.audio-cover-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.audio-cover {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(30, 60, 114, 0.2);
  overflow: hidden;
  position: relative;
  transition: all 0.3s ease;
}

.audio-cover:hover {
  transform: scale(1.02);
  box-shadow: 0 12px 32px rgba(30, 60, 114, 0.3);
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(30, 60, 114, 0.1), rgba(42, 82, 152, 0.3));
  border-radius: 50%;
  transition: all 0.3s ease;
}

.cover-overlay.playing {
  background: linear-gradient(135deg, rgba(30, 60, 114, 0.2), rgba(42, 82, 152, 0.4));
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

.audio-cover .cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.headset-icon {
  font-size: 64px;
  color: white;
  z-index: 1;
}

.wave-animation {
  display: flex;
  align-items: flex-end;
  gap: 4px;
  height: 30px;
  margin-top: 10px;
}

.wave-bar {
  width: 4px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 2px;
  animation: wave 1.2s ease-in-out infinite;
  height: 10px;
}

@keyframes wave {
  0%, 100% {
    height: 10px;
  }
  50% {
    height: 25px;
  }
}

.audio-controls {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.control-buttons {
  display: flex;
  gap: 16px;
  align-items: center;
}

.play-button {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border: none;
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.3);
  transition: all 0.3s ease;
  width: 64px;
  height: 64px;
  font-size: 24px;
}

.play-button:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(30, 60, 114, 0.4);
}

.play-button.playing {
  background: linear-gradient(135deg, #2a5298, #1e3c72);
  animation: buttonPulse 2s infinite;
}

@keyframes buttonPulse {
  0%, 100% {
    box-shadow: 0 4px 12px rgba(30, 60, 114, 0.3);
  }
  50% {
    box-shadow: 0 8px 24px rgba(30, 60, 114, 0.5);
  }
}

.progress-section {
  width: 100%;
  max-width: 600px;
}

.progress-container {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 16px;
}

.time-display {
  font-size: 14px;
  color: #606266;
  min-width: 65px;
  text-align: center;
  font-family: 'Courier New', monospace;
  font-weight: 500;
}

.progress-bar {
  flex: 1;
  height: 6px;
  background: #e4e7ed;
  border-radius: 3px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
}

.progress-bar:hover {
  background: #d4d7de;
  height: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 3px;
  transition: width 0.3s ease;
  position: relative;
}

.progress-fill::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 20px;
  height: 100%;
  background: linear-gradient(90deg, rgba(42, 82, 152, 0.8), transparent);
  border-radius: 0 3px 3px 0;
}

.progress-thumb {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 18px;
  height: 18px;
  background: white;
  border: 3px solid #2a5298;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(30, 60, 114, 0.3);
  z-index: 2;
}

.progress-thumb:hover {
  transform: translate(-50%, -50%) scale(1.3);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.4);
  border-color: #1e3c72;
}

.action-bar {
  margin: 24px 0;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.action-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 24px;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: 2px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.like-btn:hover,
.like-btn.is-active {
  border-color: #f56c6c;
  color: #f56c6c;
  background: #fef0f0;
}

.like-btn.is-active {
  background: linear-gradient(135deg, #fef0f0, #fde2e2);
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.2);
}

.favorite-btn:hover,
.favorite-btn.is-active {
  border-color: #e6a23c;
  color: #e6a23c;
  background: #fdf6ec;
}

.favorite-btn.is-active {
  background: linear-gradient(135deg, #fdf6ec, #faecd8);
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.2);
}

.detail-content {
  margin-top: 32px;
}

.content-section {
  margin-bottom: 32px;
}

.content-section h2 {
  color: #303133;
  font-size: 20px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #2a5298;
  font-weight: 600;
}

.section-text {
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
}

.related-list {
  margin-top: 16px;
}

.related-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  margin-bottom: 16px;
}

.related-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(30, 60, 114, 0.12);
}

.related-thumbnail {
  height: 140px;
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.related-icon {
  font-size: 32px;
  color: #2a5298;
}

.duration-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.related-card h3 {
  margin: 12px 0 12px 0;
  font-size: 16px;
  color: #303133;
  font-weight: 600;
  padding: 0 12px;
}

.detail-btn {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border: none;
  border-radius: 6px;
  margin: 0 12px 12px;
}

.detail-btn:hover {
  background: linear-gradient(135deg, #2a5298, #1e3c72);
}

.detail-footer {
  margin-top: 32px;
  text-align: center;
}

.back-btn {
  border-radius: 8px;
  padding: 10px 24px;
  border-color: #2a5298;
  color: #2a5298;
}

.back-btn:hover {
  background: #e8eef7;
  border-color: #1e3c72;
  color: #1e3c72;
}

@media (max-width: 768px) {
  .header-info {
    gap: 8px;
  }

  .info-tag {
    font-size: 12px;
    padding: 3px 10px;
  }

  .detail-header h1 {
    font-size: 22px;
  }

  .player-container {
    min-height: 240px;
  }

  .video-container {
    min-height: 240px;
  }

  .action-buttons {
    flex-direction: column;
    align-items: center;
  }

  .action-btn {
    width: 200px;
    justify-content: center;
  }
}
</style>
