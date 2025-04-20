<template>
  <HeaderView></HeaderView>
  <!-- 添加一个介绍卡片 -->

  <el-card class="show" shadow="hover">
    <div class="clearfix">
      <span>{{ $t('logbook.common.welcome') }}</span>
    </div>
    <div class="clearfix">
      <span>{{ $t('logbook.common.systemDesc') }}</span>
    </div>
  </el-card>
  <el-watermark :font="font" :content="$t('logbook.common.watermark', { default: 'BG2GBQ的通联日志管理系统' })">
  <div class="show" v-loading="loading">
    <!-- 分页 -->
    <el-table 
      :data="logs"
      :empty-text="$t('logbook.common.noData')"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      :row-style="{ height: '100px' }"
      >
        <el-table-column :prop="'callsign'" :label="$t('logbook.columns.callsign')" width="90" >
        </el-table-column>
        <el-table-column :prop="'time'" :label="$t('logbook.columns.time')" width="180">
        <template v-slot="scope">
            {{ scope.row.time }}
        </template>
        </el-table-column>
        <el-table-column :prop="'freq'" :label="$t('logbook.columns.freq')" width="90">
          <template v-slot="scope">
          <template v-if="isNaN(scope.row.freq)">
            <el-button type="text" @click="handleFreqClick(scope.row.freq)">
            {{ scope.row.freq }}
            </el-button>
          </template>
          <template v-else>
            {{ parseFloat(scope.row.freq).toFixed(4) }}
          </template>
          </template>
        </el-table-column>
        <el-table-column :prop="'mode'" :label="$t('logbook.columns.mode')" width="90">
        </el-table-column>
        <el-table-column :prop="'deviceId'" :label="$t('logbook.columns.deviceId')" width="80">
          <template v-slot="scope">
          <el-button type="text" @click="handleDeviceClick(scope.row.deviceId)">
            {{ scope.row.deviceId }}
          </el-button>
          </template>
        </el-table-column>
        <el-table-column :prop="'region'" :label="$t('logbook.columns.region')" width="100">
        <!-- 国家旗帜 -->
            <template v-slot="scope">
            <img :src="'https://flagsapi.com/' + scope.row.region + '/flat/64.png'">
            </template>
        </el-table-column>
        <el-table-column :prop="'qslSend'" :label="$t('logbook.columns.qslSend')" width="140">
          <!-- 如果qslSend==1 -->
          <template v-slot="scope">
            <el-tag v-if="scope.row.qslSend == 1" type="danger">{{ $t('logbook.qslStatus.send.1') }}</el-tag>
            <el-tag v-else-if="scope.row.qslSend == 2" type="warning">{{ $t('logbook.qslStatus.send.2') }}</el-tag>
            <el-tag v-else-if="scope.row.qslSend == 3" type="success">{{ $t('logbook.qslStatus.send.3') }}</el-tag>
            <el-tag v-else-if="scope.row.qslSend == 0" type="info">{{ $t('logbook.qslStatus.send.0') }}</el-tag>
            <el-tag v-else-if="scope.row.qslSend == 4" type="info">{{ $t('logbook.qslStatus.send.4') }}</el-tag>
          </template>

        </el-table-column>
      <el-table-column :prop="'qslReceive'" :label="$t('logbook.columns.qslReceive')" width="140">
            <template v-slot="scope">
              <el-tag v-if="scope.row.qslReceive == 0" type="danger">{{ $t('logbook.qslStatus.receive.0') }}</el-tag>
              <el-tag v-else-if="scope.row.qslReceive == 1" type="success">{{ $t('logbook.qslStatus.receive.1') }}</el-tag>
              <el-tag v-else-if="scope.row.qslReceive == 2" type="info">{{ $t('logbook.qslStatus.receive.2') }}</el-tag>
            </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 15, 20]"
        :size="size"
        :disabled="disabled"
        :background="background"
        :layout="computedLayout"
        :total="Number(total)"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

  </div>
</el-watermark>
</template>
<style scoped>

/* 对于小于1050px设备 */
@media screen and (max-width: 1050px) {
  .el-table {
    width: 100%;
    display: flex;
    overflow: auto;
  }
  .pagination {
    margin: 20px;
    display: flex;
    justify-content: center;
    width:100%;
    }
}
/* 对于大于1050px的设备 */
@media screen and (min-width: 1050px) {
  .show {
  margin: 20px;
  align-self: center;
}
.el-table {
  width: 100%;
  margin: 20px;
  justify-content: center;
  display: flex;
}
.pagination {
  margin: 20px;
  justify-content: center;
  display: flex;
}
}
</style>

<script>
import HeaderView from '@/components/Header.vue'
export default {
  name: 'HomeView',
  components: {
    HeaderView,
  },
  data() {
    return {
      logs: [{}],
      currentPage: 1,
      pageSize: 5,
      size: 'small',
      disabled: false,
      background: true,
      total: 0,
      loading: true
    }
  },
  created() {
    this.getLog(5, 1)
  },
  computed: {
    computedLayout() {
      const isSmallScreen = window.innerWidth < 1050;
      return isSmallScreen
        ? 'prev, pager, next' // 不包含 'sizes'
        : 'total, sizes, prev, pager, next, jumper'; // 包含 'sizes'
    }
  },
  mounted() {
    // 添加事件监听器，以便在窗口大小变化时更新 layout
    window.addEventListener('resize', this.updateLayout);
  },
  beforeUnmount() {
    // 移除事件监听器
    window.removeEventListener('resize', this.updateLayout);
  },
  methods: {
    getLog(size, page) {
      this.$axios.get('/api/log/getListPublic', {
        params: {
          size: size || this.pageSize,
          page: page || this.currentPage
        }
      }).then(res => {
        this.logs = res.data.data.records
        this.total = res.data.data.total
        this.pageSize = res.data.data.size
        this.loading = false
      })
    },
    handleSizeChange(val) {
      this.loading = true
      this.getLog(val, this.currentPage)
    },
    handleCurrentChange(val) {
      this.loading = true
      this.getLog(this.pageSize, val)
    },
    handleDeviceClick(id) {
      //axios请求数据
      this.$axios.get('/api/device/getById?id=' + id).then(res => {
        //如果没查询到数据，弹出提示
        if (!res.data.data) {
          this.$message.error(this.$t('logbook.messages.noDeviceInfo'))
          return
        }
        //弹出对话框
        this.$alert(
          this.$t('logbook.deviceFields.id') + ': ' + res.data.data.dno + '<br>' +
          this.$t('logbook.deviceFields.name') + ': ' + res.data.data.deviceName,
          this.$t('logbook.dialogTitles.deviceInfo'),
          {
            confirmButtonText: this.$t('logbook.messages.confirmButtonText'),
            dangerouslyUseHTMLString: true
          }
        );
      })
    },
    handleFreqClick(freq) {
      //axios请求数据
      this.$axios.get('/api/freq/getByName?name=' + freq).then(res => {
        //如果未查询到数据，弹出提示
        if (!res.data.data) {
          this.$alert(
            this.$t('logbook.messages.noFreqInfo'),
            this.$t('logbook.dialogTitles.freqInfo'),
            {
              confirmButtonText: this.$t('logbook.messages.confirmButtonText'),
            }
          );
        }
        //如果查询到数据，弹出对话框
        if (res.data.data) {
          //弹出对话框
          this.$alert(
            this.$t('logbook.freqFields.name') + ': ' + res.data.data.name + '<br>' +
            this.$t('logbook.freqFields.freqS') + ': ' + res.data.data.freqS + '<br>' +
            this.$t('logbook.freqFields.freqR') + ': ' + res.data.data.freqR + '<br>' +
            this.$t('logbook.freqFields.mode') + ': ' + res.data.data.frMode + '<br>' +
            this.$t('logbook.freqFields.note') + ': ' + res.data.data.note,
            this.$t('logbook.dialogTitles.freqInfo'),
            {
              confirmButtonText: this.$t('logbook.messages.confirmButtonText'),
              dangerouslyUseHTMLString: true
            }
          ).catch(() => {
            this.$message({
              type: 'info',
              message: this.$t('logbook.messages.closeAlert')
            });
          });
        }
      })
    },
    updateLayout() {
      // 由于 computed 属性会自动更新，这里实际上不需要手动做任何事情。
      // 但如果你想在 layout 变化时执行其他逻辑，可以在这里添加代码。
      // 例如，你可以打印一条消息来调试。
      console.log('Window resized, layout may have changed.');
    },
  }
}
</script> 