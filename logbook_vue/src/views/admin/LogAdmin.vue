<template>
  <div class="log-management">
    <h1>日志管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchCallsign" placeholder="请输入呼号" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="searchStation" placeholder="请输入台站" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="searchDevice" placeholder="请输入设备" style="width: 200px; margin-right: 10px;"></el-input>
      <el-date-picker v-model="searchStart" type="date" placeholder="开始日期" style="margin-right: 10px;"></el-date-picker>
      <el-date-picker v-model="searchEnd" type="date" placeholder="结束日期" style="margin-right: 10px;"></el-date-picker>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>
    <!-- 引入新建框 -->
    <el-button type="primary" @click="handleCreate"><el-icon><CirclePlus /></el-icon>新增日志</el-button>

    <!-- 引入表格 -->
    <el-table
      :data="logs"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="id" label="ID" min-width="50"></el-table-column>
      <el-table-column prop="callsign" label="呼号" min-width="100"></el-table-column>
      <el-table-column prop="freq" label="通联频率" min-width="100"></el-table-column>
      <el-table-column prop="mode" label="通联模式" min-width="100"></el-table-column>
      <el-table-column prop="deviceId" label="设备ID" min-width="100"></el-table-column>
      <el-table-column prop="ant" label="天馈" min-width="100"></el-table-column>
      <el-table-column prop="time" label="时间" min-width="150">
        <template v-slot="scope">
          <span>{{ new Date(scope.row.time).toLocaleString() }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="rstS" label="自身信号报告" min-width="100"></el-table-column>
      <el-table-column prop="rstO" label="对方信号报告" min-width="100"></el-table-column>
      <el-table-column prop="wattS" label="自身功率" min-width="100"></el-table-column>
      <el-table-column prop="wattO" label="对方功率" min-width="100"></el-table-column>
      <el-table-column prop="deviceO" label="对方设备/天馈" min-width="100"></el-table-column>
      <el-table-column prop="qthOGrid" label="对方网格" min-width="100"></el-table-column>
      <el-table-column prop="qthOLoc" label="经纬度坐标" min-width="100"></el-table-column>
      <el-table-column prop="qslSend" label="QSL发送状态" min-width="100">
        <template v-slot="scope">
          <!-- QSL发送状态（0无需卡片，1未发，2已发，3签收，4先前已发 -->
          <el-tag v-if="scope.row.qslSend === '0'" type="info">无需发卡</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '1'" type="danger">未发</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '2'" type="success">已发</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '3'" type="success">签收</el-tag>
          <el-tag v-else type="info">先前已发</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="qslReceive" label="QSL接收状态" min-width="100">
        <template v-slot="scope">
          <!-- QSL接收状态（0未收到，1已收到，2先前已收 -->
          <el-tag v-if="scope.row.qslReceive === '0'" type="danger">未收到</el-tag>
          <el-tag v-else-if="scope.row.qslReceive === '1'" type="success">已收</el-tag>
          <el-tag v-else type="info">先前已收</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="note" label="备注" min-width="100"></el-table-column>
      <el-table-column prop="station" label="台站ID" min-width="100"></el-table-column>
      <el-table-column label="操作" min-width="300">
        <template v-slot="scope">
          <el-button type="primary" @click="handleEdit(scope.row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="danger" @click="handleDelete(scope.row.id)">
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
      :total="totalLogs"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <!-- 编辑对话框 -->
  <el-dialog
    v-model="dialogVisible"
    title="编辑日志"
    width="500"
    :before-close="handleClose"
  >
    <el-form ref="form" :model="form" label-width="80px">
      <el-form-item label="呼号">
        <el-input v-model="form.callsign" placeholder="请输入呼号"></el-input>
      </el-form-item>
      <el-form-item label="通联频率">
        <el-input v-model="form.freq" placeholder="请输入通联频率"></el-input>
      </el-form-item>
      <el-form-item label="通联模式">
        <el-input v-model="form.mode" placeholder="请输入通联模式"></el-input>
      </el-form-item>
      <el-form-item label="设备ID">
        <el-input v-model="form.deviceId" placeholder="请输入设备ID"></el-input>
      </el-form-item>
      <el-form-item label="天馈">
        <el-input v-model="form.ant" placeholder="请输入天馈"></el-input>
      </el-form-item>
      <el-form-item label="时间">
        <el-date-picker v-model="form.time" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DDTHH:mm:ss"></el-date-picker>
      </el-form-item>
      <el-form-item label="信号报告">
        <el-input v-model="form.rstS" placeholder="请输入自身信号报告"></el-input>
      </el-form-item>
      <el-form-item label="功率">
        <el-input v-model="form.wattS" placeholder="请输入自身功率"></el-input>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.note" placeholder="请输入备注"></el-input>
      </el-form-item>
      <el-form-item label="台站ID">
        <el-input v-model="form.station" placeholder="请输入台站ID"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateConfirm">确认</el-button>
    </template>
  </el-dialog>
<!-- 新建窗口 -->
  <el-dialog
    v-model="createDialogVisible"
    title="新建日志"
    width="500"
    :before-close="handleClose"
  >
    <el-form ref="form" :model="form" label-width="80px">
      <el-form-item label="呼号">
        <el-input v-model="form.callsign" placeholder="请输入呼号"></el-input>
      </el-form-item>
      <el-form-item label="通联频率">
        <el-input v-model="form.freq" placeholder="请输入通联频率"></el-input>
      </el-form-item>
      <el-form-item label="通联模式">
        <el-input v-model="form.mode" placeholder="请输入通联模式"></el-input>
      </el-form-item>
      <el-form-item label="设备ID">
        <el-input v-model="form.deviceId" placeholder="请输入设备ID"></el-input>
      </el-form-item>
      <el-form-item label="天馈">
        <el-input v-model="form.ant" placeholder="请输入天馈"></el-input>
      </el-form-item>
      <el-form-item label="时间">
        <el-date-picker v-model="form.time" type="datetime" placeholder="选择时间"  value-format="YYYY-MM-DDTHH:mm:ss"></el-date-picker>
      </el-form-item>
      <el-form-item label="信号报告">
        <el-input v-model="form.rstS" placeholder="请输入自身信号报告"></el-input>
      </el-form-item>
      <el-form-item label="功率">
        <el-input v-model="form.wattS" placeholder="请输入自身功率"></el-input>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.note" placeholder="请输入备注"></el-input>
      </el-form-item>
      <el-form-item label="台站ID">
        <el-input v-model="form.station" placeholder="请输入台站ID"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateConfirm">确认</el-button>
    </template>
  </el-dialog>

</template>

<script>

export default {
  data() {
    return {
      logs: [],
      currentPage: 1,
      pageSize: 5,
      totalLogs: 0,
      searchCallsign: '',
      searchStation: '',
      searchDevice: '',
      searchStart: '',
      createDialogVisible: false,
      searchEnd: '',
      loading: true,
      dialogVisible: false,
      form: {
        callsign: '',
        freq: '',
        mode: '',
        deviceId: '',
        ant: '',
        time: '',
        rstS: '',
        rstO: '',
        wattS: '',
        wattO: '',
        deviceO: '',
        qthOGrid: '',
        qthOLoc: '',
        qslSend: '',
        qslReceive: '',
        note: '',
        station: ''
      }
    };
  },
  methods: {
    fetchLogs() {
      if (this.searchCallsign || this.searchStation || this.searchDevice || this.searchStart || this.searchEnd) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/log/getList_admin', {
        params: {
          page: this.currentPage,
          size: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.logs = response.data.data.records;
        this.totalLogs = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the logs:", error);
        this.loading = false;
      });
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchLogs();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchLogs();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/log/getList_admin', {
        params: {
          page: this.currentPage,
          size: this.pageSize,
          callsign: this.searchCallsign,
          station: this.searchStation,
          device: this.searchDevice,
          start: this.searchStart,
          end: this.searchEnd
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
          this.logs = [];
          this.totalLogs = 0;
          this.loading = false;
          return;
        }
        this.logs = response.data.data.records;
        this.totalLogs = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the logs:", error);
        this.loading = false;
      });
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogVisible = true;
      // 编辑日志的逻辑
      console.log(row);
    },
    handleCreate() {
      this.form={
        callsign: '',
        freq: '',
        mode: '',
        deviceId: '',
        ant: '',
        time: '',
        rstS: '',
        rstO: '',
        wattS: '',
        wattO: '',
        deviceO: '',
        qthOGrid: '',
        qthOLoc: '',
        note: '',
        station: ''
      };
      this.createDialogVisible = true;

    },
    handleCreateConfirm(){
      //窗口
      this.$confirm('确认新增日志信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if (this.form.time instanceof Date) {
          // 保持为本地时间字符串（北京时间），不做任何转换
          this.form.time = this.form.time.toISOString();
        }
        this.$axios.post('/api/log/add', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if(response.data.code === '200') {
            this.$message({
              type: 'success',
              message: '创建成功!'
            });
            this.createDialogVisible = false;
            this.fetchLogs();
          }else{
            this.$message({
              type: 'error',
              message: '创建失败!'
            });
          }
        }).catch(error => {
          console.error("There was an error creating the log:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    handleDelete(id) {
      this.$confirm('此操作将永久删除该日志, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {

        this.$axios.post(`/api/log/delete?id=${id}`,null, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if(response.data.code === '200') {
            this.$message({
              type: 'success',
              message: '删除成功!'
            });
            this.fetchLogs();
          }else{
            this.$message({
              type: 'error',
              message: '删除失败!'
            });
          }
        }).catch(error => {
          console.error("There was an error deleting the log:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },
    handleUpdateConfirm() {
      this.$confirm('确认修改日志信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {

        this.$axios.post('/api/log/update', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
         if(response.data.code === '200') {
            this.$message({
              type: 'success',
              message: '修改成功!'
            });
            this.dialogVisible = false;
            this.fetchLogs();
          }else{
            this.$message({
              type: 'error',
              message: '修改失败!'
            });
          }
        }).catch(error => {
          console.error("There was an error updating the log:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消修改'
        });
      });
      this.dialogVisible = false;
      this.fetchLogs();
    },
  },
  mounted() {
    this.fetchLogs();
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