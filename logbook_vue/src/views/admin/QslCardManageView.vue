<template>
  <div class="qsl-card">
    <h1>QSL卡片管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchQslNo" placeholder="请输入QSL卡片ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate"><el-icon><CirclePlus /></el-icon>新增QSL卡片</el-button>
    </div>

    <!-- 引入表格 -->
    <el-table
      :data="qslCards"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="qslno" label="卡片 ID" min-width="70"></el-table-column>
      <el-table-column label="图片链接" min-width="100">
        <template v-slot="scope">
            <img :src="scope.row.link" alt="QSL Card Image" style="max-width: 100%; height: auto;" />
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
      :total="totalQslCards"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑QSL卡片"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="QSL卡片ID">
        <el-input v-model="form.qslno" disabled></el-input>
      </el-form-item>
      <el-form-item label="图床链接">
        <el-input v-model="form.link"></el-input>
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
      title="新增QSL卡片"
      width="500"
      :before-close="handleClose"
    >
      <el-form :model="form" label-width="80px">
        <el-form-item label="QSL ID">
          <el-input v-model="form.qslno"></el-input>
        </el-form-item>
        <el-form-item label="图床链接">
          <el-input v-model="form.link"></el-input>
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
      qslCards: [],
      currentPage: 1,
      pageSize: 3,
      totalQslCards: 0,
      searchQslNo: '',
      loading: true,
      dialogVisible: false,
      createDialogVisible: false,
      form: {
        qslno: '',
        link: ''
      }
    };
  },
  methods: {
    fetchQslCards() {
      if (this.searchQslNo) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/qsl/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.qslCards = response.data.data.records;
        this.totalQslCards = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the QSL cards:", error);
        this.loading = false;
      });
    },
    handleEdit(row) {
      this.form = {
        qslno: '',
        link: ''
      };
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      let id = row.qslno;
      this.$confirm('确认删除该QSL卡片信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/qsl/delete', null, {
          params: { qslno: id },
          headers: { 'token': localStorage.getItem('token') }
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
            this.fetchQslCards();
          }
        }).catch(error => {
          console.error("There was an error deleting the QSL card:", error);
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
        qslno: '',
        link: ''
      };
      this.createDialogVisible = true;
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchQslCards();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchQslCards();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/qsl/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          qslNo: this.searchQslNo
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
          this.qslCards = [];
          this.totalQslCards = 0;
          this.loading = false;
          return;
        }
        this.qslCards = response.data.data.records;
        this.totalQslCards = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the QSL cards:", error);
        this.loading = false;
      });
    },
    handleCreateConfirm(){
      //窗口弹窗确认
      this.$confirm('确认新增该QSL卡片信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //验证qslno是不是一个6位纯数字
        if (!/^\d{6}$/.test(this.form.qslno)) {
          this.$message({
            message: "QSL卡片ID必须为6位数字",
            type: "error",
          });
          return;
        }
        //发送新增请求
        this.$axios.post('/api/qsl/add', this.form, {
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
          this.$message({
            message: "新增成功",
            type: "success",
          });
          this.createDialogVisible = false;
          this.fetchQslCards();
        }).catch(error => {
          console.error("There was an error adding the QSL card:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该QSL卡片信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/qsl/update', this.form, {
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
          this.fetchQslCards();
        }).catch(error => {
          console.error("There was an error updating the QSL card:", error);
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
    this.fetchQslCards();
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