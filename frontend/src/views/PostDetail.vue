<template>
  <div class="post-detail-container">
    <el-card shadow="hover" class="post-detail-card">
      <div class="post-header">
        <h1>{{ post.title }}</h1>
        <div class="post-meta">
          <span class="post-category">{{ getCategoryLabel(post.category) }}</span>
          <span class="post-time">{{ formatTime(post.createTime) }}</span>
          <span class="post-views">{{ post.viewCount }} 浏览</span>
        </div>
      </div>
      
      <div class="author-info">
        <div class="author-left" @click="goToUserProfile(post.authorId)">
          <el-avatar :size="48" :src="post.authorAvatar ? (post.authorAvatar.startsWith('http://') || post.authorAvatar.startsWith('https://') ? post.authorAvatar : (post.authorAvatar.startsWith('/') ? post.authorAvatar : '/uploads/avatars/' + post.authorAvatar)) : ''">{{ (post.authorName || post.authorUsername || '?').charAt(0) }}</el-avatar>
          <div class="author-details">
            <h3>{{ post.authorName || post.authorUsername }}</h3>
            <p class="author-desc">@{{ post.authorUsername }}</p>
          </div>
        </div>
        <el-button v-if="!isSelf" :type="isFollowing ? 'default' : 'primary'" size="small" @click="toggleFollow" :loading="followLoading">
          {{ isFollowing ? '已关注' : '关注' }}
        </el-button>
      </div>
      
      <div class="post-content">
        <p>{{ post.content }}</p>
      </div>
      
      <div class="post-actions">
        <el-button :type="isLiked ? 'primary' : 'default'" @click="handleLike">
          点赞 ({{ post.likeCount }})
        </el-button>
      </div>
    </el-card>
    
    <div class="comment-section">
      <el-card shadow="hover" class="comment-header-card">
        <h2>评论 ({{ post.commentCount }})</h2>
      </el-card>
      
      <el-card shadow="hover" class="comment-input-card">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="4"
          placeholder="写下你的评论..."
          resize="none"
        ></el-input>
        <div class="comment-input-footer">
          <el-button type="primary" @click="submitComment" :disabled="!commentContent.trim()">发布评论</el-button>
        </div>
      </el-card>
      
      <div class="comment-list">
        <el-card shadow="hover" class="comment-card" v-for="comment in comments" :key="comment.id">
          <div class="comment-header">
            <div class="comment-author">
              <el-avatar :size="32" :src="comment.authorAvatar ? (comment.authorAvatar.startsWith('http://') || comment.authorAvatar.startsWith('https://') ? comment.authorAvatar : (comment.authorAvatar.startsWith('/') ? comment.authorAvatar : '/uploads/avatars/' + comment.authorAvatar)) : ''">{{ comment.authorName.charAt(0) }}</el-avatar>
              <span class="author-name">{{ comment.authorName }}</span>
            </div>
            <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
          </div>
          <div class="comment-content">
            <p>{{ comment.content }}</p>
          </div>
          <div class="comment-actions">
            <el-button size="small" @click="handleCommentLike(comment.id)">
              点赞 ({{ comment.likeCount }})
            </el-button>
            <el-button size="small" @click="toggleReplyInput(comment.id, comment.authorName)">
              回复
            </el-button>
            <el-button size="small" type="danger" v-if="comment.userId === currentUserId" @click="deleteComment(comment.id)">
              删除
            </el-button>
          </div>
          <!-- 回复输入框 -->
          <div v-if="replyTargetId === comment.id" class="reply-input">
            <el-input
              v-model="replyContent"
              type="textarea"
              :rows="2"
              placeholder="写下你的回复..."
              resize="none"
            ></el-input>
            <div class="reply-input-footer">
              <el-button @click="cancelReply">取消</el-button>
              <el-button type="primary" @click="submitReply(comment.id)" :disabled="!replyContent.trim()">发布回复</el-button>
            </div>
          </div>
          <!-- 回复列表 -->
          <div v-if="comment.replies && comment.replies.length > 0" class="reply-list">
            <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
              <div class="reply-header">
                    <div class="reply-author">
                      <el-avatar :size="32" :src="reply.authorAvatar ? (reply.authorAvatar.startsWith('http://') || reply.authorAvatar.startsWith('https://') ? reply.authorAvatar : (reply.authorAvatar.startsWith('/') ? reply.authorAvatar : '/uploads/avatars/' + reply.authorAvatar)) : ''">{{ reply.authorName.charAt(0) }}</el-avatar>
                      <span class="author-name">{{ reply.authorName }}</span>
                    </div>
                    <span class="comment-time">{{ formatTime(reply.createTime) }}</span>
                  </div>
              <div class="comment-content">
                <p>{{ reply.content }}</p>
              </div>
              <div class="comment-actions">
                <el-button size="small" @click="handleCommentLike(reply.id)">
                  点赞 ({{ reply.likeCount }})
                </el-button>
                <el-button size="small" @click="toggleReplyInput(reply.id, reply.authorName)">
                  回复
                </el-button>
                <el-button size="small" type="danger" v-if="reply.userId === currentUserId" @click="deleteComment(reply.id)">
                  删除
                </el-button>
              </div>
              <!-- 回复的回复输入框 -->
              <div v-if="replyTargetId === reply.id" class="reply-input">
                <el-input
                  v-model="replyContent"
                  type="textarea"
                  :rows="2"
                  placeholder="写下你的回复..."
                  resize="none"
                ></el-input>
                <div class="reply-input-footer">
                  <el-button @click="cancelReply">取消</el-button>
                  <el-button type="primary" @click="submitReply(reply.id)" :disabled="!replyContent.trim()">发布回复</el-button>
                </div>
              </div>
              <!-- 回复的回复列表 -->
              <div v-if="reply.replies && reply.replies.length > 0" class="reply-list">
                <div v-for="nestedReply in reply.replies" :key="nestedReply.id" class="reply-item">
                  <div class="reply-header">
                    <div class="reply-author">
                      <el-avatar :size="32" :src="nestedReply.authorAvatar ? (nestedReply.authorAvatar.startsWith('http://') || nestedReply.authorAvatar.startsWith('https://') ? nestedReply.authorAvatar : (nestedReply.authorAvatar.startsWith('/') ? nestedReply.authorAvatar : '/uploads/avatars/' + nestedReply.authorAvatar)) : ''">{{ nestedReply.authorName.charAt(0) }}</el-avatar>
                      <span class="author-name">{{ nestedReply.authorName }}</span>
                    </div>
                    <span class="comment-time">{{ formatTime(nestedReply.createTime) }}</span>
                  </div>
                  <div class="comment-content">
                    <p>{{ nestedReply.content }}</p>
                  </div>
                  <div class="comment-actions">
                    <el-button size="small" @click="handleCommentLike(nestedReply.id)">
                      点赞 ({{ nestedReply.likeCount }})
                    </el-button>
                    <el-button size="small" @click="toggleReplyInput(nestedReply.id, nestedReply.authorName)">
                      回复
                    </el-button>
                    <el-button size="small" type="danger" v-if="nestedReply.userId === currentUserId" @click="deleteComment(nestedReply.id)">
                      删除
                    </el-button>
                  </div>
                  <!-- 回复的回复的回复输入框 -->
                  <div v-if="replyTargetId === nestedReply.id" class="reply-input">
                    <el-input
                      v-model="replyContent"
                      type="textarea"
                      :rows="2"
                      placeholder="写下你的回复..."
                      resize="none"
                    ></el-input>
                    <div class="reply-input-footer">
                      <el-button @click="cancelReply">取消</el-button>
                      <el-button type="primary" @click="submitReply(nestedReply.id)" :disabled="!replyContent.trim()">发布回复</el-button>
                    </div>
                  </div>
                  <!-- 递归显示回复的回复的回复 -->
                  <div v-if="nestedReply.replies && nestedReply.replies.length > 0" class="reply-list">
                    <div v-for="deepReply in nestedReply.replies" :key="deepReply.id" class="reply-item">
                      <div class="reply-header">
                        <div class="reply-author">
                          <el-avatar :size="32" :src="deepReply.authorAvatar ? (deepReply.authorAvatar.startsWith('http://') || deepReply.authorAvatar.startsWith('https://') ? deepReply.authorAvatar : (deepReply.authorAvatar.startsWith('/') ? deepReply.authorAvatar : '/uploads/avatars/' + deepReply.authorAvatar)) : ''">{{ deepReply.authorName.charAt(0) }}</el-avatar>
                          <span class="author-name">{{ deepReply.authorName }}</span>
                        </div>
                        <span class="comment-time">{{ formatTime(deepReply.createTime) }}</span>
                      </div>
                      <div class="comment-content">
                        <p>{{ deepReply.content }}</p>
                      </div>
                      <div class="comment-actions">
                        <el-button size="small" @click="handleCommentLike(deepReply.id)">
                          点赞 ({{ deepReply.likeCount }})
                        </el-button>
                        <el-button size="small" @click="toggleReplyInput(deepReply.id, deepReply.authorName)">
                          回复
                        </el-button>
                        <el-button size="small" type="danger" v-if="deepReply.userId === currentUserId" @click="deleteComment(deepReply.id)">
                          删除
                        </el-button>
                      </div>
                      <!-- 回复的回复的回复的回复输入框 -->
                      <div v-if="replyTargetId === deepReply.id" class="reply-input">
                        <el-input
                          v-model="replyContent"
                          type="textarea"
                          :rows="2"
                          placeholder="写下你的回复..."
                          resize="none"
                        ></el-input>
                        <div class="reply-input-footer">
                          <el-button @click="cancelReply">取消</el-button>
                          <el-button type="primary" @click="submitReply(deepReply.id)" :disabled="!replyContent.trim()">发布回复</el-button>
                        </div>
                      </div>
                      <!-- 递归显示更深层的回复 -->
                      <div v-if="deepReply.replies && deepReply.replies.length > 0" class="reply-list">
                        <div v-for="veryDeepReply in deepReply.replies" :key="veryDeepReply.id" class="reply-item">
                          <div class="reply-header">
                            <div class="reply-author">
                              <el-avatar :size="32" :src="veryDeepReply.authorAvatar ? (veryDeepReply.authorAvatar.startsWith('http://') || veryDeepReply.authorAvatar.startsWith('https://') ? veryDeepReply.authorAvatar : (veryDeepReply.authorAvatar.startsWith('/') ? veryDeepReply.authorAvatar : '/uploads/avatars/' + veryDeepReply.authorAvatar)) : ''">{{ veryDeepReply.authorName.charAt(0) }}</el-avatar>
                              <span class="author-name">{{ veryDeepReply.authorName }}</span>
                            </div>
                            <span class="comment-time">{{ formatTime(veryDeepReply.createTime) }}</span>
                          </div>
                          <div class="comment-content">
                            <p>{{ veryDeepReply.content }}</p>
                          </div>
                          <div class="comment-actions">
                            <el-button size="small" @click="handleCommentLike(veryDeepReply.id)">
                              点赞 ({{ veryDeepReply.likeCount }})
                            </el-button>
                            <el-button size="small" @click="toggleReplyInput(veryDeepReply.id, veryDeepReply.authorName)">
                              回复
                            </el-button>
                            <el-button size="small" type="danger" v-if="veryDeepReply.userId === currentUserId" @click="deleteComment(veryDeepReply.id)">
                              删除
                            </el-button>
                          </div>
                          <!-- 回复的回复的回复的回复的回复输入框 -->
                          <div v-if="replyTargetId === veryDeepReply.id" class="reply-input">
                            <el-input
                              v-model="replyContent"
                              type="textarea"
                              :rows="2"
                              placeholder="写下你的回复..."
                              resize="none"
                            ></el-input>
                            <div class="reply-input-footer">
                              <el-button @click="cancelReply">取消</el-button>
                              <el-button type="primary" @click="submitReply(veryDeepReply.id)" :disabled="!replyContent.trim()">发布回复</el-button>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      
      <div class="pagination">
        <el-pagination
          layout="prev, pager, next"
          :total="totalComments"
          :page-size="pageSize"
          @current-change="handleCurrentChange">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>

export default {
  name: 'PostDetail',
  components: {
  },
  data() {
    return {
      post: {
        title: '',
        content: '',
        category: '',
        authorName: '',
        authorAvatar: '',
        createTime: '',
        likeCount: 0,
        commentCount: 0,
        viewCount: 0
      },
      comments: [],
      isLiked: false,
      commentContent: '',
      totalComments: 0,
      pageSize: 10,
      currentPage: 1,
      loading: false,
      postId: '',
      currentUserId: parseInt(localStorage.getItem('userId')) || 0,
      replyTargetId: null, // 当前正在回复的评论 ID
      replyTargetName: '', // 当前正在回复的用户名字
      replyContent: '', // 回复的内容
      likedComments: [], // 存储用户已经点赞的评论 ID
      isFollowing: false,
      followLoading: false,
      isSelf: false
    }
  },
  mounted() {
    this.postId = this.$route.params.id;
    this.getPostDetail();
    this.getComments();
    this.checkFollowStatus();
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
    async getPostDetail() {
      this.loading = true;
      try {
        const response = await this.$axios.get(`/api/posts/${this.postId}`);
        this.post = response.data;
        const userId = parseInt(localStorage.getItem('userId')) || 0;
        this.isSelf = userId === this.post.authorId;
        await this.checkPostLikeStatus();
      } catch (error) {
        console.error('获取帖子详情失败:', error);
        this.$message.error('获取帖子详情失败');
      } finally {
        this.loading = false;
      }
    },
    async checkFollowStatus() {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId || !this.post.authorId) return;
        if (parseInt(userId) === this.post.authorId) {
          this.isSelf = true;
          return;
        }
        const response = await this.$axios.get('/api/follow/check', {
          params: { followerId: userId, followingId: this.post.authorId }
        });
        this.isFollowing = response.data.isFollowing;
      } catch (error) {
        console.error('检查关注状态失败:', error);
      }
    },
    async toggleFollow() {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          this.$message.error('请先登录');
          return;
        }
        this.followLoading = true;
        const response = await this.$axios.post('/api/follow/toggle', {
          followerId: Number(userId),
          followingId: this.post.authorId
        });
        this.isFollowing = response.data.isFollowing;
        this.$message.success(this.isFollowing ? '关注成功' : '已取消关注');
      } catch (error) {
        console.error('关注操作失败:', error);
        this.$message.error('关注操作失败');
      } finally {
        this.followLoading = false;
      }
    },
    goToUserProfile(userId) {
      this.$router.push(`/user/${userId}`);
    },
    async getComments() {
      this.loading = true;
      try {
        // 从后端API获取评论列表
        const response = await this.$axios.get(`/api/comments/post/${this.postId}`, {
          params: {
            page: this.currentPage,
            size: this.pageSize
          }
        });
        this.comments = response.data;
        this.totalComments = response.data.length; // 实际项目中应该从response.headers或response.data.total获取
        
        // 检查用户已经点赞的评论
        await this.checkLikedComments();
      } catch (error) {
        console.error('获取评论列表失败:', error);
        this.$message.error('获取评论列表失败');
      } finally {
        this.loading = false;
      }
    },
    // 检查用户已经点赞的评论
    async checkLikedComments() {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          return;
        }
        
        // 递归检查评论的点赞状态
        const checkLikes = async (comments) => {
          for (const comment of comments) {
            // 检查当前评论是否已被点赞
            const response = await this.$axios.get(`/api/likes/check`, {
              params: {
                userId: Number(userId),
                targetId: comment.id,
                targetType: 'comment'
              }
            });
            if (response.data.isLiked) {
              this.likedComments.push(comment.id);
            }
            // 检查回复的点赞状态
            if (comment.replies && comment.replies.length > 0) {
              await checkLikes(comment.replies);
            }
          }
        };
        
        await checkLikes(this.comments);
      } catch (error) {
        console.error('检查评论点赞状态失败:', error);
      }
    },
    // 检查帖子点赞状态
    async checkPostLikeStatus() {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          this.isLiked = false;
          return;
        }
        
        // 检查当前帖子是否已被点赞
        const response = await this.$axios.get(`/api/likes/check`, {
          params: {
            userId: Number(userId),
            targetId: this.postId,
            targetType: 'post'
          }
        });
        this.isLiked = response.data.isLiked || false;
      } catch (error) {
        console.error('检查帖子点赞状态失败:', error);
        this.isLiked = false;
      }
    },
    async handleLike() {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          this.$message.error('请先登录');
          return;
        }
        
        // 点赞/取消点赞
        if (!this.isLiked) {
          // 点赞
          await this.$axios.post(`/api/likes`, {
            userId: Number(userId),
            targetId: this.postId,
            targetType: 'post'
          });
          this.isLiked = true;
          this.post.likeCount++;
          this.$message.success('点赞成功');
        } else {
          // 取消点赞
          await this.$axios.delete(`/api/likes`, {
            params: {
              userId: Number(userId),
              targetId: this.postId,
              targetType: 'post'
            }
          });
          this.isLiked = false;
          this.post.likeCount--;
          this.$message.info('取消点赞');
        }
      } catch (error) {
        console.error('点赞失败:', error);
        this.$message.error('点赞失败');
      }
    },

    async submitComment() {
      if (!this.commentContent.trim()) {
        this.$message.warning('请输入评论内容');
        return;
      }
      
      try {
        // 获取用户信息
        const userId = localStorage.getItem('userId');
        const username = localStorage.getItem('username');
        
        if (!userId || !username) {
          this.$message.error('请先登录');
          return;
        }
        
        // 发布评论
        await this.$axios.post(`/api/comments`, {
          content: this.commentContent,
          postId: Number(this.postId),
          userId: Number(userId),
          username: username,
          authorName: username,
          authorAvatar: localStorage.getItem('userAvatar') || ''
        });
        
        this.$message.success('评论发布成功');
        this.commentContent = '';
        // 重新获取评论列表
        this.getComments();
      } catch (error) {
        console.error('发布评论失败:', error);
        this.$message.error('发布评论失败');
      }
    },
    async handleCommentLike(commentId) {
      try {
        const userId = localStorage.getItem('userId');
        if (!userId) {
          this.$message.error('请先登录');
          return;
        }
        
        // 检查是否已经点赞
        const isLiked = this.likedComments.includes(commentId);
        
        if (!isLiked) {
          // 点赞
          await this.$axios.post(`/api/likes`, {
            userId: Number(userId),
            targetId: commentId,
            targetType: 'comment'
          });
          // 更新点赞状态
          this.likedComments.push(commentId);
          // 更新点赞数
          this.updateCommentLikeCount(commentId, 1);
          this.$message.success('评论点赞成功');
        } else {
          // 取消点赞
          await this.$axios.delete(`/api/likes`, {
            params: {
              userId: Number(userId),
              targetId: commentId,
              targetType: 'comment'
            }
          });
          // 更新点赞状态
          this.likedComments = this.likedComments.filter(id => id !== commentId);
          // 更新点赞数
          this.updateCommentLikeCount(commentId, -1);
          this.$message.info('取消评论点赞');
        }
      } catch (error) {
        console.error('评论点赞失败:', error);
        this.$message.error('评论点赞失败');
      }
    },
    // 更新评论的点赞数
    updateCommentLikeCount(commentId, increment) {
      // 递归更新评论的点赞数
      const updateLikeCount = (comments) => {
        for (const comment of comments) {
          if (comment.id === commentId) {
            comment.likeCount += increment;
            return true;
          }
          if (comment.replies && comment.replies.length > 0) {
            if (updateLikeCount(comment.replies)) {
              return true;
            }
          }
        }
        return false;
      };
      updateLikeCount(this.comments);
    },
    handleReply(commentId) {
      this.$message.info('回复功能开发中');
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.getComments();
    },
    async deleteComment(commentId) {
      try {
        await this.$axios.delete(`/api/comments/${commentId}`);
        this.$message.success('评论删除成功');
        // 重新获取评论列表
        this.getComments();
      } catch (error) {
        console.error('删除评论失败:', error);
        this.$message.error('删除评论失败');
      }
    },
    // 切换回复输入框的显示状态
    toggleReplyInput(commentId, authorName) {
      console.log('toggleReplyInput called with:', commentId, authorName);
      if (this.replyTargetId === commentId) {
        this.replyTargetId = null;
        this.replyTargetName = '';
        this.replyContent = '';
      } else {
        this.replyTargetId = commentId;
        this.replyTargetName = authorName;
        this.replyContent = '';
      }
    },
    // 取消回复
    cancelReply() {
      this.replyTargetId = null;
      this.replyTargetName = '';
      this.replyContent = '';
    },
    // 提交回复
    async submitReply(commentId) {
      if (!this.replyContent.trim()) {
        this.$message.warning('请输入回复内容');
        return;
      }
      
      try {
        // 获取用户信息
        const userId = localStorage.getItem('userId');
        const username = localStorage.getItem('username');
        
        if (!userId || !username) {
          this.$message.error('请先登录');
          return;
        }
        
        // 发布回复，在内容前加上 @用户名 前缀
        const replyContentWithMention = this.replyTargetName ? `@${this.replyTargetName} ${this.replyContent}` : this.replyContent;
        await this.$axios.post(`/api/comments`, {
          content: replyContentWithMention,
          postId: Number(this.postId),
          userId: Number(userId),
          username: username,
          authorName: username,
          authorAvatar: localStorage.getItem('userAvatar') || '',
          parentId: commentId
        });
        
        this.$message.success('回复发布成功');
        this.replyTargetId = null;
        this.replyTargetName = '';
        this.replyContent = '';
        // 重新获取评论列表
        this.getComments();
      } catch (error) {
        console.error('发布回复失败:', error);
        this.$message.error('发布回复失败');
      }
    }
  }
}
</script>

<style scoped>
.post-detail-container {
  max-width: 1000px;
  margin: 0 auto;
}

.post-detail-card {
  margin-bottom: 30px;
}

.post-header {
  margin-bottom: 30px;
}

.post-header h1 {
  margin: 0 0 15px 0;
  color: #333;
}

.post-meta {
  display: flex;
  gap: 20px;
  align-items: center;
  color: #909399;
}

.post-category {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #fafafa;
  border-radius: 8px;
}

.author-left {
  display: flex;
  align-items: center;
  gap: 15px;
  cursor: pointer;
  flex: 1;
}

.author-left:hover .author-details h3 {
  color: #2a5298;
}

.author-details h3 {
  margin: 0 0 5px 0;
  color: #303133;
  font-weight: 600;
}

.author-details .author-desc {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.post-content {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  line-height: 1.8;
  color: #333;
}

.post-actions {
  display: flex;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.comment-section {
  margin-top: 30px;
}

.comment-header-card {
  margin-bottom: 20px;
}

.comment-header-card h2 {
  margin: 0;
  color: #333;
}

.comment-input-card {
  margin-bottom: 30px;
}

.comment-input-footer {
  margin-top: 15px;
  text-align: right;
}

.comment-list {
  margin-bottom: 30px;
}

.comment-card {
  margin-bottom: 20px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.comment-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-author .author-name {
  font-weight: bold;
  color: #333;
}

.comment-time {
  color: #909399;
  font-size: 14px;
}

.comment-content {
  margin-bottom: 15px;
  color: #606266;
  line-height: 1.6;
}

.comment-actions {
  display: flex;
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.reply-input {
  margin-top: 15px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.reply-input-footer {
  margin-top: 10px;
  text-align: right;
}

.reply-list {
  margin-top: 20px;
  padding-left: 40px;
  border-left: 2px solid #ebeef5;
}

.reply-item {
  margin-bottom: 15px;
  padding: 10px;
  background-color: #fafafa;
  border-radius: 6px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.reply-author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.reply-author-name {
  font-weight: bold;
  color: #333;
  font-size: 14px;
}

.reply-time {
  color: #909399;
  font-size: 12px;
}

.reply-content {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.reply-actions {
  display: flex;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.reply-actions .el-button {
  font-size: 12px;
  padding: 0 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>