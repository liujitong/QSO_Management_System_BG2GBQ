<template>
  <div class="user-address">
    <h1>用户地址管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchUserId" placeholder="请输入用户ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate"><el-icon><CirclePlus /></el-icon>新增地址</el-button>
    </div>

    <!-- 引入表格 -->
    <el-table
      :data="userAddresses"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="userid" label="用户 ID" min-width="70"></el-table-column>
      <el-table-column prop="address" label="地址" min-width="100"></el-table-column>
      <el-table-column prop="telephone" label="电话" min-width="130"></el-table-column>
      <el-table-column prop="name" label="收件人姓名" min-width="100"></el-table-column>
      <el-table-column prop="zipCode" label="邮政编码" min-width="100"></el-table-column>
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
      :total="totalUserAddresses"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑地址"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户ID">
        <el-select v-model="form.userid" placeholder="请选择用户ID">
          <el-option
            v-for="user in users"
            :key="user.id"
            :label="user.id"
            :value="user.id"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="form.address"></el-input>
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="form.telephone"></el-input>
      </el-form-item>
      <el-form-item label="收件人">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="邮政编码">
        <el-input v-model="form.zipCode"></el-input>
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
    title="新增地址"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="100px">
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
      <el-form-item label="地址">
        <el-input v-model="form.address"></el-input>
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="form.telephone"></el-input>
      </el-form-item>
      <el-form-item label="收件人">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="邮政编码">
        <el-input v-model="form.zipCode"></el-input>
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
      userAddresses: [],
      currentPage: 1,
      pageSize: 3,
      totalUserAddresses: 0,
      searchUserId: '',
      loading: true,
      dialogVisible: false,
      createDialogVisible: false,
      form: {
        userid: '',
        address: '',
        telephone: '',
        name: '',
        zipCode: ''
      },
      users: [] // Add this line
    };
  },
  methods: {
    fetchUserAddresses() {
      if (this.searchUserId) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/addr/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.userAddresses = response.data.data.records;
        this.totalUserAddresses = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the user addresses:", error);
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
      this.form = {
        userid: '',
        address: '',
        telephone: '',
        name: '',
        zipCode: ''
      };
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      let id = row.userid;
      this.$confirm('确认删除该地址信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/addr/delete', null, {
          params: { userid: id },
          headers: { 'token': localStorage.getItem('token') }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
            this.fetchUserAddresses();
          }
        }).catch(error => {
          console.error("There was an error deleting the address:", error);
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
        address: '',
        telephone: '',
        name: '',
        zipCode: ''
      };
      this.createDialogVisible = true;
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchUserAddresses();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchUserAddresses();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/addr/getList', {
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
          this.userAddresses = [];
          this.totalUserAddresses = 0;
          this.loading = false;
          return;
        }
        this.userAddresses = response.data.data.records;
        this.totalUserAddresses = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the user addresses:", error);
        this.loading = false;
      });
    },
    handleCreateConfirm(){
      //窗口弹窗确认
      this.$confirm('确认新增该地址信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //发送新增请求
        this.$axios.post('/api/addr/add', this.form, {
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
            this.fetchUserAddresses();
          }
        }).catch(error => {
          console.error("There was an error adding the address:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该地址信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/addr/update', this.form, {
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
          this.fetchUserAddresses();
        }).catch(error => {
          console.error("There was an error updating the address:", error);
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
    this.fetchUserAddresses();
    this.fetchUsers(); // Add this line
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