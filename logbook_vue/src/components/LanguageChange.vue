<template>
  <div>
    <el-dropdown split-button type="primary" @command="changeLanguage">
      {{ displayLanguage }}
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="zhCn">中文</el-dropdown-item>
          <el-dropdown-item command="en">English</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>

<script>



export default {
  data() {
    return {
      currentLanguage: this.getInitialLanguage()
    }
  },
  computed: {
    displayLanguage() {
      return this.currentLanguage === 'zhCn' ? '中文' : 'English';
    }
  },
  methods: {
    getInitialLanguage() {
      //读取用户的语言设置
      if(this.$i18n.locale){
        return this.$i18n.locale;
      }
      // 如果没有设置语言，则根据浏览器语言设置来决定
      const browserLanguage = navigator.language || navigator.userLanguage;
      if (browserLanguage.startsWith('zh')) {
        return 'zhCn';
      }
      return 'en';
    },
    changeLanguage(lang) {
      this.$i18n.locale = lang;
      this.currentLanguage = lang;
      // 保存用户的语言设置
      localStorage.setItem('lang', lang);
    }
  }
}
</script>
