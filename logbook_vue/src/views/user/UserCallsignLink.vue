<template>
  <div class="card">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>{{ $t('userCallsignLink.boundCallsigns') }}</span>
        </div>
      </template>
      <p v-for="callsign in callsigns" :key="callsign" class="text item">{{ callsign }}</p>
      <template #footer>
        <el-button type="primary" @click="handleCreate">{{ $t('userCallsignLink.applyButton') }}</el-button>
      </template>
    </el-card>
  </div>
  <el-card class="box-card" style="margin-top: 20px;">
    <template #header>
      <div class="card-header">
        <span>{{ $t('userCallsignLink.pendingApplications') }} {{ $t('userCallsignLink.limitedRecords') }}</span>
      </div>
    </template>
    <el-table :data="callsignApplys" style="width: 100%" v-if="callsignApplys.length > 0">
      <el-table-column prop="callsign" :label="$t('userCallsignLink.callsignLabel')"></el-table-column>
      <el-table-column :label="$t('userCallsignLink.latestProcessTime')" min-width="100">
      <template v-slot="scope">
        {{ new Date(scope.row.time).toLocaleDateString() }}
      </template>
      </el-table-column>
      <el-table-column :label="$t('userCallsignLink.statusLabel')" min-width="100">
      <template v-slot="scope">
        <el-tag v-if="scope.row.status === '0'" type="info">{{ $t('userCallsignLink.status.pending') }}</el-tag>
        <el-tag v-if="scope.row.status === '1'" type="success">{{ $t('userCallsignLink.status.approved') }}</el-tag>
        <el-tag v-if="scope.row.status === '2'" type="danger">{{ $t('userCallsignLink.status.rejected') }}</el-tag>
      </template>
      </el-table-column>
    </el-table>
    <div v-else class="no-data">
      {{ $i18n.locale === 'zhCn' ? '暂无数据' : 'No Data' }}
    </div>
    <template #footer>
      <span>{{ $t('userCallsignLink.adminEmail') }}：<a href="mailto:bg2gbq@mlxkj.xyz">bg2gbq@mlxkj.xyz</a></span>
    </template>
  </el-card>
  <el-dialog :title="$t('userCallsignLink.applyDialogTitle')" v-model="createDialogVisible">
    <el-form>
      <el-form-item :label="$t('userCallsignLink.callsignLabel')" class="mb-3">
        <el-input v-model="callsign" :placeholder="$t('userCallsignLink.placeholderCallsign')"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="createDialogVisible = false">{{ $t('userCallsignLink.cancelButton') }}</el-button>
        <el-button type="primary" @click="handleCreateConfirm">{{ $t('userCallsignLink.confirmButton') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { jwtDecode } from "jwt-decode";
export default {
  data() {
    return {
      userid: "",
      callsigns: [],
      callsignApplys: [],
      callsign: "",
      createDialogVisible: false,
    };
  },
  methods: {
    handleCreate() {
      this.createDialogVisible = true;
    },
    handleCreateConfirm() {
      if (!this.callsign) {
        this.$message({
          message: this.$t('userCallsignLink.messages.emptyCallsign'),
          type: 'warning',
        });
        return;
      }
      this.$axios.post('/api/callsignapply/add', {
        callsign: this.callsign,
        userid: this.userid,
      }, {
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then(response => {
        if (response.data.code !== '200') {
          this.$message({
            message: response.data.msg || this.$t('userCallsignLink.messages.applyExist'),
            type: 'error',
          });
          return;
        }
        this.$message({
          message: this.$t('userCallsignLink.messages.applySuccess'),
          type: 'success',
        });
        this.createDialogVisible = false;
        this.fetchCallsignApply();
      }).catch(error => {
        console.error("There was an error creating the callsign apply:", error);
        this.$message({
          message: this.$t('userCallsignLink.messages.applyFailed'),
          type: 'error',
        });
      });
    },
    fetchCallsigns() {
      this.$axios.get('/api/callsignlink/getByUserid', {
        params: {
          userId: this.userid,
        },
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then((res) => {
        this.callsigns = res.data.data.map((item) => item.callsign);
      });
    },
    fetchCallsignApply() {
      this.$axios.get('/api/callsignapply/getList', {
        params: {
          page: 1,
          pageSize: 10,
          userId: this.userid,
        },
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then(response => {
        this.callsignApplys = response.data.data.records.map((item) => ({
          callsign: item.callsign,
          status: item.applyStatus,
          time: item.updateTime,
        }));
      }).catch(error => {
        console.error("There was an error fetching the callsign apply:", error);
      });
    },
  },
  mounted() {
    const token = localStorage.getItem('token');
    if (token) {
      const info = jwtDecode(token);
      this.userid = info.userid;
    }
    this.fetchCallsigns();
    this.fetchCallsignApply();
  },
};
</script>

<style scoped>
.mb-3 {
  margin-bottom: 1rem;
}
</style>
