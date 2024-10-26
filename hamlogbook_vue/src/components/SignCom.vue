<template>
  <HeaderView></HeaderView>
  <!-- 一个表单：收集呼号 -->
  <div style="display: flex; justify-content: center;" v-if="this.loading===true">
    <!-- 提示语 -->
    <el-card shadow="hover" style="max-width: 500px; width: 100%;">
      <span>确认您的呼号（字母全大写）</span>
      <el-form :model="callsign_input" label-width="80px" @submit.prevent="handleSubmit">
        <el-form-item label="呼号确认">
          <el-input v-model="callsign_input" placeholder="请输入呼号" ></el-input>
        </el-form-item>
      </el-form>
      <el-button type="primary" @keyup.enter="getLog" @click="getLog" >确定</el-button>
      <template #footer>请填写完整呼号，如果您在换卡时留存如/2的后缀，请一并加上</template>
    </el-card>
  </div>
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
    <!-- 国内不适用UTC时间 -->
    <!-- <el-table-column prop="timeUtc" label="UTC时间"></el-table-column> -->
    <el-table-column prop="time" label="北京时间"></el-table-column>
    <el-table-column prop="rstSelf" label="我的信号报告"></el-table-column>
    <el-table-column prop="rstOthe" label="您的信号报告"></el-table-column>
    <el-table-column prop="watSelf" label="我的功率"></el-table-column>
    <el-table-column prop="watOthe" label="您的功率"></el-table-column>
    <el-table-column prop="deviceAntOther" label="您的设备"></el-table-column>
    <el-table-column prop="qthOtherJingwei" label="您的经纬度"></el-table-column>
    <el-table-column prop="qthOtherMeideng" label="您的网格"></el-table-column>
    <!-- QSL状态（0无需卡片，1未发，2已发，3签收）
    <el-table-column prop="qslStatus" label="卡片状态">
      <template v-slot="scope">
        <span v-if="scope.row.qslStatus === '0'">无需卡片</span>
        <span v-else-if="scope.row.qslStatus === '1'">暂未发出</span>
        <span v-else-if="scope.row.qslStatus === '2'">已发出</span>
        <span v-else-if="scope.row.qslStatus === '3'">已签收</span>
      </template>
    </el-table-column> -->

    <!-- QSL状态（0未收到，1已收到）
    <el-table-column prop="qslRecieveStatus" label="卡片接收状态">
      <template v-slot="scope">
        <span v-if="scope.row.qslRecieveStatus === '0'">未收到</span>
        <span v-else-if="scope.row.qslRecieveStatus === '1'">已收到</span>
      </template>
    </el-table-column> -->
        
    <el-table-column prop="qslMailStatus" label="卡片邮寄方式">
      <template v-slot="scope">
        <span v-if="scope.row.qslMailStatus === '中国邮政平信' || scope.row.qslMailStatus === '卡片局'">
          {{ scope.row.qslMailStatus }}
        </span>
        <el-button v-else type="text" @click="handleQslMailStatus(scope.row.qslMailStatus)">
          {{ scope.row.qslMailStatus }}
        </el-button>
      </template>
    </el-table-column>
    <!-- <el-table-column prop="qslMailTrack" label="卡片状态追踪"></el-table-column> -->
    <el-table-column prop="qslno" label="QSL卡片">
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
        :sub-title= "formattedSubTitle_succ"
      >
      </el-result>
      <el-result
        icon="warning"
        title="您还未签收，请注意查收"
        v-if = "this.log.qslStatus==='2'"
        :sub-title= "formattedSubTitle"
      >
      </el-result>
      <el-result
        icon="error"
        title="您的QSL卡片还未发出"
        v-if = "this.log.qslStatus==='1'"
        sub-title="请耐心等待（如您确认收到此卡片，烦请联系管理员）"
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
      <!-- 如果卡片未发出，设置表格的同时，添加我不需要卡片这个选项 -->

      <div style="display: flex; justify-content: center;" v-if="this.loading===false">
        <el-card shadow="hover" style="max-width: 600px; width: 100%;" v-if="this.log.qslStatus==='2'">
          <el-form :model="form" label-width="auto">
        <el-form-item label="您使用的设备和天馈情况">
          <el-input v-model="log.deviceAntOther" placeholder="请输入设备名称"></el-input>
        </el-form-item>
        <el-form-item label="您的功率">
          <el-input v-model="log.watOthe" placeholder="请输入功率"></el-input>
        </el-form-item>
        <el-form-item label="您的信号报告">
          <el-input v-model="log.rstOthe" placeholder="请输入信号报告"></el-input>
        </el-form-item>
        <!-- 经纬度 -->
        <el-form-item label="您的经纬度">
          <el-input v-model="log.qthOtherJingwei" placeholder="请输入经纬度"></el-input>
        </el-form-item>
        <!-- 请求定位 -->
        <el-form-item label="请求定位">
          <el-button type="primary" @click="getLocation">定位</el-button>
        </el-form-item>
        <!-- 梅登转经纬 -->
        <el-form-item label="梅登海德转经纬度">
          <el-button type="primary" @click="meidengToJingwei">梅登海德转经纬度转换</el-button>
        </el-form-item>
        <el-form-item label="选取地图点">
          <el-button type="primary" @click="openMap">打开地图</el-button>
        </el-form-item>
        <!-- 梅登海德坐标 -->
        <el-form-item label="您的梅登海德坐标">
          <el-input v-model="log.qthOtherMeideng" placeholder="请输入梅登海德坐标"></el-input>
        </el-form-item>
        <!-- 经纬度转梅登海德坐标 -->
        <el-form-item label="经纬度转梅登海德坐标">
          <el-button type="primary" @click="jingweiToMeideng">经纬度转梅登海德转换</el-button>
        </el-form-item>
        <!-- 备注 -->
        <el-form-item label="备注">
          <el-input v-model="log.note" placeholder="请输入备注"></el-input>
        </el-form-item>
          </el-form>
          <el-button type="success" round v-if="this.log.qslStatus==='2'||this.log.qslStatus==='1'" @click="submitForm()">我已确定收到，签收</el-button>
        </el-card>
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
import HeaderView from '../views/HeaderView.vue'
export default {
  
  name: 'SignCom',
  props: {
    msg: String
  },
  components: {
    HeaderView
  },
  computed: {  
    formattedSubTitle() {  
      return `【${this.log.qslMailStatus}】 ${this.log.qslMailTrack} ，如您已收到，烦请填写表单签收,如您认为侵犯了您的隐私，可不填写任何内容提交，谢谢啦！`;  
    },
    formattedSubTitle_succ(){
      return `${this.log.qslMailTrack} ，您已签收，谢谢！`;
    }
  },
  data() {
    return {
      callsign_input:"",
      loading: true,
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
  created() {

    },
  mounted() {
    },
  methods: {
    handleSubmit() {
      this.getLog();
    },
    getLog(){
      //callsign_input为空，弹出提示
      if(this.callsign_input === ""){
        this.$message.error('呼号不能为空')
        return
      }
      //将呼号小写转成大写
      this.callsign_input = this.callsign_input.toUpperCase()
      //axios请求数据
      this.$axios.get('/api/log/getById_and_Callsign?id='+this.$route.params.id+'&callsign='+this.callsign_input).then(res => {
        //如果呼号不匹配
        if(res.data.message=="呼号不匹配"){
            this.$message.error('呼号数据不匹配')
          return
        }
        //如果未查询到数据，弹出提示
        if(!res.data.data){
          this.$message.error('未查询到通联日志')
          return
        }
        //弹出提示
        this.$message({
          message: '查询成功',
          type: 'success'
        });
        //如果查询到数据，将数据赋值给log
        this.log = res.data.data
        //将loading设置为false
        this.loading = false
      })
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

    
    openMap(){

      //弹出消息，暂不支持
      this.$message({
        message: '暂不支持',
        type: 'warning'
      });
    },

    jingweiToMeideng(){
        //如果经纬度为空，弹出提示
        if(this.log.qthOtherJingwei === "" || this.log.qthOtherJingwei === null){
        this.$message({
        message: '经纬度不能为空',
        type: 'error'
        });
        return
        }
        // 假设this.log.qthOtherJingwei包含经纬度，格式为"经度,纬度"  
        let jingwei = this.log.qthOtherJingwei.split(',');  
        var lon = parseFloat(jingwei[0]); // 转换为浮点数以确保精度  
        var lat = parseFloat(jingwei[1]);  
          
        // 计算场(field)  
        let field1 = String.fromCharCode('A'.charCodeAt(0) + Math.floor((lon + 180) / 20));  
        let field2 = String.fromCharCode('A'.charCodeAt(0) + Math.floor((lat + 90) / 10));  
        let Field = field1 + field2;  
          
        // 计算方(square)  
        let square1 = Math.floor(((lon + 180) % 20) / 2);  
        let square2 = Math.floor((lat + 90) % 10);  
        let code = Field + square1.toString() + square2.toString();  
          
        // 计算块(subsquare)  
        let subsquare1 = Math.floor(((lon + 180) % 2) * 12);  
        let subsquare2 = Math.floor(((lat + 90) % 1) * 24);  
        code = code + String.fromCharCode('a'.charCodeAt(0) + subsquare1) + String.fromCharCode('a'.charCodeAt(0) + subsquare2);  
        // 将最终的梅登海德坐标保存到this.log.qthOtherMeideng  
        this.log.qthOtherMeideng = code;  
      
    },
    meidengToJingwei(){
      //如果梅登海德坐标为空，弹出提示
      if(this.log.qthOtherMeideng === "" || this.log.qthOtherMeideng === null){
        this.$message({
        message: '梅登海德坐标不能为空',
        type: 'error'
        });
        return
      }
      let code = this.log.qthOtherMeideng
      if(code.length != 6){
        alert('请输入6位梅登海德')
        return
      }
      //如果第一或第二不是大写字母，大写转成小写字母
      if(code[0].charCodeAt(0) < 'A'.charCodeAt(0)){
        code = String.fromCharCode(code[0].charCodeAt(0)+32)+code.substring(1)
      }
      if(code[1].charCodeAt(0) < 'A'.charCodeAt(0)){
        code = code[0]+String.fromCharCode(code[1].charCodeAt(0)+32)+code.substring(2)
      }
      //如果第五或者第六不是小写，大写转成小写字母
      if(code[4].charCodeAt(0) < 'a'.charCodeAt(0)){
        code = code.substring(0,4)+String.fromCharCode(code[4].charCodeAt(0)+32)+code[5]
      }
      if(code[5].charCodeAt(0) < 'a'.charCodeAt(0)){
        code = code.substring(0,5)+String.fromCharCode(code[5].charCodeAt(0)+32)
      }

      let lon=parseFloat((code[0].charCodeAt(0)-'A'.charCodeAt(0))*20+code[2]*2+(code[4].charCodeAt(0)-'a'.charCodeAt(0)) * 5 / 60 - 180)
      let lat=parseFloat((code[1].charCodeAt(0)-'A'.charCodeAt(0))*10+code[3]*1+(code[5].charCodeAt(0)-'a'.charCodeAt(0))* 2.5 / 60 - 90)
      this.log.qthOtherJingwei = lon.toFixed(3) + ',' + lat.toFixed(3)
      this.log.qthOtherMeideng=code
      //弹出提示Elementplus
      this.$message({
        message: '转换成功',
        type: 'success'
      });
    },
    getLocation(){
      //请求定位
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          position => {
        this.log.qthOtherJingwei = position.coords.longitude.toFixed(3) + ',' + position.coords.latitude.toFixed(3);
          },
          error => {
        alert('定位失败' + error.message);
          }
        );
      } else {
        alert('您的浏览器不支持定位');
      }
    },
    submitForm() {
      //提交表单
      //弹出对话框
      this.$confirm('确定您已签收此卡片了吗', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(
        () => {
          //如果确定，使用axios请求数据
          //将QSL状态改为3
            //并且写入最后一次追踪记录
          this.log.qslStatus = '3'
          this.log.qslMailTrack += '\n' + new Date().toLocaleString() + ': 已签收'
          this.$axios.post('/api/log/update', this.log).then(res => {
            //弹出提示
            this.$message({
              type: 'success',
              message: '提交成功!'
            });
            //如果成功，刷新页面
            if(res.data.code === "200"){
              this.$router.go(0)
            }
            
          })
        }
      ).catch(() => {
        //弹出提示
        this.$message({
          type: 'info',
          message: '已取消提交'
        });
      });
      console.log(this.log)
    },
  },

}


</script>
