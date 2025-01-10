<template>
  <div class="callsign-manage">
    <h1>呼号绑定管理</h1>
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchCallsign" placeholder="搜索呼号" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="searchUserid" placeholder="搜索用户 ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button type="primary" @click="handleCreate"><el-icon><CirclePlus /></el-icon>新增呼号</el-button>
      <!-- 呼号申请审批 -->
      <el-button type="primary" @click="handleApply"><el-icon><Checked /></el-icon>呼号申请审批</el-button>
    </div>

    <el-table
      :data="callsignLinks"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="callsign" label="呼号" min-width="120"></el-table-column>
      <el-table-column prop="userid" label="用户 ID" min-width="100"></el-table-column>
      <el-table-column prop="username" label="用户名" min-width="100"></el-table-column>
      <el-table-column prop="nickname" label="用户昵称" min-width="100"></el-table-column>
      <el-table-column label="操作" min-width="200">
        <template v-slot="scope">
          <el-button type="primary" @click="handleEdit(scope.row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="danger" @click="handleDelete(scope.row)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[5, 10, 15]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>
    <!-- 编辑呼号窗口 -->
    <el-dialog
      v-model="dialogVisible"
      title="编辑呼号"
      width="500"
      :before-close="handleClose"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="呼号">
          <el-input v-model="form.callsign"></el-input>
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="form.userid" placeholder="请选择用户">
            <el-option
              v-for="user in users"
              :key="user.userid"
              :label="`${user.userid} ${user.nickname}`"
              :value="user.userid"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirm">确认</el-button>
        </div>
      </template>
    </el-dialog>
    <!-- 新增呼号窗口 -->
    <el-dialog
      v-model="createDialogVisible"
      title="新增呼号"
      width="500"
      :before-close="handleClose"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="呼号">
          <el-input v-model="form.callsign"></el-input>
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="form.userid" placeholder="请选择用户">
            <el-option
              v-for="user in users"
              :key="user.userid"
              :label="`${user.userid} ${user.nickname}`"
              :value="user.userid"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="createDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCreateConfirm">确认</el-button>
        </div>
      </template>
    </el-dialog>
    <!-- 呼号申请审批窗口 -->
     <!-- 在这里请求后端callsignApply getList 获取所有待审核的呼号申请，字段有callsign和userid和update_time和apply_status(0未审核，1已通过，2已拒绝)，操作按钮有两个，同意或者拒绝-->
      <el-dialog
      v-model="applyDialogVisible"
      title="呼号申请审批"
      width="720"
      :before-close="handleClose"
    >
    <!-- 筛选条件 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="ApplysearchCallsign" placeholder="搜索呼号" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="ApplysearchUserid" placeholder="搜索用户 ID" style="width: 200px; margin-right: 10px;"></el-input>
      <!-- 搜索状态 -->
      <el-select v-model="ApplysearchStatus" placeholder="搜索状态" style="width: 200px; margin-right: 10px;">
        <el-option label="未审核" value="0"></el-option>
        <el-option label="已通过" value="1"></el-option>
        <el-option label="已拒绝" value="2"></el-option>
      </el-select>
      <el-button type="primary" @click="handleApplySearch">搜索</el-button>
    </div>
      <el-table
      :data="callsignApply"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <!-- 申请id -->
       <el-table-column prop="applyid" label="申请 ID" min-width="80"></el-table-column>
      <el-table-column prop="callsign" label="呼号" min-width="120"></el-table-column>
      <el-table-column prop="userid" label="用户 ID" min-width="100"></el-table-column>
      <el-table-column prop="updateTime" label="最新处理时间" min-width="100">
        <template v-slot="scope">
          {{ new Date(scope.row.updateTime).toLocaleDateString() }}
        </template>
      </el-table-column>
      <el-table-column label="申请状态" min-width="100">
        <template v-slot="scope">
          <el-tag v-if="scope.row.applyStatus === '0'" type="info">未审核</el-tag>
          <el-tag v-if="scope.row.applyStatus === '1'" type="success">已通过</el-tag>
          <el-tag v-if="scope.row.applyStatus === '2'" type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="200">
        <template v-slot="scope">
          <el-button type="primary" @click="handleAgree(scope.row)" v-if="scope.row.applyStatus === '0'">
            <el-icon><Edit /></el-icon>
            同意
          </el-button>
          <el-button type="danger" @click="handleRefuse(scope.row)" v-if="scope.row.applyStatus === '0'">
            <el-icon><Delete /></el-icon>
            拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 为callsignApply引入分页 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="callsignApplycurrentPage"
      :page-sizes="[5, 10, 15]"
      :page-size="callsignApplypageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>
    </el-dialog>
  </div>
</template>

<script>



export default {
  data() {
    return {
      callsignLinks: [],
      callsignApply: [],
      callsignApplyLoading: true,
      callsignApplycurrentPage: 1,
      callsignApplypageSize: 5,
      users: [],
      loading: true,
      dialogVisible: false,
      createDialogVisible: false,
      applyDialogVisible: false,
      form: {
        callsign: '',
        userid: ''
      },
      searchCallsign: '',
      searchUserid: '',
      ApplysearchCallsign: '',
      ApplysearchUserid: '',
      ApplysearchStatus: '',
      currentPage: 1,
      pageSize: 5,
      total: 0
    };
  },
  methods: {
    handleAgree(row){
      //同意申请状态为1
      this.$axios.post('/api/callsignapply/update', null, {
        params: {
          applyid: row.applyid,
          apply_status: 1
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        if (response.data.code === '200') {
          this.$message({
            message: "操作成功",
            type: "success"
          });
          this.fetchCallsignApply();
        }
      }).catch(error => {
        console.error("There was an error updating the callsign apply:", error);
      });
    },
    handleRefuse(row){
      //拒绝申请状态为2
      this.$axios.post('/api/callsignapply/update', null, {
        params: {
          applyid: row.applyid,
          apply_status: 2
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        if (response.data.code === '200') {
          this.$message({
            message: "操作成功",
            type: "success"
          });
          this.fetchCallsignApply(); 
        }
      })
    },
    fetchCallsignLinks() {
      this.loading = true;
      this.$axios.get('/api/callsignlink/getList', {
        params: {
          page: this.currentPage,
          pageSize: this.pageSize,
          callsign: this.searchCallsign,
          userid: this.searchUserid
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.callsignLinks = response.data.data.records;
        this.total = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the callsign links:", error);
        this.loading = false;
      });
    },
    fetchUsers() {
      this.$axios.get('/api/user/getNormalUser', {
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.users = response.data.data;
      }).catch(error => {
        console.error("There was an error fetching the users:", error);
      });
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogVisible = true;
      this.fetchUsers();
    },
    handleDelete(row) {
      let callsign = row.callsign;
      this.$confirm('确认删除该呼号信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/callsignlink/delete', null, {
          params: { callsign: callsign },
          headers: { 'token': localStorage.getItem('token') }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
            this.fetchCallsignLinks();
          }
        }).catch(error => {
          console.error("There was an error deleting the callsign link:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },
    handleCreate() {
      this.form = {
        callsign: '',
        userid: ''
      };
      this.createDialogVisible = true;
      this.fetchUsers();
    },
    handleCreateConfirm() {
      this.$confirm('确认新增该呼号信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/callsignlink/add', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "新增成功",
              type: "success"
            });
            this.createDialogVisible = false;
            this.fetchCallsignLinks();
          }
        }).catch(error => {
          console.error("There was an error adding the callsign link:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该呼号信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/callsignlink/update', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "修改成功",
              type: "success"
            });
          }
          this.dialogVisible = false;
          this.fetchCallsignLinks();
        }).catch(error => {
          console.error("There was an error updating the callsign link:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消修改'
        });
      });
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchCallsignLinks();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchCallsignLinks();
    },
    handleSearch() {
      this.callsignLinks = [];
      this.fetchCallsignLinks();
    },
    handleApply() {
      this.applyDialogVisible = true;
      this.fetchCallsignApply();
    },
    fetchCallsignApply() {
      this.callsignApplyLoading = true;
      this.$axios.get('/api/callsignapply/getList', {
        params: {
          page: this.callsignApplycurrentPage,
          pageSize: this.callsignApplypageSize,
          callsign: this.ApplysearchCallsign,
          userid: this.ApplysearchUserid,
          apply_status: this.ApplysearchStatus
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.callsignApply = response.data.data.records;
        this.callsignApplyLoading = false;
      }).catch(error => {
        console.error("There was an error fetching the callsign apply:", error);
        this.callsignApplyLoading = false;
      });
    },
    handleApplySearch() {
      this.callsignApply = [];
      this.fetchCallsignApply();
    },

  },
  mounted() {
    this.fetchCallsignLinks();
  }
};
</script>

<style>
.el-table {
  width: 100%;
  padding: 0 0 0 0;
  display: flex;
}
.pagination {
  margin: 20px;
  justify-content: center;
  display: flex;
}
</style>
