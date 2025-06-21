<template>
  <div class="admin-home">
    <h1 class="title" >BG2GBQ的通联日志管理系统管理程序仪表板</h1>
    <!-- 统计窗口 -->
    <div class="statistics-container">
      <el-statistic 
        title="已发送的卡片数目" 
        :value="qslSend">
        <template #value>
          <span class="statistic-value">{{ qslSend }}</span>
        </template>
      </el-statistic>
      <el-statistic 
        title="已接收的卡片数目" 
        :value="qslRecv">
        <template #value>
          <span class="statistic-value">{{ qslRecv }}</span>
        </template>
      </el-statistic>
      <el-statistic 
        title="QSO总数" 
        :value="qsoTotal">
        <template #value>
          <span class="statistic-value">{{ qsoTotal }}</span>
        </template>
      </el-statistic>
      <el-statistic 
        title="签收率" 
        :value="(qslSign / (qslSign + qslNoSign) * 100).toFixed(2) + '%'">
      </el-statistic>
      <el-statistic 
        title="本月QSO数" 
        :value="thisMonth">
        <template #value>
          <span class="statistic-value">{{ thisMonth }}</span>
        </template>
      </el-statistic>
      <el-statistic 
        title="本月QSO增长率" 
        :value="lastMonth === 0 ? '100%' : ((thisMonth - lastMonth) / lastMonth * 100).toFixed(2) + '%'">
        <template #value>
          <span class="statistic-value">
            {{ lastMonth === 0 ? '100' : ((thisMonth - lastMonth) / lastMonth * 100).toFixed(2) }}%
          </span>
        </template>
      </el-statistic>
      <el-statistic 
        title="本年QSO数" 
        :value="thisYear">
        <template #value>
          <span class="statistic-value">{{ thisYear }}</span>
        </template>
      </el-statistic>
      <el-statistic 
        title="本年QSO增长率" 
        :value="lastYear === 0 ? '100%' : ((thisYear - lastYear) / lastYear * 100).toFixed(2) + '%'">
        <template #value>
          <span class="statistic-value">
            {{ lastYear === 0 ? '100' : ((thisYear - lastYear) / lastYear * 100).toFixed(2) }}%
          </span>
        </template>
      </el-statistic>
    </div>

    <div class="charts-container">
      <div id="chart1" class="chart"></div>
      <div id="chart2" class="chart"></div>
      <div id="chart4" class="chart"></div>
      <div id="chart5" class="chart"></div>
    </div>

    <div class="global-charts">
      <el-button type="primary" @click="renderChinaChart">全国统计</el-button>
      <el-button type="primary" @click="renderGlobalChart">全球统计</el-button>
      <div id="chart3" class="chart-large"></div>
    </div>
  </div>
  <!-- 添加版权信息 -->
    <div class="copyright">&copy; 2024-至今 BG2GBQ版权所有  技术支持：<a href="https://github.com/liujitong">刘纪彤</a></div>
</template>

<script>
import * as echarts from 'echarts';
import { jwtDecode } from "jwt-decode";


export default {
  name: 'AdminHomeView',
  data() {
    return {
      qslSend: 0,
      qslRecv: 0,
      qslSign: 0,
      qslNoSign: 0,
      qsoTotal: 0,
      station:{},
      thisMonth:0,
      lastMonth:0,
      thisYear:0,
      lastYear:0,
      mapData: {},
      freqData: {},
      deviceData: {},
    };
  },
  methods: {
    getAllStatisticData() {
      this.$axios.get('/api/statistic/getStatisticAdmin', {
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then(response => {
        this.qslSend = response.data.data.qslSend;
        this.qslRecv = response.data.data.qslRecv;
        this.qslSign = response.data.data.qslSign;
        this.qslNoSign = response.data.data.qslNoSignButSend;
        this.station = response.data.data.station;
        this.thisMonth = response.data.data.thisMonth;
        this.lastMonth = response.data.data.lastMonth;
        this.thisYear = response.data.data.thisYear;
        this.lastYear = response.data.data.lastYear;
        this.freqData = response.data.data.frequency;
        this.deviceData = response.data.data.device;
        this.qsoTotal=response.data.data.qsoTotal;
        this.renderChart();
        this.renderStationChart();
        this.renderChinaChart();
        this.renderFreqChart();
        this.renderDeviceChart();
      });
      this.$axios.get('/api/statistic/getStatisticMapData',{
        headers: {
          token: localStorage.getItem('token'),
        },
      }).then(response => {
        this.mapData = response.data.data;
      })
    },
    renderChart() {
      const chartDom = document.getElementById('chart1');
      const myChart = echarts.init(chartDom);
      const signRate = this.qslSign;
      const nonSignRate = this.qslNoSign;

      const option = {
        title: {
          text: '签收情况统计',
          left: 'center',
        },
        tooltip: {
          trigger: 'item',
        },
        legend: {
          bottom: '10%',
          left: 'center',
        },
        series: [
          {
            name: '签收情况',
            type: 'pie',
            radius: '50%',
            data: [
              { value: signRate, name: '签收数目', itemStyle: { color: 'green' } },
              { value: nonSignRate, name: '未签收数目', itemStyle: { color: 'red' } },
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      };
      myChart.setOption(option);
    },
    renderStationChart() {
      const chartDom = document.getElementById('chart2');
      const myChart = echarts.init(chartDom);

      const stationData = Object.entries(this.station).map(([name, value]) => ({
        value,
        name,
      }));

      const option = {
        title: {
          text: '不同台站位置QSO数目统计',
          left: 'center',
        },
        tooltip: {
          trigger: 'item',
        },
        legend: {
          type: 'scroll', // 启用滚动分页
          bottom: '10%',
          left: 'center',
          orient: 'horizontal', // 设置图例为水平布局
          pageIconColor: '#5470C6', // 设置分页图标颜色
          pageTextStyle: {
            color: '#333', // 设置分页文字颜色
          },
        },
        series: [
          {
            name: '站点QSO数目',
            type: 'pie',
            radius: '50%',
            data: stationData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      };
      myChart.setOption(option);
    },
    // 渲染中国各省份柱形图
    renderChinaChart() {
      const chartDom = document.getElementById('chart3');
      const myChart = echarts.init(chartDom);

      // 翻译省份名称为中文
      const provinceTranslation = {
      "China": "其他中国地区",
      "JiLin China": "吉林",
      "TianJin China": "天津",
      "LiaoNing China": "辽宁",
      "BeiJing China": "北京",
      "GuangDong China": "广东",
      "ShanXi China": "山西",
      "JiangSu China": "江苏",
      "NeiMengGu China": "内蒙古",
      "XinJiang China": "新疆",
      "JiangXi China": "江西",
      "GanSu China": "甘肃",
      "SiChuan China": "四川",
      "HeiLongJiang China": "黑龙江",
      "ChongQing China": "重庆",
      "Hong Kong China": "香港特别行政区",
      "ShanDong China": "山东",
      "ShangHai China": "上海",
      "ZheJiang China": "浙江",
      "GuangXi China": "广西",
      "HeBei China": "河北",
      "FuJian China": "福建",
      "HeNan China": "河南",
      "AnHui China": "安徽",
      "HuBei China": "湖北",
      "ShaanXi China": "陕西",
      "HuNan China": "湖南"
      };

      // 过滤并翻译中国省份数据
      const chinaData = Object.entries(this.mapData)
      .filter(([name]) => name.includes("China"))
      .map(([name, value]) => ({
        name: provinceTranslation[name] || name,
        value,
      }));

      const option = {
      title: {
        text: '按呼号解析的中国各省份QSO数目统计',
        left: 'center',
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
        type: 'shadow',
        },
      },
      xAxis: {
        type: 'category',
        data: chinaData.map(item => item.name),
        axisLabel: {
        interval: 0,
        rotate: 30,
        },
      },
      yAxis: {
        type: 'value',
      },
      series: [
        {
        name: 'QSO数目',
        type: 'bar',
        data: chinaData.map(item => item.value),
        itemStyle: {
          color: '#5470C6',
        },
        },
      ],
      };

      myChart.setOption(option);
    },
    // 渲染全球各国柱形图
    renderGlobalChart() {
      const chartDom = document.getElementById('chart3');
      const myChart = echarts.init(chartDom);

      // Combine all "China" related data into one entry
      const globalData = Object.entries(this.mapData).reduce((acc, [name, value]) => {
      if (name.includes("China")) {
        const chinaEntry = acc.find(item => item.name === "中国");
        if (chinaEntry) {
        chinaEntry.value += value;
        } else {
        acc.push({ name: "中国", value });
        }
      } else {
        acc.push({ name, value });
      }
      return acc;
      }, []);

      const option = {
      title: {
        text: '全球各国家/地区QSO数目统计',
        left: 'center',
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
        type: 'shadow',
        },
      },
      xAxis: {
        type: 'category',
        data: globalData.map(item => item.name),
        axisLabel: {
        interval: 0,
        rotate: globalData.length > 10 ? 30 : 0, // Rotate labels more if too many entries
        },
      },
      yAxis: {
        type: 'value',
      },
      series: [
        {
        name: 'QSO数目',
        type: 'bar',
        data: globalData.map(item => item.value),
        itemStyle: {
          color: '#91CC75',
        },
        barWidth: globalData.length > 10 ? '60%' : '80%', // Adjust bar width based on number of entries
        },
      ],
      };

      myChart.setOption(option);
    },
    renderFreqChart() {
      const chartDom = document.getElementById('chart4');
      const myChart = echarts.init(chartDom);

      const freqData = this.freqData
        ? Object.entries(this.freqData)
            .filter(([, value]) => value > 0) // Filter out frequencies with value = 0
            .map(([name, value]) => ({
              value,
              name,
            }))
        : [];

            const option = {
        title: {
          text: '不同频率QSO统计',
          left: 'center',
        },
        tooltip: {
          trigger: 'item',
        },
        legend: {
          type: 'scroll', // 启用滚动分页
          bottom: '10%',
          left: 'center',
          orient: 'horizontal', // 设置图例为水平布局
          pageIconColor: '#5470C6', // 设置分页图标颜色
          pageTextStyle: {
            color: '#333', // 设置分页文字颜色
          },
        },
        series: [
          {
            name: '频率',
            type: 'pie',
            radius: '50%',
            data: freqData,
    
            emphasis: {
              itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
            },
          ],
            };

      myChart.setOption(option);
    },
    renderDeviceChart() {
      const chartDom = document.getElementById('chart5');
      const myChart = echarts.init(chartDom);

      const deviceData = this.deviceData
        ? Object.entries(this.deviceData)
            .filter(([, value]) => value > 0) // Filter out devices with value = 0
            .map(([name, value]) => ({
              value,
              name,
            }))
        : [];
        const option = {
        title: {
          text: '不同设备QSO统计',
          left: 'center',
        },
        tooltip: {
          trigger: 'item',
        },
        legend: {
          type: 'scroll', // 启用滚动分页
          bottom: '10%',
          left: 'center',
          orient: 'horizontal', // 设置图例为水平布局
          pageIconColor: '#5470C6', // 设置分页图标颜色
          pageTextStyle: {
            color: '#333', // 设置分页文字颜色
          },
        },
        series: [
          {
            name: '设备',
            type: 'pie',
            radius: '50%',
            data: deviceData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
        };

        myChart.setOption(option);
    },
  },
  mounted() {
    // 检查是否登录并且检查token是否过期
    //解析token
    var token = localStorage.getItem("token");
    var info 
    if (token) {
      info = jwtDecode(token);
      if(info.groupid==='1')
      {
        this.$message({
          message: "请以管理员身份登录",
          type: "warning",
        });
        this.$router.push('/user');
      }
    } else {
      this.$message({
        message: "请先登录",
        type: "warning",
      });
      this.$router.push("/login");
    }
    //如果JWT过期则跳转到登录页面
    if (info.exp < Date.now() / 1000) {
      this.$router.push("/login");
    }
    // 获取统计数据
    this.getAllStatisticData();
  },
};
</script>
<style scoped>
.admin-home {
  color: #ffffff;
  min-height: 78vh;
  padding-left: 10px;
  padding-right: 10px;
  padding-bottom: 10px;
  font-family: 'Roboto', sans-serif;
}

.title {
  text-align: center;
  font-size: 2rem;
  font-weight: bold;
  color: #007ff7d3;
  margin-top: 5px;
  margin-bottom: 5px;
}

.statistics-container {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 5px;
}

.el-statistic {
  background: rgba(255, 255, 255, 0.1);
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s, box-shadow 0.3s;
}

.el-statistic:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.3);
}

.statistic-value {
  font-size: 1.5rem;
  font-weight: bold;
  color: #00d4ff;
}

.charts-container {
  display: flex;
  justify-content: space-between;
  gap: 15px;
  margin-bottom: 5px;
}

.chart {
  width: 32%;
  height: 350px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.global-charts {
  text-align: center;
}

.chart-large {
  width: 100%;
  height: 300px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  margin-top: 5px;
}

.el-button {
  margin: 5px;
  background: linear-gradient(135deg, #00d4ff, #0078ff);
  border: none;
  color: #fff;
  font-weight: bold;
  transition: background 0.3s;
}

.el-button:hover {
  background: linear-gradient(135deg, #0078ff, #00d4ff);
}
</style>
