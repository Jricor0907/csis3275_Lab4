
import { createRouter, createWebHistory } from 'vue-router'
import StudentLogin from '../components/StudentLogin.vue'
import HelloWorld from '../components/HelloWorld.vue'

const routes = [
  {
    path: '/',
    alias: '/Login',
    name: 'Login',
    component: StudentLogin
  },
  {
    path: '/helloworld',
    alias: '/hello-world',
    name: 'hello-world',
    component: HelloWorld
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
