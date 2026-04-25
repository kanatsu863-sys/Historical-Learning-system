<template>
  <div class="admin-container">
    <div class="page-header">
      <h1>系统管理</h1>
      <div class="header-info">
        <span class="welcome-text">欢迎，{{ username }}</span>
        <el-button type="primary" @click="logout" class="ml-4">退出</el-button>
      </div>
    </div>
    
    <el-card shadow="hover" class="admin-card">
      <template #header>
        <div class="card-header">
          <h2>管理功能</h2>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="用户管理" name="users">
          <div class="tab-content">
            <el-button type="primary" @click="showAddUserDialog">添加用户</el-button>
            <el-table :data="users" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="username" label="用户名"></el-table-column>
              <el-table-column prop="email" label="邮箱"></el-table-column>
              <el-table-column prop="nickname" label="昵称"></el-table-column>
              <el-table-column label="角色" width="100">
                <template #default="scope">
                  <span>{{ scope.row.username === 'admin' ? '管理员' : '用户' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editUser(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteUser(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="史料管理" name="literature">
          <div class="tab-content">
            <el-button type="primary" @click="showAddLiteratureDialog">添加史料</el-button>
            <el-table :data="literatures" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="title" label="标题"></el-table-column>
              <el-table-column prop="author" label="作者"></el-table-column>
              <el-table-column prop="category" label="分类"></el-table-column>
              <el-table-column prop="views" label="浏览量" width="100"></el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editLiterature(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteLiterature(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="媒体资源管理" name="media">
          <div class="tab-content">
            <el-button type="primary" @click="showAddMediaDialog">添加媒体资源</el-button>
            <el-table :data="mediaResources" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="title" label="标题"></el-table-column>
              <el-table-column prop="mediaType" label="类型"></el-table-column>
              <el-table-column prop="category" label="分类"></el-table-column>
              <el-table-column prop="views" label="浏览量" width="100"></el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editMedia(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteMedia(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="题库管理" name="questions">
          <div class="tab-content">
            <el-button type="primary" @click="showAddQuestionDialog">添加题目</el-button>
            <el-table :data="questions" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="content" label="题目内容"></el-table-column>
              <el-table-column prop="questionType" label="类型" width="100">
                <template #default="scope">
                  {{ getQuestionTypeLabel(scope.row.questionType) }}
                </template>
              </el-table-column>
              <el-table-column prop="questionBank.name" label="题库"></el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editQuestion(scope.row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteQuestion(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="讨论区管理" name="forum">
          <div class="tab-content">
            <el-table :data="posts" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="title" label="标题"></el-table-column>
              <el-table-column prop="user.username" label="作者"></el-table-column>
              <el-table-column prop="viewCount" label="浏览量" width="100"></el-table-column>
              <el-table-column prop="commentCount" label="评论数" width="100"></el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="viewPost(scope.row.id)">查看</el-button>
                  <el-button type="danger" size="small" @click="deletePost(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="评论管理" name="comments">
          <div class="tab-content">
            <el-table :data="comments" style="width: 100%" class="mt-4">
              <el-table-column prop="id" label="ID" width="80"></el-table-column>
              <el-table-column prop="content" label="评论内容"></el-table-column>
              <el-table-column prop="authorName" label="评论者"></el-table-column>
              <el-table-column label="所属帖子" width="150">
                <template #default="scope">
                  <span>{{ scope.row.postTitle || scope.row.postId }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="评论时间" width="150">
                <template #default="scope">
                  <span>{{ formatDate(scope.row.createTime) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="scope">
                  <el-button type="danger" size="small" @click="deleteComment(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 用户编辑对话框 -->
    <el-dialog v-model="userDialogVisible" :title="userForm.id ? '编辑用户' : '添加用户'" width="600px">
      <el-form :model="userForm" :rules="userFormRules" ref="userFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称"></el-input>
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input v-model="userForm.bio" type="textarea" :rows="4" placeholder="请输入个人简介"></el-input>
        </el-form-item>
        <el-form-item label="头像">
          <el-input v-model="userForm.avatar" placeholder="请输入头像URL"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 史料编辑对话框 -->
    <el-dialog v-model="literatureDialogVisible" :title="literatureForm.id ? '编辑史料' : '添加史料'" width="800px">
      <el-form :model="literatureForm" :rules="literatureFormRules" ref="literatureFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="literatureForm.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="literatureForm.author" placeholder="请输入作者"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="literatureForm.content" type="textarea" :rows="8" placeholder="请输入内容"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="literatureForm.category" placeholder="请输入分类"></el-input>
        </el-form-item>
        <el-form-item label="时期">
          <el-input v-model="literatureForm.period" placeholder="请输入时期"></el-input>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="literatureForm.description" type="textarea" :rows="4" placeholder="请输入简介"></el-input>
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="literatureDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitLiteratureForm">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 媒体资源编辑对话框 -->
    <el-dialog v-model="mediaDialogVisible" :title="mediaForm.id ? '编辑媒体资源' : '添加媒体资源'" width="800px">
      <el-form :model="mediaForm" :rules="mediaFormRules" ref="mediaFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="mediaForm.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="mediaForm.description" type="textarea" :rows="4" placeholder="请输入描述"></el-input>
        </el-form-item>
        <el-form-item label="媒体类型" prop="mediaType">
          <el-select v-model="mediaForm.mediaType" placeholder="请选择媒体类型">
            <el-option label="视频" value="video"></el-option>
            <el-option label="音频" value="audio"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="mediaForm.category" placeholder="请输入分类"></el-input>
        </el-form-item>
        <el-form-item label="时期">
          <el-input v-model="mediaForm.period" placeholder="请输入时期"></el-input>
        </el-form-item>
        <el-form-item label="文件URL">
          <el-input v-model="mediaForm.fileUrl" placeholder="请输入文件URL"></el-input>
        </el-form-item>
        <el-form-item label="上传媒体文件">
          <el-upload
            class="upload-demo"
            action=""
            :auto-upload="false"
            :on-change="handleFileChange"
            :show-file-list="true"
            :accept="getMediaAccept()"
            :file-list="mediaFileList"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传视频、音频文件，大小不超过100MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="mediaForm.coverUrl" placeholder="请输入封面URL"></el-input>
        </el-form-item>
        <el-form-item label="上传封面图片">
          <el-upload
            class="upload-demo"
            action=""
            :auto-upload="false"
            :on-change="handleCoverChange"
            :show-file-list="true"
            accept="image/*"
            :file-list="coverFileList"
          >
            <el-button type="primary">选择图片</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传图片文件，大小不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="时长（秒）">
          <el-input v-model.number="mediaForm.duration" type="number" placeholder="请输入时长"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="mediaDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitMediaForm">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 题目编辑对话框 -->
    <el-dialog v-model="questionDialogVisible" :title="questionForm.id ? '编辑题目' : '添加题目'" width="800px">
      <el-form :model="questionForm" :rules="questionFormRules" ref="questionFormRef" label-width="100px">
        <el-form-item label="题目内容" prop="content">
          <el-input v-model="questionForm.content" type="textarea" :rows="4" placeholder="请输入题目内容"></el-input>
        </el-form-item>
        <el-form-item label="题目类型">
          <el-select v-model="questionForm.questionType" placeholder="请选择题目类型">
            <el-option label="单选题" value="1"></el-option>
            <el-option label="多选题" value="2"></el-option>
            <el-option label="判断题" value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="所属题库">
          <el-select v-model="questionForm.questionBankId" placeholder="请选择题库">
            <el-option v-for="bank in questionBanks" :key="bank.id" :label="bank.name" :value="bank.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="选项">
          <div class="option-inputs">
            <div class="option-item">
              <span class="option-label">A:</span>
              <el-input v-model="questionForm.optionA" placeholder="请输入选项A内容"></el-input>
            </div>
            <div class="option-item">
              <span class="option-label">B:</span>
              <el-input v-model="questionForm.optionB" placeholder="请输入选项B内容"></el-input>
            </div>
            <div class="option-item">
              <span class="option-label">C:</span>
              <el-input v-model="questionForm.optionC" placeholder="请输入选项C内容"></el-input>
            </div>
            <div class="option-item">
              <span class="option-label">D:</span>
              <el-input v-model="questionForm.optionD" placeholder="请输入选项D内容"></el-input>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="答案" prop="answer">
          <el-input v-model="questionForm.answer" placeholder="请输入答案"></el-input>
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="questionForm.explanation" type="textarea" :rows="4" placeholder="请输入解析"></el-input>
        </el-form-item>
        <el-form-item label="分值">
          <el-input v-model.number="questionForm.score" type="number" placeholder="请输入分值"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="questionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitQuestionForm">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'Admin',
  data() {
    return {
      activeTab: 'users',
      username: localStorage.getItem('username') || '',
      users: [],
      literatures: [],
      mediaResources: [],
      questions: [],
      posts: [],
      comments: [],
      // 用户编辑对话框
      userDialogVisible: false,
      userForm: {
        id: '',
        username: '',
        password: '',
        email: '',
        nickname: '',
        bio: '',
        avatar: ''
      },
      userFormRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ]
      },
      // 史料编辑对话框
      literatureDialogVisible: false,
      literatureForm: {
        id: '',
        title: '',
        author: '',
        content: '',
        category: '',
        period: '',
        description: ''
      },
      literatureFormRules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' }
        ],
        author: [
          { required: true, message: '请输入作者', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入内容', trigger: 'blur' }
        ]
      },
      // 媒体资源编辑对话框
      mediaDialogVisible: false,
      mediaForm: {
        id: '',
        title: '',
        description: '',
        mediaType: '',
        category: '',
        period: '',
        fileUrl: '',
        coverUrl: '',
        duration: 0,
        file: null,
        cover: null
      },
      mediaFormRules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' }
        ],
        mediaType: [
          { required: true, message: '请选择媒体类型', trigger: 'blur' }
        ]
      },
      // 题目编辑对话框
      questionDialogVisible: false,
      questionForm: {
        id: '',
        content: '',
        questionType: 1,
        options: '',
        optionA: '',
        optionB: '',
        optionC: '',
        optionD: '',
        answer: '',
        explanation: '',
        score: 5,
        questionBankId: 1
      },
      questionFormRules: {
        content: [
          { required: true, message: '请输入题目内容', trigger: 'blur' }
        ],
        answer: [
          { required: true, message: '请输入答案', trigger: 'blur' }
        ]
      },
      // 题库列表
      questionBanks: [],
      // 文件上传列表
      mediaFileList: [],
      coverFileList: []
    }
  },
  mounted() {
    this.loadUsers();
    this.loadLiteratures();
    this.loadMediaResources();
    this.loadQuestions();
    this.loadPosts();
    this.loadComments();
    this.loadQuestionBanks();
  },
  methods: {
    getQuestionTypeLabel(type) {
      const typeMap = {
        1: '单选题',
        2: '多选题',
        3: '判断题'
      };
      return typeMap[type] || type;
    },
    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      return d.toLocaleString();
    },
    async loadUsers() {
      try {
        const response = await this.$axios.get('/api/users');
        this.users = response.data;
      } catch (error) {
        console.error('获取用户列表失败:', error);
        this.$message.error('获取用户列表失败');
      }
    },
    async loadLiteratures() {
      try {
        const response = await this.$axios.get('/api/literature');
        this.literatures = response.data;
      } catch (error) {
        console.error('获取史料列表失败:', error);
        this.$message.error('获取史料列表失败');
      }
    },
    async loadMediaResources() {
      try {
        const response = await this.$axios.get('/api/media');
        this.mediaResources = response.data;
      } catch (error) {
        console.error('获取媒体资源列表失败:', error);
        this.$message.error('获取媒体资源列表失败');
      }
    },
    async loadQuestions() {
      try {
        const response = await this.$axios.get('/api/questions');
        this.questions = response.data;
      } catch (error) {
        console.error('获取题目列表失败:', error);
        this.$message.error('获取题目列表失败');
      }
    },
    async loadPosts() {
      try {
        const response = await this.$axios.get('/api/posts');
        this.posts = response.data;
      } catch (error) {
        console.error('获取帖子列表失败:', error);
        this.$message.error('获取帖子列表失败');
      }
    },
    async loadComments() {
      try {
        const response = await this.$axios.get('/api/comments');
        this.comments = response.data;
      } catch (error) {
        console.error('获取评论列表失败:', error);
        this.$message.error('获取评论列表失败');
      }
    },
    async loadQuestionBanks() {
      try {
        const response = await this.$axios.get('/api/question-banks');
        this.questionBanks = response.data;
      } catch (error) {
        console.error('获取题库列表失败:', error);
        this.$message.error('获取题库列表失败');
      }
    },
    showAddUserDialog() {
      // 重置表单
      this.userForm = {
        id: '',
        username: '',
        password: '',
        email: '',
        nickname: '',
        bio: '',
        avatar: ''
      };
      this.userDialogVisible = true;
    },
    editUser(user) {
      // 填充表单
      this.userForm = {
        id: user.id,
        username: user.username,
        password: '',
        email: user.email,
        nickname: user.nickname || '',
        bio: user.bio || '',
        avatar: user.avatar || ''
      };
      this.userDialogVisible = true;
    },
    async submitUserForm() {
      this.$refs.userFormRef.validate(async (valid) => {
        if (valid) {
          try {
            if (this.userForm.id) {
              // 编辑用户
              await this.$axios.put(`/api/users/${this.userForm.id}`, this.userForm);
              this.$message.success('编辑用户成功');
            } else {
              // 添加用户
              await this.$axios.post('/api/users', this.userForm);
              this.$message.success('添加用户成功');
            }
            this.userDialogVisible = false;
            this.loadUsers();
          } catch (error) {
            console.error('保存用户失败:', error);
            this.$message.error('保存用户失败');
          }
        }
      });
    },
    async deleteUser(userId) {
      try {
        await this.$axios.delete(`/api/users/${userId}`);
        this.$message.success('删除用户成功');
        this.loadUsers();
      } catch (error) {
        console.error('删除用户失败:', error);
        this.$message.error('删除用户失败');
      }
    },
    showAddLiteratureDialog() {
      // 重置表单
      this.literatureForm = {
        id: '',
        title: '',
        author: '',
        content: '',
        category: '',
        period: '',
        description: ''
      };
      this.literatureDialogVisible = true;
    },
    editLiterature(literature) {
      // 填充表单
      this.literatureForm = {
        id: literature.id,
        title: literature.title,
        author: literature.author,
        content: literature.content,
        category: literature.category,
        period: literature.period,
        description: literature.description || ''
      };
      this.literatureDialogVisible = true;
    },
    async submitLiteratureForm() {
      this.$refs.literatureFormRef.validate(async (valid) => {
        if (valid) {
          try {
            if (this.literatureForm.id) {
              // 编辑史料
              await this.$axios.put(`/api/literature/${this.literatureForm.id}`, this.literatureForm);
              this.$message.success('编辑史料成功');
            } else {
              // 添加史料
              await this.$axios.post('/api/literature', this.literatureForm);
              this.$message.success('添加史料成功');
            }
            this.literatureDialogVisible = false;
            this.loadLiteratures();
          } catch (error) {
            console.error('保存史料失败:', error);
            this.$message.error('保存史料失败');
          }
        }
      });
    },
    showAddMediaDialog() {
      // 重置表单
      this.mediaForm = {
        id: '',
        title: '',
        description: '',
        mediaType: '',
        category: '',
        period: '',
        fileUrl: '',
        coverUrl: '',
        duration: 0,
        file: null,
        cover: null
      };
      // 重置文件列表
      this.mediaFileList = [];
      this.coverFileList = [];
      this.mediaDialogVisible = true;
    },
    editMedia(media) {
      // 填充表单
      this.mediaForm = {
        id: media.id,
        title: media.title,
        description: media.description,
        mediaType: media.mediaType,
        category: media.category,
        period: media.period,
        fileUrl: media.fileUrl,
        coverUrl: media.coverUrl,
        duration: media.duration || 0,
        file: null,
        cover: null
      };
      // 重置文件列表
      this.mediaFileList = [];
      this.coverFileList = [];
      this.mediaDialogVisible = true;
    },
    getMediaAccept() {
      if (this.mediaForm.mediaType === 'video') {
        return 'video/*';
      } else if (this.mediaForm.mediaType === 'audio') {
        return 'audio/*';
      }
      return 'video/*,audio/*';
    },
    handleFileChange(file) {
      this.mediaForm.file = file.raw;
      this.mediaFileList = [file];
    },
    handleCoverChange(file) {
      this.mediaForm.cover = file.raw;
      this.coverFileList = [file];
    },
    async submitMediaForm() {
      this.$refs.mediaFormRef.validate(async (valid) => {
        if (valid) {
          try {
            const formData = new FormData();
            
            // 添加表单数据
            formData.append('title', this.mediaForm.title);
            formData.append('description', this.mediaForm.description);
            formData.append('mediaType', this.mediaForm.mediaType);
            formData.append('category', this.mediaForm.category);
            formData.append('period', this.mediaForm.period);
            formData.append('fileUrl', this.mediaForm.fileUrl);
            formData.append('coverUrl', this.mediaForm.coverUrl);
            formData.append('duration', this.mediaForm.duration);
            
            // 添加文件
            if (this.mediaForm.file) {
              formData.append('file', this.mediaForm.file);
            }
            if (this.mediaForm.cover) {
              formData.append('cover', this.mediaForm.cover);
            }
            
            if (this.mediaForm.id) {
              // 编辑媒体资源
              await this.$axios.put(`/api/media/${this.mediaForm.id}`, formData, {
                headers: {
                  'Content-Type': 'multipart/form-data'
                }
              });
              this.$message.success('编辑媒体资源成功');
            } else {
              // 添加媒体资源
              await this.$axios.post('/api/media', formData, {
                headers: {
                  'Content-Type': 'multipart/form-data'
                }
              });
              this.$message.success('添加媒体资源成功');
            }
            this.mediaDialogVisible = false;
            this.loadMediaResources();
            // 重置文件列表
            this.mediaFileList = [];
            this.coverFileList = [];
          } catch (error) {
            console.error('保存媒体资源失败:', error);
            this.$message.error('保存媒体资源失败');
          }
        }
      });
    },
    showAddQuestionDialog() {
      // 重置表单
      this.questionForm = {
        id: '',
        content: '',
        questionType: 1,
        options: '',
        optionA: '',
        optionB: '',
        optionC: '',
        optionD: '',
        answer: '',
        explanation: '',
        score: 5,
        questionBankId: this.questionBanks.length > 0 ? this.questionBanks[0].id : 1
      };
      this.questionDialogVisible = true;
    },
    editQuestion(question) {
      // 填充表单
      let optionA = '';
      let optionB = '';
      let optionC = '';
      let optionD = '';
      
      // 处理选项数据
      if (question.options) {
        try {
          const options = typeof question.options === 'string' ? JSON.parse(question.options) : question.options;
          optionA = options.A || '';
          optionB = options.B || '';
          optionC = options.C || '';
          optionD = options.D || '';
        } catch (e) {
          console.error('解析选项失败:', e);
        }
      }
      
      this.questionForm = {
        id: question.id,
        content: question.content,
        questionType: question.questionType,
        options: '',
        optionA: optionA,
        optionB: optionB,
        optionC: optionC,
        optionD: optionD,
        answer: question.answer,
        explanation: question.explanation,
        score: question.score,
        questionBankId: question.questionBankId || (this.questionBanks.length > 0 ? this.questionBanks[0].id : 1)
      };
      this.questionDialogVisible = true;
    },
    async submitQuestionForm() {
      this.$refs.questionFormRef.validate(async (valid) => {
        if (valid) {
          try {
            // 构建选项对象
            const options = {};
            if (this.questionForm.optionA) options.A = this.questionForm.optionA;
            if (this.questionForm.optionB) options.B = this.questionForm.optionB;
            if (this.questionForm.optionC) options.C = this.questionForm.optionC;
            if (this.questionForm.optionD) options.D = this.questionForm.optionD;
            
            // 创建提交数据
            const submitData = {
              ...this.questionForm,
              options: JSON.stringify(options)
            };
            
            if (submitData.id) {
              // 编辑题目
              await this.$axios.put(`/api/questions/${submitData.id}`, submitData);
              this.$message.success('编辑题目成功');
            } else {
              // 添加题目
              await this.$axios.post('/api/questions', submitData);
              this.$message.success('添加题目成功');
            }
            this.questionDialogVisible = false;
            this.loadQuestions();
          } catch (error) {
            console.error('保存题目失败:', error);
            this.$message.error('保存题目失败');
          }
        }
      });
    },
    async deleteLiterature(literatureId) {
      try {
        await this.$axios.delete(`/api/literature/${literatureId}`);
        this.$message.success('删除史料成功');
        this.loadLiteratures();
      } catch (error) {
        console.error('删除史料失败:', error);
        this.$message.error('删除史料失败');
      }
    },
    async deleteMedia(mediaId) {
      try {
        await this.$axios.delete(`/api/media/${mediaId}`);
        this.$message.success('删除媒体资源成功');
        this.loadMediaResources();
      } catch (error) {
        console.error('删除媒体资源失败:', error);
        this.$message.error('删除媒体资源失败');
      }
    },
    async deleteQuestion(questionId) {
      try {
        await this.$axios.delete(`/api/questions/${questionId}`);
        this.$message.success('删除题目成功');
        this.loadQuestions();
      } catch (error) {
        console.error('删除题目失败:', error);
        this.$message.error('删除题目失败');
      }
    },
    viewPost(postId) {
      this.$router.push(`/forum/${postId}`);
    },
    async deletePost(postId) {
      try {
        await this.$axios.delete(`/api/posts/${postId}`);
        this.$message.success('删除帖子成功');
        this.loadPosts();
      } catch (error) {
        console.error('删除帖子失败:', error);
        this.$message.error('删除帖子失败');
      }
    },
    async deleteComment(commentId) {
      try {
        await this.$axios.delete(`/api/comments/${commentId}`);
        this.$message.success('删除评论成功');
        this.loadComments();
      } catch (error) {
        console.error('删除评论失败:', error);
        this.$message.error('删除评论失败');
      }
    },
    logout() {
      // 跳转到个人中心页面
      this.$router.push('/profile');
    }
  }
}
</script>

<style scoped>
.admin-container {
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

.welcome-text {
  color: #666;
  font-size: 16px;
}

.admin-card {
  margin-bottom: 30px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.tab-content {
  padding: 20px 0;
}

.mt-4 {
  margin-top: 16px;
}

.ml-4 {
  margin-left: 16px;
}

/* 选项输入样式 */
.option-inputs {
  margin-bottom: 16px;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.option-label {
  width: 30px;
  font-weight: bold;
  margin-right: 8px;
  color: #333;
}

.option-item .el-input {
  flex: 1;
}


</style>
