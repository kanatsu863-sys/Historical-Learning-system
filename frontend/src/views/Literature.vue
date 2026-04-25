<template>
  <div class="literature-container page-container">
    <div class="page-header">
      <h1>史料阅读</h1>
      <el-input v-model="searchQuery" placeholder="搜索史料" prefix-icon="Search" class="search-input" @keyup.enter="handleSearch">
        <template #append>
          <el-button :icon="Search" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    
    <el-row :gutter="24" class="literature-list">
      <el-col :xs="24" :sm="12" :md="8" v-for="item in literatureList" :key="item.id">
        <el-card shadow="hover" class="literature-card">
          <template #header>
            <div class="card-header">
              <h3>{{ item.title }}</h3>
              <span class="period-tag">{{ item.period }}</span>
            </div>
          </template>
          <div class="card-content">
            <p class="description">{{ item.description && item.description.length > 100 ? item.description.substring(0, 100) + '...' : item.description || '暂无简介' }}</p>
            <div class="card-footer">
              <span class="author"><el-icon><User /></el-icon>{{ item.author }}</span>
              <div class="stats-info">
                <span class="stat-item"><el-icon><Star /></el-icon>{{ item.likeCount || 0 }}</span>
                <span class="stat-item"><el-icon><Collection /></el-icon>{{ item.favoriteCount || 0 }}</span>
              </div>
              <el-button type="primary" size="small" @click="$router.push(`/literature/${item.id}`)" class="detail-btn">查看详情</el-button>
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
import { Search, User, Star, Collection } from '@element-plus/icons-vue'

export default {
  name: 'Literature',
  components: {
    Search,
    User,
    Star,
    Collection
  },
  data() {
    return {
      literatureList: [],
      searchQuery: '',
      total: 0,
      pageSize: 6,
      currentPage: 1,
      loading: false
    }
  },
  mounted() {
    this.getLiteratureList();
  },

  methods: {
    async getLiteratureList() {
      this.loading = true;
      try {
        let response;
        if (this.searchQuery && this.searchQuery.trim() !== '') {
          response = await this.$axios.get('/api/literature/search', {
            params: {
              keyword: this.searchQuery
            }
          });
        } else {
          response = await this.$axios.get('/api/literature');
        }
        this.literatureList = response.data;
        this.total = response.data.length;
      } catch (error) {
        console.error('获取史料列表失败:', error);
        this.$message.error('获取史料列表失败');
      } finally {
        this.loading = false;
      }
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.getLiteratureList();
    },
    handleSearch() {
      this.currentPage = 1;
      this.getLiteratureList();
    }
  }
}
</script>

<style scoped>
.literature-container {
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

.search-input {
  width: 320px;
}

.literature-list {
  margin-bottom: 32px;
}

.literature-card {
  height: 280px;
  display: flex;
  flex-direction: column;
  margin-bottom: 24px;
  border: none;
  transition: all 0.3s ease;
}

.literature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(30, 60, 114, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  flex: 1;
  line-height: 1.4;
}

.period-tag {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.card-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.description {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  flex: 1;
  font-size: 14px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.author {
  color: #909399;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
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
  .search-input {
    width: 100%;
  }

  .literature-card {
    height: auto;
    min-height: 240px;
  }
}
</style>
