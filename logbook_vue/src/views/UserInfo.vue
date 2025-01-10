<template>
  <el-card class="box-card">
    <template #header>
      <div class="clearfix">
        <h1>{{ $t('userInfo.title') }}</h1>
      </div>
    </template>
    <el-descriptions :border="true" size="large">
      <el-descriptions-item :label="$t('userInfo.userId')">{{ userInfo.userid }}</el-descriptions-item>
      <el-descriptions-item :label="$t('userInfo.nickname')">{{ userInfo.nickname }}</el-descriptions-item>
      <el-descriptions-item :label="$t('userInfo.username')">{{ userInfo.username }}</el-descriptions-item>
      <el-descriptions-item :label="$t('userInfo.email')">{{ userInfo.email }}</el-descriptions-item>
      <el-descriptions-item :label="$t('userInfo.group')">
      <el-tag v-if="userInfo.groupid === '0'" type="success">{{ $t('userInfo.admin') }}</el-tag>
      <el-tag v-else-if="userInfo.groupid === '1'" type="info">{{ $t('userInfo.normalUser') }}</el-tag>
      <el-tag v-else type="warning">{{ $t('userInfo.unknown') }}</el-tag>
      </el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script>
import { jwtDecode } from 'jwt-decode';

export default {
  data() {
    return {
      userInfo: {
        userid: 'Not Login',
        username: 'Not Login',
        nickname: 'Not Login',
        email: 'Not Login',
        groupid: 'Not Login'
      }
    };
  },
  created() {
    this.fetchUserInfo();
  },
  methods: {
    fetchUserInfo() {
      const token = localStorage.getItem('token');
      if(token){
        this.userInfo = jwtDecode(token);
      }else{
        this.$message({
          message: this.$t('userInfo.loginFirst'),
          type: 'warning'
        });
      }
    }
  }
};
</script>

<style scoped>
/* ... existing code ... */
.el-card__body {
  padding: 20px;
}
</style>
