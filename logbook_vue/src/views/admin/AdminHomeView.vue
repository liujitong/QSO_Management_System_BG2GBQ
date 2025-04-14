<template>
  <h1>BG2GBQ的通联日志管理系统后台管理程序</h1>
  <!-- 统计窗口 -->
  <div style="border: 1px solid #ccc; padding: 10px; border-radius: 5px;">
    <el-row>
      <el-col :span="6">
        <el-statistic 
          title="已发送的卡片数目" 
          :value="qslSend">
          <template #value>
            <span style="background-color: lightblue; color: black; padding: 2px 5px; border-radius: 3px;">{{ qslSend }}</span>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic 
          title="已接收的卡片数目" 
          :value="qslRecv">
          <template #value>
            <span style="background-color: lightgray; color: black; padding: 2px 5px; border-radius: 3px;">{{ qslRecv }}</span>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic 
          title="签收率" 
          :value="(qslSign / (qslSign + qslNoSign) * 100).toFixed(2) + '%'">
        </el-statistic>
       </el-col>
      <el-col :span="6">
        <el-statistic 
          title="未签收率" 
          :value="(qslNoSign / (qslSign + qslNoSign) * 100).toFixed(2) + '%'">
          <template #value>
        <span style="color: red !important;">{{ (qslNoSign / (qslSign + qslNoSign) * 100).toFixed(2) }}%</span>
          </template>
        </el-statistic>
      </el-col>

    </el-row>
  </div>
  <div style="margin-top:5px;" >
  <div style="display: flex; justify-content: space-between;">
    <div id="chart1" style="width: 48%; height: 400px;"></div>
    <div id="chart2" style="width: 48%; height: 400px;"></div>
  </div>
  <el-row :gutter="16">
    <el-col :span="12">
      <div class="statistic-card">
        <el-statistic :value="thisMonth">
          <template #title>
            <div style="display: inline-flex; align-items: center">
              本月QSO数
              <el-tooltip
                effect="dark"
                content="本月的QSO数量"
                placement="top"
              >
                <el-icon style="margin-left: 4px" :size="12">
                  <Warning />
                </el-icon>
              </el-tooltip>
            </div>
          </template>
        </el-statistic>
        <div class="statistic-footer">
          <div class="footer-item">
            <span>相比上月</span>
            <span :class="thisMonth > lastMonth ? 'green' : 'red'">
              {{ (((thisMonth - lastMonth) / lastMonth) * 100).toFixed(2) }}%
              <el-icon>
                <component :is="thisMonth > lastMonth ? 'CaretTop' : 'CaretBottom'" />
              </el-icon>
            </span>
          </div>
        </div>
      </div>
    </el-col>
    <el-col :span="12">
      <div class="statistic-card">
        <el-statistic :value="thisYear">
          <template #title>
            <div style="display: inline-flex; align-items: center">
              本年QSO数
              <el-tooltip
                effect="dark"
                content="今年的QSO数量"
                placement="top"
              >
                <el-icon style="margin-left: 4px" :size="12">
                  <Warning />
                </el-icon>
              </el-tooltip>
            </div>
          </template>
        </el-statistic>
        <div class="statistic-footer">
          <div class="footer-item">
            <span>相比去年</span>
            <span :class="thisYear > lastYear ? 'green' : 'red'">
              {{ (((thisYear - lastYear) / lastYear) * 100).toFixed(2) }}%
              <el-icon>
                <component :is="thisYear > lastYear ? 'CaretTop' : 'CaretBottom'" />
              </el-icon>
            </span>
          </div>
        </div>
      </div>
    </el-col>
  </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'AdminHomeView',
  data() {
    return {
      qslSend: 0,
      qslRecv: 0,
      qslSign: 0,
      qslNoSign: 0,
      station:{},
      thisMonth:0,
      lastMonth:0,
      thisYear:0,
      lastYear:0,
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
        
        this.renderChart();
        this.renderStationChart();
      });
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
          bottom: '10%',
          left: 'center',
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
  },
  mounted() {
    this.getAllStatisticData();
  },
};
</script>
<style scoped>
:global(h2#card-usage ~ .example .example-showcase) {
  background-color: var(--el-fill-color) !important;
}

.el-statistic {
  --el-statistic-content-font-size: 32px;
  --el-statistic-title-font-size: 18px;
  --el-statistic-title-color: var(--el-text-color-primary);
  --el-statistic-content-color: var(--el-color-primary);
}

.statistic-card {
  height: 100%;
  padding: 20px;
  border-radius: 12px;
  background-color: var(--el-bg-color-overlay);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.statistic-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
}

.statistic-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
  font-size: 18px; /* Increased font size */
  color: var(--el-text-color-secondary);
  margin-top: 20px;
  font-weight: bold; /* Added bold for emphasis */
}

.statistic-footer .footer-item {
  display: flex;
  justify-content: center; /* Centered content */
  align-items: center;
}

.statistic-footer .footer-item span:last-child {
  display: inline-flex;
  align-items: center;
  margin-left: 6px;
}

.green {
  color: var(--el-color-success);
  font-weight: bold;
}

.red {
  color: var(--el-color-error);
  font-weight: bold;
}

.el-statistic__title {
  font-size: 18px;
  font-weight: bold;
  color: var(--el-text-color-primary);
}

.el-statistic__content {
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}
</style>
