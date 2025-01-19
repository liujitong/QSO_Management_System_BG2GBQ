
<template>
  <div class="card">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>你账号下绑定的呼号</span>
        </div>
      </template>
      <p v-for="callsign in callsigns" :key="callsign" class="text item">{{ callsign }}</p>
      <template #footer>
        <el-button type="primary" @click="handleCreate">呼号绑定申请</el-button>
      </template>
    </el-card>
  </div>
  <!-- 呼号绑定申请，用一个card里面套个table，表示正在申请的呼号绑定 -->
  <el-card class="box-card" style=" margin-top: 20px;">
    <template #header>
      <div class="card-header">
        <span>正在申请的呼号绑定(仅显示最近10条记录，如果需要更多记录请向网站管理员反应)</span>
      </div>
    </template>
    <el-table :data="callsignApplys" style="width: 100%">
      <el-table-column prop="callsign" label="呼号"></el-table-column>
      <el-table-column  label="最新处理时间" min-width="100">
        <template v-slot="scope">
          {{ new Date(scope.row.time).toLocaleDateString() }}
        </template>
      </el-table-column>
      <el-table-column label="申请状态" min-width="100">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status === '0'" type="info">未审核</el-tag>
          <el-tag v-if="scope.row.status === '1'" type="success">已通过</el-tag>
          <el-tag v-if="scope.row.status === '2'" type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <span>网站管理员邮箱：<a href="mailto:bg2gbq@mlxkj.xyz">bg2gbq@mlxkj.xyz</a></span>
    </template>
  </el-card>
  <!-- 绑定申请对话框只有一个callsign输入框就行 -->
  <el-dialog title="呼号绑定申请" v-model="createDialogVisible">
    <el-form>
      <el-form-item label="呼号" class="mb-3">
        <el-input v-model="callsign" placeholder="请输入呼号"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateConfirm">确认</el-button>
      </div>
    </template>
  </el-dialog>
</template>


<script>
import { jwtDecode } from "jwt-decode";
export default {
  data() {
    return {
      userid: "",
      callsigns:[],
      callsignApplys: [],//正在申请的呼号
      callsign: "", // 呼号
      createDialogVisible: false,
    };
  },methods: {
    handleCreate() {
      this.createDialogVisible = true;
      //
    },
    handleCreateConfirm() {
      //两次确认
      if (!this.callsign) {
        this.$message({
          message: '请输入呼号',
          type: 'warning'
        });
        return;
      }
      //提交呼号绑定申请
      this.$axios.post('/api/callsignapply/add', {
        callsign: this.callsign,
        userid: this.userid,
      }, {
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        if(response.data.code !== '200'){
          this.$message({
            message: response.data.msg,
            type: 'error'
          });
          return;
        }
        this.$message({
          message: '呼号绑定申请成功',
          type: 'success'
        });
        this.createDialogVisible = false;
        this.fetchCallsignApply();

      }).catch(error => {
        console.error("There was an error creating the callsign apply:", error);
        this.$message({
          message: '呼号绑定申请失败',
          type: 'error'
        });
      });
    },

    fetchCallsigns() {
      //获取用户绑定的呼号
      this.$axios.get('/api/callsignlink/getByUserid', {
        params: {
          userId: this.userid,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        // 遍历返回值的数据
        this.callsigns = res.data.data.map((item) => {
          return item.callsign;
        });
      });
    },
    fetchCallsignApply() {
      //我们就用getList来获取数据
      this.callsignApplyLoading = true;
      this.$axios.get('/api/callsignapply/getList', {
        params: {
          page: 1,
          pageSize: 10,
          userId: this.userid,
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.callsignApplyLoading = false;
        this.callsignApplys = response.data.data.records.map((item) => {
          return {
            callsign: item.callsign,
            status: item.applyStatus,
            time: item.updateTime,
          };
        });
      }).catch(error => {
        console.error("There was an error fetching the callsign apply:", error);
        this.callsignApplyLoading = false;
      });
    },
  },
  mounted() {
    //获取userid
    const token = localStorage.getItem('token');
    if(token){
      const info = jwtDecode(token);
      this.userid = info.userid;
    }
    this.fetchCallsigns();
    this.fetchCallsignApply();
  },
};
</script>

<style scoped>

.mb-3 {
  margin-bottom: 1rem;
}
</style>
