<template>
  <div>
    <el-form-item :label="$t('userHome.selectCallsign')">
      <el-select 
        v-model="selectedCallsign" 
        :placeholder="$t('userHome.selectCallsignPlaceholder')"
        @change="reGet"
      >
        <el-option
          v-for="callsign in callsigns"
          :key="callsign"
          :label="callsign"
          :value="callsign"
        >
        </el-option>
      </el-select>
    </el-form-item>
  </div>
  <div class="user-home">
    <h1 class="title">{{ $t('userHome.dashboardTitle') }}</h1>
    <p>{{ $t('userHome.selectedCallsign') }}: {{ selectedCallsign }}</p>
    <!-- 统计窗口 -->
    <div class="statistics-container">
      <el-statistic 
      :title="$t('userHome.qslSendTitle')" 
      :value="qslSend">
      <template #value>
        <span class="statistic-value">{{ qslSend }}</span>
      </template>
      </el-statistic>
      <el-statistic 
      :title="$t('userHome.qslSignTitle')" 
      :value="qslSign">
      <template #value>
        <span class="statistic-value">{{ qslSign }}</span>
      </template>
      </el-statistic>
      <el-statistic 
      :title="$t('userHome.qslRecvTitle')" 
      :value="qslRecv">
      <template #value>
        <span class="statistic-value">{{ qslRecv }}</span>
      </template>
      </el-statistic>
      <el-statistic 
      :title="$t('userHome.qsoTotalTitle')" 
      :value="qsoTotal">
      <template #value>
        <span class="statistic-value">{{ qsoTotal }}</span>
      </template>
      </el-statistic>
    </div>
  <!-- 卡片展示 -->
  <div class="log-container" v-if="log && log.total > 0">
    <div 
    v-for="item in log.records" 
    :key="item.id" 
    class="log-card"
    style="flex: 1 1 calc(50% - 20px); max-width: calc(50% - 20px);">
      <el-card>
        <!-- 头部 -->
        <template #header>
          <div class="header-id">
            <span>ID:{{ item.id }}</span>
            <!-- 添加分割 -->
            <el-divider direction="vertical"></el-divider>
            <span class="header-time">{{ $t('userHome.time') }}: {{ new Date(item.time).toLocaleString() }}</span>
          </div>
        </template>
        <!-- 正文部分 -->
        <div class="log-content">
          <div class="text-head">
            <div class="user-info">
              <!-- 引入头像 -->
              <el-avatar>{{ item.callsign.slice(-3) }}</el-avatar>
              <p class="user-callsign"> {{ item.callsign }}</p>
              <!-- 一些字段 devico:设备-->
              <p v-if="item.deviceO" class="user-field">{{ $t('userHome.device') }}: {{ item.deviceO }}</p>
              <!-- rstO -->
              <p v-if="item.rstO" class="user-field">{{ $t('userHome.rst') }}: {{ item.rstO }}</p>
              <!-- qthOLoc -->
              <p v-if="item.qthOLoc" class="user-field">{{ $t('userHome.qth') }}: {{ item.qthOLoc }}</p>
              <!-- qthOGrid -->
              <p v-if="item.qthOGrid" class="user-field">{{ $t('userHome.grid') }}: {{ item.qthOGrid }}</p>
            </div>
            <!-- 添加收发信息 -->
            <div class="qsl-info">
              <div class="arrow-and-info">
                <!-- 发送状态 -->
                <el-tag v-if="item.qslSend == 2" type="warning" size="normal">{{ $t('userHome.qslSend') }}</el-tag>
                <el-tag v-else-if="item.qslSend == 3" type="success" size="normal">{{ $t('userHome.qslSign') }}</el-tag>
                <el-tag v-else-if="item.qslSend == 4" type="info" size="normal">{{ $t('userHome.qslhasSend') }}</el-tag>
                <div class="arrow-info">
                  <el-icon v-if="item.qslSend !== 1 && item.qslSend !== 0"><svg t="1744795460607" class="icon" viewBox="0 0 1280 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="2446" width="256" height="256"><path d="M1259.402299 529.655172 19.616858 529.655172C7.846743 529.655172 0 521.808429 0 510.038314s7.846743-19.616858 19.616858-19.616858l1239.785441 0c11.770115 0 19.616858 7.846743 19.616858 19.616858S1271.172414 529.655172 1259.402299 529.655172z" p-id="2447" fill="#35cb3f"></path><path d="M510.038314 1024c-3.923372 0-11.770115 0-15.693487-3.923372L3.923372 525.731801C3.923372 521.808429 0 517.885057 0 510.038314s3.923372-11.770115 3.923372-15.693487L498.268199 3.923372c7.846743-7.846743 19.616858-7.846743 27.463602 0s7.846743 19.616858 0 27.463602L47.08046 510.038314l478.651341 478.651341c7.846743 7.846743 7.846743 19.616858 0 27.463602C521.808429 1020.076628 517.885057 1024 510.038314 1024z" p-id="2448" fill="#35cb3f"></path></svg></el-icon>
                  <el-icon v-if="item.qslReceive !==0"><svg t="1744797495334" class="icon" viewBox="0 0 1280 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3900" width="256" height="256"><path d="M1259.402299 529.655172 19.616858 529.655172C7.846743 529.655172 0 521.808429 0 510.038314s7.846743-19.616858 19.616858-19.616858l1239.785441 0c11.770115 0 19.616858 7.846743 19.616858 19.616858S1271.172414 529.655172 1259.402299 529.655172z" p-id="3901" fill="#35cb3f"></path><path d="M768.980843 1024c-3.923372 0-11.770115 0-15.693487-3.923372-7.846743-7.846743-7.846743-19.616858 0-27.463602L1231.938697 510.038314 753.287356 35.310345c-7.846743-7.846743-7.846743-19.616858 0-27.463602s19.616858-7.846743 27.463602 0l490.421456 490.421456c3.923372 3.923372 3.923372 7.846743 3.923372 15.693487s-3.923372 11.770115-3.923372 15.693487L784.67433 1016.153257C780.750958 1020.076628 772.904215 1024 768.980843 1024z" p-id="3902" fill="#35cb3f"></path></svg></el-icon>
                </div>
                <!-- 接收状态 -->
                <el-tag v-if="item.qslReceive == 1" type="success" size="normal">{{ $t('userHome.qslReceive') }}</el-tag>
                <el-tag v-else-if="item.qslReceive == 2" type="info" size="normal">{{ $t('userHome.qslhasRecv') }}</el-tag>
              </div>
            </div>
            <div class="admin-info">
              <el-avatar :src="require('@/assets/BG2GBQ.png')"></el-avatar>
              <p class="admin-name"> BG2GBQ</p>
              <!-- 用户的一些字段 -->
              <!-- deviceId -->
              <p v-if="item.deviceId" class="admin-field">
                <el-link type="primary" @click="showDeviceInfo(item.deviceId)">
                  {{ $t('userHome.deviceId') }}: {{ item.deviceId }}
                </el-link>
              </p>
              <!-- station超链接 -->
              <p v-if="item.station" class="admin-field">
                <el-link type="primary" @click="showStationInfo(item.station)">
                  {{ $t('userHome.station') }}: {{ item.station }}
                </el-link>
              </p>
              <!-- rstS -->
              <p v-if="item.rstS" class="admin-field">{{ $t('userHome.rst') }}: {{ item.rstS }}</p>
              <!-- wattS -->
              <p v-if="item.wattS" class="admin-field">{{ $t('userHome.watt') }}: {{ item.wattS }}</p>
            </div>
          </div>
          <!-- 标准信息-freq/mode -->
          <div class="standard-info">
            <p>
              <el-link type="primary" @click="showFreqInfo(item.freq)">
                {{ $t('userHome.freq') }}: {{ item.freq }}
              </el-link>
            </p>
            <!-- 分隔-->
            <el-divider direction="vertical"></el-divider>
            <p>{{ $t('userHome.mode') }}: {{ item.mode }}</p>
          </div>
        </div>
        <!-- 脚部 -->
        <template #footer>
          <!-- 如果qslsend==2或3 展示出邮件追踪窗口，只展示一个按钮就可以了-->
          <div class="footer">
            <el-button v-if="item.qslSend == 3||item.qslSend==2" type="primary" @click="showMailTrack(item)">{{ $t('userHome.qslInfo') }}</el-button>
            <el-divider v-if="(item.qslSend == 3 || item.qslSend == 2) && item.note" direction="vertical"></el-divider>
            <p v-if="item.note">{{ $t('userHome.note') }}: {{ item.note }}</p>
          </div>
        </template>
      </el-card>
    </div>
  </div>
  <el-pagination
    v-if="log && log.total > 0"
    background
    layout="prev, pager, next"
    :total="log.total"
    :page-size="log.size"
    :current-page="log.current"
    @current-change="handlePageChange">
  </el-pagination>
</div>

</template>

<script>
import {jwtDecode} from "jwt-decode";
export default {
  name: "UserCallsignLink",
  data() {
    return {
      selectedCallsign: "",
      callsigns: [],
      qslSend:0,
      qslRecv:0,
      qslSign:0,
      qsoTotal:0,
      log: {
      },
    };
  },
  methods: {
    fetchcallsigns() {
      this.$axios.get('/api/callsignlink/getByUserid', {
        params: {
          userId: jwtDecode(localStorage.getItem('token')).userid,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        // 遍历返回值的数据
        this.callsigns = res.data.data.map((item) => {
          return item.callsign;
        });
        // 默认选中第一个
        if (this.callsigns.length > 0) {
          this.selectedCallsign = this.callsigns[0];
          this.reGet();
        }
      });
    },
    getLog(page = 1)
    {
      this.$axios.get('/api/log/getList_user', {
        params: {
          callsign: this.selectedCallsign,
          page: page,
          size: 2,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        this.log=res.data.data;
      });
    },
    getStatisticData() {
      this.$axios.get('/api/statistic/getStatisticDataUser',{
        params:{
          callsign: this.selectedCallsign,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        this.qslSend = res.data.data.qslSend;
        this.qslRecv = res.data.data.qslRecv;
        this.qsoTotal = res.data.data.qsoTotal;
      });
    },
    reGet(){
      this.getLog();
      this.getStatisticData();

    },
    handlePageChange(page) {
      this.getLog(page);
    },
    showMailTrack(item){
      // 调用elemenplus的dialog
      this.$alert(
        `<p>${this.$t('userHome.mailWay')}: ${item.mailWay || this.$t('userHome.noInfo')}</p>
        <p>${this.$t('userHome.mailNo')}: ${item.mailNo || this.$t('userHome.noInfo')}</p>
         <p>${this.$t('userHome.mailTrack')}: ${item.mailTrack || this.$t('userHome.noInfo')}</p>`,

        this.$t('userHome.mailTrackTitle'),
        {
          dangerouslyUseHTMLString: true,
          confirmButtonText: this.$t('userHome.confirm'),
        }
      );
    },
    showFreqInfo(freq) {
      // 调用axios获取数据
      this.$axios.get('/api/freq/getByName', {
        params: {
          name: freq,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        // 调用elemenplus的dialog
        this.$alert(
            `<p>${this.$t('userHome.freqInfo')}: ${res.data.data.name}</p>
            <p>${this.$t('userHome.freqSend')}: ${res.data.data.freqS || this.$t('userHome.noInfo')}</p>
            <p>${this.$t('userHome.freqReceive')}: ${res.data.data.freqR || this.$t('userHome.noInfo')}</p>
            <p>${this.$t('userHome.freqMode')}: ${res.data.data.frMode || this.$t('userHome.noInfo')}</p>
            <p>${this.$t('userHome.note')}: ${res.data.data.note || this.$t('userHome.noInfo')}</p>`,
            this.$t('userHome.freqTitle'),
            {
            dangerouslyUseHTMLString: true,
            confirmButtonText: this.$t('userHome.confirm'),
            }
        );
      }).catch((error) => {
        // 弹出错误信息
        this.$message.error(this.$t('userHome.freqError')+error);
      });
    },
    showStationInfo(staionid){
      this.$axios.get('/api/station/getByID', {
        params: {
          stationId: staionid,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        // 调用elemenplus的dialog
        this.$alert(
            `<p>${this.$t('userHome.stationInfo')}: ${res.data.data.stationname}</p>
            <p>${this.$t('userHome.stationQth')}: ${res.data.data.location || this.$t('userHome.noInfo')}</p>
            <p>${this.$t('userHome.stationGrid')}: ${res.data.data.grid || this.$t('userHome.noInfo')}</p>
            <p>${this.$t('userHome.stationNote')}: ${res.data.data.note || this.$t('userHome.noInfo')}</p>`,
            this.$t('userHome.stationTitle'),
            {
            dangerouslyUseHTMLString: true,
            confirmButtonText: this.$t('userHome.confirm'),
            }
        );
      }).catch((error) => {
        // 弹出错误信息
        this.$message.error(this.$t('userHome.stationError')+error);
      });
    },
    showDeviceInfo(deviceid){
      this.$axios.get('/api/device/getById', {
        params: {
          id: deviceid,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        // 调用elemenplus的dialog
        this.$alert(
          `<p>${this.$t('userHome.deviceName')}: ${res.data.data.deviceName}</p>
        <p>${this.$t('userHome.deviceDno')}: ${res.data.data.dno || this.$t('userHome.noInfo')}</p>`,
            this.$t('userHome.deviceTitle'),
            {
            dangerouslyUseHTMLString: true,
            confirmButtonText: this.$t('userHome.confirm'),
            }
        );
      }).catch((error) => {
        // 弹出错误信息
        this.$message.error(this.$t('userHome.deviceError')+error);
        });
    }

  },
  mounted() {
    this.fetchcallsigns();
  }
}
</script>

<style scoped>
.user-home {
  color: #000000;
  min-height: 78vh;
  padding: 10px;
  font-family: 'Roboto', sans-serif;
  background: linear-gradient(135deg, #ffffff, #f0f8ff);
}

.title {
  text-align: center;
  font-size: 2.5rem;
  font-weight: bold;
  color: #007ff7d3;
  margin: 10px 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.statistics-container {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.el-statistic {
  background: rgba(255, 255, 255, 0.8);
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s, box-shadow 0.3s;
  text-align: center;
  border: 1px solid #e0e0e0;
}

.el-statistic:hover {
  transform: translateY(-8px);
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.25);
}

.statistic-value {
  font-size: 1.8rem;
  font-weight: bold;
  color: #007bff;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
}

.log-container {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
}

.el-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s, box-shadow 0.3s;
  transform: scale(0.95); /* Scale down the card slightly */
  margin: 0; /* Remove margin */
  padding: 0; /* Remove padding */
}
.el-card :deep(.el-card__body) {
  padding-bottom: 0;
}
.el-card :deep(.el-card__footer) {
  padding: 0;
}


.el-card:hover {
  transform: scale(1); /* Restore to original size on hover */
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.25);
}

.arrow-and-info {
  display: flex;
  align-items: center;
}
.arrow-info{
  display: flex;
  justify-content: center;
  align-items: center;
}

.footer {
  display: flex;
  justify-content: center;
  align-items: center;
}

.el-button {
  transition: background-color 0.3s, transform 0.3s;
}

.el-button:hover {
  background-color: #0056b3;
  transform: scale(1.05);
}

.text-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e0e0e0;
}
.user-info{

}
.admin-field{
  margin-block-end: 0px;
  margin-block-start: 0px;
  }
.user-field{
  margin-block-end: 0px;
  margin-block-start: 0px;
}
.qsl-info{
  display: flex;
  justify-content: center;
  align-items: center;
}
.standard-info{
  /* 居中中心对齐 */
  display: flex;
  justify-content: center;
  align-items: center;
  
}

</style>