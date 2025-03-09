<template>
  <div class="layout">
    <el-container v-if="userInfo.username !== 'Not Login'">
      <el-aside width="30vw" style="background-color: #F2F3F5;" coll>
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
        height="100vh"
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
            <el-menu-item index="4-1" @click="this.$router.push('/admin/logAdmin')">
              <el-icon><notebook/></el-icon>
              <span>通联日志管理</span>
            </el-menu-item>
            <el-menu-item index="4-2" @click="this.$router.push('/admin/AddLogbyADIF')">
              <el-icon><notebook/></el-icon>
              <span>批量添加日志（ADIF）</span>
            </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5">
          <template #title>
            <el-icon><user /></el-icon>
            <span>用户管理</span>
          </template>
            <el-menu-item index="5-1" @click="this.$router.push('/admin/userInfoManagement')">
            <el-icon><svg t="1736342892262" class="icon" viewBox="0 0 1303 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="6288" width="200" height="200"><path d="M1153.285902 0H151.418467A159.354467 159.354467 0 0 0 0.179274 165.994236v692.011528a158.616715 158.616715 0 0 0 151.239193 165.994236h1001.867435a158.616715 158.616715 0 0 0 147.550432-165.994236V165.994236a159.354467 159.354467 0 0 0-147.550432-165.994236zM465.700888 168.945245a147.550432 147.550432 0 1 1-147.550433 147.550432 147.550432 147.550432 0 0 1 147.550433-147.550432z m264.115273 628.564841H201.585614A60.495677 60.495677 0 0 1 147.729706 714.144092a368.876081 368.876081 0 0 1 329.775216-191.07781 339.365994 339.365994 0 0 1 307.642651 186.651297 61.233429 61.233429 0 0 1-55.331412 87.792507z m410.927954-90.743515h-139.435158a42.789625 42.789625 0 0 1-46.478386-37.625361 42.051873 42.051873 0 0 1 46.478386-36.887608h139.435158a42.051873 42.051873 0 0 1 46.478386 36.887608 42.789625 42.789625 0 0 1-46.478386 37.625361z m23.608069-186.651297H885.481867a42.051873 42.051873 0 0 1-46.478386-36.887608A42.789625 42.789625 0 0 1 885.481867 442.651297h279.60807a43.527378 43.527378 0 0 1 46.478386 37.62536 42.789625 42.789625 0 0 1-47.216139 39.838617z m0-185.913545H885.481867a42.789625 42.789625 0 0 1-47.216138-39.100864 42.789625 42.789625 0 0 1 46.478386-36.887609h279.608069a43.527378 43.527378 0 0 1 46.478387 36.887609 43.527378 43.527378 0 0 1-46.478387 39.100864z" fill="#CCCCCC" p-id="6289"></path></svg></el-icon>
            <span>用户信息管理</span>
            </el-menu-item>
            <el-menu-item index="5-2" @click="this.$router.push('/admin/userAddr')">
            <el-icon><svg t="1736342857921" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="4261" width="200" height="200"><path d="M465.851311 557.869214c-11.609733 0-20.317033 0-28.443846 0-124.224145 0-247.867803 0-372.091947 0-8.126813 0-16.253626 0-23.799953-0.580487-20.317033-2.321947-33.087739-13.93168-38.892606-33.087739-5.804867-18.575573 1.160973-34.248713 14.512166-47.019419 5.804867-5.22438 13.351193-8.7073 20.317033-12.19022C340.466193 313.484331 642.899741 161.977314 945.913777 10.470296c17.995086-9.287787 35.990173-15.67314 55.726719-4.643893 23.219466 13.351193 28.443846 39.473093 13.93168 68.497426-54.565746 109.131492-109.131492 217.682497-163.697237 326.813988-97.521758 195.043517-195.043517 390.087034-292.565275 585.130551-15.092653 30.185306-32.507253 41.214553-56.887692 35.990173-24.960926-5.804867-36.570659-24.38044-36.570659-59.209639 0-125.385118 0-250.770236 0-376.155354C465.851311 578.766734 465.851311 570.059434 465.851311 557.869214z" p-id="4262"></path></svg></el-icon>
            <span>用户地址管理</span>
            </el-menu-item>
            <el-menu-item index="5-3" @click="this.$router.push('/admin/callsignLink')">
            <el-icon><svg t="1736343198467" class="icon" viewBox="0 0 1102 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="10864" width="200" height="200"><path d="M966.701718 0H136.152347A136.302737 136.302737 0 0 0 0 136.152347V887.797523a136.302737 136.302737 0 0 0 136.152347 136.152347h830.549371A136.302737 136.302737 0 0 0 1102.854066 887.847653V136.152347A136.302737 136.302737 0 0 0 966.701718 0z m58.551525 887.847653a58.601655 58.601655 0 0 1-58.551525 58.551525H136.152347a58.601655 58.601655 0 0 1-58.551525-58.551525V136.152347a58.601655 58.601655 0 0 1 58.551525-58.551525h830.549371a58.601655 58.601655 0 0 1 58.551525 58.551525z" fill="#004098" p-id="10865"></path><path d="M463.900524 433.772556H244.582954a86.975082 86.975082 0 0 0-86.874823 86.874822v219.31757a86.975082 86.975082 0 0 0 86.874823 86.874823h219.31757a86.975082 86.975082 0 0 0 86.874822-86.874823v-219.31757a86.975082 86.975082 0 0 0-86.874822-86.874822z m9.22387 306.192392a9.274 9.274 0 0 1-9.22387 9.223871H244.582954a9.274 9.274 0 0 1-9.22387-9.223871v-219.31757a9.274 9.274 0 0 1 9.22387-9.22387h219.31757a9.274 9.274 0 0 1 9.22387 9.22387z m433.772556-542.804719H197.160229a38.800411 38.800411 0 1 0 0 77.650952h709.786851a38.800411 38.800411 0 1 0 0-77.650952z m0 236.612327h-236.612327a38.800411 38.800411 0 0 0 0 77.650952h236.612327a38.800411 38.800411 0 1 0 0-77.650952z m0 235.359083h-236.612327a38.800411 38.800411 0 0 0 0 77.650953h236.612327a38.800411 38.800411 0 1 0 0-77.650953z" fill="#004098" p-id="10866"></path></svg></el-icon>
            <span>呼号绑定管理</span>
            </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="6" @click="this.$router.push('/admin/qslcard')">
          <el-icon><postcard /></el-icon>
          <span>QSL卡片管理</span>
        </el-menu-item>
        <el-menu-item index="7" @click="this.$router.push('/admin/device')">
          <el-icon><svg t="1736343156867" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="8160" width="200" height="200"><path d="M829.725939 382.322444H194.833299a23.23776 23.23776 0 0 0-23.480352 23.03475v144.817211a23.097312 23.097312 0 0 0 23.480352 23.287556h634.89264c13.101245 0 22.926221-10.125024 22.926222-23.287556V405.357194a22.775559 22.775559 0 0 0-22.926222-23.03475zM350.955298 527.138379H217.482455v-98.468094h133.472843v98.468094z m455.568631 0H427.925911v-98.468094h378.598018v98.468094zM955.289007 291.548347l-1.636858-1.922861c-35.220529-35.112001-82.992001-56.77802-135.666386-56.77802h-19.927018l-1.638134-1.11337-165.392844-96.270721a38.263143 38.263143 0 0 0-34.413591-1.620259L401.190995 20.571802a22.931328 22.931328 0 1 0-22.397626 40.02002l194.894586 113.023614c1.65984 11.795079 8.188119 22.756407 18.567225 28.78035l52.402427 30.45168H206.273427a192.397165 192.397165 0 0 0-133.451138 54.018855l-1.9152 2.759165c-34.942186 34.27442-56.230273 82.268056-56.230273 135.476143v389.443158a191.84431 191.84431 0 0 0 54.06482 133.273663l2.17056 2.20248a188.725088 188.725088 0 0 0 135.361231 56.498401h611.71489c52.679492 0 100.445858-21.388954 135.666386-56.498401a192.541443 192.541443 0 0 0 55.676142-135.476143V425.101629a192.007741 192.007741 0 0 0-54.039284-133.553282z m-22.926221 522.99644a113.063195 113.063195 0 0 1-33.579841 80.900603 112.613762 112.613762 0 0 1-80.794628 34.021613h-611.71489a113.727131 113.727131 0 0 1-81.048711-34.016506l-1.636858-1.366176a115.755967 115.755967 0 0 1-31.920001-79.534427V425.101629a115.491669 115.491669 0 0 1 33.556859-81.180222l1.361068-1.644518a115.061387 115.061387 0 0 1 79.687643-32.097476h611.71489a112.375 112.375 0 0 1 80.794628 33.741994l1.9152 1.367453a115.750859 115.750859 0 0 1 31.664641 79.812769v389.443158z m-121.204073-165.118332a139.650002 139.650002 0 0 0-197.085574-1.366176l-1.612598 1.366176a141.184716 141.184716 0 0 0 0 199.946883 139.220997 139.220997 0 0 0 198.698172 0h0.554132a141.586908 141.586908 0 0 0 40.939316-99.557205 144.094543 144.094543 0 0 0-40.939316-100.392232h-0.554132z m-32.474131 167.295276c-16.652026 17.567491-40.660973 27.996394-66.887723 27.996394a91.572097 91.572097 0 0 1-66.585121-27.996394 94.158894 94.158894 0 0 1-28.115136-66.904321 96.215819 96.215819 0 0 1 28.115136-67.990878l1.108262-0.860563a93.505173 93.505173 0 0 1 65.476859-26.575316 94.570024 94.570024 0 0 1 66.887723 27.43971 97.15299 97.15299 0 0 1 27.83424 67.990878 95.066699 95.066699 0 0 1-27.83424 66.904321z" fill="#3B3F51" p-id="8161"></path></svg></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item index="8" @click="this.$router.push('/admin/freq')">
          <el-icon><svg t="1736265247004" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1537" width="200" height="200"><path d="M507.712 628.48A114.816 114.816 0 0 1 392.64 513.28c0-63.744 51.328-115.072 115.072-115.072 63.808 0 115.136 51.328 115.136 115.072 0 63.808-51.328 115.136-115.136 115.136z m0-136.96a21.248 21.248 0 0 0-21.76 21.824c0 12.48 9.344 21.76 21.76 21.76 12.48 0 21.76-9.28 21.76-21.76a21.248 21.248 0 0 0-21.76-21.76zM803.2 857.088a44.8 44.8 0 0 1-32.64-14.016c-18.624-18.624-18.624-48.192 0-65.28a369.408 369.408 0 0 0 108.928-262.912 369.408 369.408 0 0 0-108.928-262.848c-18.624-18.624-18.624-48.192 0-65.28 18.688-18.688 48.256-18.688 65.344 0C924.608 272.192 972.8 388.864 972.8 513.28a462.4 462.4 0 0 1-136.896 329.728 44.8 44.8 0 0 1-32.64 14.08zM210.624 855.552a44.8 44.8 0 0 1-32.64-14.016A461.056 461.056 0 0 1 42.688 513.344c0-124.416 48.192-241.088 136.832-328.192 18.688-18.624 48.256-18.624 65.344 0a45.12 45.12 0 0 1 0 65.28 369.408 369.408 0 0 0-108.864 262.912c0 99.584 38.848 192.896 108.864 262.848 18.688 18.688 18.688 48.256 0 65.344a48.256 48.256 0 0 1-34.24 14.016z" fill="#172B4D" p-id="1538"></path><path d="M669.44 723.328a44.8 44.8 0 0 1-32.64-14.016c-18.624-18.624-18.624-48.192 0-65.28 34.24-34.24 54.464-80.896 54.464-130.688 0-48.192-18.688-94.848-54.4-129.088-18.688-18.688-18.688-48.192 0-65.28 18.624-18.688 48.192-18.688 65.28 0a272.704 272.704 0 0 1 80.896 195.904c0 74.688-29.568 143.104-80.896 196.032a47.232 47.232 0 0 1-32.64 12.416zM344.384 721.792a44.8 44.8 0 0 1-32.64-14.016c-51.328-52.864-80.896-121.344-80.896-194.432 0-74.624 28.032-143.104 80.896-195.968 18.688-18.688 48.192-18.688 65.28 0 18.688 18.688 18.688 48.192 0 65.28a183.936 183.936 0 0 0-54.4 129.152c0 48.192 18.688 94.848 52.864 129.088 18.688 18.688 18.688 48.192 0 65.28-7.744 12.48-18.624 15.616-31.104 15.616z" fill="#172B4D" p-id="1539"></path></svg></el-icon>
          <span>频率管理</span>
        </el-menu-item>
        <el-menu-item index="9" @click="this.$router.push('/admin/qslcardChange')">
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
          <el-menu-item index="1" @click="this.$router.push('/admin/userInfo')">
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
      this.userInfo.groupid = info.groupid;
      if(info.groupid==='1')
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
        groupid:'Not Login',
      },
    }
  },
};
</script>

<style>
.layout {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.el-container {
  flex: 1;
  min-height: 0; /* 修复flex容器溢出问题 */
}

.el-aside {
  background: #f2f3f5;
  display: flex;
  flex-direction: column;
  width: 20vw !important; /* 使用视口单位 */
  min-width: 200px; /* 最小宽度 */
  max-width: 300px; /* 最大宽度 */
  transition: width 0.3s;
}

.el-aside.coll {
  width: 8vw !important;
  min-width: 80px;
}

.el-menu-admin {
  flex: 1;
  overflow-y: auto;
  border-right: none;
}

.el-header {
  height: 60px;
  padding: 0;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
}

.el-main {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background: #f0f2f5;
}

/* 响应式调整 */
@media (max-width: 992px) {
  .el-aside {
    width: 25vw !important;
    min-width: 180px;
  }
}

@media (max-width: 768px) {
  .el-aside {
    width: 60px !important;
    min-width: 60px;
  }
  
  .logo img {
    width: 40px !important;
    transition: all 0.3s;
  }
}

.logo {
  padding: 15px;
  text-align: center;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  flex-shrink: 0; /* 防止logo区域被压缩 */
}

.el-menu-horizontal {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-right: 20px;
}
</style>