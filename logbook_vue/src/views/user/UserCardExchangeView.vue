<template>
  <div class="card-management">
    <h1>卡片管理</h1>
    <!-- 引入选择框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <span v-if="!selectedCallsign" style="color: red; margin-right: 10px;">请先选择呼号</span>
      <el-select v-model="selectedCallsign" placeholder="请选择呼号" style="width: 200px; margin-right: 10px;" @change="handleCallsignChange">
        <el-option
          v-for="callsign in callsigns"
          :key="callsign"
          :label="callsign"
          :value="callsign">
        </el-option>
      </el-select>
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
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[1, 3, 5]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalCards"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
</template>

<script>
import { jwtDecode } from "jwt-decode";
export default {
  data() {
    return {
      callsigns: [],
      selectedCallsign: '',
      cards: [],
      currentPage: 1,
      pageSize: 1,
      totalCards: 0,
      loading: true,
      userid: '',
    };
  },
  methods: {
    fetchCallsigns() {
      //获取用户绑定的呼号
      this.$axios.get('/api/callsignlink/getByUserid', {
        params: {
          userId: this.userid,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        //给个提示
        if (res.data.data.length === 0) {
          this.$message({
            message: '您还没有绑定呼号，请先绑定呼号',
            type: 'warning'
          });
          return;
        }
        //获取成功的话，遍历返回值的数据
        // 遍历返回值的数据
        this.callsigns = res.data.data.map((item) => {
          return item.callsign;
        });
        //如果有呼号，就默认选中第一个呼号
        if (this.callsigns.length > 0) {
          this.selectedCallsign = this.callsigns[0];
          this.fetchCards();
        }
      });
    },
    fetchCards() {
      this.cards= [];
      if (!this.selectedCallsign) return;
      this.loading = true;
      this.$axios.get('/api/card/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          callsign: this.selectedCallsign
        },
        headers: {
          token: localStorage.getItem('token')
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
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchCards();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchCards();
    },
    handleCallsignChange() {
      this.currentPage = 1;
      this.fetchCards();
    }
  },
  mounted() {
    this.userid = jwtDecode(localStorage.getItem('token')).userid
    this.fetchCallsigns();
    //首选选中呼号的第一个
    if (this.callsigns.length > 0) {
      this.selectedCallsign = this.callsigns[0];
      this.fetchCards();
    }
  }
};
</script>

<style>

</style>