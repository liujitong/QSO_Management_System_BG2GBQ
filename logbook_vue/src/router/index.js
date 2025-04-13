import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path:'/',
    name:'Main',
    component: () => import(/* webpackChunkName: "main" */ '../views/MainView.vue'),
    //设置标题
    meta:{
      title:'首页'
    }
  },
  {
    path:'/sign/:id',
    name:'Sign',
    component: () => import(/* webpackChunkName: "sign" */ '../views/visitor/SignView.vue'),
    //设置标题
    meta:{
      title:'签收系统'
    }
  },
  {
    path:'/confirm/:id',
    name:'Confirm',
    component: () => import(/* webpackChunkName: "sign" */ '../views/visitor/ConfirmView.vue'),
    //设置标题
    meta:{
      title:'确认系统'
    }
  },
  {
    path: '/register',
    name: 'RegisterView',
    component: () => import('../views/RegisterView.vue')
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
        path:'/admin/userInfo',
        name:'Userinfo',
        component: () => import('../views/UserInfo.vue')
      },
      {
        path:'/admin/freq',
        name:'FreqManageView',
        component:() => import('../views/admin/FreqManageView.vue')
      },
      {
        path:'/admin/userAddr',
        name:'UserAddrManageView',
        component:() => import('../views/admin/UserAddrManageView.vue')
      },
      {
        path:'/admin/userInfoManagement',
        name:'UserInfoManageView',
        component:() => import('../views/admin/UserInfoManageView.vue')
      },
      {
        path:'/admin/callsignLink',
        name:'CallsignLinkManageView',
        component:() => import('../views/admin/UserCallsignLinkManageView.vue')
      },
      {
        path:'/admin/qslcardChange',
        name:'CardChangeAdminView.vue',
        component:() => import('../views/admin/CardChangeAdminView.vue')
      },
      {
        path:'/admin/logAdmin',
        name:'LogAdmin',
        component:() => import('../views/admin/LogAdmin.vue')
      },
      {
        path:'/admin/AddLogbyADIF',
        name:'AddLogbyADIF',
        component:() => import('../views/admin/AddLogbyADIF.vue')
      },
      {
        path:'/admin/qslCardRecv',
        name:'qslCardRecv',
        component:() => import('../views/admin/QslCardRecvView.vue')
      },
      {
        path:'/admin/qslCardSend',
        name:'qslCardSend',
        component:() => import('../views/admin/QslCardSendView.vue')
      },
      {
        path:'/admin/PrintCard',
        name:'PrintCard',
        component:() => import('../views/admin/PrintCard.vue')
      },
      {
      path:'/admin/ExportData',
      name:'ExportData',
      component:() => import('../views/admin/ExportData.vue')
      },
    ]
  },
  {
    path:'/user',
    name:'UserView',
    component:() => import('../views/UserView.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path:'/user/',
        name:'UserHome',
        component:() => import('../views/user/UserHomeView.vue')
      },
      {
        path:'/user/userInfo',
        name:'UserInfo',
        component: () => import('../views/UserInfo.vue')
      },
      {
        path:'/user/userAddr',
        name:'UserAddrView',
        component:() => import('../views/user/UserAddr.vue')
      },
      {
        path:'/user/callsignLink',
        name:'UserCallsignLinkView',
        component:() => import('../views/user/UserCallsignLink.vue')
      },
      {
        path:'/user/qslCardChange',
        name:'CardChangeView',
        component:() => import('../views/user/UserCardExchangeView.vue')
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
