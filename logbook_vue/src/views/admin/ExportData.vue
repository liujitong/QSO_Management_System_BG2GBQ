<template>
  <div>
    <el-form :model="this" label-width="100px">
      <el-row :gutter="20">
      <el-col :span="8">
        <el-form-item label="呼号">
        <el-input v-model="callsign" placeholder="请输入呼号"></el-input>
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="台站">
        <el-select v-model="station" placeholder="请选择台站">
          <el-option
          v-for="item in stations"
          :key="item"
          :label="item"
          :value="item">
          </el-option>
        </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="设备">
        <el-select v-model="device" placeholder="请选择设备">
          <el-option
          v-for="item in devices"
          :key="item"
          :label="item"
          :value="item">
          </el-option>
        </el-select>
        </el-form-item>
      </el-col>
      </el-row>
      <el-form-item label="时间范围">
      <el-date-picker v-model="start" type="datetime" placeholder="选择开始时间"></el-date-picker>
      <span style="margin: 0 10px;">至</span>
      <el-date-picker v-model="end" type="datetime" placeholder="选择结束时间"></el-date-picker>
      </el-form-item>
      <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="QSL发送状态">
        <el-select v-model="qsl_send" placeholder="请选择QSL发送状态">
          <el-option label="无需卡片" :value="0"></el-option>
          <el-option label="未发" :value="1"></el-option>
          <el-option label="已发" :value="2"></el-option>
          <el-option label="签收" :value="3"></el-option>
          <el-option label="先前已发" :value="4"></el-option>
        </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="QSL接收状态">
        <el-select v-model="qsl_recv" placeholder="请选择QSL接收状态">
          <el-option label="未收到" :value="0"></el-option>
          <el-option label="已收到" :value="1"></el-option>
          <el-option label="先前已收" :value="2"></el-option>
        </el-select>
        </el-form-item>
      </el-col>
      </el-row>
    
      <el-form-item label="导出条数">
      <el-input-number v-model="need_size" :min="1" placeholder="请输入需要大小"></el-input-number>
      </el-form-item>
    </el-form>
  </div>
  <!-- 导出按钮 -->
  <el-button type="primary" @click="exportData">导出数据</el-button>

</template>
<script>
import * as XLSX from 'xlsx';

export default {
  data() {
    return {
      callsign:'',
      station:'',
      device:'',
      start:'',
      end:'',
      qsl_send:'',
      qsl_recv:'',
      need_size:100,
      stations:'',
      devices:'',
    }
  },
  methods: {
    fetchData() {
      this.fetchStations();
      this.fetchDevices();
    },
    fetchStations() {
      this.$axios.get('/api/station/getAllStation').then(response => {
        this.stations = response.data.data;
      }).catch(error => {
        this.$message.error('获取台站地址'+error);
      });
    },
    fetchDevices() {
      this.$axios.get('/api/device/getDeviceNameAndDno').then(response => {
        this.devices = response.data.data;
      }).catch(error => {
        this.$message.error('获取设备地址'+error);
      });
    },
    exportData() {
      const params = {
        callsign: this.callsign,
        station: this.station.split(' ')[0],
        device: this.device.split(' ')[0],
        start: this.start,
        end: this.end,
        qsl_send: this.qsl_send,
        qsl_recv: this.qsl_recv,
        size: this.need_size
      };
      this.$axios.get('/api/log/getList_admin', {
        params: params,
        headers: {
          'token': localStorage.getItem('token')
        }
      },).then(response => {
        if (response.data.code === '200') {
          this.$message.success('获取成功');
          const data = response.data.data.records;

          // 映射标题为中文
          const mappedData = data.map(record => ({
            'ID': record.id,
            '呼号': record.callsign,
            '频率': record.freq,
            '模式': record.mode,
            '设备编号': record.deviceId,
            '天线': record.ant,
            '时间': record.time,
            '发信RST': record.rstS,
            '收信RST': record.rstO,
            '发信功率': record.wattS,
            '收信功率': record.wattO,
            '对方设备': record.deviceO,
            '对方网格': record.qthOGrid,
            '对方位置': record.qthOLoc,
            '区域': record.region,
            '备注': record.note,
            'QSL发送状态': record.qslSend,
            'QSL接收状态': record.qslReceive
          }));

          const ws = XLSX.utils.json_to_sheet(mappedData);
          const wb = XLSX.utils.book_new();
          XLSX.utils.book_append_sheet(wb, ws, 'Sheet1');

          // 下载
          const blob = new Blob([XLSX.write(wb, { bookType: 'xlsx', type: 'array' })], { type: 'application/octet-stream' });
          const url = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.style.display = 'none';
          a.href = url;
          a.download = 'exported_data.xlsx';
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
          URL.revokeObjectURL(url);
        } else if (response.data.code === '500') {
          this.$message.error('获取失败');          
        } else {
          this.$message.error('未知的其他错误失败');
        }
      });
    }

  },
  mounted() {
    this.fetchData();
  }
}

</script>