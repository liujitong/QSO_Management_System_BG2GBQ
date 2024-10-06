 <template>
 <!-- 设置一个表格 -->
  <el-table :data="[log]"
  style="width: 100%"
  v-loading="loading"
  >
    <el-table-column v-if="this.loading===true" prop="callsign" label="呼号">****</el-table-column>
    <el-table-column v-else prop="callsign" label="呼号"></el-table-column>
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
    <el-table-column prop="qslno" label="QSL卡片编号">
      <template v-slot="scope">
      <el-button type="text" @click="handleQslnoClick(scope.row.qslno)">
        {{ scope.row.qslno }}
      </el-button>
      </template>
    </el-table-column>
  </el-table>

  <div v-if="this.loading===false">
  <el-result
        icon="success"
        title="您已签收"
        v-if = "this.log.qslStatus==='3'"
        sub-title="谢谢您的通联"
      >
      </el-result>
      <el-result
        icon="warning"
        title="您还未签收，但已发出"
        v-if = "this.log.qslStatus==='2'"
        sub-title="请注意查收，如您已经收到，烦请填写表单并签收（表单内容如涉及隐私，可不填写，直接提交）"
      >
      </el-result>
      <el-result
        icon="error"
        title="您的QSL卡片还未发出"
        v-if = "this.log.qslStatus==='1'"
        sub-title="请耐心等待，如果您不需要QSL卡片，烦请填写表单并提交（表单内容如涉及隐私，可不填写，直接提交），我将不会寄出卡片"
      >
      </el-result>
      <el-result
        icon="info"
        title="您无需QSL卡片"
        v-if = "this.log.qslStatus==='0'"
        sub-title="谢谢您的通联"
      >
    </el-result>
  </div>

</template>

<style scoped>


  .demo-border .text {
    width: 15%;
  }
  .demo-border .line {
    width: 70%;
  }
  .demo-border .line div {
    width: 100%;
    height: 0;
    border-top: 1px solid var(--el-border-color);
  }
  .demo-border .line .dashed {
    border-top: 2px dashed var(--el-border-color);
  }
</style>

<script>
import { Base64 } from 'js-base64';


export default {
  name: 'DetailCom',
  props: {
    msg: String
  },
  created(){
    //请求后端数据
    this.loading = true;
    //获取当前页面的id
    let id = this.$route.params.id;
    //解码base64
    id = Base64.decode(id);
    this.$axios.get('/api/log/getById',
      {
        params: {
          id: id
        }
      }).then(res => {
        this.log = res.data.data;
        this.loading = false;
      }).catch(err => {
        console.log(err);
      });
  },
  data() {
    return {
      callsign_input:"",
      log:{
      callsign: "",
      freq: "",
      mode: "",
      deviceSelfId: "",
      antSelf: "",
      timeUtc: "",
      time: "",
      rstSelf: "",
      rstOthe: "",
      watSelf: "",
      watOthe: "",
      deviceAntOther: "",
      qthOtherJingwei: "",
      qthOtherMeideng: "",
      qslStatus: "",
      qslRecieveStatus: "",
      qslMailStatus: "",
      qslMailTrack: "",
      note: "",
      qslno: ""
      }
    };
  },
  methods: {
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