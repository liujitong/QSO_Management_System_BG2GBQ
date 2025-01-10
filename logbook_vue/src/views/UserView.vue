<template>
  <div class="layout">
    <el-container v-if="userInfo.username !== 'Not Login'">
      <el-aside width="30vw" style="background-color: #F2F3F5;">
        <!-- 添加logo -->
        <div class="logo">
          <img src="../assets/BG2GBQ.png" alt="logo" style="width: 80%;" v-show="!isCollapse"/>
          <img src="../assets/BG2GBQ.png" alt="logo" style="width: 60%;" v-show="isCollapse"/>
        </div>

        <el-menu
          class="el-menu-user"
          :collapse="isCollapse"
          @open="handleOpen"
          @close="handleClose"
          height="100% "
        >
          <el-menu-item index="1" @click="this.$router.push('/user')">
            <el-icon><HomeFilled /></el-icon>
            <span>{{ $t('user.home') }}</span>
          </el-menu-item>
          <el-menu-item index="2">
            <el-icon><DataBoard /></el-icon>
            <span>{{ $t('user.dashboard') }}</span>
          </el-menu-item>
          <el-sub-menu index="3">
            <template #title>
              <el-icon><user /></el-icon>
              <span>{{ $t('user.infoMaintenance') }}</span>
            </template>
            <el-menu-item index="3-1" @click="this.$router.push('/user/userInfo')">
              <el-icon><Edit /></el-icon>
              <span>{{ $t('user.editInfo') }}</span>
            </el-menu-item>
            <el-menu-item index="3-2" @click="this.$router.push('/user/userAddr')">
              <el-icon><location /></el-icon>
              <span>{{ $t('user.addressMaintenance') }}</span>
            </el-menu-item>
            <el-menu-item index="3-3" @click="this.$router.push('/user/callsignLink')">
              <el-icon><svg t="1736343198467" class="icon" viewBox="0 0 1102 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="10864" width="200" height="200"><path d="M966.701718 0H136.152347A136.302737 136.302737 0 0 0 0 136.152347V887.797523a136.302737 136.302737 0 0 0 136.152347 136.152347h830.549371A136.302737 136.302737 0 0 0 1102.854066 887.847653V136.152347A136.302737 136.302737 0 0 0 966.701718 0z m58.551525 887.847653a58.601655 58.601655 0 0 1-58.551525 58.551525H136.152347a58.601655 58.601655 0 0 1-58.551525-58.551525V136.152347a58.601655 58.601655 0 0 1 58.551525-58.551525h830.549371a58.601655 58.601655 0 0 1 58.551525 58.551525z" fill="#004098" p-id="10865"></path><path d="M463.900524 433.772556H244.582954a86.975082 86.975082 0 0 0-86.874823 86.874822v219.31757a86.975082 86.975082 0 0 0 86.874823 86.874823h219.31757a86.975082 86.975082 0 0 0 86.874822-86.874823v-219.31757a86.975082 86.975082 0 0 0-86.874822-86.874822z m9.22387 306.192392a9.274 9.274 0 0 1-9.22387 9.223871H244.582954a9.274 9.274 0 0 1-9.22387-9.223871v-219.31757a9.274 9.274 0 0 1 9.22387-9.22387h219.31757a9.274 9.274 0 0 1 9.22387 9.22387z m433.772556-542.804719H197.160229a38.800411 38.800411 0 1 0 0 77.650952h709.786851a38.800411 38.800411 0 1 0 0-77.650952z m0 236.612327h-236.612327a38.800411 38.800411 0 0 0 0 77.650952h236.612327a38.800411 38.800411 0 1 0 0-77.650952z m0 235.359083h-236.612327a38.800411 38.800411 0 0 0 0 77.650953h236.612327a38.800411 38.800411 0 1 0 0-77.650953z" fill="#004098" p-id="10866"></path></svg></el-icon>
              <span>{{ $t('user.callsignManagement') }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item index="4" @click="this.$router.push('/user/qslCardChange')">
            <el-icon><Stamp /></el-icon>
            <span>{{ $t('user.cardExchange') }}</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <!-- header头部菜单 -->
        <el-header class="header">
          <!-- 引入LanguageChange组件 -->

          <el-menu
            class="el-menu-horizontal"
            mode="horizontal"
            :ellipsis="false"
          >
          <div style="display: flex; justify-content: center; align-items: center;">
              <LanguageChange />
            </div>  
            <el-menu-item index="1" @click="this.$router.push('/user/userInfo')">
              <el-icon><User /></el-icon>
              <span>{{ userInfo.nickname }}</span>
            </el-menu-item>
            <el-menu-item index="2" @click="logout">
              <el-icon><Logout /></el-icon>
              <span>{{ $t('user.logout') }}</span>
            </el-menu-item>
          </el-menu>
        </el-header>
      
        <!-- 内容区域，根据/user/路由渲染不同的组件 -->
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
  name: "UserView",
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
      this.userInfo.groupid = info.groupid;
      if(info.groupid !== '1') {
        this.$message({
          message: "请以用户身份登录",
          type: "warning",
        });
        this.$router.push('/admin');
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
        groupid:'Not Login',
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
.el-menu-user {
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