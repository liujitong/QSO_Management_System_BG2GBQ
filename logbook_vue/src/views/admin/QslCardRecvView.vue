<template>
  <div>
    <h1 class="text-h4 q-mb-md">QSL卡接收窗口</h1>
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
    <!-- 引入表格 -->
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
  <!-- 添加按钮 -->
  <div style="margin-top: 20px; text-align: left;">
    <el-button type="primary" @click="handleBatchReceive">批量接收</el-button>
  </div>
  <!-- 添加一个true false的状态变量，用于控制需要将呼号下的所有非选中的未接收卡片改为先前已收-->
  <div style="margin-top: 20px; text-align: left;">
    <el-checkbox v-model="need_change">需要将呼号下的所有非选中的未接收卡片改为先前已收</el-checkbox>
  </div>
  <!-- 添加日志文本输出位置 -->
    <div class="log-text" style="white-space: pre-wrap; background-color: #f9f9f9; padding: 10px; border: 1px solid #ddd; border-radius: 5px;">
      <span v-for="(line, index) in logText.split('\n')" :key="index">
      {{ line }}<br />
      </span>
    </div>
    <!-- 添加日志文本清空按钮 -->
    <div style="margin-top: 20px; text-align: left;">
      <el-button type="danger" @click="logText = ' '">清空日志</el-button>
    </div>
</template>

<script>

export default {
  name: 'QslCardRecvView',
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
      selectedRows: [],//选择的行数据
      logText: '',//日志文本输出位置
      need_change: false,//询问用户是否需要将呼号下的所有非选中的未接收卡片改为先前已收
    }
  },
  mounted() {
    this.FetchData(this.searchCallsign,this.searchStart,this.searchEnd);
  },
  methods: {
    // 向后端请求数据
    FetchData(callsign,start,end,page=1,size=5) {
      this.$axios.get('/api/log/getList_admin',{
        params:{
          callsign: callsign,
          qsl_recv: '0',
          start: start,
          end: end,
          page: page,
          size: size
        },
        headers:{
          'token': localStorage.getItem('token')
        }
      }).then((response) => {
        if (response.data.code === '200') {
          this.logs = response.data.data.records;
          this.totalLogs = response.data.data.total;
          this.loading = false;
        } else {
          this.$message.error("请求数据失败，请稍后重试。(或者数据库不存在该条件下的数据)");
        }
      }).catch((error) => {
        this.$message.error('请求数据失败，请稍后重试。'+error.message);
      });
    },
    handleSearch() {
      this.loading = true;
      this.currentPage = 1; // 重置当前页码
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd);
    },
    handleBatchReceive() {
    this.$confirm('是否确认批量接收选中的QSL卡片？', '确认批量接收', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        // 执行批量接收逻辑
        for (const row of this.selectedRows) {
            const { id, callsign } = row;
            this.logText += `正在处理接收QSL卡片：ID=${id}, 呼号=${callsign}\n`;
            this.$axios.post(`/api/card/receive?id=${id}`, {}, {
                headers: {
                    'token': localStorage.getItem('token')
                }
            }).then((response) => {
                if (response.data.code === '200') {
                    this.logText += `接收成功：ID=${id}, 呼号=${callsign}\n`;
                    if (this.need_change) {
                        this.logText += `正在处理修改呼号=${callsign}的接收状态\n`;
                        this.$axios.post('/api/card/changeCallsignCardStatus', null, {
                            params: {
                                callsign: callsign,
                                type: 'receive',
                                number: '2'
                            },
                            headers: {
                                'token': localStorage.getItem('token')
                            }
                        }).then((response) => {
                            if (response.data.code === '200') {
                                this.FetchData('', this.searchStart, this.searchEnd,this.currentPage, this.pageSize);
                                this.logText += `呼号:${callsign},修改状态\n`;
                            } else {
                                this.logText += `呼号:${callsign},修改状态失败，错误：${response.data.message}\n`;
                            }
                        }).catch((error) => {
                            this.logText += `呼号:${callsign},批量接收失败，错误：${error.message}\n`;
                        });
                    }
                }
            }).catch((error) => {
                this.logText += `接收失败：ID=${id}, 呼号=${callsign}, 错误信息：${error.message}\n`;
            });
        }

        this.$message.success('批量接收成功！');
        this.logText += '批量接收完成！\n';
    }).catch(() => {
        this.$message.info('已取消批量接收');
    });
},
    handleCurrentChange(page) {
      this.currentPage = page;
      this.loading = true;
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd,page,this.pageSize);
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.loading = true;
      this.FetchData(this.searchCallsign, this.searchStart, this.searchEnd,this.currentPage,size);
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    }
  }
}

</script>