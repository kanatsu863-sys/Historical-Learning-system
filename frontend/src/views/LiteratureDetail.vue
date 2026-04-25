<template>
  <div class="literature-detail-container page-container">
    <el-card shadow="hover" class="literature-detail-card">
      <template #header>
        <div class="detail-header">
          <h1>{{ literature.title }}</h1>
          <div class="header-info">
            <span class="info-tag author-tag"><el-icon><User /></el-icon>{{ literature.author }}</span>
            <span class="info-tag period-tag"><el-icon><Clock /></el-icon>{{ literature.period }}</span>
            <span class="info-tag category-tag"><el-icon><Folder /></el-icon>{{ literature.category }}</span>
            <span class="info-tag views-tag"><el-icon><View /></el-icon>{{ literature.views }}</span>
          </div>
        </div>
      </template>
      
      <div class="detail-content">
        <div class="content-section">
          <h2>简介</h2>
          <p class="section-text">{{ literature.description || '暂无简介' }}</p>
        </div>
        
        <div class="content-section">
          <h2>原文</h2>
          <div class="original-text">
            <div class="paragraph" v-if="!showFullContent" v-html="(literature.content.length > 100 ? literature.content.substring(0, 100) + '...' : literature.content).replace(/\n/g, '<br>')"></div>
            <div class="paragraph" v-else v-html="literature.content.replace(/\n/g, '<br>')"></div>
            <el-button v-if="literature.content.length > 100" type="primary" link @click="showFullContent = !showFullContent" class="expand-btn">
              {{ showFullContent ? '收起内容' : '查看完整内容' }}
            </el-button>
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
        
        <div class="content-section">
          <h2>相关推荐</h2>
          <el-row :gutter="24" class="related-list">
            <el-col :xs="24" :sm="12" v-for="item in relatedLiterature" :key="item.id">
              <el-card shadow="hover" class="related-card" @click="$router.push(`/literature/${item.id}`)">
                <h3>{{ item.title }}</h3>
                <p class="related-description">{{ item.description }}</p>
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
import { User, Clock, Folder, View, ArrowLeft, Star, StarFilled, Collection, CollectionTag } from '@element-plus/icons-vue'

export default {
  name: 'LiteratureDetail',
  components: {
    User,
    Clock,
    Folder,
    View,
    ArrowLeft,
    Star,
    StarFilled,
    Collection,
    CollectionTag
  },
  data() {
    return {
      showFullContent: false,
      literature: {
        title: '',
        author: '',
        period: '',
        content: '',
        category: '',
        views: 0,
        description: '',
        likeCount: 0,
        favoriteCount: 0
      },
      relatedLiterature: [],
      loading: false,
      literatureId: '',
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
    this.literatureId = this.$route.params.id;
    this.getLiteratureDetail();
    this.getRelatedLiterature();
    this.checkLikeStatus();
    this.checkFavoriteStatus();
  },
  methods: {
    async getLiteratureDetail() {
      this.loading = true;
      try {
        const response = await this.$axios.get(`/api/literature/${this.literatureId}`);
        this.literature = response.data;
        this.likeCount = response.data.likeCount || 0;
        this.favoriteCount = response.data.favoriteCount || 0;
      } catch (error) {
        console.error('获取史料详情失败:', error);
        this.$message.error('获取史料详情失败');
      } finally {
        this.loading = false;
      }
    },
    async getRelatedLiterature() {
      try {
        const response = await this.$axios.get('/api/literature');
        this.relatedLiterature = response.data.filter(item => item.id !== parseInt(this.literatureId)).slice(0, 2);
      } catch (error) {
        console.error('获取相关史料失败:', error);
        this.relatedLiterature = [];
      }
    },
    async checkLikeStatus() {
      if (!this.userId) return;
      try {
        const response = await this.$axios.get('/api/likes/check', {
          params: { userId: this.userId, targetId: this.literatureId, targetType: 'literature' }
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
          params: { userId: this.userId, targetId: this.literatureId, targetType: 'literature' }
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
          targetId: parseInt(this.literatureId),
          targetType: 'literature'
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
          targetId: parseInt(this.literatureId),
          targetType: 'literature'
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
.literature-detail-container {
  max-width: 1200px;
  margin: 0 auto;
}

.literature-detail-card {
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

.author-tag {
  background: #e8eef7;
  color: #2a5298;
}

.period-tag {
  background: #f0f5e8;
  color: #52982a;
}

.category-tag {
  background: #f5e8e8;
  color: #982a52;
}

.views-tag {
  background: #f5f0e8;
  color: #986a2a;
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

.original-text {
  background: linear-gradient(135deg, #f8f9fc, #f0f2f8);
  padding: 24px;
  border-radius: 12px;
  border-left: 4px solid #2a5298;
}

.paragraph {
  line-height: 1.8;
  margin-bottom: 16px;
  text-indent: 2em;
  color: #303133;
  font-size: 15px;
}

.expand-btn {
  color: #2a5298;
  font-weight: 500;
}

.action-bar {
  margin-bottom: 32px;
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

.related-list {
  margin-top: 16px;
}

.related-card {
  height: 160px;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  margin-bottom: 16px;
}

.related-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(30, 60, 114, 0.12);
}

.related-card h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #303133;
  font-weight: 600;
}

.related-description {
  color: #606266;
  font-size: 14px;
  margin-bottom: 16px;
  flex: 1;
  line-height: 1.5;
}

.detail-btn {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border: none;
  border-radius: 6px;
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

  .related-card {
    height: auto;
    min-height: 140px;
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
