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
      qsoTotal:0,
      log:[],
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
    getLog()
    {
      this.$axios.get('/api/log/getList_user', {
        params: {
          callsign: this.selectedCallsign,
        },
        headers:{
          token: localStorage.getItem('token')
        }
      }).then((res) => {
        this.logo=res.data.data;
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

    }

  },
  mounted() {
    this.fetchcallsigns();
  }
}
</script>

<style>

</style>