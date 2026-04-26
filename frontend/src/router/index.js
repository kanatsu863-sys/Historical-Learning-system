import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/literature',
    name: 'Literature',
    component: () => import('../views/Literature.vue')
  },
  {
    path: '/literature/:id',
    name: 'LiteratureDetail',
    component: () => import('../views/LiteratureDetail.vue')
  },
  {
    path: '/media',
    name: 'Media',
    component: () => import('../views/Media.vue')
  },
  {
    path: '/media/:id',
    name: 'MediaDetail',
    component: () => import('../views/MediaDetail.vue')
  },
  {
    path: '/question-daily',
    name: 'QuestionDaily',
    component: () => import('../views/QuestionDaily.vue')
  },
  {
    path: '/question-section',
    name: 'QuestionSection',
    component: () => import('../views/QuestionSection.vue')
  },
  {
    path: '/wrong-questions',
    name: 'WrongQuestions',
    component: () => import('../views/WrongQuestions.vue')
  },
  {
    path: '/forum',
    name: 'Forum',
    component: () => import('../views/Forum.vue')
  },
  {
    path: '/forum/:id',
    name: 'PostDetail',
    component: () => import('../views/PostDetail.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: () => import('../views/UserProfile.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/Admin.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const whiteList = ['/login', '/register'];
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true';
  
  if (!whiteList.includes(to.path) && !isLoggedIn) {
    next('/login');
  } else if (whiteList.includes(to.path) && isLoggedIn) {
    next('/');
  } else {
    next();
  }
});

export default router
