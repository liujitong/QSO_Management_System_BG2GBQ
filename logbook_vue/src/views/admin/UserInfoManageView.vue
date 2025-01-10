<template>
  <div class="user-info">
    <h1>用户信息管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchUserId" placeholder="请输入用户ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate"><el-icon><CirclePlus /></el-icon>新增用户</el-button>
    </div>

    <!-- 引入表格 -->
    <el-table
      :data="userInfos"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="userid" label="用户 ID" min-width="70"></el-table-column>
      <el-table-column prop="username" label="用户名" min-width="100"></el-table-column>
      <el-table-column prop="nickname" label="昵称" min-width="100"></el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="150"></el-table-column>
      <el-table-column prop="groupid" label="用户组" min-width="100">
        <!-- 如果用户组为0，显示管理员，为1，显示普通用户  并用原型el-tag标记-->
        <template v-slot="{ row }">
          <el-tag v-if="row.groupid === '0'" type="success">管理员</el-tag>
          <el-tag v-else-if="row.groupid === '1'" type="info">普通用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="300">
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
      :page-sizes="[3, 5, 10]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalUserInfos"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑用户"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户ID">
        <el-input v-model="form.userid" disabled></el-input>
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="form.username"></el-input>
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="form.nickname"></el-input>
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" disabled></el-input>
      </el-form-item>
      <el-form-item label="用户组">
        <el-select v-model="form.groupid" placeholder="请选择用户组">
          <el-option label="管理员" value="0"></el-option>
          <el-option label="普通用户" value="1"></el-option>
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
  <el-dialog
    v-model="createDialogVisible"
    title="新增用户"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="100px">
      <el-form-item label="用户名">
        <el-input v-model="form.username"></el-input>
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="form.nickname"></el-input>
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email"></el-input>
      </el-form-item>
      <el-form-item label="用户组">
        <el-select v-model="form.groupid" placeholder="请选择用户组">
          <el-option label="管理员" value="0"></el-option>
          <el-option label="普通用户" value="1"></el-option>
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
</template>

<script>
export default {

  data() {
    return {
      userInfos: [],
      currentPage: 1,
      pageSize: 3,
      totalUserInfos: 0,
      searchUserId: '',
      loading: true,
      dialogVisible: false,
      createDialogVisible: false,
      form: {
        userid: '',
        username: '',
        nickname: '',
        email: '',
        groupid: ''
      }
    };
  },
  methods: {
    fetchUserInfos() {
      if (this.searchUserId) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/user/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.userInfos = response.data.data.records;
        this.totalUserInfos = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the user infos:", error);
        this.loading = false;
      });
    },
    handleEdit(row) {
      this.form = {
        userid: '',
        username: '',
        nickname: '',
        email: '',
        groupid: ''
      };
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      let id = row.userid;
      this.$confirm('确认删除该用户信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/user/delete', null, {
          params: { userid: id },
          headers: { 'token': localStorage.getItem('token') }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
            this.fetchUserInfos();
          }
        }).catch(error => {
          console.error("There was an error deleting the user info:", error);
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
        userid: '',
        username: '',
        nickname: '',
        email: '',
        groupid: ''
      };
      this.createDialogVisible = true;
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchUserInfos();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchUserInfos();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/user/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          userid: this.searchUserId
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        if (response.data.message == "NoData") {
          this.$message({
            message: "没有找到相关数据",
            type: "warning",
          });
          this.userInfos = [];
          this.totalUserInfos = 0;
          this.loading = false;
          return;
        }
        this.userInfos = response.data.data.records;
        this.totalUserInfos = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the user infos:", error);
        this.loading = false;
      });
    },
    handleCreateConfirm(){
      //窗口弹窗确认
      this.$confirm('确认新增该用户信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //发送新增请求
        this.$axios.post('/api/user/add', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if(response.data.code !== '200') {
            this.$message({
              message: response.data.message,
              type: "error",
            });
            return;
          }
          if(response.data.code==='200') {
            if(response.data.message==='Update success') {
              this.$message({
                message: "更新成功",
                type: "success",
              });
            }
            else{
              this.$message({
              message: "新增成功",
              type: "success",
            });
            }
            this.createDialogVisible = false;
            this.fetchUserInfos();
          }
        }).catch(error => {
          console.error("There was an error adding the user info:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该用户信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/user/update', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          console.log(response.data);
          this.$message({
            message: "修改成功",
            type: "success",
          });
          this.dialogVisible = false;
          this.fetchUserInfos();
        }).catch(error => {
          console.error("There was an error updating the user info:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消修改'
        });
      });
    }
  },
  mounted() {
    this.fetchUserInfos();
  },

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
