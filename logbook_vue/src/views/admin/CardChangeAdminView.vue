<template>
  <div class="card-management">
    <h1>卡片收发管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchCallsign" placeholder="请输入呼号" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 引入表格 -->
    <el-table
      :data="cards"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="callsign" label="呼号" min-width="100"></el-table-column>
      <el-table-column prop="receive" label="来卡状态" min-width="100">
        <template v-slot="scope">
            <el-tag v-if="scope.row.receive === '0'" type="danger">未收</el-tag>
            <el-tag v-else type="success">已收</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="send" label="发卡状态" min-width="100">
        <template v-slot="scope">
            <el-tag v-if="scope.row.send === '0'" type="danger">未发卡</el-tag>
            <el-tag v-else-if="scope.row.send === '1'" type="success">已发卡</el-tag>
            <el-tag v-else type="info">无需发卡</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="最新更新时间" min-width="150">
        <template v-slot="scope">
          <!-- 如果是null 显示未记录-->
          <span v-if="scope.row.updateTime === null">未记录</span>
          <span v-else>{{ new Date(scope.row.updateTime).toLocaleDateString() }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="number" label="收到卡片数量" min-width="150"></el-table-column>
      <!-- 引入两个操作按钮，分别是：批量发卡和批量收卡 -->
      <el-table-column label="操作" width="250">
        <template v-slot="scope">
          <el-button type="primary" size="small" @click="handleRec(scope.row)">批量收卡</el-button>
          <el-button type="danger" size="small" @click="handleSend(scope.row)">批量发卡</el-button>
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
      :total="totalCards"
      style="margin-top: 20px; text-align: right;"
    />
  </div >

  <div style="margin-top: 20px;">
      <!-- 引入两个按钮，分别是：获取所有已发卡但在log表中存在发送状态为未发卡的呼号按钮，获取所有已收卡但log表中存在发送状态为未收卡的呼号按钮 -->
  <el-button type="primary" @click="fetchHaveSend">获取已发卡但log表未发卡的呼号</el-button>
  <el-button type="primary" @click="fetchHaveRec">获取已收卡但log表未收卡的呼号</el-button>
  </div>
    
    <div style="margin-top: 20px; display: flex; justify-content: center;">
      <el-input type="textarea" :value="callsigns" placeholder="获取到的呼号" ></el-input>
    </div>  
    <!-- 添加按钮，对所有已收卡/发卡但log表中存在发送状态为未发/收卡的呼号进行批量操作 -->
    <div style="margin-top: 20px; display: flex; justify-content: center;">
      <el-button type="primary" @click="handleProcess">批量收/发卡</el-button>
    </div>

</template>

<script>
import { postRequest } from '../../utils/axios_token.js';
export default {
  data() {
    return {
      cards: [],
      currentPage: 1,
      pageSize: 5,
      totalCards: 0,
      searchCallsign: '',
      loading: true,
      callsigns: [],//获取所有已收卡/发卡但log表中存在发送状态为未发/收卡的呼号
      callsigns_area:'',//获取到的呼号
      type_get: ' ',//获取的类型，默认是收卡
    };
  },
  methods: {
    fetchCards() {
      if (this.searchCallsign) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/card/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        this.cards = response.data.data.records;
        this.totalCards = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the cards:", error);
        this.loading = false;
      });
    },
    fetchHaveRec() {
      this.type_get = 'receive';
      this.$axios.get("/api/card/getAllReceiveCard", {
      headers: {
        'token': localStorage.getItem('token')
      }
      }).then(response => {
      this.callsigns = response.data.data;
      this.splitCallsigns(this.callsigns);
      }).catch(error => {
      console.error("There was an error fetching received cards:", error);
      });
    },
    fetchHaveSend() {
      this.type_get = 'send';
      this.$axios.get("/api/card/getAllSendCard", {
      headers: {
        'token': localStorage.getItem('token')
      }
      }).then(response => {
      this.callsigns = response.data.data;
      this.splitCallsigns(this.callsigns);
      }).catch(error => {
      console.error("There was an error fetching sent cards:", error);
      });
    },
    // 分割呼号函数
    splitCallsigns(callsigns) {
      return callsigns.split(',').map(callsign => callsign.trim()).filter(callsign => callsign !== '');
    },
    handleProcess() {
      if (this.type_get == 'receive') {
      // 询问是否批量收卡
      this.$confirm('是否对所有已收卡但log表中存在发送状态为未收卡的呼号进行批量收卡？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 确认批量收卡，遍历每一个callsign并发送请求
        const promises = this.callsigns.map(callsign => {
          return postRequest("/api/card/changeCallsignCardStatus", {
        callsign: callsign,
        type: 'receive',
        number: '2'
          });
        });

        // 等待所有请求完成
        Promise.all(promises)
          .then(() => {
        this.$message({
          message: "批量收卡完成",
          type: "success"
        });
        this.callsigns = []; // 清空呼号列表
              this.callsigns_area = ''; // 清空呼号文本框
              // 发卡成功，刷新页面
              this.fetchCards();
              this.fetchHaveSend();
          })
          .catch(() => {
        this.$message({
          message: "发生错误或者数据库中无需要修改的日志",
          type: "error"
        });
          });
      }).catch(() => {
        // 点击取消，无需任何操作
      });
      } else if (this.type_get == 'send') {
        // 询问是否批量发卡
        this.$confirm('是否对所有已发卡但log表中存在发送状态为未发卡的呼号进行批量发卡？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // 确认批量发卡，遍历每一个callsign并发送请求
          const promises = this.callsigns.map(callsign => {
            return postRequest("/api/card/changeCallsignCardStatus", {
              callsign: callsign,
              type: 'send',
              number: '4'
            });
          });

          // 等待所有请求完成
          Promise.all(promises)
            .then(() => {
              this.$message({
                message: "批量发卡完成",
                type: "success"
              });
              this.callsigns = []; // 清空呼号列表
              this.callsigns_area = ''; // 清空呼号文本框
              // 发卡成功，刷新页面
              this.fetchCards();
              this.fetchHaveSend();
            })
            .catch(() => {
              this.$message({
                message: "发生错误或者数据库中无需要修改的日志",
                type: "error"
              });
            });
        }).catch(() => {
          // 点击取消，无需任何操作
        });
        
      }
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchCards();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchCards();
    },
    handleSearch() {
      this.loading = true;
      this.$axios.get('/api/card/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          callsign: this.searchCallsign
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
          this.cards = [];
          this.totalCards = 0;
          this.loading = false;
          return;
        }
        this.cards = response.data.data.records;
        this.totalCards = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the cards:", error);
        this.loading = false;
      });
    },
    handleRec(row) {
      // 获取改行呼号
      const callsign = row.callsign;
      // 获取本行收卡状态
      const receive = row.receive;
      //如果售卡状态为0，提示不可以对未收卡片进行操作
      if (receive === '0') {
        this.$message({
          message: '呼号'+callsign+'未收卡，请先收卡',
          type: 'warning'
        });
        return;
      }
      // 如果已收卡，提示是否收卡
      if (receive === '1') {
        // 询问是否需要收卡
        this.$confirm('呼号'+callsign+'已收卡'+row.number+'次，是否需要对该呼号所有未收卡卡片设置为卡片已收？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // 确认收卡，发送请求
          postRequest("/api/card/changeCallsignCardStatus", {
            callsign: callsign,
            type: 'receive',
            number: '2'
          }, "批量收卡完成", "发生错误或者数据库中无需要修改的日志", () => {
            // 收卡成功，刷新页面
            this.fetchCards();
          });
        }).catch(() => {
          // 点击取消，无需任何操作
        });
      }
    },
    handleSend(row) {
    // 获取改行呼号
    const callsign = row.callsign;
    // 获取本行发卡状态
    const send = row.send;
    //如果发卡状态为0，提示不可以对未发卡片进行操作
    if (send === '0') {
      this.$message({
        message: '呼号'+callsign+'无发卡记录，请先发卡',
        type: 'warning'
      })
    }
    // 如果发卡状态为1，提示是否发卡
    if (send === '1') {
      // 询问是否需要发卡
      this.$confirm('呼号'+callsign+'已发卡，是否需要对该呼号所有未发卡卡片设置为卡片已发？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 确认发卡，发送请求
        postRequest("/api/card/changeCallsignCardStatus", {
          callsign: callsign,
          type: 'send',
          number: '4'
        }, "批量发卡完成", "发生错误或者数据库中无需要修改的日志", () => {
          // 发卡成功，刷新页面
          this.fetchCards();
        });
      }).catch(() => {
        // 点击取消，无需任何操作
      });
    }
  },
  },

  mounted() {
    this.fetchCards();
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
