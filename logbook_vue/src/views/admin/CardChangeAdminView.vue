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
  </div>

</template>

<script>

export default {
  data() {
    return {
      cards: [],
      currentPage: 1,
      pageSize: 5,
      totalCards: 0,
      searchCallsign: '',
      loading: true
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
    }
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
