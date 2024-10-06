<template>
  <nav>
    <!-- 插入一张图片 宽度自适应-->
    <img src="./assets/BG2GBQ.png" alt="BG2GBQ" width="100"/>
    <!-- 标题文字 -->
    <h1>BG2GBQ的通联日志管理系统</h1>
  </nav>
  <router-view/>
  <!-- 引入脚 -->
  <FooterView/>
</template>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
}

nav {
  padding: 30px;
}

nav a {
  font-weight: bold;
  color: #2c3e50;
}

nav a.router-link-exact-active {
  color: #42b983;
}
</style>
<script>
  import FooterView from './views/FooterView.vue'
  export default {
    name: 'App',
    components: {
      FooterView
    }
  }
</script>