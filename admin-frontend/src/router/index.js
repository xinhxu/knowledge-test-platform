import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: {
          title: '仪表板',
          requiresAuth: true,
        },
      },
      {
        path: '/users',
        name: 'Users',
        component: () => import('@/views/users/UserList.vue'),
        meta: {
          title: '用户管理',
          requiresAuth: true,
        },
      },
      {
        path: '/questions',
        name: 'Questions',
        component: () => import('@/views/questions/QuestionList.vue'),
        meta: {
          title: '题目管理',
          requiresAuth: true,
        },
      },
      {
        path: '/categories',
        name: 'Categories',
        component: () => import('@/views/categories/CategoryList.vue'),
        meta: {
          title: '分类管理',
          requiresAuth: true,
        },
      },
      {
        path: '/tests',
        name: 'Tests',
        component: () => import('@/views/tests/TestList.vue'),
        meta: {
          title: '测试发布',
          requiresAuth: true,
        },
      },
      {
        path: '/tests/form',
        name: 'TestForm',
        component: () => import('@/views/tests/TestForm.vue'),
        meta: {
          title: '测试表单',
          requiresAuth: true,
        },
      },
      {
        path: '/tests/:testId/instances',
        name: 'TestInstances',
        component: () => import('@/views/tests/TestInstanceList.vue'),
        meta: {
          title: '测试实例',
          requiresAuth: true,
        },
      },
      {
        path: '/tests/:testId/publish-links',
        name: 'TestPublishLinkList',
        component: () => import('@/views/tests/TestPublishLinkList.vue'),
        meta: {
          title: '发布链接管理',
          requiresAuth: true,
        },
      },
      {
        path: '/publish-links/:linkId',
        name: 'TestPublishLinkDetail',
        component: () => import('@/views/tests/TestPublishLinkDetail.vue'),
        meta: {
          title: '发布链接详情',
          requiresAuth: true,
        },
      },
      {
        path: '/exams',
        name: 'Exams',
        component: () => import('@/views/exams/ExamList.vue'),
        meta: {
          title: '考试管理',
          requiresAuth: true,
        },
      },
      {
        path: '/statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/Statistics.vue'),
        meta: {
          title: '统计分析',
          requiresAuth: true,
        },
      },
      {
        path: '/results',
        name: 'Results',
        component: () => import('@/views/results/ResultList.vue'),
        meta: {
          title: '结果统计',
          requiresAuth: true,
        },
      },
    ],
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
    },
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/NotFound.vue'),
    meta: {
      title: '404',
    },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    document.title = to.meta.title ? `${to.meta.title} - 管理后台` : '知识付费答题平台 - 管理后台'
    next()
  }
})

export default router