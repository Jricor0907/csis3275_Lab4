import { createRouter, createWebHistory } from 'vue-router'
import StudentLogin from '../components/StudentLogin.vue'
import HelloWorld from '../components/HelloWorld.vue'
import FacultyView from '../views/FacultyView.vue'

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
  },
  {
    path: '/faculty',
    name: 'Faculty',
    component: FacultyView
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router