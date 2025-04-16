<template>
  <div class="card-management">
    <h1>{{ $t('userCardExchangeView.title') }}</h1>
    <!-- 引入选择框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <span v-if="!selectedCallsign" style="color: red; margin-right: 10px;">
        {{ $t('userCardExchangeView.selectRequired') }}
      </span>
      <el-select
        v-model="selectedCallsign"
        :placeholder="$t('userCardExchangeView.selectPlaceholder')"
        style="width: 200px; margin-right: 10px;"
        @change="handleCallsignChange"
      >
        <el-option
          v-for="callsign in callsigns"
          :key="callsign"
          :label="callsign"
          :value="callsign"
        ></el-option>
      </el-select>
    </div>

    <!-- 引入表格 -->
    <el-table
      :data="cards"
      :empty-text="$t('userCardExchangeView.messages.noData')"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column
        prop="callsign"
        :label="$t('userCardExchangeView.table.callsign')"
        min-width="100"
      ></el-table-column>
      <el-table-column
        prop="receive"
        :label="$t('userCardExchangeView.table.receiveStatus')"
        min-width="100"
      >
        <template v-slot="scope">
          <el-tag
            v-if="scope.row.receive === '0'"
            type="danger"
          >
            {{ $t('userCardExchangeView.status.receive.notReceived') }}
          </el-tag>
          <el-tag v-else type="success">
            {{ $t('userCardExchangeView.status.receive.received') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="send"
        :label="$t('userCardExchangeView.table.sendStatus')"
        min-width="100"
      >
        <template v-slot="scope">
          <el-tag
            v-if="scope.row.send === '0'"
            type="danger"
          >
            {{ $t('userCardExchangeView.status.send.notSent') }}
          </el-tag>
          <el-tag
            v-else-if="scope.row.send === '1'"
            type="success"
          >
            {{ $t('userCardExchangeView.status.send.sent') }}
          </el-tag>
          <el-tag v-else type="info">
            {{ $t('userCardExchangeView.status.send.noNeed') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="updateTime"
        :label="$t('userCardExchangeView.table.lastUpdateTime')"
        min-width="150"
      >
        <template v-slot="scope">
          <span v-if="scope.row.updateTime === null">
            {{ $t('userCardExchangeView.status.noRecord') }}
          </span>
          <span v-else>{{ new Date(scope.row.updateTime).toLocaleDateString() }}</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="number"
        :label="$t('userCardExchangeView.table.receivedCount')"
        min-width="150"
      ></el-table-column>
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[1, 3, 5]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalCards"
      :total-text="$t('userCardExchangeView.pagination.total', { total: totalCards })"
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
      this.$axios
        .get('/api/callsignlink/getByUserid', {
          params: {
            userId: this.userid,
          },
          headers: {
            token: localStorage.getItem('token'),
          },
        })
        .then((res) => {
          if (res.data.data.length === 0) {
            this.$message({
              message: this.$t('userCardExchangeView.messages.noCallsignBound'),
              type: 'warning',
            });
            return;
          }
          this.callsigns = res.data.data.map((item) => item.callsign);
          if (this.callsigns.length > 0) {
            this.selectedCallsign = this.callsigns[0];
            this.fetchCards();
          }
        });
    },
    fetchCards() {
      this.cards = [];
      if (!this.selectedCallsign) return;
      this.loading = true;
      this.$axios
        .get('/api/card/getList', {
          params: {
            currentPage: this.currentPage,
            pageSize: this.pageSize,
            callsign: this.selectedCallsign,
          },
          headers: {
            token: localStorage.getItem('token'),
          },
        })
        .then((response) => {
          this.cards = response.data.data.records;
          this.totalCards = response.data.data.total;
          this.loading = false;
        })
        .catch((error) => {
          console.error('There was an error fetching the cards:', error);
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
    },
  },
  mounted() {
    this.userid = jwtDecode(localStorage.getItem('token')).userid;
    this.fetchCallsigns();
    if (this.callsigns.length > 0) {
      this.selectedCallsign = this.callsigns[0];
      this.fetchCards();
    }
  },
};
</script>

<style>
</style>