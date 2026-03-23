import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/funtctionOne',
    name: 'FuntctionOne',
    component: () => import('../components/FuntctionOne.vue')
  },
  {
    path: '/funtctionTwo',
    name: 'FuntctionTwo',
    component: () => import('../components/FuntctionTwo.vue')
  },
  {
    path: '/funtctionThree',
    name: 'FuntctionThree',
    component: () => import('../components/FuntctionThree.vue')
  },
  {
    path: '/funtctionFour',
    name: 'FuntctionFour',
    component: () => import('../components/FuntctionFour.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
