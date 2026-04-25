<template>
  <div class="question-section-container">
    <div class="header">
      <h1>章节练习</h1>
      <p>选择题库和题目数量，开始你的练习</p>
    </div>
    
    <div class="section-form">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="选择题库" prop="bankIds">
          <el-select
            v-model="form.bankIds"
            multiple
            placeholder="请选择题库"
            class="width-full"
          >
            <el-option
              v-for="bank in questionBanks"
              :key="bank.id"
              :label="bank.name"
              :value="bank.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="题目数量" prop="questionCount">
          <el-input-number
            v-model="form.questionCount"
            :min="1"
            :max="50"
            :step="1"
            class="width-full"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="generateQuestions" :loading="loading">
            生成练习
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-if="questions.length > 0" class="questions-container">
      <div class="timer-bar">
        <el-icon><Clock /></el-icon>
        <span class="timer-text">{{ formatTime(elapsedTime) }}</span>
      </div>
      <div class="question-card" v-for="(question, index) in questions" :key="question.id">
        <div class="question-header">
          <span class="question-number">第 {{ index + 1 }} 题</span>
          <span class="question-type">{{ getQuestionTypeLabel(question.questionType) }}</span>
          <span class="question-score">分值: {{ question.score || 0 }}分</span>
          <span v-if="showResult" :class="['question-status', questionResults[question.id] ? 'correct' : 'incorrect']">
            {{ questionResults[question.id] ? '正确' : '错误' }}
          </span>
        </div>
        <div class="question-content">
          {{ question.content }}
        </div>
        <div class="question-options">
          <!-- 单选题 -->
          <el-radio-group v-if="question.questionType === 1" v-model="answers[question.id]">
            <el-radio v-for="(option, key) in sortedOptions(question.options)" :key="key" :label="key" class="option-item">
              {{ key }}. {{ option }}
            </el-radio>
          </el-radio-group>
          <!-- 多选题 -->
          <el-checkbox-group v-else-if="question.questionType === 2" v-model="answers[question.id]">
            <el-checkbox v-for="(option, key) in sortedOptions(question.options)" :key="key" :label="key" class="option-item">
              {{ key }}. {{ option }}
            </el-checkbox>
          </el-checkbox-group>
          <!-- 判断题 -->
          <el-radio-group v-else-if="question.questionType === 3" v-model="answers[question.id]">
            <el-radio label="A">正确</el-radio>
            <el-radio label="B">错误</el-radio>
          </el-radio-group>
        </div>
      </div>
      
      <div class="submit-container">
        <el-button type="primary" @click="submitAnswers" :loading="submitting">
          提交答案
        </el-button>
      </div>
    </div>
    
    <div v-if="showResult" class="result-container">
      <h2>练习结果</h2>
      <div class="result-stats">
        <div class="stat-item">
          <span class="stat-label">总题目数：</span>
          <span class="stat-value">{{ questions.length }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">正确题目数：</span>
          <span class="stat-value correct">{{ correctCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">错误题目数：</span>
          <span class="stat-value incorrect">{{ incorrectCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">正确率：</span>
          <span class="stat-value">{{ accuracy }}%</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">总分：</span>
          <span class="stat-value">{{ totalScore }}分</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">得分：</span>
          <span class="stat-value correct">{{ obtainedScore }}分</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">完成时长：</span>
          <span class="stat-value">{{ formatTime(elapsedTime) }}</span>
        </div>
      </div>
      <el-button type="primary" @click="resetPractice">
        重新练习
      </el-button>
    </div>
  </div>
</template>

<script>
import { Clock } from '@element-plus/icons-vue'

export default {
  name: 'QuestionSection',
  components: {
    Clock
  },
  data() {
    return {
      loading: false,
      submitting: false,
      form: {
        bankIds: [],
        questionCount: 5
      },
      rules: {
        bankIds: [
          { required: true, message: '请选择题库', trigger: 'blur' }
        ],
        questionCount: [
          { required: true, message: '请输入题目数量', trigger: 'blur' }
        ]
      },
      questionBanks: [],
      questions: [],
      answers: {},
      showResult: false,
      correctCount: 0,
      incorrectCount: 0,
      accuracy: 0,
      totalScore: 0,
      obtainedScore: 0,
      questionResults: {},
      timerInterval: null,
      startTime: null,
      elapsedTime: 0
    }
  },
  mounted() {
    this.loadQuestionBanks();
    // 检查URL参数，是否需要自动加载指定题目
    const questionId = this.$route.query.questionId;
    if (questionId) {
      this.loadSingleQuestion(questionId);
    }
  },
  methods: {
    async loadQuestionBanks() {
      try {
        const response = await this.$axios.get('/api/question-banks');
        this.questionBanks = response.data;
      } catch (error) {
        console.error('获取题库失败:', error);
        this.$message.error('获取题库失败');
      }
    },
    async loadSingleQuestion(questionId) {
      try {
        // 调用后端API获取指定ID的题目
        const response = await this.$axios.get(`/api/questions/${questionId}`);
        const question = response.data;
        
        // 重置练习状态
        this.resetPractice();
        
        // 将题目添加到questions数组
        this.questions = [question];
        
        // 初始化answers对象
        if (question.questionType === 2) {
          this.answers[question.id] = [];
        } else {
          this.answers[question.id] = '';
        }
        
        // 显示题目
        this.showResult = false;
      } catch (error) {
        console.error('加载题目失败:', error);
        this.$message.error('加载题目失败');
      }
    },
    async generateQuestions() {
      this.$refs.formRef.validate(async (valid) => {
        if (valid) {
          this.loading = true;
          try {
            // 构建API请求URL
            const bankIds = this.form.bankIds.join(',');
            const response = await this.$axios.get(`/api/questions/random/banks/${bankIds}/${this.form.questionCount}`);
            this.questions = response.data;
            this.answers = {};
            // 初始化answers对象，确保多选题的答案是数组
            this.questions.forEach(question => {
              if (question.questionType === 2) {
                this.answers[question.id] = [];
              } else {
                this.answers[question.id] = '';
              }
            });
            this.showResult = false;
            this.startTimer();
            this.$message.success('题目生成成功');
          } catch (error) {
            console.error('生成题目失败:', error);
            this.$message.error('生成题目失败');
          } finally {
            this.loading = false;
          }
        }
      });
    },
    submitAnswers() {
      this.submitting = true;
      try {
        let correct = 0;
        let total = this.questions.length;
        let totalScore = 0;
        let obtainedScore = 0;
        
        this.questions.forEach(question => {
          const questionScore = question.score || 0;
          totalScore += questionScore;
          
          const userAnswer = this.answers[question.id];
          let isCorrect = false;
          
          if (userAnswer) {
            // 处理判断题
            if (question.questionType === 3) {
              // 前端存储的是A/B，后端存储的是true/false
              const normalizedUserAnswer = userAnswer === 'A' ? 'true' : 'false';
              isCorrect = normalizedUserAnswer === question.answer;
              if (isCorrect) {
                correct++;
                obtainedScore += questionScore;
              }
            } 
            // 处理多选题
            else if (question.questionType === 2) {
              // 确保答案格式一致
              const userAnswerStr = Array.isArray(userAnswer) ? userAnswer.sort().join(',') : userAnswer;
              const correctAnswerStr = Array.isArray(question.answer) ? question.answer.sort().join(',') : question.answer;
              isCorrect = userAnswerStr === correctAnswerStr;
              if (isCorrect) {
                correct++;
                obtainedScore += questionScore;
              }
            }
            // 处理单选题
            else if (question.questionType === 1) {
              isCorrect = userAnswer === question.answer;
              if (isCorrect) {
                correct++;
                obtainedScore += questionScore;
              }
            }
          }
          
          // 存储每道题的对错状态
          this.questionResults[question.id] = isCorrect;
        });
        
        this.correctCount = correct;
        this.incorrectCount = total - correct;
        this.accuracy = Math.round((correct / total) * 100);
        this.totalScore = totalScore;
        this.obtainedScore = obtainedScore;
        this.showResult = true;
        this.stopTimer();
        this.saveStudyRecord(correct, total, totalScore, obtainedScore);
        
        // 将错题添加到错题本
        const userId = localStorage.getItem('userId');
        if (userId) {
          this.questions.forEach(question => {
            const userAnswer = this.answers[question.id];
            let isCorrect = false;
            
            if (userAnswer) {
              if (question.questionType === 3) {
                const normalizedUserAnswer = userAnswer === 'A' ? 'true' : 'false';
                isCorrect = normalizedUserAnswer === question.answer;
              } else if (question.questionType === 2) {
                const userAnswerStr = Array.isArray(userAnswer) ? userAnswer.sort().join(',') : userAnswer;
                const correctAnswerStr = Array.isArray(question.answer) ? question.answer.sort().join(',') : question.answer;
                isCorrect = userAnswerStr === correctAnswerStr;
              } else if (question.questionType === 1) {
                isCorrect = userAnswer === question.answer;
              }
            }
            
            if (!isCorrect) {
              this.addToWrongQuestions(userId, question.id, userAnswer);
            }
          });
        }
      } catch (error) {
        console.error('提交答案失败:', error);
        this.$message.error('提交答案失败');
      } finally {
        this.submitting = false;
      }
    },
    async addToWrongQuestions(userId, questionId, userAnswer) {
      try {
        await this.$axios.post('/api/wrong-questions', {
          userId: parseInt(userId),
          questionId: questionId,
          userAnswer: userAnswer
        });
      } catch (error) {
        console.error('添加错题失败:', error);
      }
    },
    resetPractice() {
      this.stopTimer();
      this.questions = [];
      this.answers = {};
      this.showResult = false;
      this.correctCount = 0;
      this.incorrectCount = 0;
      this.accuracy = 0;
      this.totalScore = 0;
      this.obtainedScore = 0;
      this.questionResults = {};
      this.elapsedTime = 0;
    },
    getQuestionTypeLabel(type) {
      const typeMap = {
        1: '单选题',
        2: '多选题',
        3: '判断题'
      };
      return typeMap[type] || type;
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
    startTimer() {
      this.stopTimer();
      this.startTime = Date.now();
      this.elapsedTime = 0;
      this.timerInterval = setInterval(() => {
        this.elapsedTime = Date.now() - this.startTime;
      }, 1000);
    },
    stopTimer() {
      if (this.timerInterval) {
        clearInterval(this.timerInterval);
        this.timerInterval = null;
      }
    },
    formatTime(milliseconds) {
      const totalSeconds = Math.floor(milliseconds / 1000);
      const minutes = Math.floor(totalSeconds / 60);
      const seconds = totalSeconds % 60;
      return `${minutes}分${seconds}秒`;
    },
    async saveStudyRecord(correctCount, totalCount, totalScore, obtainedScore) {
      try {
        const userId = parseInt(localStorage.getItem('userId')) || 1;
        const durationMinutes = Math.round(this.elapsedTime / 60000);
        const durationSeconds = Math.round(this.elapsedTime / 1000);
        const bankNames = this.questionBanks
          .filter(bank => this.form.bankIds.includes(bank.id))
          .map(bank => bank.name)
          .join('、');

        await this.$axios.post('/api/study-records', {
          userId: userId,
          type: 'section',
          content: `章节练习 - ${bankNames} - 完成${totalCount}题`,
          completedQuestions: totalCount,
          correctCount: correctCount,
          duration: durationSeconds,
          score: obtainedScore,
          totalScore: totalScore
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
.question-section-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 40px;
}

.header h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #303133;
  position: relative;
  padding-left: 16px;
}

.header h1::before {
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

.header p {
  font-size: 16px;
  color: #606266;
}

.section-form {
  background-color: #f9f9f9;
  padding: 30px;
  border-radius: 12px;
  margin-bottom: 40px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  border: none;
}

.width-full {
  width: 100%;
}

.questions-container {
  margin-bottom: 40px;
}

.timer-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  color: #fff;
  border-radius: 12px;
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 600;
}

.timer-text {
  font-variant-numeric: tabular-nums;
}

.question-card {
  background-color: #fff;
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  border: none;
  transition: all 0.3s ease;
}

.question-card:hover {
  box-shadow: 0 4px 18px rgba(30, 60, 114, 0.12);
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eaeaea;
  flex-wrap: wrap;
  gap: 10px;
}

.question-number {
  font-weight: 700;
  font-size: 16px;
  color: #303133;
}

.question-type {
  background: linear-gradient(135deg, #e8eef7, #d4e0f5);
  color: #2a5298;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.question-score {
  background-color: #f6ffed;
  color: #52c41a;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.question-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
}

.question-status.correct {
  background-color: #f6ffed;
  color: #52c41a;
}

.question-status.incorrect {
  background-color: #fff2f0;
  color: #f5222d;
}

.question-content {
  margin-bottom: 20px;
  font-size: 16px;
  line-height: 1.6;
  color: #303133;
}

.question-options {
  margin-bottom: 10px;
}

.question-options div {
  margin-bottom: 10px;
}

.submit-container {
  text-align: center;
  margin-top: 30px;
}

.result-container {
  background-color: #f9f9f9;
  padding: 30px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  border: none;
}

.result-container h2 {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
  color: #303133;
}

.result-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.stat-item {
  margin: 10px;
}

.stat-label {
  font-size: 16px;
  color: #666;
  margin-right: 10px;
}

.stat-value {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.stat-value.correct {
  color: #52c41a;
}

.stat-value.incorrect {
  color: #ff4d4f;
}

@media (max-width: 768px) {
  .question-section-container {
    padding: 10px;
  }
  
  .header h1 {
    font-size: 24px;
  }
  
  .section-form {
    padding: 20px;
  }
  
  .question-card {
    padding: 15px;
  }
  
  .result-stats {
    flex-direction: column;
    align-items: center;
  }
}
</style>