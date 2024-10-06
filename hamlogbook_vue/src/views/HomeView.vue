<template>
  <!-- 表格展示最近7日通联 -->
     <!-- 设置一个表格 -->
    <el-table :data="log"
      style="width: 100%"
      v-loading="loading"
      >
        <el-table-column prop="callsign" label="呼号">
            <template v-slot="scope">
            <el-button type="text" @click="handleCallsignClick(scope.row.idBase64)">
            {{ scope.row.callsign }}
            </el-button>
            </template>
        </el-table-column>
        <el-table-column prop="freq" label="频率">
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
        <el-table-column prop="mode" label="模式"></el-table-column>
        <el-table-column prop="deviceSelfId" label="我的设备">
          <template v-slot="scope">
          <el-button type="text" @click="handleDeviceClick(scope.row.deviceSelfId)">
            {{ scope.row.deviceSelfId }}
          </el-button>
          </template>
        </el-table-column>

        <el-table-column prop="antSelf" label="我的天馈"></el-table-column>
        <el-table-column prop="timeUtc" label="UTC时间"></el-table-column>
        <el-table-column prop="time" label="北京时间"></el-table-column>
        <el-table-column prop="rstSelf" label="我的信号报告"></el-table-column>
        <el-table-column prop="rstOthe" label="您的信号报告"></el-table-column>
        <el-table-column prop="watSelf" label="我的功率"></el-table-column>
        <el-table-column prop="watOthe" label="您的功率"></el-table-column>
        <el-table-column prop="deviceAntOther" label="您的设备"></el-table-column>
        <el-table-column prop="qthOtherJingwei" label="您的经纬度"></el-table-column>
        <el-table-column prop="qthOtherMeideng" label="您的梅登海德坐标"></el-table-column>
        <!-- QSL状态（0无需卡片，1未发，2已发，3签收） -->
        <el-table-column prop="qslStatus" label="卡片状态">
          <template v-slot="scope">
            <span v-if="scope.row.qslStatus === '0'">无需卡片</span>
            <span v-else-if="scope.row.qslStatus === '1'">暂未发出</span>
            <span v-else-if="scope.row.qslStatus === '2'">已发出</span>
            <span v-else-if="scope.row.qslStatus === '3'">已签收</span>
          </template>
        </el-table-column>

        <!-- QSL状态（0未收到，1已收到） -->
        <el-table-column prop="qslRecieveStatus" label="卡片接收状态">
          <template v-slot="scope">
            <span v-if="scope.row.qslRecieveStatus === '0'">未收到</span>
            <span v-else-if="scope.row.qslRecieveStatus === '1'">已收到</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="qslMailStatus" label="卡片邮寄状态">
          <template v-slot="scope">
            <span v-if="scope.row.qslMailStatus === '中国邮政平信' || scope.row.qslMailStatus === '卡片局'">
              {{ scope.row.qslMailStatus }}
            </span>
            <el-button v-else type="text" @click="handleQslMailStatus(scope.row.qslMailStatus)">
              {{ scope.row.qslMailStatus }}
            </el-button>
          </template>
        </el-table-column>

        <el-table-column prop="qslMailTrack" label="卡片状态追踪"></el-table-column>
        <el-table-column prop="note" label="Note"></el-table-column>
        <el-table-column prop="qslno" label="QSL卡片编号">
          <template v-slot="scope">
          <el-button type="text" @click="handleQslnoClick(scope.row.qslno)">
            {{ scope.row.qslno }}
          </el-button>
          </template>
        </el-table-column>
      </el-table>
</template>

<script>
import { Base64 } from 'js-base64';

export default{
  
  data() {
    return {
      log: [],
      loading: true
    }
  },
  mounted() {
    this.getLog()
  },
  methods: {
    getLog() {
      // 起始时间是7天前，结束时间是现在
      this.$axios.get('/api/log/getByTime',
        {
          params: {
            start: new Date(new Date().getTime() - 7 * 24 * 60 * 60 * 1000),
            end: new Date()
        }
      }
      ).then(res => {
        this.log = res.data.data
        this.loading = false
      })
    },
    handleCallsignClick(idBase64)
    {
      // 路由到/detail/:idBASE64
      idBase64 = Base64.encode(idBase64);
      this.$router.push(`/detail/${idBase64}`)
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
    handleQslMailStatus(status) {
        //调用express_api：/express_api
        //Header:X-APISpace-Token=truto4n01l117j28g70bk70na76qlina
        //Content-Type=application/json
        //请求方式：POST
        //参数cpCode：EMS
        //参数cpNo：status以空格分割的第二个
        //请求

        //axios请求数据
        this.$axios.post('https://eolink.o.apispace.com/wlgj1/paidtobuy_api/trace_search',{
          cpCode: 'EMS',
          mailNo: status.split(' ')[1]
        },{
          headers: {
          'X-APISpace-Token': 'truto4n01l117j28g70bk70na76qlina',
          'Content-Type': 'application/json'
        }
      }).then(res => {
        console.log(res.data)
          //如果未查询到数据，弹出提示
          if(!res.data){
            this.$message.error('未查询到快递信息')
            return
          }
          //弹出对话框
          let logisticsDetails = res.data.logisticsTrace.logisticsTraceDetailList.map(detail => 
            `<p>【 ${detail.areaName} 】 ${detail.desc}</p>`
          ).join('');
          this.$alert(
            '快递公司: ' + res.data.logisticsTrace.logisticsCompanyName + '<br>' +
            '快递单号: ' + res.data.logisticsTrace.mailNo + '<br>' +
            '快递状态: ' + res.data.logisticsTrace.theLastMessage + '<br>' +
            '快递详情: ' + res.data.logisticsTrace.logisticsStatusDesc+ '<br>' +
            '快递时间: ' + res.data.logisticsTrace.theLastTime + '<br>' +
            '快递追踪：' + logisticsDetails,
            '快递信息',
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
        })
    },
  }
}




</script>
