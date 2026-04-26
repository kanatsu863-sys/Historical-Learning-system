<template>
  <div class="user-profile-container">
    <el-card shadow="hover" class="profile-header-card">
      <div class="profile-header">
        <div class="profile-avatar">
          <el-avatar :size="100" :src="profile.avatar ? (profile.avatar.startsWith('http') || profile.avatar.startsWith('/') ? profile.avatar : '/uploads/avatars/' + profile.avatar) : ''">{{ (profile.nickname || profile.username || '?').charAt(0) }}</el-avatar>
        </div>
        <div class="profile-info">
          <div class="profile-name">
            <h1>{{ profile.nickname || profile.username }}</h1>
            <el-tag v-if="profile.isPrivate" type="warning" size="small">私密账号</el-tag>
          </div>
          <p class="profile-username">@{{ profile.username }}</p>
          <p class="profile-bio" v-if="profile.bio">{{ profile.bio }}</p>
          <p class="profile-email" v-if="profile.email"><el-icon><Message /></el-icon> {{ profile.email }}</p>
          <div class="profile-stats">
            <div class="stat-item" @click="switchTab('following')">
              <span class="stat-value">{{ profile.followingCount }}</span>
              <span class="stat-label">关注</span>
            </div>
            <div class="stat-item" @click="switchTab('followers')">
              <span class="stat-value">{{ profile.followerCount }}</span>
              <span class="stat-label">粉丝</span>
            </div>
            <div class="stat-item" v-if="!profile.isPrivate || profile.isSelf">
              <span class="stat-value">{{ profile.studyDays }}</span>
              <span class="stat-label">学习天数</span>
            </div>
            <div class="stat-item" v-if="!profile.isPrivate || profile.isSelf">
              <span class="stat-value">{{ profile.completedQuestions }}</span>
              <span class="stat-label">完成题目</span>
            </div>
            <div class="stat-item" v-if="!profile.isPrivate || profile.isSelf">
              <span class="stat-value">{{ profile.correctRate }}%</span>
              <span class="stat-label">正确率</span>
            </div>
            <div class="stat-item" v-if="!profile.isPrivate || profile.isSelf">
              <span class="stat-value">{{ profile.postCount }}</span>
              <span class="stat-label">帖子</span>
            </div>
          </div>
        </div>
        <div class="profile-actions">
          <el-button v-if="!profile.isSelf" :type="profile.isFollowing ? 'default' : 'primary'" @click="toggleFollow" :loading="followLoading">
            {{ profile.isFollowing ? '已关注' : '关注' }}
          </el-button>
          <el-button v-if="profile.isSelf" type="primary" @click="$router.push('/profile')">编辑资料</el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="profile-content-card">
      <template #header>
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="帖子" name="posts"></el-tab-pane>
          <el-tab-pane label="关注" name="following"></el-tab-pane>
          <el-tab-pane label="粉丝" name="followers"></el-tab-pane>
          <el-tab-pane label="收藏" name="favorites" v-if="!profile.isPrivate || profile.isSelf"></el-tab-pane>
        </el-tabs>
      </template>

      <div v-if="activeTab === 'posts'" class="posts-content">
        <div v-if="userPosts.length === 0" class="empty-content">
          <el-empty description="暂无帖子"></el-empty>
        </div>
        <el-card v-for="post in userPosts" :key="post.id" shadow="hover" class="post-card" @click="$router.push(`/forum/${post.id}`)">
          <div class="post-item">
            <h3>{{ post.title }}</h3>
            <div class="post-meta">
              <span class="post-category">{{ getCategoryLabel(post.category) }}</span>
              <span>{{ post.likeCount }} 赞</span>
              <span>{{ post.commentCount }} 评论</span>
              <span>{{ post.viewCount }} 浏览</span>
              <span>{{ formatTime(post.createTime) }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <div v-if="activeTab === 'following'" class="follow-content">
        <div v-if="profile.isPrivate && !profile.isSelf" class="private-notice">
          <el-empty description="该用户已设为私密账号，无法查看关注列表"></el-empty>
        </div>
        <div v-else-if="followingList.length === 0" class="empty-content">
          <el-empty description="暂无关注用户"></el-empty>
        </div>
        <el-row v-else :gutter="16">
          <el-col :xs="24" :sm="12" :md="8" v-for="user in followingList" :key="user.id">
            <el-card shadow="hover" class="follow-card" @click="$router.push(`/user/${user.id}`)">
              <div class="follow-card-inner">
                <el-avatar :size="48" :src="user.avatar ? (user.avatar.startsWith('http') || user.avatar.startsWith('/') ? user.avatar : '/uploads/avatars/' + user.avatar) : ''">{{ (user.nickname || user.username || '?').charAt(0) }}</el-avatar>
                <div class="follow-info">
                  <h4>{{ user.nickname || user.username }}</h4>
                  <p>@{{ user.username }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-if="activeTab === 'followers'" class="follow-content">
        <div v-if="profile.isPrivate && !profile.isSelf" class="private-notice">
          <el-empty description="该用户已设为私密账号，无法查看粉丝列表"></el-empty>
        </div>
        <div v-else-if="followerList.length === 0" class="empty-content">
          <el-empty description="暂无粉丝"></el-empty>
        </div>
        <el-row v-else :gutter="16">
          <el-col :xs="24" :sm="12" :md="8" v-for="user in followerList" :key="user.id">
            <el-card shadow="hover" class="follow-card" @click="$router.push(`/user/${user.id}`)">
              <div class="follow-card-inner">
                <el-avatar :size="48" :src="user.avatar ? (user.avatar.startsWith('http') || user.avatar.startsWith('/') ? user.avatar : '/uploads/avatars/' + user.avatar) : ''">{{ (user.nickname || user.username || '?').charAt(0) }}</el-avatar>
                <div class="follow-info">
                  <h4>{{ user.nickname || user.username }}</h4>
                  <p>@{{ user.username }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-if="activeTab === 'favorites'" class="favorites-content">
        <div v-if="favoritesList.length === 0" class="empty-content">
          <el-empty description="暂无收藏内容"></el-empty>
        </div>
        <el-row v-else :gutter="16">
          <el-col :xs="24" :sm="12" :md="8" v-for="item in favoritesList" :key="item.id">
            <el-card shadow="hover" class="favorite-card" @click="goToFavoriteDetail(item)">
              <div class="favorite-card-inner">
                <div class="favorite-thumbnail">
                  <img v-if="item.coverImage" :src="item.coverImage" alt="封面" class="cover-image">
                  <div v-else class="default-thumbnail">
                    <el-icon v-if="item.targetType === 'media'" class="thumbnail-icon"><VideoPlay /></el-icon>
                    <el-icon v-else class="thumbnail-icon"><Document /></el-icon>
                  </div>
                  <span class="type-badge">{{ item.targetType === 'literature' ? '史料' : '音视频' }}</span>
                </div>
                <div class="favorite-info">
                  <h4>{{ item.title || '未知资源' }}</h4>
                  <p>{{ item.description ? (item.description.length > 50 ? item.description.substring(0, 50) + '...' : item.description) : '暂无描述' }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script>
import { Message, Document, VideoPlay } from '@element-plus/icons-vue'

export default {
  name: 'UserProfile',
  components: { Message, Document, VideoPlay },
  data() {
    return {
      userId: null,
      profile: {},
      activeTab: 'posts',
      userPosts: [],
      followingList: [],
      followerList: [],
      favoritesList: [],
      followLoading: false
    }
  },
  mounted() {
    this.userId = parseInt(this.$route.params.id);
    this.loadProfile();
  },
  watch: {
    activeTab(val) {
      if (val === 'posts') this.loadPosts();
      else if (val === 'following') this.loadFollowing();
      else if (val === 'followers') this.loadFollowers();
      else if (val === 'favorites') this.loadFavorites();
    }
  },
  methods: {
    getCategoryLabel(category) {
      const map = { 'history': '历史讨论', 'study': '学习交流', 'resource': '资源分享', 'other': '其他' };
      return map[category] || category;
    },
    formatTime(time) {
      if (!time) return '';
      const d = new Date(time);
      return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`;
    },
    switchTab(tab) {
      this.activeTab = tab;
    },
    async loadProfile() {
      try {
        const viewerId = parseInt(localStorage.getItem('userId')) || 0;
        const response = await this.$axios.get(`/api/users/${this.userId}/profile`, {
          params: { viewerId }
        });
        this.profile = response.data;
        this.loadPosts();
      } catch (error) {
        console.error('获取用户信息失败:', error);
        this.$message.error('获取用户信息失败');
      }
    },
    async loadPosts() {
      try {
        const response = await this.$axios.get(`/api/users/${this.userId}/posts`);
        this.userPosts = response.data || [];
      } catch (error) {
        console.error('获取帖子失败:', error);
      }
    },
    async loadFollowing() {
      if (this.profile.isPrivate && !this.profile.isSelf) return;
      try {
        const response = await this.$axios.get(`/api/follow/following/${this.userId}`, {
          params: { page: 0, size: 20 }
        });
        this.followingList = response.data.content || [];
      } catch (error) {
        console.error('获取关注列表失败:', error);
      }
    },
    async loadFollowers() {
      if (this.profile.isPrivate && !this.profile.isSelf) return;
      try {
        const response = await this.$axios.get(`/api/follow/followers/${this.userId}`, {
          params: { page: 0, size: 20 }
        });
        this.followerList = response.data.content || [];
      } catch (error) {
        console.error('获取粉丝列表失败:', error);
      }
    },
    async loadFavorites() {
      try {
        const viewerId = parseInt(localStorage.getItem('userId')) || 0;
        const response = await this.$axios.get(`/api/users/${this.userId}/favorites`, {
          params: { viewerId }
        });
        if (response.data.private) {
          this.favoritesList = [];
          return;
        }
        const litList = response.data.literature || [];
        const mediaList = response.data.media || [];
        this.favoritesList = [...litList, ...mediaList];
      } catch (error) {
        console.error('获取收藏失败:', error);
      }
    },
    async toggleFollow() {
      try {
        const followerId = parseInt(localStorage.getItem('userId'));
        if (!followerId) {
          this.$message.error('请先登录');
          return;
        }
        this.followLoading = true;
        const response = await this.$axios.post('/api/follow/toggle', {
          followerId,
          followingId: this.userId
        });
        this.profile.isFollowing = response.data.isFollowing;
        this.profile.followerCount = response.data.followerCount;
        this.$message.success(response.data.isFollowing ? '关注成功' : '已取消关注');
      } catch (error) {
        console.error('关注操作失败:', error);
        this.$message.error('关注操作失败');
      } finally {
        this.followLoading = false;
      }
    },
    goToFavoriteDetail(item) {
      if (item.targetType === 'literature') {
        this.$router.push(`/literature/${item.targetId}`);
      } else if (item.targetType === 'media') {
        this.$router.push(`/media/${item.targetId}`);
      }
    }
  }
}
</script>

<style scoped>
.user-profile-container {
  max-width: 1000px;
  margin: 0 auto;
}

.profile-header-card {
  margin-bottom: 24px;
}

.profile-header {
  display: flex;
  align-items: flex-start;
  gap: 24px;
}

.profile-avatar {
  flex-shrink: 0;
}

.profile-info {
  flex: 1;
  min-width: 0;
}

.profile-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.profile-name h1 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.profile-username {
  color: #909399;
  font-size: 14px;
  margin: 4px 0;
}

.profile-bio {
  color: #606266;
  font-size: 14px;
  margin: 8px 0;
  line-height: 1.6;
}

.profile-email {
  color: #909399;
  font-size: 13px;
  margin: 4px 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.profile-stats {
  display: flex;
  gap: 24px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.stat-item:hover {
  background: #f5f7fa;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.profile-actions {
  flex-shrink: 0;
}

.post-card {
  margin-bottom: 12px;
  cursor: pointer;
  transition: transform 0.2s;
}

.post-card:hover {
  transform: translateY(-1px);
}

.post-item h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 16px;
}

.post-meta {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;
  flex-wrap: wrap;
}

.post-category {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.follow-card {
  margin-bottom: 12px;
  cursor: pointer;
  transition: transform 0.2s;
}

.follow-card:hover {
  transform: translateY(-2px);
}

.follow-card-inner {
  display: flex;
  align-items: center;
  gap: 12px;
}

.follow-info {
  flex: 1;
  min-width: 0;
}

.follow-info h4 {
  margin: 0 0 2px 0;
  color: #303133;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.follow-info p {
  margin: 0;
  color: #909399;
  font-size: 12px;
}

.favorite-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: transform 0.2s;
}

.favorite-card:hover {
  transform: translateY(-2px);
}

.favorite-card-inner {
  display: flex;
  gap: 12px;
}

.favorite-thumbnail {
  width: 80px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 6px;
  overflow: hidden;
  position: relative;
}

.favorite-thumbnail .cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-thumbnail {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}

.thumbnail-icon {
  font-size: 24px;
  color: #909399;
}

.type-badge {
  position: absolute;
  bottom: 2px;
  right: 2px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 8px;
}

.favorite-info {
  flex: 1;
  min-width: 0;
}

.favorite-info h4 {
  margin: 0 0 4px 0;
  color: #303133;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.favorite-info p {
  margin: 0;
  color: #909399;
  font-size: 12px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-content {
  padding: 40px 0;
}

.private-notice {
  padding: 40px 0;
}

@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  .profile-stats {
    justify-content: center;
  }
  .profile-actions {
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
</style>
