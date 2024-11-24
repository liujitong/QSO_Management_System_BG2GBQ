<template>
    <HeaderView></HeaderView> 
    <!-- 一个表单：收集呼号 -->
    <div style="display: flex; justify-content: center;" v-if="this.loading===true">
    <!-- 提示语 -->
      <el-card shadow="hover" style="max-width: 500px; width: 100%;">
        <span>确认您的呼号（字母全大写）</span>
        <el-form :model="callsign_input" label-width="80px" @submit.prevent="handleSubmit">
          <el-form-item label="呼号确认" style="margin-top:20px">
            <el-input v-model="callsign_input" placeholder="请输入呼号" ></el-input>
          </el-form-item>
        </el-form>
        <el-button type="primary" @keyup.enter="handleSubmit" @click="handleSubmit" >确定</el-button>
        <template #footer>请填写完整呼号，如果您在换卡时留存如/2的后缀，请一并加上</template>
      </el-card>
    </div>
  <!-- 设置一个表格 -->
  <el-table :data="[log]"
  style="width: 100%"
  v-loading="loading"
  empty-text="暂无数据"
       :cell-style="{ textAlign: 'center' }"
       :header-cell-style="{ 'text-align': 'center' }"
  >
    <el-table-column v-if="this.loading===true" prop="callsign" label="呼号" width="150">****</el-table-column>
    <el-table-column v-else prop="callsign" label="呼号" width="120"></el-table-column>
    <el-table-column prop="freq" label="频率"  width="110">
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
    <el-table-column prop="mode" label="模式"  width="80"></el-table-column>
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
    <el-table-column prop="time" label="北京时间（UTC+08:00）" width="180">
      <template v-slot="scope">
        {{ new Date(scope.row.time).toLocaleString("zh-CN", { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit' }) }}
      </template>
    </el-table-column>
    <!-- 将信号报告合并成一个 -->
    <el-table-column label="信号报告（我/您）" width="100">
      <template v-slot="scope">
        {{ scope.row.rstSelf }}/{{ scope.row.rstOthe }}
      </template>
    </el-table-column>
    <!-- 功率也合并成一个 -->
    <el-table-column label="功率（我/您）" width="120">
      <template v-slot="scope">
        {{ scope.row.watSelf }}/{{ scope.row.watOthe }}
      </template>
    </el-table-column>
    <el-table-column prop="deviceAntOther" label="您的设备和天馈" width="200"></el-table-column>
    <el-table-column prop="qthOtherJingwei" label="您的经纬度" width="150"></el-table-column>
    <el-table-column prop="qthOtherMeideng" label="您的网格" width="100"></el-table-column>
  </el-table>

  <div class="step"  v-if="this.loading===false">
    <el-steps style="max-width: 100%; width:90%;" :active="step" finish-status="success" align-center>
      <el-step title="确认通联" description="Confirm our QSO" />
      <el-step title="填写卡片需求" description="告知我您是否需要QSL卡片" />
      <el-step title="耐心等待吧!这不会消耗太长时间" description="Waiting~ It will not be a long time" />
    </el-steps>
  </div>
  <!-- 这是通联确认表单 -->
  <div style="display: flex; justify-content: center;" v-if="this.loading===false && step===0">
        <el-card shadow="hover" style="max-width: 600px; width: 100%;" >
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
          <el-button type="success" round @click="submitForm()">确认通联</el-button>
        </el-card>
      </div>
  <!-- 这是卡片需求表单 -->
   <div style="display: flex; justify-content: center;">
    <!-- 放入四个单选框，分别写明，无需卡片，需要卡片 -->
    <el-card v-if="this.step===1">
      <span>请告知我您是否需要QSL卡片</span>
      <br>
      <el-radio-group v-model="this.cardNeed">
        <el-radio label="0">无需卡片</el-radio>
        <el-radio label="1">需要卡片</el-radio>
        <el-radio label="2">之前已交换</el-radio>
      </el-radio-group>
      <!-- 另起一行 -->
     <br>
      <el-button type="primary" @click="submitCardNeed()">提交</el-button>
    </el-card>
   </div>

   <!-- 发送情况卡片 -->
    <div style="display: flex; justify-content: center;" v-if="this.step===2">
      <el-card shadow="hover" style="max-width: 600px; width: 100%;">
        <!-- 根据QSL_status展示一个result -->
        <el-result
          icon="warning"
          title="还未发出"
          v-if = "this.log.qslStatus==='1'"
          sub-title="谢谢您的通联">
        </el-result>
        <el-result
          icon="success"
          title="已经发出"
          v-if = "this.log.qslStatus==='2'"
          sub-title="Has been mailed"
        >
        </el-result>
          <el-form :model="log" label-width="auto">
          <el-form-item label="QSL卡片编号"  v-if = "this.log.qslStatus==='2'">
          <el-button type="text" @click="handleQslnoClick(log.qslno)">{{ log.qslno }}</el-button>
          </el-form-item>
          <el-form-item label="QSL卡片寄出方式"  v-if = "this.log.qslStatus==='2'">
            <span>{{ log.qslMailStatus }}</span>
          </el-form-item>
          <el-form-item label="邮寄状态查询"  v-if = "this.log.qslStatus==='2'">
            <el-button type="primary" @click="handleQslMailStatus(log.qslMailStatus)">查看</el-button>
          </el-form-item>
          <el-form-item label="邮寄状态（日志系统自动生成）" v-if = "this.log.qslStatus==='2'">
            <span>{{ log.qslMailTrack }}</span>
          </el-form-item>         
        </el-form>
      </el-card>
    </div>
   <!--这里是地址表单收集地址，电话，姓名，邮政编码-->
    <div style="display: flex; justify-content: center;" v-if="this.step===2&&this.log.qslStatus!=='2'">
      <el-card shadow="hover" style="max-width: 600px; width: 100%;" >
        <!-- 提示语 -->
        <span style="margin-bottom: 10px; ">请填写您的地址信息</span>
        <el-form :model="addr" label-width="auto" style="margin-top: 10px">
          <el-form-item label="您的姓名">
            <el-input v-model="addr.name" placeholder="请输入姓名"></el-input>
          </el-form-item>
          <el-form-item label="您的电话">
            <el-input v-model="addr.telephone" placeholder="请输入电话"></el-input>
          </el-form-item>
          <el-form-item label="您的地址">
            <el-input v-model="addr.address" placeholder="请输入地址"></el-input>
          </el-form-item>
          <el-form-item label="您的邮政编码">
            <el-input v-model="addr.zipCode" placeholder="请输入邮政编码"></el-input>
          </el-form-item>
        </el-form>
        <el-button type="success" round @click="submitAddr()">提交</el-button>
        <!-- 提示语 -->
        <template #footer>如您在本系统中填写过地址信息，将会自动展示，如需更改，可直接提交</template>
      </el-card>
    </div>

   <!-- 这是不需要卡片的确认状态 -->
   <el-result
        icon="info"
        title="您无需QSL卡片"
        v-if = "this.log.qslStatus==='0'&&this.step===4"
        sub-title="谢谢您的通联"
      >
    </el-result>
    <!-- 以前已经交换过 -->
    <el-result
        icon="success"
        title="已经发过卡片"
        v-if = "this.log.qslStatus==='4'&&this.step===4"
        sub-title="Has been sended"
      > 
    </el-result>
    <!-- 已经签收 -->
    <el-result
        icon="success"
        title="已经签收"
        v-if = "this.log.qslStatus==='3'&&this.step===4"
        sub-title="Has been signed"
      >
    </el-result>
   
</template>

<style>
/* 所有内容居中 */
.step {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  margin-top: 30px;
  margin-bottom: 30px;
}
</style>

<script>
import HeaderView from '@/views/HeaderView.vue';

export default {
  name: 'SignCom',
  props: {
    msg: String
  },
  components: {
    HeaderView

  },
  data() {
    return {
      visible: false,
      loading: true,
      callsign_input: '',
      step: -1,
      cardNeed: -1,//卡片需求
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
      },
      addr:{
        name: "",
        telephone: "",
        address: "",
        zipCode: "",
        callsign: ""
      }
    }
  },
  methods: {
    handleSubmit: async function() {
      await this.getLog()
      this.getConfirmStatus()
    },
    getLog() {
      return new Promise((resolve,) => {
        if(this.callsign_input === ""){
          this.$message.error('呼号不能为空')
          return
        }
        this.callsign_input = this.callsign_input.toUpperCase()
        this.$axios.get('/api/log/getById_and_Callsign?id='+this.$route.params.id+'&callsign='+this.callsign_input).then(res => {
          if(res.data.message === "呼号不匹配"){
            this.$message.error('呼号数据不匹配')
            return
          }
          if(!res.data.data){
            this.$message.error('未查询到通联日志')
            return
          }
          //如果有callsign有值
          if(this.log.callsign !== ""){
            this.$message({
            message: '查询成功',
            type: 'success'
          });
          }
          this.log = res.data.data
          this.loading = false
          resolve()
        }).catch(() => {
          this.$message.error('获取日志失败')
        })
      })
    },
    getConfirmStatus(){
      if(this.loading === false){
        this.$axios.get('/api/confirm/IsConfirm?id='+this.$route.params.id).then(res => {
          if(this.log.qslStatus==='3'){
              this.step = 4
              return
          }
          if(this.log.qslStatus==='4'){
              this.step = 4
              return
          }
          if(this.log.qslStatus==='0'){
              this.step = 4
              return
          }
          if(res.data.message === "isConfirm"){
            this.step = 1
          }
          else if(res.data.message === "NotConfirm"){ 
            this.step = 0
          }
          else if(res.data.message === "CardConfirm"){
            this.step = 2
            this.getAddr()
          }
        }).catch(() => {
          this.$message.error('获取确认状态失败')
        })
      }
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
    handleQslMailStatus(status){
        //如果为中国邮政平信或者卡片局，弹出提示
        if(status === '中国邮政平信' || status === '卡片局'){
          this.$message({
            message: '平信/卡片局暂不支持查询',
            type: 'warning'
          });
          return
        }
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
      this.log.qthOtherJingwei = lon.toFixed(4) + ',' + lat.toFixed(4)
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
        this.log.qthOtherJingwei = position.coords.longitude.toFixed(4) + ',' + position.coords.latitude.toFixed(4);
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
      //弹出二次确认
      this.$confirm('确定提交通联确认吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //提交通联确认
        //提交表单
        this.$axios.post('/api/confirm/log',this.log).then(res => {
          //如果提交成功，弹出提示
          if(res.data.message=="successfully"){
            this.$message({
              message: '提交成功',
              type: 'success'
            });
            //确定通联后，step+1
            this.getConfirmStatus()

          }
          //如果提交失败，弹出提示
          else{
            this.$message.error('提交失败')
          }
        }).catch(() => {
          this.$message.error('提交失败')
        });
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '已取消提交'
          });
        });
      },
    submitCardNeed(){
      //弹出提示
      if(this.cardNeed==-1){
        this.$message.error('请选择是否需要卡片')
        return
      }
      //弹出二次确认
      this.$confirm('确定提交卡片需求吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //提交卡片需求
        this.$axios.post('/api/confirm/cardNeed?id='+this.$route.params.id+'&cardNeed='+this.cardNeed).then(res => {
          //如果提交成功，弹出提示
          if(res.data.message=="successfully"){
            this.$message({
              message: '提交成功',
              type: 'success'
            });
            //提交成功后，step+1
            this.getConfirmStatus()
            //提交过后需要对内容进行判断
            this.getAddr()
          }
          //如果提交失败，弹出提示
          else{
            this.$message.error('提交失败')
          }
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消提交'
        });
      });
    },
    submitAddr(){
      //弹出二次确认
      this.$confirm('确定提交地址信息吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        //将呼号赋值给addr里的callsign
        this.addr.callsign = this.log.callsign
        //提交地址信息
        this.$axios.post('/api/addr/setAddr',this.addr).then(res => {
          //如果提交成功，弹出提示
          if(res.data.message=="successfully"){
            this.$message({
              message: '提交成功',
              type: 'success'
            });
            //提交成功后，step+1
            this.step = 2
          }
          //如果提交失败，弹出提示
          else{
            this.$message.error('提交失败')
          }
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消提交'
        });
      });
    },
    getAddr(){
      this.getLog()
      //如果this.log.qslStatus为0
      if(this.log.qslStatus==='0'){
        //不查询地址信息
        this.step = 4
        return
      }
      //如果this.log.qslStatus为4
      else if(this.log.qslStatus==='4'){
        this.step = 4
      }
      //如果this.log.qslStatus为3
      else if(this.log.qslStatus==='3'){
        this.step = 4
      }
      //如果this.log.qslStatus为2
      else if(this.log.qslStatus==='2'){
        this.step = 2
        //不查询地址信息
        return
      }
      //获取地址信息
      this.$axios.get('/api/addr/getAddr?callsign='+this.log.callsign).then(res => {
        //如果未查询到数据，弹出提示
        if(!res.data.data){
          this.$message.error('未查询到地址信息')
          return
        }
        //如果查询到数据，弹出对话框
        this.addr = res.data.data
        //弹出提示
        this.$message({
          message: '获取地址成功',
          type: 'success'
        });
      })
    },
  },
}
</script>