<template>
  <div class="profile-container">
    <el-card shadow="hover" class="profile-header-card">
      <div class="profile-header">
        <div class="profile-avatar">
          <el-avatar :size="120" :src="userInfo.avatar">{{ userInfo.username.charAt(0) }}</el-avatar>
        </div>
        <div class="user-info">
          <h1>{{ userInfo.username }}</h1>
          <p class="user-role">{{ getUserRoleLabel(userInfo.role) }}</p>
          <div class="user-details">
            <div class="detail-item">
              <el-icon><Message /></el-icon>
              <span>{{ userInfo.email || '未设置邮箱' }}</span>
            </div>
            <div class="detail-item">
              <el-icon><User /></el-icon>
              <span>{{ userInfo.nickname || '未设置昵称' }}</span>
            </div>
            <div class="detail-bio" v-if="userInfo.bio">
              <el-icon><Document /></el-icon>
              <p>{{ userInfo.bio }}</p>
            </div>
          </div>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.studyDays }}</span>
              <span class="stat-label">学习天数</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.completedQuestions }}</span>
              <span class="stat-label">完成题目</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.correctRate }}%</span>
              <span class="stat-label">正确率</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.postCount }}</span>
              <span class="stat-label">发布帖子</span>
            </div>
          </div>
        </div>
        <div class="profile-actions">
          <el-button type="primary" @click="editProfile">编辑资料</el-button>
          <!-- 管理员入口 -->
          <div v-if="userInfo.role === 'admin'" class="admin-entry">
            <el-button type="danger" @click="goToAdmin">进入管理后台</el-button>
          </div>
        </div>
      </div>
    </el-card>
    
    <el-card shadow="hover" class="profile-content-card">
      <template #header>
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="学习记录" name="study"></el-tab-pane>
          <el-tab-pane label="我的收藏" name="favorites"></el-tab-pane>
          <el-tab-pane label="我的关注" name="following"></el-tab-pane>
          <el-tab-pane label="我的粉丝" name="followers"></el-tab-pane>
          <el-tab-pane label="错题集" name="wrongQuestions"></el-tab-pane>
          <el-tab-pane label="我的帖子" name="myPosts"></el-tab-pane>
          <el-tab-pane label="我的评论" name="myComments"></el-tab-pane>
          <el-tab-pane label="设置" name="settings"></el-tab-pane>
        </el-tabs>
      </template>
      
      <div v-if="activeTab === 'study'" class="study-record-content">
        <el-card shadow="hover" class="study-summary-card">
          <h3>本周学习统计</h3>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-item">
                <span class="summary-value">{{ weeklyStats.completedDays }}</span>
                <span class="summary-label">完成天数</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <span class="summary-value">{{ weeklyStats.completedQuestions }}</span>
                <span class="summary-label">完成题目</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <span class="summary-value">{{ weeklyStats.correctRate }}%</span>
                <span class="summary-label">正确率</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <span class="summary-value">{{ formatStudyTime(weeklyStats.studyTime) }}</span>
                <span class="summary-label">学习时长</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
        
        <el-card shadow="hover" class="ai-assistant-card">
          <div class="ai-assistant-header">
            <h3>🤖 AI 学霸导师</h3>
            <p class="ai-desc">基于你的学习数据，AI 为你生成个性化学习建议</p>
            <el-button type="primary" @click="callAiAssistant" :loading="aiLoading" class="ai-btn">
              <el-icon style="margin-right: 6px;"><MagicStick /></el-icon>
              召唤 AI 学霸导师
            </el-button>
          </div>
        </el-card>

        <el-card shadow="hover" class="study-list-card">
          <h3>最近学习记录</h3>
          <el-table :data="recentStudyRecords" stripe>
            <el-table-column prop="date" label="日期" width="150"></el-table-column>
            <el-table-column prop="type" label="学习类型" width="120"></el-table-column>
            <el-table-column prop="content" label="内容"></el-table-column>
            <el-table-column prop="duration" label="时长" width="100"></el-table-column>
            <el-table-column prop="score" label="得分" width="80"></el-table-column>
            <el-table-column prop="accuracy" label="正确率" width="100"></el-table-column>
          </el-table>
        </el-card>
      </div>
      
      <div v-else-if="activeTab === 'favorites'" class="favorites-content">
        <div class="favorites-filter">
          <el-radio-group v-model="favoriteFilter" @change="filterFavorites">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="literature">史料文献</el-radio-button>
            <el-radio-button label="media">音视频</el-radio-button>
          </el-radio-group>
        </div>
        <div v-if="filteredFavorites.length === 0" class="empty-favorites">
          <el-empty description="暂无收藏内容"></el-empty>
        </div>
        <el-row v-else :gutter="20" class="favorites-list">
          <el-col :xs="24" :sm="12" :md="8" v-for="item in filteredFavorites" :key="item.id">
            <el-card shadow="hover" class="favorite-card">
              <div class="favorite-card-inner" @click="goToFavoriteDetail(item)">
                <div class="favorite-thumbnail">
                  <img v-if="item.coverUrl" :src="item.coverUrl" alt="封面" class="cover-image">
                  <div v-else class="default-thumbnail">
                    <el-icon v-if="item.targetType === 'media'" class="thumbnail-icon"><VideoPlay /></el-icon>
                    <el-icon v-else class="thumbnail-icon"><Document /></el-icon>
                  </div>
                  <span class="type-badge">{{ item.targetType === 'literature' ? '史料' : '音视频' }}</span>
                </div>
                <div class="favorite-info">
                  <h4 class="favorite-title">{{ item.title || '未知资源' }}</h4>
                  <p class="favorite-desc">{{ item.description ? (item.description.length > 60 ? item.description.substring(0, 60) + '...' : item.description) : '暂无描述' }}</p>
                  <div class="favorite-meta">
                    <span class="meta-item">{{ formatDateTime(item.createTime) }}</span>
                    <el-button type="danger" size="small" text @click.stop="removeFavorite(item)">
                      <el-icon><Delete /></el-icon>取消收藏
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div v-else-if="activeTab === 'following'" class="follow-content">
        <div v-if="followingList.length === 0" class="empty-follow">
          <el-empty description="暂无关注用户"></el-empty>
        </div>
        <el-row v-else :gutter="16" class="follow-list">
          <el-col :xs="24" :sm="12" :md="8" v-for="user in followingList" :key="user.id">
            <el-card shadow="hover" class="follow-card" @click="goToUserProfile(user.id)">
              <div class="follow-card-inner">
                <el-avatar :size="56" :src="user.avatar ? (user.avatar.startsWith('http') || user.avatar.startsWith('/') ? user.avatar : '/uploads/avatars/' + user.avatar) : ''">{{ (user.nickname || user.username || '?').charAt(0) }}</el-avatar>
                <div class="follow-info">
                  <h4>{{ user.nickname || user.username }}</h4>
                  <p>@{{ user.username }}</p>
                  <span class="follow-counts">{{ user.followingCount }} 关注 · {{ user.followerCount }} 粉丝</span>
                </div>
                <el-button size="small" type="primary" plain @click.stop="toggleFollowUser(user)">已关注</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <div class="follow-pagination" v-if="followingTotal > 20">
          <el-pagination layout="prev, pager, next" :total="followingTotal" :page-size="20" @current-change="handleFollowingPageChange"></el-pagination>
        </div>
      </div>

      <div v-else-if="activeTab === 'followers'" class="follow-content">
        <div v-if="followerList.length === 0" class="empty-follow">
          <el-empty description="暂无粉丝"></el-empty>
        </div>
        <el-row v-else :gutter="16" class="follow-list">
          <el-col :xs="24" :sm="12" :md="8" v-for="user in followerList" :key="user.id">
            <el-card shadow="hover" class="follow-card" @click="goToUserProfile(user.id)">
              <div class="follow-card-inner">
                <el-avatar :size="56" :src="user.avatar ? (user.avatar.startsWith('http') || user.avatar.startsWith('/') ? user.avatar : '/uploads/avatars/' + user.avatar) : ''">{{ (user.nickname || user.username || '?').charAt(0) }}</el-avatar>
                <div class="follow-info">
                  <h4>{{ user.nickname || user.username }}</h4>
                  <p>@{{ user.username }}</p>
                  <span class="follow-counts">{{ user.followingCount }} 关注 · {{ user.followerCount }} 粉丝</span>
                </div>
                <el-button v-if="!user.isSelf" size="small" :type="user.isFollowed ? 'default' : 'primary'" plain @click.stop="toggleFollowFollower(user)">{{ user.isFollowed ? '已关注' : '关注' }}</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <div class="follow-pagination" v-if="followerTotal > 20">
          <el-pagination layout="prev, pager, next" :total="followerTotal" :page-size="20" @current-change="handleFollowerPageChange"></el-pagination>
        </div>
      </div>

      <div v-else-if="activeTab === 'wrongQuestions'" class="wrong-questions-content">
        <div class="wrong-questions-info">
          <h3>错题集</h3>
          <p>共有 {{ wrongQuestionsCount }} 道错题</p>
        </div>
        <el-button type="primary" @click="$router.push('/wrong-questions')">查看完整错题集</el-button>
      </div>
      
      <div v-else-if="activeTab === 'myPosts'" class="my-posts-content">
        <div class="my-posts-info">
          <h3>我的帖子</h3>
          <p>共发布 {{ myPosts.length }} 篇帖子</p>
        </div>
        <el-table :data="myPosts" stripe>
          <el-table-column prop="title" label="标题" min-width="300"></el-table-column>
          <el-table-column prop="category" label="分类" width="120">
            <template #default="scope">{{ getCategoryLabel(scope.row.category) }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="180"></el-table-column>
          <el-table-column prop="viewCount" label="浏览量" width="100"></el-table-column>
          <el-table-column prop="commentCount" label="评论数" width="100"></el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button type="primary" size="small" @click="$router.push(`/forum/${scope.row.id}`)">查看</el-button>
              <el-button size="small" @click="editPost(scope.row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deletePost(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div v-else-if="activeTab === 'myComments'" class="my-comments-content">
        <div class="my-comments-info">
          <h3>我的评论</h3>
          <p>共发布 {{ myComments.length }} 条评论</p>
        </div>
        <el-table :data="myComments" stripe>
          <el-table-column prop="content" label="评论内容" min-width="400"></el-table-column>
          <el-table-column prop="postTitle" label="所属帖子" min-width="200">
            <template #default="scope">
              <router-link :to="`/forum/${scope.row.postId}`">{{ scope.row.postTitle }}</router-link>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="180"></el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="danger" size="small" @click="deleteComment(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div v-else-if="activeTab === 'settings'" class="settings-content">
        <el-form :model="settingsForm" label-width="120px">
          <el-form-item label="账号设置">
            <el-button type="primary" size="small" @click="showPasswordDialog">修改密码</el-button>
          </el-form-item>
          <el-form-item label="隐私账号">
            <el-switch v-model="settingsForm.privateProfile" active-text="开启" inactive-text="关闭" @change="savePrivacy" />
            <div class="setting-desc">开启后，其他用户只能看到你的关注和粉丝数量，无法查看具体列表、学习记录和个人收藏</div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveSettings">保存设置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
    
    <!-- 编辑资料对话框 -->
    <el-dialog v-model="editProfileVisible" title="编辑资料" width="600px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="头像">
          <div class="avatar-uploader">
            <el-avatar :size="100" :src="editForm.avatar">{{ editForm.username.charAt(0) }}</el-avatar>
            <el-upload
              class="avatar-uploader"
              action="/api/users/avatar/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              :data="{userId: userId}"
            >
              <el-button type="primary" size="small">上传头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="个人简介" prop="bio">
          <el-input v-model="editForm.bio" type="textarea" :rows="4" placeholder="请输入个人简介"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editProfileVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 编辑帖子对话框 -->
    <el-dialog v-model="editPostVisible" title="编辑帖子" width="800px">
      <el-form :model="editPostForm" :rules="editPostRules" ref="editPostFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editPostForm.title" placeholder="请输入帖子标题"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editPostForm.category" placeholder="请选择帖子分类">
            <el-option label="历史讨论" value="history"></el-option>
            <el-option label="学习交流" value="study"></el-option>
            <el-option label="资源分享" value="resource"></el-option>
            <el-option label="其他" value="other"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="editPostForm.content" type="textarea" :rows="8" placeholder="请输入帖子内容"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editPostVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPostEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPasswordChange" :loading="passwordLoading">确认修改</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="aiDialogVisible" title="🤖 AI 学霸导师 — 个性化学习分析" width="700px" :close-on-click-modal="false" class="ai-dialog">
      <div class="ai-dialog-content">
        <div v-if="aiLoading" class="ai-loading">
          <el-icon class="ai-loading-icon is-loading"><Loading /></el-icon>
          <p>AI 正在深度分析你的学习数据，请稍候...</p>
          <p class="ai-loading-sub">正在读取错题详情、题型分布、错因分析...</p>
        </div>
        <div v-else-if="aiAnalysis" class="ai-result">
          <div class="ai-result-text" v-html="formatAiAnalysis(aiAnalysis)"></div>

          <div class="ai-data-summary" v-if="aiStudyData">
            <h4>📊 学习数据概览</h4>
            <el-row :gutter="12">
              <el-col :span="6"><div class="ai-data-item"><span class="ai-data-value">{{ aiStudyData.studyDays }}</span><span class="ai-data-label">学习天数</span></div></el-col>
              <el-col :span="6"><div class="ai-data-item"><span class="ai-data-value">{{ aiStudyData.completedQuestions }}</span><span class="ai-data-label">完成题目</span></div></el-col>
              <el-col :span="6"><div class="ai-data-item"><span class="ai-data-value">{{ aiStudyData.correctRate }}%</span><span class="ai-data-label">正确率</span></div></el-col>
              <el-col :span="6"><div class="ai-data-item"><span class="ai-data-value">{{ aiStudyData.wrongCount }}</span><span class="ai-data-label">错题数</span></div></el-col>
            </el-row>
          </div>

          <div class="ai-distribution" v-if="aiWrongTypeDistribution && Object.keys(aiWrongTypeDistribution).length > 0">
            <h4>📋 错题题型分布</h4>
            <div class="ai-distribution-bars">
              <div class="ai-dist-row" v-for="(count, type) in aiWrongTypeDistribution" :key="type">
                <span class="ai-dist-label">{{ type }}</span>
                <div class="ai-dist-bar-wrap">
                  <div class="ai-dist-bar" :style="{ width: getDistBarWidth(count, aiStudyData.wrongCount) }"></div>
                </div>
                <span class="ai-dist-count">{{ count }} 道</span>
              </div>
            </div>
          </div>

          <div class="ai-distribution" v-if="aiWrongBankDistribution && Object.keys(aiWrongBankDistribution).length > 0">
            <h4>📖 错题来源分布</h4>
            <div class="ai-distribution-bars">
              <div class="ai-dist-row" v-for="(count, bank) in aiWrongBankDistribution" :key="bank">
                <span class="ai-dist-label">{{ bank }}</span>
                <div class="ai-dist-bar-wrap">
                  <div class="ai-dist-bar ai-dist-bar-bank" :style="{ width: getDistBarWidth(count, aiStudyData.wrongCount) }"></div>
                </div>
                <span class="ai-dist-count">{{ count }} 道</span>
              </div>
            </div>
          </div>

          <div class="ai-wrong-details" v-if="aiWrongDetails && aiWrongDetails.length > 0">
            <h4>❌ 典型错题示例</h4>
            <div class="ai-wrong-item" v-for="(item, index) in aiWrongDetails" :key="index">
              <div class="ai-wrong-header">
                <span class="ai-wrong-index">错题 {{ index + 1 }}</span>
                <el-tag size="small" type="warning">{{ item.type }}</el-tag>
                <el-tag size="small" type="info">{{ item.bankName }}</el-tag>
              </div>
              <div class="ai-wrong-body">
                <p class="ai-wrong-question">{{ item.content }}</p>
                <div class="ai-wrong-answers">
                  <span class="ai-answer-wrong">你的答案：{{ item.userAnswer }}</span>
                  <span class="ai-answer-correct">正确答案：{{ item.correctAnswer }}</span>
                </div>
                <p class="ai-wrong-explanation" v-if="item.explanation && item.explanation !== '无解析'">💡 {{ item.explanation }}</p>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="ai-empty">
          <p>点击下方按钮获取 AI 个性化学习分析</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="aiDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="callAiAssistant" :loading="aiLoading">重新分析</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { Message, Document, VideoPlay, Delete, MagicStick, Loading } from '@element-plus/icons-vue'

export default {
  name: 'Profile',
  components: {
    Message,
    Document,
    VideoPlay,
    Delete
  },
  data() {
    return {
      activeTab: 'study',
      userInfo: {
        username: '',
        email: '',
        bio: '',
        avatar: '',
        role: 'user',
        studyDays: 0,
        completedQuestions: 0,
        correctRate: 0,
        postCount: 0
      },
      weeklyStats: {
        completedDays: 0,
        completedQuestions: 0,
        correctRate: 0,
        studyTime: 0
      },
      recentStudyRecords: [],
      wrongQuestionsCount: 0,
      myPosts: [],
      myComments: [],
      favoriteList: [],
      favoriteFilter: 'all',
      filteredFavorites: [],
      followingList: [],
      followingTotal: 0,
      followingPage: 0,
      followerList: [],
      followerTotal: 0,
      followerPage: 0,
      settingsForm: {
        privateProfile: false
      },
      editProfileVisible: false,
      editForm: {
        username: '',
        nickname: '',
        email: '',
        bio: '',
        avatar: ''
      },
      editRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ]
      },
      editPostVisible: false,
      editPostForm: {
        id: '',
        title: '',
        content: '',
        category: ''
      },
      editPostRules: {
        title: [
          { required: true, message: '请输入帖子标题', trigger: 'blur' },
          { min: 5, max: 100, message: '标题长度在 5 到 100 个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入帖子内容', trigger: 'blur' },
          { min: 10, message: '内容长度至少 10 个字符', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择帖子分类', trigger: 'blur' }
        ]
      },
      loading: false,
      // 密码修改相关
      passwordDialogVisible: false,
      passwordLoading: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入新密码', trigger: 'blur' },
          { validator: this.validateConfirmPassword, trigger: 'blur' }
        ]
      },
      aiDialogVisible: false,
      aiLoading: false,
      aiAnalysis: '',
      aiStudyData: null,
      aiWrongTypeDistribution: null,
      aiWrongBankDistribution: null,
      aiWrongDetails: null,
      // 从localStorage获取当前登录用户名
      currentUsername: localStorage.getItem('username') || '',
      // 从localStorage获取当前用户ID
      userId: parseInt(localStorage.getItem('userId')) || 1
    }
  },
  mounted() {
    this.getUserInfo();
    this.getStudyRecords();
    this.getMyPosts();
    this.getMyComments();
    this.getWrongQuestionsCount();
    this.getFavorites();
  },
  watch: {
    activeTab(val) {
      if (val === 'following') {
        this.followingPage = 0;
        this.loadFollowingList();
      } else if (val === 'followers') {
        this.followerPage = 0;
        this.loadFollowerList();
      }
    }
  },
  methods: {
    getUserRoleLabel(role) {
      const roleMap = {
        'admin': '管理员',
        'user': '普通用户'
      };
      return roleMap[role] || role;
    },
    getCategoryLabel(category) {
      const categoryMap = {
        'history': '历史讨论',
        'study': '学习交流',
        'resource': '资源分享',
        'other': '其他'
      };
      return categoryMap[category] || category;
    },
    async getUserInfo() {
      try {
        const response = await this.$axios.get(`/api/users/${this.userId}`);
        const userType = localStorage.getItem('userType') || 'user';
        this.userInfo = {
          ...response.data,
          role: userType
        };
        this.editForm.username = response.data.username;
        this.editForm.nickname = response.data.nickname || '';
        this.editForm.email = response.data.email || '';
        this.editForm.bio = response.data.bio || '';
        this.editForm.avatar = response.data.avatar || '';
        localStorage.setItem('userAvatar', response.data.avatar || '');
        this.settingsForm.privateProfile = response.data.privateAccount || false;
        await this.loadStudyStats();
      } catch (error) {
        console.error('获取用户信息失败:', error);
        this.$message.warning('获取用户信息失败，使用默认数据');
        this.userInfo = {
          username: this.currentUsername || '用户',
          email: '',
          bio: '这个人很懒，还没有填写个人简介',
          avatar: '',
          role: localStorage.getItem('userType') || 'user',
          studyDays: 0,
          completedQuestions: 0,
          correctRate: 0,
          postCount: 0
        };
        this.editForm.username = this.userInfo.username;
        this.editForm.nickname = this.userInfo.nickname || '';
        this.editForm.email = this.userInfo.email;
        this.editForm.bio = this.userInfo.bio;
        this.editForm.avatar = this.userInfo.avatar;
      }
    },
    async loadStudyStats() {
      try {
        const statsResponse = await this.$axios.get(`/api/users/${this.userId}/study-stats`);
        this.userInfo.studyDays = statsResponse.data.studyDays || 0;
        this.userInfo.completedQuestions = statsResponse.data.completedQuestions || 0;
        this.userInfo.correctRate = statsResponse.data.correctRate || 0;
        this.userInfo.postCount = statsResponse.data.postCount || 0;
      } catch (error) {
        console.error('获取学习统计失败:', error);
      }
    },
    async getStudyRecords() {
      try {
        const weeklyResponse = await this.$axios.get(`/api/study-records/user/${this.userId}/weekly-stats`);
        this.weeklyStats = weeklyResponse.data || {
          completedDays: 0,
          completedQuestions: 0,
          correctRate: 0,
          studyTime: 0
        };
        const recentResponse = await this.$axios.get(`/api/study-records/user/${this.userId}/recent?limit=20`);
        this.recentStudyRecords = (recentResponse.data || []).map(record => {
          const accuracy = record.completedQuestions > 0
            ? Math.round((record.correctCount / record.completedQuestions) * 100)
            : 0;
          return {
            date: this.formatDateTime(record.createTime),
            type: record.type === 'daily' ? '每日练习' : '章节练习',
            content: record.content,
            duration: record.duration ? this.formatDuration(record.duration) : '-',
            score: record.score != null && record.totalScore != null ? `${record.score}/${record.totalScore}` : '-',
            accuracy: `${accuracy}%`
          };
        });
      } catch (error) {
        console.error('获取学习记录失败:', error);
        this.weeklyStats = {
          completedDays: 0,
          completedQuestions: 0,
          correctRate: 0,
          studyTime: 0
        };
        this.recentStudyRecords = [];
      }
    },
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '';
      const date = new Date(dateTimeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    formatDuration(seconds) {
      if (!seconds) return '-';
      const minutes = Math.floor(seconds / 60);
      const remainingSeconds = seconds % 60;
      if (minutes > 0) {
        return `${minutes}分${remainingSeconds}秒`;
      }
      return `${remainingSeconds}秒`;
    },
    formatStudyTime(seconds) {
      if (!seconds || seconds === 0) return '0分钟';
      const minutes = Math.floor(seconds / 60);
      if (minutes >= 1) {
        return `${minutes}分钟`;
      }
      return `${seconds}秒`;
    },
    async getMyPosts() {
      try {
        // 从后端API获取用户的帖子
        const response = await this.$axios.get('/api/posts/author/' + this.userId);
        this.myPosts = response.data;
      } catch (error) {
        console.error('获取我的帖子失败:', error);
        this.$message.error('获取我的帖子失败');
      }
    },
    async getMyComments() {
      try {
        // 从后端API获取用户的评论
        const response = await this.$axios.get('/api/comments/user/' + this.userId);
        // 为每个评论添加所属帖子的标题
        this.myComments = await Promise.all(response.data.map(async (comment) => {
          try {
            const postResponse = await this.$axios.get('/api/posts/' + comment.postId);
            return {
              ...comment,
              postTitle: postResponse.data.title
            };
          } catch (error) {
            console.error('获取帖子信息失败:', error);
            return {
              ...comment,
              postTitle: '未知帖子'
            };
          }
        }));
      } catch (error) {
        console.error('获取我的评论失败:', error);
        this.$message.error('获取我的评论失败');
      }
    },
    async deletePost(postId) {
      try {
        await this.$axios.delete('/api/posts/' + postId);
        this.$message.success('帖子删除成功');
        // 重新获取帖子列表
        this.getMyPosts();
      } catch (error) {
        console.error('删除帖子失败:', error);
        this.$message.error('删除帖子失败');
      }
    },
    async deleteComment(commentId) {
      try {
        await this.$axios.delete('/api/comments/' + commentId);
        this.$message.success('评论删除成功');
        // 重新获取评论列表
        this.getMyComments();
      } catch (error) {
        console.error('删除评论失败:', error);
        this.$message.error('删除评论失败');
      }
    },
    editPost(post) {
      // 填充编辑表单
      this.editPostForm = {
        id: post.id,
        title: post.title,
        content: post.content,
        category: post.category
      };
      // 显示编辑对话框
      this.editPostVisible = true;
    },
    async submitPostEdit() {
      this.$refs.editPostFormRef.validate(async (valid) => {
        if (valid) {
          try {
            // 调用后端API更新帖子
            await this.$axios.put(`/api/posts/${this.editPostForm.id}`, this.editPostForm);
            this.$message.success('帖子更新成功');
            this.editPostVisible = false;
            // 重新获取帖子列表
            this.getMyPosts();
          } catch (error) {
            console.error('更新帖子失败:', error);
            this.$message.error('更新帖子失败');
          }
        }
      });
    },
    async getWrongQuestionsCount() {
      try {
        const response = await this.$axios.get(`/api/wrong-questions/user/${this.userId}`);
        this.wrongQuestionsCount = response.data.length;
      } catch (error) {
        console.error('获取错题集数量失败:', error);
        this.$message.error('获取错题集数量失败');
      }
    },
    async getFavorites() {
      try {
        const response = await this.$axios.get(`/api/favorites/user/${this.userId}`);
        this.favoriteList = response.data;
        this.filterFavorites();
      } catch (error) {
        console.error('获取收藏列表失败:', error);
        this.favoriteList = [];
        this.filteredFavorites = [];
      }
    },
    filterFavorites() {
      if (this.favoriteFilter === 'all') {
        this.filteredFavorites = this.favoriteList;
      } else {
        this.filteredFavorites = this.favoriteList.filter(item => item.targetType === this.favoriteFilter);
      }
    },
    goToFavoriteDetail(item) {
      if (item.targetType === 'literature') {
        this.$router.push(`/literature/${item.targetId}`);
      } else if (item.targetType === 'media') {
        this.$router.push(`/media/${item.targetId}`);
      }
    },
    async removeFavorite(item) {
      try {
        await this.$axios.post('/api/favorites', {
          userId: this.userId,
          targetId: item.targetId,
          targetType: item.targetType
        });
        this.$message.success('已取消收藏');
        await this.getFavorites();
      } catch (error) {
        console.error('取消收藏失败:', error);
        this.$message.error('取消收藏失败');
      }
    },
    editProfile() {
      this.editProfileVisible = true;
    },
    async submitEdit() {
      this.$refs.editFormRef.validate(async (valid) => {
        if (valid) {
          try {
            console.log('更新用户信息，userId:', this.userId);
            console.log('API路径:', `/api/users/${this.userId}`);
            console.log('更新数据:', this.editForm);
            const response = await this.$axios.put(`/api/users/${this.userId}`, this.editForm);
            console.log('更新用户信息成功:', response.data);
            this.$message.success('资料更新成功');
            this.editProfileVisible = false;
            // 更新用户信息
            await this.getUserInfo();
          } catch (error) {
            console.error('更新用户信息失败:', error);
            console.error('错误状态:', error.response?.status);
            console.error('错误数据:', error.response?.data);
            this.$message.error('更新用户信息失败');
          }
        }
      });
    },
    async saveSettings() {
      try {
        await this.$axios.put(`/api/users/${this.userId}/privacy`, {
          privateAccount: this.settingsForm.privateProfile
        });
        this.$message.success('设置保存成功');
      } catch (error) {
        console.error('保存设置失败:', error);
        this.$message.error('保存设置失败');
      }
    },
    async savePrivacy() {
      try {
        await this.$axios.put(`/api/users/${this.userId}/privacy`, {
          privateAccount: this.settingsForm.privateProfile
        });
        this.$message.success(this.settingsForm.privateProfile ? '已开启私密账号' : '已关闭私密账号');
      } catch (error) {
        console.error('保存隐私设置失败:', error);
        this.$message.error('保存隐私设置失败');
      }
    },
    async loadFollowingList() {
      try {
        const response = await this.$axios.get(`/api/follow/following/${this.userId}`, {
          params: { page: this.followingPage, size: 20 }
        });
        this.followingList = response.data.content || [];
        this.followingTotal = response.data.totalElements || 0;
      } catch (error) {
        console.error('获取关注列表失败:', error);
      }
    },
    async loadFollowerList() {
      try {
        const response = await this.$axios.get(`/api/follow/followers/${this.userId}`, {
          params: { page: this.followerPage, size: 20 }
        });
        this.followerList = (response.data.content || []).map(u => ({
          ...u,
          isFollowed: true,
          isSelf: u.id === this.userId
        }));
        this.followerTotal = response.data.totalElements || 0;
        for (let u of this.followerList) {
          if (!u.isSelf) {
            try {
              const res = await this.$axios.get('/api/follow/check', {
                params: { followerId: this.userId, followingId: u.id }
              });
              u.isFollowed = res.data.isFollowing;
            } catch (e) {}
          }
        }
      } catch (error) {
        console.error('获取粉丝列表失败:', error);
      }
    },
    async toggleFollowUser(user) {
      try {
        const response = await this.$axios.post('/api/follow/toggle', {
          followerId: this.userId,
          followingId: user.id
        });
        if (!response.data.isFollowing) {
          this.followingList = this.followingList.filter(u => u.id !== user.id);
          this.followingTotal--;
        }
        this.$message.success(response.data.isFollowing ? '关注成功' : '已取消关注');
      } catch (error) {
        console.error('关注操作失败:', error);
        this.$message.error('关注操作失败');
      }
    },
    async toggleFollowFollower(user) {
      try {
        const response = await this.$axios.post('/api/follow/toggle', {
          followerId: this.userId,
          followingId: user.id
        });
        user.isFollowed = response.data.isFollowing;
        this.$message.success(response.data.isFollowing ? '关注成功' : '已取消关注');
      } catch (error) {
        console.error('关注操作失败:', error);
        this.$message.error('关注操作失败');
      }
    },
    handleFollowingPageChange(page) {
      this.followingPage = page - 1;
      this.loadFollowingList();
    },
    handleFollowerPageChange(page) {
      this.followerPage = page - 1;
      this.loadFollowerList();
    },
    goToUserProfile(userId) {
      this.$router.push(`/user/${userId}`);
    },
    handleAvatarSuccess(response) {
      if (response.success) {
        // 确保头像URL是完整的
        const avatarUrl = response.data;
        this.editForm.avatar = avatarUrl;
        this.userInfo.avatar = avatarUrl;
        console.log('头像URL:', avatarUrl);
        this.$message.success('头像上传成功');
      } else {
        this.$message.error('头像上传失败');
      }
    },
    beforeAvatarUpload(file) {
      const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isJpgOrPng) {
        this.$message.error('只支持JPG和PNG格式的图片');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过2MB');
        return false;
      }
      return true;
    },
    async callAiAssistant() {
      this.aiDialogVisible = true;
      this.aiLoading = true;
      this.aiAnalysis = '';
      this.aiStudyData = null;
      this.aiWrongTypeDistribution = null;
      this.aiWrongBankDistribution = null;
      this.aiWrongDetails = null;
      try {
        const response = await this.$axios.get(`/api/ai/analyze/${this.userId}`);
        if (response.data.success) {
          this.aiAnalysis = response.data.analysis;
          this.aiStudyData = response.data.studyData;
          this.aiWrongTypeDistribution = response.data.wrongTypeDistribution || null;
          this.aiWrongBankDistribution = response.data.wrongBankDistribution || null;
          this.aiWrongDetails = response.data.wrongDetails || null;
        } else {
          this.aiAnalysis = response.data.analysis || 'AI 分析暂时不可用，请稍后再试。';
        }
      } catch (error) {
        console.error('AI 分析请求失败:', error);
        this.aiAnalysis = 'AI 分析请求失败，请检查网络连接后重试。';
      } finally {
        this.aiLoading = false;
      }
    },
    formatAiAnalysis(text) {
      if (!text) return '';
      return text
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br/>');
    },
    getDistBarWidth(count, total) {
      if (!total || total === 0) return '0%';
      const pct = Math.round((count / total) * 100);
      return Math.max(pct, 8) + '%';
    },
    goToAdmin() {
      this.$router.push('/admin');
    },
    showPasswordDialog() {
      this.passwordDialogVisible = true;
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
    },
    validateConfirmPassword(rule, value, callback) {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    },
    async submitPasswordChange() {
      this.$refs.passwordFormRef.validate(async (valid) => {
        if (valid) {
          this.passwordLoading = true;
          try {
            await this.$axios.post(`/api/users/${this.userId}/change-password`, {
              oldPassword: this.passwordForm.oldPassword,
              newPassword: this.passwordForm.newPassword
            });
            this.$message.success('密码修改成功，请使用新密码重新登录');
            this.passwordDialogVisible = false;
            this.passwordForm = {
              oldPassword: '',
              newPassword: '',
              confirmPassword: ''
            };
            await this.handleLogout();
          } catch (error) {
            console.error('修改密码失败:', error);
            this.$message.error(error.response?.data?.message || '修改密码失败');
          } finally {
            this.passwordLoading = false;
          }
        }
      });
    },
    async handleLogout() {
      try {
        await this.$axios.post('/api/auth/logout');
      } catch (error) {
        console.error('服务器登出请求失败:', error);
      } finally {
        this.performLocalLogout();
      }
    },
    performLocalLogout() {
      localStorage.removeItem('isLoggedIn');
      localStorage.removeItem('userId');
      localStorage.removeItem('username');
      localStorage.removeItem('userType');
      localStorage.removeItem('userAvatar');
      localStorage.removeItem('token');
      sessionStorage.clear();
      this.$message.info('已退出登录');
      this.$router.push('/login');
    }
  }
}
</script>

<style scoped>
/* 全局样式变量 */
:root {
  --primary-color: #2a5298;
  --primary-light: #e6f0ff;
  --text-primary: #303133;
  --text-secondary: #606266;
  --text-tertiary: #909399;
  --border-color: #ebeef5;
  --background-light: #f5f7fa;
  --background-white: #ffffff;
  --spacing-xs: 8px;
  --spacing-sm: 16px;
  --spacing-md: 24px;
  --spacing-lg: 32px;
  --border-radius: 8px;
  --shadow-sm: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  --shadow-md: 0 4px 16px 0 rgba(0, 0, 0, 0.12);
}

/* 页面容器 */
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-md);
}

/* 头部卡片 */
.profile-header-card {
  margin-bottom: var(--spacing-lg);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
}

.profile-header-card:hover {
  box-shadow: var(--shadow-md);
}

/* 头部布局 */
.profile-header {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-lg);
  justify-content: space-between;
  padding: var(--spacing-lg);
  flex-wrap: wrap;
}

/* 头像区域 */
.profile-avatar {
  flex-shrink: 0;
}

.profile-avatar .el-avatar {
  width: 120px;
  height: 120px;
  font-size: 48px;
  border: 3px solid var(--border-color);
  transition: all 0.3s ease;
}

.profile-avatar .el-avatar:hover {
  border-color: var(--primary-color);
  transform: scale(1.05);
}

/* 用户信息区域 */
.user-info {
  flex: 1;
  min-width: 300px;
}

.user-info h1 {
  margin: 0 0 var(--spacing-xs) 0;
  color: var(--text-primary);
  font-size: 24px;
  font-weight: 700;
}

.user-role {
  margin: 0 0 var(--spacing-md) 0;
  color: var(--primary-color);
  font-size: 16px;
  font-weight: 500;
}

/* 用户详情 */
.user-details {
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-md);
  background-color: var(--background-light);
  border-radius: var(--border-radius);
  width: 100%;
  max-width: 600px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  margin-bottom: var(--spacing-xs);
  color: var(--text-secondary);
  font-size: 14px;
}

.detail-item :deep(el-icon) {
  color: var(--primary-color);
  font-size: 16px;
  flex-shrink: 0;
}

.detail-bio {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-xs);
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  margin-top: var(--spacing-xs);
}

.detail-bio :deep(el-icon) {
  color: var(--primary-color);
  font-size: 16px;
  margin-top: 2px;
  flex-shrink: 0;
}

.detail-bio p {
  margin: 0;
  max-width: 100%;
  word-break: break-word;
}

/* 用户统计 */
.user-stats {
  display: flex;
  gap: var(--spacing-lg);
  flex-wrap: wrap;
  margin-top: var(--spacing-md);
}

.stat-item {
  text-align: center;
  min-width: 80px;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 4px;
  line-height: 1.2;
}

.stat-label {
  display: block;
  color: var(--text-tertiary);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 操作按钮区域 */
.profile-actions {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
  align-items: flex-end;
  flex-shrink: 0;
}

.admin-entry {
  margin-top: 0;
}

/* 内容卡片 */
.profile-content-card {
  margin-bottom: var(--spacing-lg);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
}

.profile-content-card:hover {
  box-shadow: var(--shadow-md);
}

/* 标签页 */
.profile-tabs {
  width: 100%;
}

.profile-tabs :deep(.el-tabs__header) {
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 0;
}

.profile-tabs :deep(.el-tabs__item) {
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 500;
  padding: 0 var(--spacing-md);
  height: 48px;
  line-height: 48px;
}

.profile-tabs :deep(.el-tabs__item.is-active) {
  color: var(--primary-color);
  font-weight: 600;
}

.profile-tabs :deep(.el-tabs__active-bar) {
  background-color: var(--primary-color);
  height: 3px;
}

/* 内容区域通用样式 */
.study-record-content,
.wrong-questions-content,
.my-posts-content,
.my-comments-content,
.settings-content,
.favorites-content {
  padding: var(--spacing-lg);
}

/* 收藏区域 */
.favorites-filter {
  margin-bottom: var(--spacing-lg);
  display: flex;
  justify-content: center;
}

.favorites-filter :deep(.el-radio-group) {
  border-radius: var(--border-radius);
  overflow: hidden;
}

.favorites-filter :deep(.el-radio-button) {
  margin: 0;
}

.favorites-filter :deep(.el-radio-button__inner) {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background-color: #fff;
  transition: all 0.3s ease;
}

.favorites-filter :deep(.el-radio-button__inner:hover) {
  background-color: var(--primary-light);
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.favorites-filter :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
  color: #fff;
  box-shadow: -1px 0 0 0 var(--primary-color);
}

.favorites-filter :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: var(--border-radius) 0 0 var(--border-radius);
}

.favorites-filter :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 0 var(--border-radius) var(--border-radius) 0;
  box-shadow: -1px 0 0 0 var(--primary-color);
}

.favorites-list {
  margin-top: var(--spacing-md);
}

.favorite-card {
  margin-bottom: var(--spacing-md);
  border-radius: var(--border-radius);
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
}

.favorite-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.favorite-card :deep(.el-card__body) {
  padding: 0;
}

.favorite-card-inner {
  display: flex;
  flex-direction: column;
}

.favorite-thumbnail {
  height: 140px;
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.favorite-thumbnail .cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-thumbnail {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.thumbnail-icon {
  font-size: 40px;
  color: var(--primary-color);
}

.type-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: rgba(42, 82, 152, 0.85);
  color: white;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.favorite-info {
  padding: var(--spacing-sm);
}

.favorite-title {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: var(--text-primary);
  font-weight: 600;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.favorite-desc {
  margin: 0 0 12px 0;
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.favorite-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.meta-item {
  color: var(--text-tertiary);
  font-size: 12px;
}

.empty-favorites {
  padding: var(--spacing-lg) 0;
}

/* 统计卡片 */
.study-summary-card {
  margin-bottom: var(--spacing-lg);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
}

.study-summary-card:hover {
  box-shadow: var(--shadow-md);
}

.study-summary-card h3 {
  margin: 0 0 var(--spacing-md) 0;
  color: var(--text-primary);
  font-size: 18px;
  font-weight: 600;
  padding: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
  background-color: var(--background-light);
}

/* 统计项 */
.summary-item {
  text-align: center;
  padding: var(--spacing-lg);
  background-color: var(--background-white);
  border-radius: var(--border-radius);
  transition: all 0.3s ease;
  border: 1px solid var(--border-color);
}

.summary-item:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(42, 82, 152, 0.1);
  transform: translateY(-2px);
}

.summary-value {
  display: block;
  font-size: 32px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 4px;
  line-height: 1.2;
}

.summary-label {
  display: block;
  color: var(--text-tertiary);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 学习记录列表 */
.study-list-card {
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
}

.study-list-card:hover {
  box-shadow: var(--shadow-md);
}

.study-list-card h3 {
  margin: 0 0 var(--spacing-md) 0;
  color: var(--text-primary);
  font-size: 16px;
  font-weight: 600;
  padding: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);
  background-color: var(--background-light);
}

/* 表格样式 */
:deep(.el-table) {
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: none;
}

:deep(.el-table th) {
  background-color: var(--background-light);
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 14px;
  padding: 12px;
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-table td) {
  padding: 12px;
  font-size: 14px;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-table__row:hover) {
  background-color: var(--primary-light) !important;
}

:deep(.el-table--striped .el-table__row--striped) {
  background-color: var(--background-light);
}

/* 错题集、帖子、评论区域 */
.wrong-questions-info,
.my-posts-info,
.my-comments-info {
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md);
  background-color: var(--background-light);
  border-radius: var(--border-radius);
}

.wrong-questions-info h3,
.my-posts-info h3,
.my-comments-info h3 {
  margin: 0 0 var(--spacing-xs) 0;
  color: var(--text-primary);
  font-size: 16px;
  font-weight: 600;
}

.wrong-questions-info p,
.my-posts-info p,
.my-comments-info p {
  margin: 0;
  color: var(--text-tertiary);
  font-size: 14px;
}

/* 设置区域 */
.settings-content :deep(.el-form) {
  max-width: 600px;
}

.settings-content :deep(.el-form-item) {
  margin-bottom: var(--spacing-md);
}

.settings-content :deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-weight: 500;
}

/* 对话框样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-xs);
  padding: var(--spacing-md);
  border-top: 1px solid var(--border-color);
  background-color: var(--background-light);
}

/* 头像上传 */
.avatar-uploader {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

.avatar-uploader .el-avatar {
  width: 100px;
  height: 100px;
  font-size: 40px;
  border: 2px solid var(--border-color);
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-uploader .el-avatar:hover {
  border-color: var(--primary-color);
  transform: scale(1.05);
}

.avatar-uploader .el-upload {
  display: inline-block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-container {
    padding: var(--spacing-sm);
  }
  
  .profile-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .profile-actions {
    align-items: center;
    width: 100%;
    margin-top: var(--spacing-md);
  }
  
  .user-info {
    width: 100%;
  }
  
  .user-details {
    max-width: 100%;
  }
  
  .user-stats {
    justify-content: center;
  }
  
  .study-record-content,
  .wrong-questions-content,
  .my-posts-content,
  .my-comments-content,
  .settings-content,
  .favorites-content {
    padding: var(--spacing-md);
  }
  
  :deep(.el-table) {
    font-size: 12px;
  }
  
  :deep(.el-table th),
  :deep(.el-table td) {
    padding: 8px;
  }
  
  .study-summary-card h3,
  .study-list-card h3 {
    font-size: 14px;
    padding: var(--spacing-sm);
  }
  
  .summary-item {
    padding: var(--spacing-md);
  }
  
  .summary-value {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .user-stats {
    gap: var(--spacing-md);
  }
  
  .stat-item {
    min-width: 60px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .profile-actions {
    flex-direction: row;
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .user-info h1 {
    font-size: 20px;
  }
}

.follow-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: transform 0.2s;
}

.follow-card:hover {
  transform: translateY(-2px);
}

.follow-card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.follow-info {
  flex: 1;
  min-width: 0;
}

.follow-info h4 {
  margin: 0 0 4px 0;
  color: #303133;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.follow-info p {
  margin: 0 0 4px 0;
  color: #909399;
  font-size: 13px;
}

.follow-counts {
  color: #b0b0b0;
  font-size: 12px;
}

.follow-pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.setting-desc {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
  line-height: 1.5;
}

.ai-assistant-card {
  margin-bottom: var(--spacing-lg);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #e8eef7 0%, #f0f4ff 100%);
}

.ai-assistant-card:hover {
  box-shadow: var(--shadow-md);
}

.ai-assistant-header {
  text-align: center;
  padding: var(--spacing-lg);
}

.ai-assistant-header h3 {
  margin: 0 0 8px 0;
  color: var(--primary-color);
  font-size: 20px;
  font-weight: 700;
}

.ai-desc {
  margin: 0 0 var(--spacing-md) 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.ai-btn {
  background: linear-gradient(135deg, #2a5298, #1e3c72);
  border: none;
  font-size: 15px;
  padding: 12px 28px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.ai-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(42, 82, 152, 0.4);
}

.ai-dialog-content {
  min-height: 200px;
  padding: var(--spacing-md);
}

.ai-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.ai-loading-icon {
  font-size: 40px;
  color: var(--primary-color);
  margin-bottom: 16px;
}

.ai-loading p {
  color: var(--text-secondary);
  font-size: 15px;
}

.ai-loading-sub {
  color: var(--text-tertiary);
  font-size: 13px;
  margin-top: 8px;
}

.ai-result {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.ai-result-text {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-primary);
  padding: var(--spacing-md);
  background-color: var(--background-light);
  border-radius: var(--border-radius);
  border-left: 4px solid var(--primary-color);
  margin-bottom: var(--spacing-md);
}

.ai-data-summary {
  padding: var(--spacing-md);
  background-color: var(--background-white);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
}

.ai-data-summary h4 {
  margin: 0 0 12px 0;
  color: var(--text-primary);
  font-size: 15px;
  font-weight: 600;
}

.ai-data-item {
  text-align: center;
  padding: 12px 8px;
  background-color: var(--background-light);
  border-radius: var(--border-radius);
}

.ai-data-value {
  display: block;
  font-size: 22px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 4px;
}

.ai-data-label {
  display: block;
  color: var(--text-tertiary);
  font-size: 12px;
}

.ai-distribution {
  padding: var(--spacing-md);
  background-color: var(--background-white);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
  margin-top: var(--spacing-md);
}

.ai-distribution h4 {
  margin: 0 0 12px 0;
  color: var(--text-primary);
  font-size: 15px;
  font-weight: 600;
}

.ai-distribution-bars {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ai-dist-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-dist-label {
  min-width: 70px;
  font-size: 13px;
  color: var(--text-secondary);
  text-align: right;
}

.ai-dist-bar-wrap {
  flex: 1;
  height: 20px;
  background-color: var(--background-light);
  border-radius: 10px;
  overflow: hidden;
}

.ai-dist-bar {
  height: 100%;
  background: linear-gradient(90deg, #2a5298, #5b8def);
  border-radius: 10px;
  transition: width 0.6s ease;
  min-width: 8%;
}

.ai-dist-bar-bank {
  background: linear-gradient(90deg, #e6a23c, #f5c861);
}

.ai-dist-count {
  min-width: 50px;
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 600;
}

.ai-wrong-details {
  padding: var(--spacing-md);
  background-color: var(--background-white);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
  margin-top: var(--spacing-md);
}

.ai-wrong-details h4 {
  margin: 0 0 12px 0;
  color: var(--text-primary);
  font-size: 15px;
  font-weight: 600;
}

.ai-wrong-item {
  padding: 12px;
  background-color: var(--background-light);
  border-radius: var(--border-radius);
  margin-bottom: 10px;
  border-left: 3px solid #e6a23c;
}

.ai-wrong-item:last-child {
  margin-bottom: 0;
}

.ai-wrong-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.ai-wrong-index {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary-color);
}

.ai-wrong-body {
  padding-left: 4px;
}

.ai-wrong-question {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.6;
}

.ai-wrong-answers {
  display: flex;
  gap: 16px;
  margin-bottom: 6px;
  font-size: 13px;
}

.ai-answer-wrong {
  color: #f56c6c;
  font-weight: 500;
}

.ai-answer-correct {
  color: #67c23a;
  font-weight: 500;
}

.ai-wrong-explanation {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  padding-top: 6px;
  border-top: 1px dashed var(--border-color);
}

.ai-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: var(--text-tertiary);
  font-size: 15px;
}
</style>