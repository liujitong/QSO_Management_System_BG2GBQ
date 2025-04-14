<template>
  <div>
    <h1 class="text-h4 q-mb-md">QSL卡发送窗口</h1>
    <p class="q-mb-md">请在下方输入框中输入呼号，点击“查询”按钮进行查询。</p>
  </div>
  <div>
    <!-- 搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input 
        v-model="searchCallsign" 
        placeholder="请输入呼号" 
        style="width: 200px; margin-right: 10px;" 
        @keyup.enter="handleSearch">
      </el-input>
      <el-date-picker v-model="searchStart" type="date" placeholder="开始日期" style="margin-right: 10px;"></el-date-picker>
      <el-date-picker v-model="searchEnd" type="date" placeholder="结束日期" style="margin-right: 10px;"></el-date-picker>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>
  </div>
  <div>
    <!-- 表格 -->
    <el-table
      :data="logs"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" min-width="50"></el-table-column>
      <el-table-column prop="callsign" label="呼号" min-width="100"></el-table-column>
      <el-table-column prop="freq" label="通联频率" min-width="100"></el-table-column>
      <el-table-column prop="time" label="时间" min-width="150">
        <template v-slot="scope">
          <span>{{ new Date(scope.row.time).toLocaleString() }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="qslSend" label="QSL发送状态" min-width="100">
        <template v-slot="scope">
          <el-tag v-if="scope.row.qslSend === '0'" type="info">无需发卡</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '1'" type="danger">未发</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '2'" type="success">已发</el-tag>
          <el-tag v-else-if="scope.row.qslSend === '3'" type="success">签收</el-tag>
          <el-tag v-else type="info">先前已发</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="note" label="备注" min-width="100"></el-table-column>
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
  <!-- 发送方式选择 -->
  <div style="margin-top: 20px;">
    <el-select v-model="mailWay" placeholder="请选择发送方式" style="width: 200px; margin-right: 10px;">
      <el-option label="中国邮政平信" value="中国邮政平信"></el-option>
      <el-option label="中国邮政挂号信" value="中国邮政挂号信"></el-option>
      <el-option label="卡片局" value="卡片局"></el-option>
    </el-select>
    <el-input 
      v-if="mailWay === '中国邮政挂号信'" 
      v-model="mailNo" 
      placeholder="请输入挂号信编号" 
      style="width: 200px; margin-right: 10px;">
    </el-input>
    <el-select v-model="selectedQslNo" placeholder="请选择QSL卡片编号" style="width: 200px;">
      <el-option
        v-for="qslNo in QslNoList"
        :key="qslNo"
        :label="qslNo"
        :value="qslNo"
      />
    </el-select>
  </div>
  <!-- 批量发送按钮 -->
  <div style="margin-top: 20px; text-align: left;">
    <el-button type="primary" @click="handleBatchSend">批量发送</el-button>
    <el-button type="information" @click="handleBatchSendNoCard" style="margin-left: 10px;">批量无需发卡</el-button>
  </div>
  <!-- 添加复选框 -->
  <div style="margin-top: 20px; text-align: left;">
    <el-checkbox v-model="needChange">需要将呼号下的所有非选中的未发送卡片改为先前已发</el-checkbox>
  </div>
  <!-- 日志文本输出 -->
  <div class="log-text" style="white-space: pre-wrap; background-color: #f9f9f9; padding: 10px; border: 1px solid #ddd; border-radius: 5px;">
    <span v-for="(line, index) in logText.split('\n')" :key="index">
      {{ line }}<br />
    </span>
  </div>
  <!-- 清空日志按钮 -->
  <div style="margin-top: 20px; text-align: left;">
    <el-button type="danger" @click="logText = ''">清空日志</el-button>
  </div>
</template>

<script>
export default {
  name: 'QslCardSendView',
  data() {
    return {
      logs: [],
      currentPage: 1,
      pageSize: 5,
      totalLogs: 0,
      loading: true,
      searchCallsign: '',
      searchStart: '',
      searchEnd: '',
      selectedRows: [],
      mailWay: '',
      mailNo: '',
      selectedQslNo: null,
      QslNoList: [],
      logText: '', // 日志文本
      needChange: false, // 是否需要修改状态
    };
  },
  created() {
    this.fetchQslNoList();
  },
  mounted() {
    this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd);
  },
  methods: {
    fetchQslNoList() {
      this.$axios.get('/api/qsl/GetAllQslNo', {
        headers: {
          token: localStorage.getItem('token'),
        },
      })
        .then((response) => {
          this.QslNoList = response.data.data;
        })
        .catch((error) => {
          console.error('Error fetching QSL numbers:', error);
        });
    },
    FetchData(callsign, start, end, page = 1, size = 5) {
      this.$axios.get('/api/log/getList_admin', {
        params: {
          callsign: callsign,
          qsl_send: '1',
          start: start,
          end: end,
          page: page,
          size: size,
        },
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then((response) => {
        if (response.data.code === '200') {
          this.logs = response.data.data.records;
          this.totalLogs = response.data.data.total;
          this.loading = false;
        } else {
          this.$message.error('请求数据失败，请稍后重试。(或者数据库不存在该条件下的数据)');
        }
      }).catch((error) => {
        this.$message.error('请求数据失败，请稍后重试。' + error.message);
      });
    },
    handleSearch() {
      this.loading = true;
      this.currentPage = 1;
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd);
    },
    handleBatchSend() {
      if (!this.mailWay) {
        this.$message.error('请选择发送方式');
        return;
      }
      if (this.mailWay === '中国邮政挂号信' && !this.mailNo) {
        this.$message.error('请输入挂号信编号');
        return;
      }
      if (!this.selectedQslNo) {
        this.$message.error('请选择QSL卡片编号');
        return;
      }
      this.$confirm('是否确认批量发送选中的QSL卡片？', '确认批量发送', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        for (const row of this.selectedRows) {
          const { id, callsign } = row;
          this.logText += `正在处理发送QSL卡片：ID=${id}, 呼号=${callsign}\n`;
          this.$axios.post(`/api/card/send?id=${id}`, { }, {
            params: {
              mail_way: this.mailWay,
              MailNo: this.mailNo,
              qslno: this.selectedQslNo,
            },
            headers: {
              token: localStorage.getItem('token'),
            },
          }).then((response) => {
            if (response.data.code === '200') {
              this.logText += `发送成功：ID=${id}, 呼号=${callsign}\n`;
              if (this.needChange) {
                this.logText += `正在处理修改呼号=${callsign}的发送状态\n`;
                this.$axios.post('/api/card/changeCallsignCardStatus', null, {
                  params: {
                    callsign: callsign,
                    type: 'send',
                    number: '4',
                  },
                  headers: {
                    token: localStorage.getItem('token'),
                  },
                }).then((response) => {
                  if (response.data.code === '200') {
                    this.logText += `呼号:${callsign}, 修改状态成功\n`;
                    this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd, this.currentPage, this.pageSize);
                  } else {
                    this.logText += `呼号:${callsign}, 修改状态失败，错误：${response.data.message}\n`;
                  }
                }).catch((error) => {
                  this.logText += `呼号:${callsign}, 修改状态失败，错误：${error.message}\n`;
                });
              }
            } else {
              this.logText += `发送失败：ID=${id}, 呼号=${callsign}, 错误信息：${response.data.message}\n`;
            }
          }).catch((error) => {
            this.logText += `发送失败：ID=${id}, 呼号=${callsign}, 错误信息：${error.message}\n`;
          });
        }
        this.$message.success('批量发送完成！');
        this.logText += '批量发送完成！\n';
      }).catch(() => {
        this.$message.info('已取消批量发送');
      });
    },
    handleBatchSendNoCard(){
      //将选中的呼号的send状态改为0，输出在日志中
      for (const row of this.selectedRows) {
        const { callsign } = row;
        this.logText += `正在处理修改呼号=${callsign}的发送状态\n`;
        this.$axios.post('/api/card/changeCallsignCardStatus', null, {
          params: {
            callsign: callsign,
            type: 'send',
            number: '0',
          },
          headers: {
            token: localStorage.getItem('token'),
          },
        }).then((response) => {
          if (response.data.code === '200') {
            this.logText += `呼号:${callsign}, 修改状态成功\n`;
            this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd, this.currentPage, this.pageSize);
         } else {
          this.logText += `呼号:${callsign}, 修改状态失败，错误：${response.data.message}\n`;
         }
        })
      } 
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.loading = true;
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd, page, this.pageSize);
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.loading = true;
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd, this.currentPage, size);
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    },
  },
};
</script>