import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/functionOne',
    name: 'FunctionOne',
    component: () => import('../components/FuntctionOne.vue')
  },
  {
    path: '/functionTwo',
    name: 'FunctionTwo',
    component: () => import('../components/FuntctionTwo.vue')
  },
  {
    path: '/functionThree',
    name: 'FunctionThree',
    component: () => import('../components/FuntctionThree.vue')
  },
  {
    path: '/functionFour',
    name: 'FunctionFour',
    component: () => import('../components/FuntctionFour.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
