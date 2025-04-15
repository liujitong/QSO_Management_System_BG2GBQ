<template>
  <div class="device">
    <h1>设备管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchDeviceId" placeholder="请输入设备ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="searchDeviceName" placeholder="请输入设备名称" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate">
        <el-icon><CirclePlus /></el-icon>
        新增设备
      </el-button>
    </div>
    <!-- 引入表格 -->
    <el-table
      :data="devices"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="dno" label="设备ID" min-width="70"></el-table-column>
      <el-table-column prop="deviceName" label="设备名称" min-width="200"></el-table-column>
      <el-table-column prop="deviceSno" label="设备出厂编码" min-width="200"></el-table-column>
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
      :total="totalDevices"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑设备"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="设备ID">
        <el-input v-model="form.dno" disabled></el-input>
      </el-form-item>
      <el-form-item label="设备名称">
        <el-input v-model="form.deviceName"></el-input>
      </el-form-item>
      <el-form-item label="设备出厂编码">
        <el-input v-model="form.deviceSno"></el-input>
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
    title="新增设备"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="设备ID">
        <el-input v-model="form.dno" disabled></el-input>
      </el-form-item>
      <el-form-item label="设备名称">
        <el-input v-model="form.deviceName"></el-input>
      </el-form-item>
      <el-form-item label="出厂编码" >
        <el-input v-model="form.deviceSno"></el-input>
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
      devices: [],
      currentPage: 1,
      pageSize: 5,
      totalDevices: 0,
      searchDeviceId: '',
      searchDeviceName: '',
      loading: true,
      dialogVisible: false,
      form: {
        dno: '',
        deviceName: '',
        deviceSno: ''
      },
      createDialogVisible: false,
    };
  },
  methods: {
    handleCreate() {
      this.form = {
        dno: '',
        deviceName: '',
        deviceSno: ''
      };
      this.createDialogVisible = true;
      this.generateNewDeviceId();
    },
    handleCreateConfirm() {
      this.$confirm('确认新增该设备信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/device/add', this.form, {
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
          this.fetchDevices();
        }).catch(error => {
          console.error("There was an error adding the device:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    fetchDevices() {
      if (this.searchDeviceId || this.searchDeviceName) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/device/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.devices = response.data.data.records;
        this.totalDevices = response.data.data.total;
      }).catch(error => {
        console.error("There was an error fetching the devices:", error);
      });
      this.loading = false;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      let id = row.dno;
      this.$confirm('确认删除该设备信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/device/delete', null, {
          params: { dno: id },
          headers: { 'token': localStorage.getItem('token') },
        }).then(response => {
          if (response.data.code === '200') {
            this.$message({
              message: "删除成功",
              type: "success"
            });
          }
          this.fetchDevices();
        }).catch(error => {
          console.error("There was an error deleting the device:", error);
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
      this.fetchDevices();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchDevices();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/device/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          dno: this.searchDeviceId,
          deviceName: this.searchDeviceName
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
          this.devices = [];
          this.totalDevices = 0;
          this.loading = false;
          return;
        }
        this.devices = response.data.data.records;
        this.totalDevices = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the devices:", error);
      });
    },
    handleConfirm() {
      this.$confirm('确认修改该设备信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/device/update', this.form, {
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
          this.fetchDevices();
        }).catch(error => {
          console.error("There was an error updating the device:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消修改'
        });
      });
    },
    generateNewDeviceId() {
      // 请求后端请求到目前最大的设备ID，然后加1
      this.$axios.get('/api/device/getMaxId',{
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        let maxId = parseInt(response.data.message, 10);
        let newId = (maxId + 1).toString().padStart(5, '0');
        this.form.dno = newId;
      }).catch(error => {
        console.error("There was an error getting the max device ID:", error);
      });
    }
  },
  mounted() {
    this.fetchDevices();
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