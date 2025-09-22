<template>
  <el-upload
    v-model:file-list="fileList"
    class="uploadADIF"
    drag
    action="#"
    :auto-upload="false"
    :on-change="handleFileChange"
    :show-file-list="false"
    multiple
  >
    <el-icon class="el-icon--upload"><upload-filled /></el-icon>
    <div class="el-upload__text">
      拖拽文件至此 <em>点击上传</em>
    </div>
    <template #tip>
      <div class="el-upload__tip">
        上传文件格式为 .adi,
      </div>
      <div v-if="fileList.length > 0" style="margin-top: 10px;">
          已上传{{ fileList[0].name }} 等{{ fileList.length }}个文件
      <!-- 添加移除按钮 -->
      <el-button type="text" @click="fileList = []">移除文件</el-button>
      </div>
      
    </template>
  </el-upload>

  <!-- 添加设备选择框（Combox）和台站地址选择框（Combox）在同一行 -->
  <div class="Analyse" style="display: flex; flex-direction: column; gap: 10px;">
    <div style="display: flex; gap: 10px;">
      <el-select v-model="selectedDevice" placeholder="设备" style="flex: 1;">
        <el-option
          v-for="item in devices"
          :key="item"
          :label="item"
          :value="item"
        >
        </el-option>
      </el-select>
      <el-select v-model="selectedStation" placeholder="台站地址" style="flex: 1;">
        <el-option
          v-for="item in stations"
          :key="item"
          :label="item"
          :value="item"
        >
        </el-option>
      </el-select>
    </div>
    <!-- 添加输入框  填写天线名称和功率在同一行 -->
    <div style="display: flex; gap: 10px;">
      <el-input v-model="antennaName" placeholder="天线" style="flex: 1;"></el-input>
      <el-input v-model="power" placeholder="功率" style="flex: 1;"></el-input>
    </div>
    <div style="display: flex; gap: 10px;">

      <el-input v-model="rst" placeholder="信号报告" style="flex: 1;" :disabled="isFT8"></el-input>
      <el-checkbox v-model="isFT8" style="align-self: center;">FT8模式</el-checkbox>
      <el-input v-model="remark" placeholder="备注" style="flex: 1;"></el-input>
    </div>
    <div style="display: flex; gap: 10px;">
      <el-button type="primary" @click="Analyse" style="flex: 1;">解析</el-button>
      <el-button type="primary" @click="uploadfunc" style="flex: 1;">上传日志</el-button>
    </div>
  </div>
  <!-- 添加表格表示已经解析好的数据，做好分页 -->
  <el-table
    :data="logs"
    style="width: 100%"
    height="200"
  >
    <el-table-column label="状态" width="80" margin-top="5px">
      <template #default="{ row }">
        <el-icon v-if="row.status === 'success'" color="#67C23A"><SuccessFilled /></el-icon>
        <el-icon v-else-if="row.status === 'error'" color="#F56C6C"><CircleCloseFilled /></el-icon>
        <el-icon v-else color="#909399"><InfoFilled /></el-icon>
      </template>
    </el-table-column>
    <el-table-column prop="callsign" label="呼号" width="150"></el-table-column>
    <el-table-column prop="freq" label="频率" width="150"></el-table-column>
    <el-table-column prop="mode" label="模式" width="150"></el-table-column>
    <el-table-column prop="device" label="设备" width="150"></el-table-column>
    <el-table-column prop="ant" label="天线" width="150"></el-table-column>
    <el-table-column prop="time" label="时间" width="150"></el-table-column>
    <el-table-column prop="station" label="台站地址" width="150"></el-table-column>
    <el-table-column prop="power" label="功率" width="150"></el-table-column>
    <el-table-column prop="note" label="备注" width="150"></el-table-column>
    <el-table-column prop="rstS" label="信号报告" width="150"></el-table-column>
    <el-table-column prop="rstO" label="对方信号报告" width="150"></el-table-column>
    <el-table-column prop="qthOGrid" label="对方网格" width="150"></el-table-column>
  </el-table>
</template>

<script>
const { parseADIF } = require('../../js/qso.js').default;
export default {
  name: 'AddLogbyADIF',
  data() {
    return {
      fileList: [],
      devices: [],
      selectedDevice: '',
      antennaName: '',
      logs:[],
      stations: [],
      selectedStation: '',
      power: '',
      rst: '59',
      remark: '日志系统批量导入',
      isFT8: false,
    };
  },
  methods: {

    handleFileChange(file, fileList) {
      this.fileList = fileList;
      this.$message.success(file.name + ' 文件上传成功');
    },
    Analyse() {
      //没有上传文件时，提示上传文件
      if (this.fileList.length === 0) {
        this.$message.error('请先上传文件');
        return;
      }
      // 判断设备/台站地址/天线/功率是不是为空
      if (this.selectedDevice === '' || this.selectedStation === '' || this.antennaName === '' || this.power === '') {
        this.$message.error('设备/台站地址/天线/功率不能为空');
        return;
      }
      // 清空 logs 数组
      this.logs = [];
      // 遍历文件列表，解析每个文件
      const promises = this.fileList.map(file => {
        return new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onload = () => {
            const adif = reader.result;
            const qsos = parseADIF(adif);
            let log_new;
            qsos.forEach(qso => {
              const localTime = new Date(`${qso.QSO_DATE.slice(0, 4)}-${qso.QSO_DATE.slice(4, 6)}-${qso.QSO_DATE.slice(6, 8)}T${qso.TIME_ON.slice(0, 2)}:${qso.TIME_ON.slice(2, 4)}:${qso.TIME_ON.slice(4, 6)}Z`);
              const utc8Time = new Date(localTime.getTime() + 8 * 60 * 60 * 1000);
              var rstS=''
              var rstO=''
              var qthOGrid=''
              if(this.isFT8)
            {
              rstS = qso.RST_SENT || '';
              rstO = qso.RST_RCVD || '';
              qthOGrid = qso.GRIDSQUARE || '';
            }else{
              rstS=this.rst;
            }
              log_new = {
                status: 'waiting',
                callsign: qso.CALL,
                freq: '',
                mode: qso.MODE,
                device: this.selectedDevice,
                ant: this.antennaName,
                time : utc8Time.toISOString().slice(0, 19),
                station: this.selectedStation,
                power: this.power,
                note: this.remark,
                rstS: rstS,
                rstO: rstO,
                qthOGrid: qthOGrid,
              };
              if (qso.PROP_MODE === 'SAT') {
                log_new.freq = qso.SAT_NAME;
              } else {
                // 去掉末尾不需要的0，比如 7.074000 最终变为 7.074
                log_new.freq = qso.FREQ
                  ? parseFloat(qso.FREQ).toString().replace(/(\.\d*?[1-9])0+$/,'$1').replace(/\.0+$/,'')
                  : '';
              }
              this.logs.push(log_new);
            });
            resolve();
          };
          reader.onerror = reject;
          reader.readAsText(file.raw);
        });
      });

      Promise.all(promises).then(() => {
        // 输出每一个日志
        this.logs.forEach(log => {
          console.log(log);
        });
      }).catch(error => {
        this.$message.error('文件解析失败: ' + error);
      });
    },
    uploadfunc() {
      //判断logs是否解析
      if (this.logs.length === 0) {
        this.$message.error('请先解析日志');
        return;
      }
      //二次弹窗确认
      this.$confirm('确定要上传吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 上传逻辑
        this.logs.forEach(log => {
          let log_up={
            callsign: log.callsign,
            freq: log.freq,
            mode: log.mode,
            deviceId: log.device.split(' ')[0],
            ant: log.ant,
            time: log.time,
            station: log.station.split(' ')[0],
            wattS: log.power,
            note: log.note,
            rstS: log.rstS,
            rstO: log.rstO,
            qthOGrid: log.qthOGrid
          };
          this.$axios.post('/api/log/add', log_up,{
            headers: {
            'token': localStorage.getItem('token')
          }
          }).then(response => {
            if (response.data.message === 'Add success') {
              log.status = 'success';
            } else {
              log.status = 'error';
            }
          }).catch(error => {
            log.status = 'error';
            this.$message.error('上传日志失败: ' + error);
          });
        });
      });
    },
  },
  mounted(){
    // 获取设备列表
    this.$axios.get('/api/device/getDeviceNameAndDno').then(response => {
      this.devices = response.data.data;
    }).catch(error => {
      this.$message.error('获取设备列表失败'+error);
    });
    // 获取台站地址列表
    this.$axios.get('/api/station/getAllStation').then(response => {
      this.stations = response.data.data;
    }).catch(error => {
      this.$message.error('获取台站地址列表失败'+error);
    });
  }
}
</script>

<style>
.uploadADIF {
  text-align: center;
  padding: 10px;
  border: 2px dashed #dcdfe6;
  border-radius: 6px;
  background: #f5f7fa;
}

.el-icon--upload {
  font-size: 67px;
  color: #c0c4cc;
  margin: 40px 0 16px;
  line-height: 50px;
}


</style>