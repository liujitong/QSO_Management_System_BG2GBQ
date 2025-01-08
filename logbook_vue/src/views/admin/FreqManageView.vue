<template>
  <div class="frequency">
    <h1>频率管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchName" placeholder="请输入名称" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate">
        <el-icon><CirclePlus /></el-icon>
        新增频率
      </el-button>
    </div>
    <!-- 引入表格 -->
    <el-table
      :data="frequencies"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="name" label="名称" min-width="100"></el-table-column>
      <el-table-column prop="freqS" label="发送频率" min-width="150"></el-table-column>
      <el-table-column prop="freqR" label="接收频率" min-width="150"></el-table-column>
      <el-table-column prop="frMode" label="模式" min-width="150"></el-table-column>
      <el-table-column prop="note" label="备注" min-width="200"></el-table-column>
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
      :page-sizes="[5, 10, 20]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalFrequencies"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑频率"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="名称">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="发送频率">
        <el-input v-model="form.freqS"></el-input>
      </el-form-item>
      <el-form-item label="接收频率">
        <el-input v-model="form.freqR"></el-input>
      </el-form-item>
      <el-form-item label="模式">
        <el-input v-model="form.frMode"></el-input>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.note"></el-input>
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
    title="新增频率"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="名称">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="发送频率">
        <el-input v-model="form.freqS"></el-input>
      </el-form-item>
      <el-form-item label="接收频率">
        <el-input v-model="form.freqR"></el-input>
      </el-form-item>
      <el-form-item label="模式">
        <el-input v-model="form.frMode"></el-input>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.note"></el-input>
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
      frequencies: [],
      currentPage: 1,
      pageSize: 5,
      totalFrequencies: 0,
      searchName: '',
      loading: true,
      dialogVisible: false,
      form: {
        name: '',
        freqS: '',
        freqR: '',
        frMode: '',
        note: ''
      },
      createDialogVisible: false,
    };
  },
  methods: {
    handleCreate() {
      this.form = {
        name: '',
        freqS: '',
        freqR: '',
        frMode: '',
        note: ''
      };
      this.createDialogVisible = true;
    },
    handleCreateConfirm() {
      this.$confirm('确认新增该频率信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/freq/add', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if (response.data.code !== '200') {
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
          this.fetchFrequencies();
        }).catch(error => {
          console.error("There was an error adding the frequency:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    fetchFrequencies() {
      if (this.searchName) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/freq/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.frequencies = response.data.data.records;
        this.totalFrequencies = response.data.data.total;
      }).catch(error => {
        console.error("There was an error fetching the frequencies:", error);
      });
      this.loading = false;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      let name = row.name;
      this.$confirm('确认删除该频率信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/freq/delete', null, {
          params: { name: name },
          headers: { 'token': localStorage.getItem('token') },
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
          }
          this.fetchFrequencies();
        }).catch(error => {
          console.error("There was an error deleting the frequency:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchFrequencies();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchFrequencies();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/freq/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          name: this.searchName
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
          this.frequencies = [];
          this.totalFrequencies = 0;
          this.loading = false;
          return;
        }
        this.frequencies = response.data.data.records;
        this.totalFrequencies = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the frequencies:", error);
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该频率信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/freq/update', this.form, {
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
          this.fetchFrequencies();
        }).catch(error => {
          console.error("There was an error updating the frequency:", error);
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
    this.fetchFrequencies();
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