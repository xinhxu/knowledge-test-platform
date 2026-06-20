import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/link/demo'
  },
  {
    path: '/test-intro',
    redirect: '/link/demo'
  },
  {
    path: '/link/:linkCode',
    name: 'LinkIntro',
    component: () => import('../views/TestIntro.vue')
  },
  {
    path: '/link/:linkCode/test/:instanceId',
    name: 'TestQuestion',
    component: () => import('../views/TestQuestion.vue')
  },
  {
    path: '/link/:linkCode/result/:instanceId',
    name: 'TestResult',
    component: () => import('../views/TestResult.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router