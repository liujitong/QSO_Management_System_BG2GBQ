<template>
  <div class="layout">
    <el-container v-if="userInfo.username !== 'Not Login'">
      <el-aside width="10vw" style="background-color: #F2F3F5;">
        <!-- 添加logo -->
        <div class="logo">
          <img src="../assets/BG2GBQ.png" alt="logo" style="width: 80%;" v-show="!isCollapse"/>
          <img src="../assets/BG2GBQ.png" alt="logo" style="width: 60%;" v-show="isCollapse"/>
        </div>

      <el-menu
        class="el-menu-admin"
        :collapse="isCollapse"
        @open="handleOpen"
        @close="handleClose"
        height="100%"
      >
        <el-menu-item index="1" @click="this.$router.push('/admin')">
          <el-icon><HomeFilled /></el-icon>
          <span>主页</span>
        </el-menu-item>
        <el-menu-item index="2">
          <el-icon><DataBoard /></el-icon>
          <span>看板</span>
        </el-menu-item>
        <el-menu-item index="3" @click="this.$router.push('/admin/station')">
            <el-icon><location /></el-icon>
            <span>台站地址管理</span>
        </el-menu-item>
        <el-sub-menu index="4">
          <template #title>
            <el-icon><notebook /></el-icon>
            <span>日志管理</span>
          </template>
            <el-menu-item index="4-1">
              <el-icon><CirclePlus /></el-icon>
              <span>新增日志</span>
            </el-menu-item>
            <el-menu-item index="4-2">
              <el-icon><Edit /></el-icon>
              <span>修改日志</span>
            </el-menu-item>
            <el-menu-item index="4-3">
              <el-icon><Delete /></el-icon>
              <span>删除日志</span>
            </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5">
          <template #title>
            <el-icon><user /></el-icon>
            <span>用户管理</span>
          </template>
            <el-menu-item index="5-1">
            <el-icon><CirclePlus /></el-icon>
            <span>新增用户</span>
            </el-menu-item>
            <el-menu-item index="5-2">
            <el-icon><Edit /></el-icon>
            <span>修改用户</span>
            </el-menu-item>
            <el-menu-item index="5-3">
            <el-icon><Delete /></el-icon>
            <span>删除用户</span>
            </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="6" @click="this.$router.push('/admin/qslcard')">
          <el-icon><postcard /></el-icon>
          <span>QSL卡片管理</span>
        </el-menu-item>
        <el-menu-item index="7" @click="this.$router.push('/admin/device')">
          <el-icon><tools /></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item index="8" @click="this.$router.push('/admin/freq')">
          <el-icon><svg t="1736265247004" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1537" width="200" height="200"><path d="M507.712 628.48A114.816 114.816 0 0 1 392.64 513.28c0-63.744 51.328-115.072 115.072-115.072 63.808 0 115.136 51.328 115.136 115.072 0 63.808-51.328 115.136-115.136 115.136z m0-136.96a21.248 21.248 0 0 0-21.76 21.824c0 12.48 9.344 21.76 21.76 21.76 12.48 0 21.76-9.28 21.76-21.76a21.248 21.248 0 0 0-21.76-21.76zM803.2 857.088a44.8 44.8 0 0 1-32.64-14.016c-18.624-18.624-18.624-48.192 0-65.28a369.408 369.408 0 0 0 108.928-262.912 369.408 369.408 0 0 0-108.928-262.848c-18.624-18.624-18.624-48.192 0-65.28 18.688-18.688 48.256-18.688 65.344 0C924.608 272.192 972.8 388.864 972.8 513.28a462.4 462.4 0 0 1-136.896 329.728 44.8 44.8 0 0 1-32.64 14.08zM210.624 855.552a44.8 44.8 0 0 1-32.64-14.016A461.056 461.056 0 0 1 42.688 513.344c0-124.416 48.192-241.088 136.832-328.192 18.688-18.624 48.256-18.624 65.344 0a45.12 45.12 0 0 1 0 65.28 369.408 369.408 0 0 0-108.864 262.912c0 99.584 38.848 192.896 108.864 262.848 18.688 18.688 18.688 48.256 0 65.344a48.256 48.256 0 0 1-34.24 14.016z" fill="#172B4D" p-id="1538"></path><path d="M669.44 723.328a44.8 44.8 0 0 1-32.64-14.016c-18.624-18.624-18.624-48.192 0-65.28 34.24-34.24 54.464-80.896 54.464-130.688 0-48.192-18.688-94.848-54.4-129.088-18.688-18.688-18.688-48.192 0-65.28 18.624-18.688 48.192-18.688 65.28 0a272.704 272.704 0 0 1 80.896 195.904c0 74.688-29.568 143.104-80.896 196.032a47.232 47.232 0 0 1-32.64 12.416zM344.384 721.792a44.8 44.8 0 0 1-32.64-14.016c-51.328-52.864-80.896-121.344-80.896-194.432 0-74.624 28.032-143.104 80.896-195.968 18.688-18.688 48.192-18.688 65.28 0 18.688 18.688 18.688 48.192 0 65.28a183.936 183.936 0 0 0-54.4 129.152c0 48.192 18.688 94.848 52.864 129.088 18.688 18.688 18.688 48.192 0 65.28-7.744 12.48-18.624 15.616-31.104 15.616z" fill="#172B4D" p-id="1539"></path></svg></el-icon>
          <span>频率管理</span>
        </el-menu-item>
        <el-menu-item index="9">
          <el-icon><Stamp /></el-icon>
          <span>卡片交换管理</span>
        </el-menu-item>

      </el-menu>
      </el-aside>
      <el-container>
        <!-- header头部菜单 -->
        <el-header class="header">
          <el-menu
          class="el-menu-horizontal"
          mode="horizontal"
          :ellipsis="false"
          >
          <!-- 引入LanguageChange组件 -->
          <div style="display: flex; justify-content: center; align-items: center;">
            <LanguageChange />
          </div>  
          <el-menu-item index="1">
            <el-icon><User /></el-icon>
            <span>{{ userInfo.nickname }}</span>
          </el-menu-item>
          <el-menu-item index="2" @click="logout">
            <el-icon><Logout /></el-icon>
            <span>退出登录</span>
          </el-menu-item>
          </el-menu>
        </el-header>
      
        <!-- 内容区域，根据/admin/路由渲染不同的组件 -->
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>

</template>

<script>
import { jwtDecode } from "jwt-decode";
import LanguageChange from '@/components/LanguageChange.vue';
export default {
  
  name: "AdminView",
  components: {
    LanguageChange
  },
  methods: {
    logout() {
      //删除token
      localStorage.removeItem("token");
      //跳转到登录页面
      this.$router.push("/login");
    },
    handleOpen(){
      console.log('handleOpen')
    },
    handleClose(){
      console.log('handleClose')
    }
  },
  //在mounted中获取用户信息
  mounted() {
    //解析token
    var token = localStorage.getItem("token");
    var info 
    if (token) {
      info = jwtDecode(token);
      this.userInfo.username = info.username;
      this.userInfo.nickname = info.nickname;
      this.userInfo.email = info.email;
      this.userInfo.group = info.group;
      if(info.group==='1')
      {
        this.$message({
          message: "请以管理员身份登录",
          type: "warning",
        });
        this.$router.push('/user');
      }
    } else {
      this.$message({
        message: "请先登录",
        type: "warning",
      });
      this.$router.push("/login");
    }
    //如果JWT过期则跳转到登录页面
    if (info.exp < Date.now() / 1000) {
      this.$router.push("/login");
    }
  },

  data() {
    return {
      isCollapse: false,
      //用户信息
      userInfo: {
        username:'Not Login',
        nickname:'Not Login',
        email:'Not Login',
        group:'Not Login',
      },
    }
  },
};
</script>

<style>
.layout {
  /* 背景色 */
  background-color: #f0f2f5;
  padding: 0 0 0 0;
  margin: 0;
  height: 100vh;
  width: 100vw;

}
.el-aside {
  /* 高度按照屏幕高度 */
  height: 100vh;
  /* 宽度 */
  width: 20vw;
}
.el-header {
  /* 宽度按照屏幕宽度-侧边栏宽度 */
  width: 80vw;
  padding: 0 0px;
}
/* 侧边栏默认底色 */
.el-menu-admin {
  --el-menu-bg-color: #F2F3F5;
  --el-menu-text-color: #606266;
  --el-menu-active-color: #409EFF;
}
.el-menu--horizontal {
  --el-menu-bg-color: #F2F3F5;
  --el-menu-text-color: #606266;
  --el-menu-active-color: #409EFF;
}
/* 将el-menu-horizontal的内容放在右侧 */
.el-menu-horizontal{
  float: right ;
  margin-right : 2vw;
}


</style>