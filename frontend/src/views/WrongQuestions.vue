<template>
  <div class="wrong-questions-container">
    <div class="page-header">
      <h1>错题集</h1>
      <div class="header-actions">
        <el-select v-model="filterType" placeholder="筛选类型" style="width: 150px;">
          <el-option label="全部" value=""></el-option>
          <el-option label="单选题" value="single"></el-option>
          <el-option label="多选题" value="multiple"></el-option>
          <el-option label="判断题" value="truefalse"></el-option>
        </el-select>
        <el-button type="danger" @click="clearAllWrongQuestions">清空错题集</el-button>
      </div>
    </div>
    
    <el-card shadow="hover" class="wrong-question-card" v-for="(item, index) in filteredWrongQuestions" :key="item.id">
      <div class="wrong-question-header">
        <h3>第 {{ index + 1 }} 题</h3>
        <span class="question-type" v-if="item.question">{{ getQuestionTypeLabel(item.question.questionType) }}</span>
        <span class="add-time">{{ item.addedTime }}</span>
      </div>
      
      <div class="wrong-question-content" v-if="item.question">
        <p class="question-text">{{ item.question.content }}</p>
        
        <div class="options" v-if="item.question.questionType === 1 || item.question.questionType === 2">
          <div v-for="(value, key) in sortedOptions(item.question.options)" :key="key" class="option-item">
            <span class="option-key">{{ key }}.</span>
            <span class="option-text">{{ value }}</span>
            <el-icon v-if="item.userAnswer && item.userAnswer.includes(key)" class="selected-icon"><Check /></el-icon>
            <el-icon v-if="item.question.answer && item.question.answer.includes(key)" class="correct-icon"><CircleCheck /></el-icon>
          </div>
        </div>
        
        <div class="options" v-else-if="item.question.questionType === 3">
          <div class="option-item">
            <span class="option-text">正确</span>
            <el-icon v-if="item.userAnswer === '正确' || item.userAnswer === 'true'" class="selected-icon"><Check /></el-icon>
            <el-icon v-if="item.question.answer === '正确' || item.question.answer === 'true'" class="correct-icon"><CircleCheck /></el-icon>
          </div>
          <div class="option-item">
            <span class="option-text">错误</span>
            <el-icon v-if="item.userAnswer === '错误' || item.userAnswer === 'false'" class="selected-icon"><Check /></el-icon>
            <el-icon v-if="item.question.answer === '错误' || item.question.answer === 'false'" class="correct-icon"><CircleCheck /></el-icon>
          </div>
        </div>
      </div>
      
      <div class="wrong-question-footer" v-if="item.question">
        <div class="answer-info">
          <span class="your-answer">你的答案：{{ formatAnswer(item.userAnswer, item.question) }}</span>
          <span class="correct-answer">正确答案：{{ formatAnswer(item.question.answer, item.question) }}</span>
        </div>
        <div class="explanation">
          <h4>解析：</h4>
          <p>{{ item.question.explanation }}</p>
        </div>
        <div class="footer-actions">
          <el-button type="success" size="small" @click="reviewQuestion(item.question.id)">再次练习</el-button>
          <el-button type="danger" size="small" @click="removeWrongQuestion(item.id)">移除错题</el-button>
        </div>
      </div>
    </el-card>
    
    <div v-if="filteredWrongQuestions.length === 0" class="empty-state">
      <el-empty description="暂无错题"></el-empty>
    </div>
    
    <div class="pagination" v-if="filteredWrongQuestions.length > 0">
      <el-pagination
        layout="prev, pager, next"
        :total="filteredWrongQuestions.length"
        :page-size="pageSize"
        @current-change="handleCurrentChange">
      </el-pagination>
    </div>
  </div>
</template>

<script>
import { Check, CircleCheck } from '@element-plus/icons-vue'

export default {
  name: 'WrongQuestions',
  components: {
    Check,
    CircleCheck
  },
  data() {
    return {
      wrongQuestions: [],
      filterType: '',
      total: 0,
      pageSize: 10,
      currentPage: 1,
      loading: false,
      userId: localStorage.getItem('userId') || 1
    }
  },
  computed: {
    filteredWrongQuestions() {
      if (!this.filterType) {
        return this.wrongQuestions;
      }
      
      // 根据筛选类型过滤错题
      const typeMap = {
        'single': 1,   // 单选题
        'multiple': 2, // 多选题
        'truefalse': 3 // 判断题
      };
      
      const questionType = typeMap[this.filterType];
      return this.wrongQuestions.filter(item => item.question && item.question.questionType === questionType);
    }
  },
  mounted() {
    this.getWrongQuestions();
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
    getDifficultyLabel(difficulty) {
      const difficultyMap = {
        'easy': '简单',
        'medium': '中等',
        'hard': '困难'
      };
      return difficultyMap[difficulty] || difficulty;
    },
    sortedOptions(options) {
      const optionsObj = typeof options === 'string' ? JSON.parse(options) : options;
      const keys = Object.keys(optionsObj).sort();
      const sorted = {};
      keys.forEach(key => {
        sorted[key] = optionsObj[key];
      });
      return sorted;
    },
    formatAnswer(answer, question) {
      if (!answer) return answer;
      if (question.questionType === 3) {
        if (answer === 'true' || answer === 'A') return '正确';
        if (answer === 'false' || answer === 'B') return '错误';
        return answer;
      }
      const optionsObj = typeof question.options === 'string' ? JSON.parse(question.options) : question.options;
      if (optionsObj && optionsObj[answer]) {
        return `${answer}. ${optionsObj[answer]}`;
      }
      return answer;
    },
    async getWrongQuestions() {
      this.loading = true;
      try {
        // 从后端API获取用户错题集
        const response = await this.$axios.get(`/api/wrong-questions/user/${this.userId}`);
        this.wrongQuestions = response.data;
        this.total = this.wrongQuestions.length;
      } catch (error) {
        console.error('获取错题集失败:', error);
        this.$message.error('获取错题集失败');
      } finally {
        this.loading = false;
      }
    },
    reviewQuestion(questionId) {
      // 跳转到章节练习页面，并传递题目ID
      this.$router.push({
        path: '/question-section',
        query: { questionId: questionId }
      });
    },
    async removeWrongQuestion(id) {
      this.$confirm('确定要移除这道错题吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 调用后端API删除错题
          await this.$axios.delete(`/api/wrong-questions/${id}`);
          // 更新本地数据
          const index = this.wrongQuestions.findIndex(item => item.id === id);
          if (index > -1) {
            this.wrongQuestions.splice(index, 1);
            this.total--;
          }
          this.$message.success('移除成功');
        } catch (error) {
          console.error('移除错题失败:', error);
          this.$message.error('移除错题失败');
        }
      }).catch(() => {
        this.$message.info('已取消移除');
      });
    },
    async clearAllWrongQuestions() {
      this.$confirm('确定要清空所有错题吗？此操作不可恢复！', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        try {
          // 调用后端API清空错题集（这里假设后端有对应的API，实际项目中可能需要遍历删除）
          await this.$axios.delete(`/api/wrong-questions/user/${this.userId}`);
          // 更新本地数据
          this.wrongQuestions = [];
          this.total = 0;
          this.$message.success('清空成功');
        } catch (error) {
          console.error('清空错题集失败:', error);
          this.$message.error('清空错题集失败');
        }
      }).catch(() => {
        this.$message.info('已取消清空');
      });
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      // 分页逻辑
    }
  }
}
</script>

<style scoped>
.wrong-questions-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 15px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 15px;
}

.wrong-question-card {
  margin-bottom: 30px;
}

.wrong-question-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.wrong-question-header h3 {
  margin: 0;
  color: #303133;
  font-weight: 600;
}

.question-type {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.add-time {
  color: #909399;
  font-size: 14px;
  margin-left: auto;
}

.wrong-question-content {
  margin-bottom: 20px;
}

.question-text {
  font-size: 16px;
  color: #303133;
  margin-bottom: 20px;
  line-height: 1.6;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  position: relative;
  transition: all 0.3s;
}

.option-item:hover {
  background-color: #f5f7fa;
}

.option-key {
  font-weight: 600;
  margin-right: 10px;
  color: #303133;
}

.option-text {
  flex: 1;
  color: #606266;
}

.selected-icon {
  color: #f56c6c;
  margin-left: 10px;
}

.correct-icon {
  color: #52c41a;
  margin-left: 10px;
}

.wrong-question-footer {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.answer-info {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
}

.your-answer {
  color: #f56c6c;
}

.correct-answer {
  color: #52c41a;
}

.explanation {
  margin-bottom: 20px;
}

.explanation h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.explanation p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}

.footer-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.empty-state {
  text-align: center;
  margin: 50px 0;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>