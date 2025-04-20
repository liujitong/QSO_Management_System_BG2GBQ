<template>
  <nav>
    <!-- 插入一张图片 宽度自适应-->
    <img src="../assets/BG2GBQ.png" alt="BG2GBQ" width="100" />
    <!-- 标题文字 -->
    <h1>{{ $t('header.title') }}</h1>
    <!-- 菜单 -->
    <el-menu
      class="el-menu-horizontal"
      mode="horizontal"
      :ellipsis="false"
      style="position: absolute; right: 0; top: 0; border-bottom: none; text-align: center;"
    >
      <!-- 引入LanguageChange组件 -->
      <div style="display: flex; justify-content: right; align-items: center;">
        <LanguageChange />
      </div>
      <el-menu-item index="1">
        <el-icon><User /></el-icon>
        <span @click="navigateBasedOnUserGroup">
          {{ nickname }}
        </span>
      </el-menu-item>
      <el-menu-item index="2" @click="logout" v-if="nickname !== $t('header.user.guest')">
        <el-icon>
          <svg
            t="1741605559130"
            class="icon"
            viewBox="0 0 1024 1024"
            version="1.1"
            xmlns="http://www.w3.org/2000/svg"
            p-id="3666"
            width="200"
            height="200"
          >
            <path
              d="M179.2 819.2h102.4v102.4h614.4V102.4H281.6v102.4H179.2V51.2a51.2 51.2 0 0 1 51.2-51.2h716.8a51.2 51.2 0 0 1 51.2 51.2v921.6a51.2 51.2 0 0 1-51.2 51.2H230.4a51.2 51.2 0 0 1-51.2-51.2v-153.6z m102.4-358.4h358.4v102.4H281.6v153.6l-256-204.8 256-204.8v153.6z"
              fill="#000000"
              p-id="3667"
            ></path>
          </svg>
        </el-icon>
        <span>{{ $t('header.menu.logout') }}</span>
      </el-menu-item>
      <el-menu-item index="2" @click="this.$router.push('/login')" v-if="nickname === $t('header.user.guest')">
        <el-icon>
          <svg
            t="1741605513432"
            class="icon"
            viewBox="0 0 1024 1024"
            version="1.1"
            xmlns="http://www.w3.org/2000/svg"
            p-id="2639"
            width="200"
            height="200"
          >
            <path
              d="M832 896H298.666667a104.533333 104.533333 0 0 1-106.666667-102.4v-101.973333h53.333333v102.826666A52.48 52.48 0 0 0 298.666667 845.653333h533.333333a52.48 52.48 0 0 0 53.333333-51.2V229.546667a52.48 52.48 0 0 0-53.333333-51.2H298.666667a52.48 52.48 0 0 0-53.333334 51.2v102.826666H192V229.546667A104.533333 104.533333 0 0 1 298.666667 128h533.333333A104.533333 104.533333 0 0 1 938.666667 229.546667v564.906666A104.533333 104.533333 0 0 1 832 896zM601.173333 352a25.6 25.6 0 0 1 0-36.693333 27.733333 27.733333 0 0 1 37.546667 0l184.32 177.066666a30.293333 30.293333 0 0 1 0 39.253334L640 708.693333a27.733333 27.733333 0 0 1-37.546667 0 25.173333 25.173333 0 0 1 0-36.266666l139.946667-134.826667H112.213333a25.6 25.6 0 1 1 0-51.2h628.906667z"
              fill="#666666"
              p-id="2640"
            ></path>
          </svg>
        </el-icon>
        <span>{{ $t('header.menu.login') }}</span>
      </el-menu-item>
    </el-menu>
  </nav>
</template>

<script>
import LanguageChange from './LanguageChange.vue';
import { jwtDecode } from 'jwt-decode';

export default {
  name: 'HeaderComponent',
  components: {
    LanguageChange,
  },
  data() {
    return {
      nickname: this.$t('header.user.guest'), // Default to guest
    };
  },
  created() {
    this.parseToken();
  },
  methods: {
    navigateBasedOnUserGroup() {
      if (this.nickname === this.$t('header.user.guest')) {
        this.$router.push('/login');
      } else if (jwtDecode(localStorage.getItem('token')).groupid === '0') {
        this.$router.push('/admin');
      } else {
        this.$router.push('/user');
      }
    },
    parseToken() {
      const token = localStorage.getItem('token');
      if (token) {
        const info = jwtDecode(token);
        this.nickname = info.nickname;
      }
    },
    logout() {
      if (confirm(this.$t('header.tooltip.logoutConfirm'))) {
        localStorage.removeItem('token');
        this.$router.push('/login');
      }
    },
  },
};
</script>