<template>
  <div class="question-daily-container">
    <div class="page-header">
      <h1>每日练习</h1>
      <div class="header-info">
        <span class="date">{{ currentDate }}</span>
        <span class="question-count">已完成 {{ completedCount }} / {{ totalCount }} 题</span>
      </div>
    </div>
    
    <el-card shadow="hover" class="question-card">
      <template #header>
        <div class="question-header">
          <h2>第 {{ currentQuestionIndex + 1 }} 题</h2>
          <span class="question-type" v-if="currentQuestion">{{ getQuestionTypeLabel(currentQuestion.questionType) }}</span>
        </div>
      </template>
      
      <div class="question-content" v-if="currentQuestion">
        <p class="question-text">{{ currentQuestion.content }}</p>
        
        <div class="options" v-if="currentQuestion.questionType === 1 || currentQuestion.questionType === 2">
          <el-radio-group v-model="selectedOptions" v-if="currentQuestion.questionType === 1">
            <el-radio v-for="(option, key) in sortedOptions(currentQuestion.options)" :key="key" :label="key" class="option-item">
              {{ key }}. {{ option }}
            </el-radio>
          </el-radio-group>
          
          <el-checkbox-group v-model="selectedOptions" v-else-if="currentQuestion.questionType === 2">
            <el-checkbox v-for="(option, key) in sortedOptions(currentQuestion.options)" :key="key" :label="key" class="option-item">
              {{ key }}. {{ option }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
        
        <div class="options" v-else-if="currentQuestion.questionType === 3">
          <el-radio-group v-model="selectedOptions">
            <el-radio label="正确" class="option-item">正确</el-radio>
            <el-radio label="错误" class="option-item">错误</el-radio>
          </el-radio-group>
        </div>
      </div>
      <div class="question-content" v-else>
        <p class="loading-text">加载题目中...</p>
      </div>
      
      <div class="question-footer">
        <el-button @click="handlePrevious" :disabled="currentQuestionIndex === 0">上一题</el-button>
        <el-button @click="handleSubmit" type="primary">提交答案</el-button>
        <el-button @click="handleNext" :disabled="currentQuestionIndex === questions.length - 1">下一题</el-button>
      </div>
      
      <div class="answer-result" v-if="showResult && currentQuestion">
        <el-alert
          :title="isCorrect ? '回答正确！' : '回答错误！'"
          :type="isCorrect ? 'success' : 'error'"
          show-icon>
          <template #default>
            <div v-if="!isCorrect">
              <p>正确答案：{{ currentQuestion.answer }}</p>
              <p>解析：{{ currentQuestion.explanation }}</p>
            </div>
            <p v-else>{{ currentQuestion.explanation }}</p>
          </template>
        </el-alert>
      </div>
    </el-card>
    
    <div class="progress-section">
      <h3>学习进度</h3>
      <el-progress :percentage="progress" :stroke-width="20"></el-progress>
      <div class="progress-buttons">
        <el-button type="success" @click="handleFinish">完成练习</el-button>
        <el-button @click="handleReset">重新开始</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'QuestionDaily',
  data() {
    return {
      currentDate: new Date().toLocaleDateString(),
      questions: [],
      currentQuestionIndex: 0,
      selectedOptions: '',
      showResult: false,
      isCorrect: false,
      completedCount: 0,
      totalCount: 3,
      loading: false,
      correctCount: 0
    }
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentQuestionIndex];
    },
    progress() {
      return Math.round((this.completedCount / this.totalCount) * 100);
    }
  },
  mounted() {
    // 检查今天是否已经完成练习
    this.checkTodayCompletion();
    this.getQuestionList();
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
    sortedOptions(optionsJson) {
      const options = JSON.parse(optionsJson);
      // 按照A、B、C、D的顺序排序
      const keys = Object.keys(options).sort();
      const sorted = {};
      keys.forEach(key => {
        sorted[key] = options[key];
      });
      return sorted;
    },
    async getQuestionList() {
      this.loading = true;
      try {
        // 从后端API获取每日一题的题目列表（这里使用随机题目API，从所有题库中获取3道题）
        const response = await this.$axios.get('/api/questions/random/all/3');
        this.questions = response.data;
        // 为每个题目添加completed属性
        this.questions.forEach(question => {
          question.completed = false;
          console.log('Question options:', question.options);
          console.log('Parsed options:', JSON.parse(question.options));
        });
        this.totalCount = this.questions.length;
        // 初始化selectedOptions
        this.initSelectedOptions();
        
        // 获取题目列表后，再次检查今天是否已完成
        this.checkTodayCompletion();
      } catch (error) {
        console.error('获取题目列表失败:', error);
        this.$message.error('获取题目列表失败');
      } finally {
        this.loading = false;
      }
    },
    handlePrevious() {
      if (this.currentQuestionIndex > 0) {
        this.currentQuestionIndex--;
        // 根据题目类型初始化selectedOptions
        this.initSelectedOptions();
        this.showResult = false;
      }
    },
    handleNext() {
      if (this.currentQuestionIndex < this.questions.length - 1) {
        this.currentQuestionIndex++;
        // 根据题目类型初始化selectedOptions
        this.initSelectedOptions();
        this.showResult = false;
      }
    },
    initSelectedOptions() {
      if (this.currentQuestion && this.currentQuestion.questionType === 2) {
        this.selectedOptions = [];
      } else {
        this.selectedOptions = '';
      }
    },
    handleSubmit() {
      if (!this.selectedOptions) {
        this.$message.warning('请选择答案');
        return;
      }
      
      // 检查答案是否正确
      if (this.currentQuestion.questionType === 2) {
        // 多选题需要排序后比较
        const selected = Array.isArray(this.selectedOptions) ? this.selectedOptions.sort().join(',') : this.selectedOptions;
        // 确保答案格式一致，去除空格
        const normalizedSelected = selected.replace(/\s/g, '');
        const normalizedAnswer = this.currentQuestion.answer.replace(/\s/g, '');
        this.isCorrect = normalizedSelected === normalizedAnswer;
      } else if (this.currentQuestion.questionType === 3) {
        // 判断题需要特殊处理
        const normalizedSelected = this.selectedOptions === '正确' ? 'true' : 'false';
        this.isCorrect = normalizedSelected === this.currentQuestion.answer;
      } else {
        // 单选题直接比较
        this.isCorrect = this.selectedOptions === this.currentQuestion.answer;
      }
      
      // 打印调试信息
      console.log('Selected:', this.selectedOptions);
      console.log('Answer:', this.currentQuestion.answer);
      console.log('Is correct:', this.isCorrect);
      
      this.showResult = true;
      
      if (this.isCorrect) {
        this.$message.success('回答正确！');
        this.correctCount++;
      } else {
        this.$message.error('回答错误！');
        // 添加错题到错题本
        this.addToWrongQuestions();
      }
      
      // 更新完成计数
      if (!this.questions[this.currentQuestionIndex].completed) {
        this.questions[this.currentQuestionIndex].completed = true;
        this.completedCount++;
      }
    },
    handleFinish() {
      this.markTodayAsCompleted();
      this.saveStudyRecord();
      this.$message.success('恭喜完成今日练习！');
    },
    handleReset() {
      this.currentQuestionIndex = 0;
      this.showResult = false;
      this.isCorrect = false;
      this.completedCount = 0;
      this.correctCount = 0;
      this.getQuestionList();
    },
    async addToWrongQuestions() {
      try {
        // 假设当前用户ID为1，实际项目中应该从登录状态中获取
        const userId = localStorage.getItem('userId') || 1;
        const questionId = this.currentQuestion.id;
        const userAnswer = this.selectedOptions;
        
        // 调用后端API添加错题
        await this.$axios.post('/api/wrong-questions', {
          userId: userId,
          questionId: questionId,
          userAnswer: userAnswer
        });
        console.log('错题添加成功');
      } catch (error) {
        console.error('添加错题失败:', error);
        this.$message.error('添加错题失败');
      }
    },
    checkTodayCompletion() {
      // 获取今天的日期字符串
      const today = new Date().toLocaleDateString();
      // 从localStorage获取已完成日期
      const completedDate = localStorage.getItem('dailyPracticeCompletedDate');
      
      // 如果已完成日期是今天，则显示100%进度
      if (completedDate === today) {
        this.completedCount = this.totalCount;
        this.progress = 100;
      }
    },
    markTodayAsCompleted() {
      const today = new Date().toLocaleDateString();
      localStorage.setItem('dailyPracticeCompletedDate', today);
    },
    async saveStudyRecord() {
      try {
        const userId = parseInt(localStorage.getItem('userId')) || 1;
        const completedQuestions = this.completedCount;
        const correctRate = completedQuestions > 0
          ? Math.round((this.correctCount / completedQuestions) * 10000) / 100
          : 0;

        await this.$axios.post('/api/study-records', {
          userId: userId,
          type: 'daily',
          content: `每日练习 - 完成${completedQuestions}题`,
          completedQuestions: completedQuestions,
          correctCount: this.correctCount,
          duration: null,
          score: null,
          totalScore: null
        });
        console.log('学习记录保存成功');
      } catch (error) {
        console.error('保存学习记录失败:', error);
      }
    }
  }
}
</script>

<style scoped>
.question-daily-container {
  max-width: 1000px;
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

.header-info {
  display: flex;
  gap: 20px;
  color: #666;
}

.question-card {
  margin-bottom: 30px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-header h2 {
  margin: 0;
  color: #303133;
  font-weight: 700;
}

.question-type {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.question-content {
  margin: 30px 0;
}

.question-text {
  font-size: 18px;
  color: #303133;
  margin-bottom: 30px;
  line-height: 1.6;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.option-item {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s;
}

.option-item:hover {
  background-color: #f5f7fa;
  border-color: #2a5298;
}

.option-letter {
  font-weight: bold;
  margin-right: 10px;
  min-width: 30px;
  display: inline-block;
}

.question-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
}

.answer-result {
  margin-top: 30px;
}

.progress-section {
  text-align: center;
  margin-top: 50px;
}

.progress-section h3 {
  margin: 0 0 20px 0;
  color: #303133;
  font-weight: 600;
}

.progress-buttons {
  margin-top: 30px;
  display: flex;
  justify-content: center;
  gap: 20px;
}
</style>