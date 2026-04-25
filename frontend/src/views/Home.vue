<template>
  <div class="home-container">
    <el-carousel height="400px" indicator-position="outside" class="home-carousel">
      <el-carousel-item>
        <div class="carousel-item">
          <img :src="carousel1"  class="carousel-image" />
          <div class="carousel-text">
            <h2>探索历史文献</h2>
            <p>浏览丰富的历史文献资料，了解中国历史文化的博大精深</p>
          </div>
        </div>
      </el-carousel-item>
      <el-carousel-item>
        <div class="carousel-item">
          <img :src="carousel2" class="carousel-image" />
          <div class="carousel-text">
            <h2>历史文化音视频资源学习</h2>
            <p>通过音视频资源了解历史文化，感受古代文明的魅力与智慧</p>
          </div>
        </div>
      </el-carousel-item>
      <el-carousel-item>
        <div class="carousel-item">
          <img :src="carousel3"  class="carousel-image" />
          <div class="carousel-text">
            <h2>历史文化题库资源</h2>
            <p>通过题库练习巩固历史知识，提升历史文化素养</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="section-title">
      <h2>功能导航</h2>
    </div>

    <el-row :gutter="24" class="content-row">
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover" class="content-card" @click="$router.push('/literature')">
          <div class="card-icon-wrapper literature-icon">
            <el-icon><Document /></el-icon>
          </div>
          <h3>史料阅读</h3>
          <p>浏览丰富的历史文献资料，了解中国历史文化的博大精深</p>
          <el-button type="primary" class="card-btn">进入学习</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover" class="content-card" @click="$router.push('/media')">
          <div class="card-icon-wrapper media-icon">
            <el-icon><VideoPlay /></el-icon>
          </div>
          <h3>音视频资源</h3>
          <p>观看历史纪录片，收听历史讲解，直观感受历史文化</p>
          <el-button type="primary" class="card-btn">进入学习</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card shadow="hover" class="content-card" @click="$router.push('/question-daily')">
          <div class="card-icon-wrapper question-icon">
            <el-icon><EditPen /></el-icon>
          </div>
          <h3>题库练习</h3>
          <p>每日一题，专题测试，巩固历史知识，提升学习效果</p>
          <el-button type="primary" class="card-btn">进入练习</el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="content-row">
      <el-col :xs="24" :sm="12">
        <el-card shadow="hover" class="content-card" @click="$router.push('/forum')">
          <div class="card-icon-wrapper forum-icon">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <h3>讨论区</h3>
          <p>与其他历史爱好者交流学习心得，分享历史知识</p>
          <el-button type="primary" class="card-btn">进入讨论</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card shadow="hover" class="content-card" @click="$router.push('/profile')">
          <div class="card-icon-wrapper profile-icon">
            <el-icon><User /></el-icon>
          </div>
          <h3>个人中心</h3>
          <p>管理个人信息，查看学习记录，整理错题集</p>
          <el-button type="primary" class="card-btn">进入中心</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { Document, VideoPlay, EditPen, ChatDotRound, User } from '@element-plus/icons-vue'
import carousel1 from '../assets/images/carousel1.jpg'
import carousel2 from '../assets/images/carousel2.jpg'
import carousel3 from '../assets/images/carousel3.jpg'

export default {
  name: 'Home',
  components: {
    Document,
    VideoPlay,
    EditPen,
    ChatDotRound,
    User
  },
  data() {
    return {
      carousel1,
      carousel2,
      carousel3
    }
  }
}
</script>

<style scoped>
.home-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.home-carousel {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(30, 60, 114, 0.15);
}

.carousel-item {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  overflow: hidden;
}

.carousel-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 1;
}

.carousel-text {
  position: relative;
  z-index: 2;
  text-align: center;
  color: white;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  background: rgba(0, 0, 0, 0.35);
  padding: 30px 40px;
  border-radius: 12px;
  max-width: 80%;
  backdrop-filter: blur(4px);
}

.carousel-text h2 {
  font-size: 32px;
  margin-bottom: 16px;
  font-weight: 700;
  letter-spacing: 1px;
}

.carousel-text p {
  font-size: 18px;
  color: white;
  margin: 0;
  line-height: 1.6;
}

.section-title {
  margin: 40px 0 24px;
  text-align: center;
}

.section-title h2 {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  position: relative;
  display: inline-block;
  padding-bottom: 10px;
}

.section-title h2::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border-radius: 2px;
}

.content-row {
  margin-bottom: 24px;
}

.content-card {
  text-align: center;
  padding: 30px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  height: 100%;
}

.content-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(30, 60, 114, 0.15);
}

.card-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 16px;
  margin-bottom: 20px;
  font-size: 28px;
  color: white;
  transition: all 0.3s ease;
}

.content-card:hover .card-icon-wrapper {
  transform: scale(1.1);
}

.literature-icon {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
}

.media-icon {
  background: linear-gradient(135deg, #2a5298, #4b6cb7);
}

.question-icon {
  background: linear-gradient(135deg, #4b6cb7, #6b8dd6);
}

.forum-icon {
  background: linear-gradient(135deg, #1e3c72, #4b6cb7);
}

.profile-icon {
  background: linear-gradient(135deg, #2a5298, #6b8dd6);
}

.content-card h3 {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 12px;
}

.content-card p {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 20px;
}

.card-btn {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  border: none;
  border-radius: 8px;
  padding: 10px 28px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.card-btn:hover {
  background: linear-gradient(135deg, #2a5298, #1e3c72);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.3);
  transform: translateY(-1px);
}

@media (max-width: 768px) {
  .carousel-text h2 {
    font-size: 24px;
  }

  .carousel-text p {
    font-size: 14px;
  }

  .carousel-text {
    padding: 20px;
    max-width: 90%;
  }

  .content-card {
    padding: 24px 16px;
    margin-bottom: 12px;
  }

  .section-title h2 {
    font-size: 20px;
  }
}
</style>
