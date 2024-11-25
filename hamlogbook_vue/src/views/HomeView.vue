<template>
  <HeaderView></HeaderView>
  <!-- 添加一个介绍卡片 -->
  <el-card class="show" shadow="hover">
    <div class="clearfix">
      <span>欢迎使用BG2GBQ的通联日志管理系统</span>
    </div>
    <div class="clearfix">
      <span>本系统用于记录通信日志，管理设备信息，发送QSL卡片</span>
    </div>
  </el-card>
  <el-watermark :font="font"  content="BG2GBQ的通联日志管理系统">
  <div class="show" v-loading="loading">
    <!-- 分页 -->
    <el-table 
      :data="logs"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      :row-style="{ height: '100px' }"
      >
        <el-table-column prop="callsign" label="呼号" width="90" >
        </el-table-column>
        <el-table-column prop="time" label="北京时间（UTC+08:00）" width="180">
        <template v-slot="scope">
          {{ new Date(scope.row.time).toLocaleString("zh-CN", { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit' }) }}
        </template>
        </el-table-column>
        <el-table-column prop="freq" label="频率" width="90">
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
        <el-table-column prop="mode" label="模式" width="90">
        </el-table-column>
        <el-table-column prop="deviceSelfId" label="我的设备" width="80">
          <template v-slot="scope">
          <el-button type="text" @click="handleDeviceClick(scope.row.deviceSelfId)">
            {{ scope.row.deviceSelfId }}
          </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="region" label="国家或地区" width="100">
          <!-- 插入国家旗帜图片 -->
          <template v-slot="scope">
            <img :src="`https://flagsapi.com/${scope.row.region}/flat/64.png`" alt="国家或地区" style="width: 64px; height:64px;">
          </template>
        </el-table-column>
        <el-table-column prop="qslStatus" label="QSL发送状态" width="140">
          <!-- 如果qslStatus==1 -->
          <template v-slot="scope">
            <el-tag v-if="scope.row.qslStatus == 1" type="danger">未发送</el-tag>
            <el-tag v-else-if="scope.row.qslStatus == 2" type="warning">已发送</el-tag>
            <el-tag v-else-if="scope.row.qslStatus == 3" type="success">已签收</el-tag>
            <el-tag v-else-if="scope.row.qslStatus == 0" type="info">无需卡片</el-tag>
            <el-tag v-else-if="scope.row.qslStatus == 4" type="info">先前已发</el-tag>
          </template>

        </el-table-column>
      <el-table-column prop="qslRecieveStatus" label="QSL接收状态" width="140">
            <template v-slot="scope">
              <el-tag v-if="scope.row.qslRecieveStatus == 0" type="danger">未收到</el-tag>
              <el-tag v-else-if="scope.row.qslRecieveStatus == 1" type="success">已收到</el-tag>
              <el-tag v-else-if="scope.row.qslRecieveStatus == 2" type="info">先前已收</el-tag>
            </template>
      </el-table-column>
        <el-table-column prop="qslno" label="QSL卡片" width="100">
          <template v-slot="scope">
          <!-- 点击按钮查看详情 -->
          <el-button v-if="scope.row.qslno!==null" type="text" @click="handleQslnoClick(scope.row.qslno)">
            {{ scope.row.qslno }}
          </el-button>
          <!-- 如果qslNO==null，显示暂无数据 -->
          <span v-if="scope.row.qslno==null">暂无数据</span>
          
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
import HeaderView from './HeaderView.vue';
export default {
  name: 'HomeView',
  components: {
    HeaderView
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
    this.getLog(5,1)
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
      this.$axios.get('/api/log/getList',{
        params: {
          size: size || this.pageSize,
          page: page || this.currentPage
        }
      }
      ).then(res => {
        this.logs = res.data.data.records
        this.total = res.data.data.total
        this.pageSize = res.data.data.size
        this.loading = false
      })
    },
    handleSizeChange(val) {
      this.getLog(val, this.currentPage)
    },
    handleCurrentChange(val) {
      this.getLog(this.pageSize, val)
    },
    
    handleDeviceClick(id) {
      //axios请求数据
      this.$axios.get('/api/device/getById?id='+id).then(res => {
        //如果没查询到数据，弹出提示
        if(!res.data.data){
          this.$message.error('未查询到设备信息')
          return
        }
        //弹出对话框
        this.$alert(
          '设备ID: ' + res.data.data.dno + '<br>' + '设备名称: ' + res.data.data.deviceName,
          '设备信息',
          {
            confirmButtonText: '确定',
            dangerouslyUseHTMLString: true
          }
        );
      })
    },
    handleQslnoClick(qslNo)
    {
      //axios请求数据
      this.$axios.get('/api/qsl/getByQslno?qslno='+qslNo).then(res => {
        //如果未查询到数据，弹出提示
        if(!res.data.data){
          this.$message.error('未查询到QSL卡片信息')
          return
        }
        //弹出对话框
        this.$alert(
          'QSL卡片编号: ' + res.data.data.qslno + '<br>' +
          'QSL卡片预览: <br>' +
          //图片预览
          '<img src="' + res.data.data.link + '" style="width: 100%; height: auto;">',
          {
            confirmButtonText: '确定',
            dangerouslyUseHTMLString: true
          }
          //点击cancel按钮，关闭对话框
        ).catch(() => {
          this.$message({
            type: 'info',
            message: '关闭查看窗口'
          });
        }
        );
      })
    },
    handleFreqClick(freq) {
      //axios请求数据
      this.$axios.get('/api/freq/getByName?name='+freq).then(res => {
        //如果未查询到数据，弹出提示
        if(!res.data.data){
          this.$alert(
          '未查询到频率信息',
          '频率信息',
          {
            confirmButtonText: '确定',
          }
        );
        }
        //如果查询到数据，弹出对话框
        if(res.data.data)
        {
        //弹出对话框
        this.$alert(
          '名称: ' + res.data.data.name + '<br>' +
          '发送频率: ' + res.data.data.freqS + '<br>' +
          '接收频率: ' + res.data.data.freqR + '<br>' +
          '模式: ' + res.data.data.frMode + '<br>' +
          '备注: ' + res.data.data.note,
          '频率信息',
          {
            confirmButtonText: '确定',
            dangerouslyUseHTMLString: true
          }
        ).catch(() => {
          this.$message({
            type: 'info',
            message: '关闭查看窗口'
          });
        }
        );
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