<template>
  <div class="media-container page-container">
    <div class="page-header">
      <h1>音视频资源</h1>
      <div class="header-actions">
        <el-input v-model="searchQuery" placeholder="搜索音视频" prefix-icon="Search" class="search-input" @keyup.enter="handleSearch">
          <template #append>
            <el-button :icon="Search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
        <el-select v-model="mediaType" placeholder="筛选类型" class="type-select">
          <el-option label="全部" value=""></el-option>
          <el-option label="视频" value="video"></el-option>
          <el-option label="音频" value="audio"></el-option>
        </el-select>
      </div>
    </div>
    
    <el-row :gutter="24" class="media-list">
      <el-col :xs="24" :sm="12" :md="8" v-for="item in mediaList" :key="item.id">
        <el-card shadow="hover" class="media-card">
          <div class="media-thumbnail">
            <img v-if="item.coverUrl" :src="item.coverUrl" alt="封面" class="cover-image">
            <div v-else class="default-icon">
              <el-icon v-if="item.mediaType === 'video'" class="media-icon"><VideoPlay /></el-icon>
              <el-icon v-else class="media-icon"><Headset /></el-icon>
            </div>
            <span class="duration">{{ formatDuration(item.duration) }}</span>
          </div>
          <div class="card-body">
            <h3>{{ item.title }}</h3>
            <p class="description">{{ item.description }}</p>
            <div class="card-footer">
              <span class="category-tag">{{ item.category }}</span>
              <div class="stats-info">
                <span class="stat-item"><el-icon><Star /></el-icon>{{ item.likeCount || 0 }}</span>
                <span class="stat-item"><el-icon><Collection /></el-icon>{{ item.favoriteCount || 0 }}</span>
              </div>
              <el-button type="primary" size="small" @click="$router.push(`/media/${item.id}`)" class="detail-btn">查看详情</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <div class="pagination">
      <el-pagination
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        @current-change="handleCurrentChange">
      </el-pagination>
    </div>
  </div>
</template>

<script>
import { VideoPlay, Headset, Search, Star, Collection } from '@element-plus/icons-vue'

export default {
  name: 'Media',
  components: {
    VideoPlay,
    Headset,
    Search,
    Star,
    Collection
  },
  data() {
    return {
      mediaList: [],
      searchQuery: '',
      mediaType: '',
      total: 0,
      pageSize: 6,
      currentPage: 1,
      loading: false
    }
  },
  mounted() {
    this.getMediaList();
  },
  watch: {
    mediaType(val) {
      this.currentPage = 1;
      this.getMediaList();
    }
  },
  methods: {
    handleSearch() {
      this.currentPage = 1;
      this.getMediaList();
    },
    async getMediaList() {
      this.loading = true;
      try {
        let url = '/api/media/search';
        const params = {};
        if (this.searchQuery && this.searchQuery.trim()) {
          params.keyword = this.searchQuery;
        }
        if (this.mediaType) {
          params.type = this.mediaType;
        }
        const response = await this.$axios.get(url, { params });
        this.mediaList = response.data.map(item => ({
          id: item.id,
          title: item.title,
          mediaType: item.media_type || item.mediaType,
          fileUrl: (item.file_url || item.fileUrl || '').replace(/\\/g, '/'),
          coverUrl: (item.cover_url || item.coverUrl || '').replace(/\\/g, '/'),
          duration: item.duration,
          category: item.category,
          description: item.description,
          likeCount: item.likeCount || 0,
          favoriteCount: item.favoriteCount || 0
        }));
        this.total = this.mediaList.length;
      } catch (error) {
        console.error('获取媒体资源列表失败:', error);
        this.$message.error('获取媒体资源列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.getMediaList();
    },
    formatDuration(seconds) {
      if (!seconds || isNaN(seconds)) return '00:00';
      const minutes = Math.floor(seconds / 60);
      const remainingSeconds = seconds % 60;
      return `${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}`;
    }
  }
}
</script>

<style scoped>
.media-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  flex-wrap: wrap;
  gap: 16px;
}

.page-header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 700;
  position: relative;
  padding-left: 16px;
}

.page-header h1::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 2px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: 280px;
}

.type-select {
  width: 140px;
}

.media-list {
  margin-bottom: 32px;
}

.media-card {
  margin-bottom: 24px;
  border: none;
  transition: all 0.3s ease;
  overflow: hidden;
}

.media-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(30, 60, 114, 0.12);
}

.media-thumbnail {
  height: 180px;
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

.media-icon {
  font-size: 48px;
  color: #2a5298;
}

.duration {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.card-body {
  padding: 16px;
}

.card-body h3 {
  margin: 0 0 10px 0;
  font-size: 17px;
  color: #303133;
  font-weight: 600;
  line-height: 1.4;
}

.description {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-tag {
  background: linear-gradient(135deg, #e8f7ef, #d4f5e0);
  color: #2a9842;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.stats-info {
  display: flex;
  gap: 12px;
  align-items: center;
}

.stats-info .stat-item {
  display: flex;
  align-items: center;
  gap: 3px;
  color: #909399;
  font-size: 13px;
}

.stats-info .stat-item .el-icon {
  font-size: 14px;
}

.detail-btn {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border: none;
  border-radius: 6px;
}

.detail-btn:hover {
  background: linear-gradient(135deg, #2a5298, #1e3c72);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.3);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .header-actions {
    width: 100%;
  }

  .search-input {
    width: 100%;
  }

  .type-select {
    width: 100%;
  }

  .media-card {
    margin-bottom: 16px;
  }
}
</style>
