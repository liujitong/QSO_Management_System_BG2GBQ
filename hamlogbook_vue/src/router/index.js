import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/about',
    name: 'about',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: () => import(/* webpackChunkName: "about" */ '../views/AboutView.vue')
  },
  {
    path:'/sign/:id',
    name:'Sign',
    component: () => import(/* webpackChunkName: "sign" */ '../components/SignCom.vue'),
    //设置标题
    meta:{
      title:'签收系统'
    }
  },
  {
    path:'/confirm/:id',
    name:'Confirm',
    component: () => import(/* webpackChunkName: "sign" */ '../components/ConfirmCom.vue'),
    //设置标题
    meta:{
      title:'确认系统'
    }
  },
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

export default router
