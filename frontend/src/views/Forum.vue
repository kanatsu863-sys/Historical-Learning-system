<template>
  <div class="forum-container">
    <div class="page-header">
      <h1>讨论区</h1>
      <el-button type="primary" @click="createPost">发布新帖</el-button>
    </div>
    
    <el-card shadow="hover" class="forum-filter-card">
      <div class="filter-content">
        <el-input v-model="searchQuery" placeholder="搜索帖子" prefix-icon="Search" style="width: 300px;"></el-input>
        <el-select v-model="categoryFilter" placeholder="筛选分类" style="width: 150px;">
          <el-option label="全部" value=""></el-option>
          <el-option label="历史讨论" value="history"></el-option>
          <el-option label="学习交流" value="study"></el-option>
          <el-option label="资源分享" value="resource"></el-option>
          <el-option label="其他" value="other"></el-option>
        </el-select>
        <el-select v-model="sortBy" placeholder="排序方式" style="width: 150px;">
          <el-option label="最新发布" value="latest"></el-option>
          <el-option label="最多回复" value="mostComments"></el-option>
          <el-option label="最多点赞" value="mostLikes"></el-option>
        </el-select>
      </div>
    </el-card>
    
    <div class="post-list">
      <el-card shadow="hover" class="post-card" v-for="item in postList" :key="item.id">
        <div class="post-header">
          <div class="post-title">
            <h3 @click="$router.push(`/forum/${item.id}`)">{{ item.title }}</h3>
            <span class="post-category">{{ getCategoryLabel(item.category) }}</span>
          </div>
          <span class="post-time">{{ formatTime(item.createTime) }}</span>
        </div>
        
        <div class="post-content">
          <p class="post-text">{{ item.content }}</p>
        </div>
        
        <div class="post-footer">
          <div class="author-info">
            <el-avatar :size="32" :src="item.authorAvatar ? (item.authorAvatar.startsWith('http://') || item.authorAvatar.startsWith('https://') ? item.authorAvatar : (item.authorAvatar.startsWith('/') ? item.authorAvatar : '/uploads/avatars/' + item.authorAvatar)) : ''">{{ (item.authorName || item.authorUsername).charAt(0) }}</el-avatar>
            <div class="author-text">
              <span class="author-name">{{ item.authorName || item.authorUsername }}</span>
              <span class="author-username">@{{ item.authorUsername }}</span>
            </div>
          </div>
          <div class="post-stats">
            <el-button size="small" @click="handleLike(item.id)">
              <span>{{ item.likeCount }} 赞</span>
            </el-button>
            <el-button size="small">
              <span>{{ item.commentCount }} 评论</span>
            </el-button>
            <el-button size="small">
              <span>{{ item.viewCount }} 浏览</span>
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="pagination">
      <el-pagination
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        @current-change="handleCurrentChange">
      </el-pagination>
    </div>
    
    <!-- 发布新帖对话框 -->
    <el-dialog v-model="dialogVisible" title="发布新帖" width="600px">
      <el-form :model="newPost" :rules="postRules" ref="postFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newPost.title" placeholder="请输入帖子标题"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="newPost.category" placeholder="请选择帖子分类">
            <el-option label="历史讨论" value="history"></el-option>
            <el-option label="学习交流" value="study"></el-option>
            <el-option label="资源分享" value="resource"></el-option>
            <el-option label="其他" value="other"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="newPost.content" type="textarea" :rows="8" placeholder="请输入帖子内容"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'Forum',
  components: {
  },
  data() {
    return {
      postList: [],
      searchQuery: '',
      categoryFilter: '',
      sortBy: 'latest',
      total: 0,
      pageSize: 10,
      currentPage: 1,
      dialogVisible: false,
      loading: false,
      newPost: {
        title: '',
        category: '',
        content: ''
      },
      postRules: {
        title: [
          { required: true, message: '请输入帖子标题', trigger: 'blur' },
          { min: 5, max: 100, message: '标题长度在 5 到 100 个字符', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择帖子分类', trigger: 'change' }
        ],
        content: [
          { required: true, message: '请输入帖子内容', trigger: 'blur' },
          { min: 10, message: '内容长度不能少于 10 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.getPostList();
  },
  watch: {
    searchQuery(val) {
      // 当搜索关键词变化时，重新获取数据
      this.currentPage = 1;
      this.getPostList();
    },
    categoryFilter(val) {
      // 当分类筛选变化时，重新获取数据
      this.currentPage = 1;
      this.getPostList();
    },
    sortBy(val) {
      // 当排序方式变化时，重新获取数据
      this.currentPage = 1;
      this.getPostList();
    }
  },
  methods: {
    getCategoryLabel(category) {
      const categoryMap = {
        'history': '历史讨论',
        'study': '学习交流',
        'resource': '资源分享',
        'other': '其他'
      };
      return categoryMap[category] || category;
    },
    formatTime(time) {
      if (!time) return '';
      const date = new Date(time);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    createPost() {
      this.dialogVisible = true;
    },
    async submitPost() {
      this.$refs.postFormRef.validate(async (valid) => {
        if (valid) {
          try {
            // 获取用户信息
            const userId = localStorage.getItem('userId');
            const username = localStorage.getItem('username');
            
            if (!userId || !username) {
              this.$message.error('请先登录');
              return;
            }
            
            // 构建帖子对象
            const postData = {
              ...this.newPost,
              authorId: Number(userId),
              authorName: username,
              authorAvatar: localStorage.getItem('userAvatar') || ''
            };
            
            // 发布新帖
            await this.$axios.post('/api/posts', postData);
            this.$message.success('帖子发布成功');
            this.dialogVisible = false;
            // 重置表单
            this.$refs.postFormRef.resetFields();
            // 重新获取帖子列表
            this.getPostList();
          } catch (error) {
            console.error('发布帖子失败:', error);
            this.$message.error('发布帖子失败');
          }
        }
      });
    },
    async handleLike(postId) {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          this.$message.error('请先登录');
          return;
        }
        
        // 点赞
        await this.$axios.post(`/api/likes`, {
          userId: Number(userId),
          targetId: postId,
          targetType: 'post'
        });
        // 重新获取帖子列表
        this.getPostList();
        this.$message.success('点赞成功');
      } catch (error) {
        console.error('点赞失败:', error);
        this.$message.error('点赞失败');
      }
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.getPostList();
    },
    async getPostList() {
      this.loading = true;
      try {
        let url = '/api/posts';
        
        // 根据排序方式选择不同的API端点
        if (this.sortBy === 'mostComments') {
          url = '/api/posts/hot/comment';
        } else if (this.sortBy === 'mostLikes') {
          url = '/api/posts/hot/like';
        }
        
        // 根据分类筛选选择不同的API端点
        if (this.categoryFilter) {
          url = `/api/posts/category/${this.categoryFilter}`;
        }
        
        // 如果有搜索关键词，使用搜索API
        if (this.searchQuery) {
          url = `/api/posts/search`;
        }
        
        // 从后端API获取帖子列表
        const response = await this.$axios.get(url, {
          params: {
            keyword: this.searchQuery
          }
        });
        
        console.log('获取帖子列表成功:', JSON.stringify(response.data, null, 2));
        this.postList = response.data;
        this.total = response.data.length; // 实际项目中应该从response.headers或response.data.total获取
      } catch (error) {
        console.error('获取帖子列表失败:', error);
        this.$message.error('获取帖子列表失败');
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.forum-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.forum-filter-card {
  margin-bottom: 30px;
}

.filter-content {
  display: flex;
  gap: 20px;
  align-items: center;
}

.post-list {
  margin-bottom: 30px;
}

.post-card {
  margin-bottom: 20px;
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.post-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.post-title h3 {
  margin: 0;
  color: #303133;
  cursor: pointer;
  transition: color 0.3s;
  font-weight: 600;
}

.post-title h3:hover {
  color: #2a5298;
}

.post-category {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.post-time {
  color: #909399;
  font-size: 14px;
}

.post-content {
  margin-bottom: 20px;
}

.post-text {
  color: #606266;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.author-name {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.author-username {
  color: #909399;
  font-size: 12px;
}

.post-stats {
  display: flex;
  gap: 20px;
}

.post-stats .el-button {
  padding: 5px 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>