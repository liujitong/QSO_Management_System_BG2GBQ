import { createRouter, createWebHistory } from 'vue-router'


import RegisterView from '../views/RegisterView.vue'

const routes = [
  {
    path: '/register',
    name: 'RegisterView',
    component: RegisterView
  },
  {
    path:'/login',
    name:'LoginView',
    component: () => import('../views/LoginView.vue')
  },
  {
    path:'/admin',
    name:'AdminView',
    component: () => import('../views/AdminView.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path:'/admin/',
        name:'AdminHome',
        component:() => import('../views/admin/AdminHomeView.vue')
      },
      {
        path:'/admin/station',
        name:'StationManageView',
        component:() => import('../views/admin/StationManageView.vue')
      },
      {
        path:'/admin/qslcard',
        name:'QslCardManageView',
        component:() => import('../views/admin/QslCardManageView.vue')
      },
      {
        path:'/admin/device',
        name:'DeviceManageView',
        component:() => import('../views/admin/DeviceManageView.vue')
      },
      {
        path:'/admin/freq',
        name:'FreqManageView',
        component:() => import('../views/admin/FreqManageView.vue')
      }
    ]

  },
]



const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})
router.beforeEach((to, from, next) => {
  // 如果路由配置中有 requiresAuth 字段，且为 true，则需要登录
  
  if (to.matched.some(record => record.meta.requiresAuth)) {
    const token = localStorage.getItem('token');
    if (!token) {
      next({ path: '/login' });
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router
