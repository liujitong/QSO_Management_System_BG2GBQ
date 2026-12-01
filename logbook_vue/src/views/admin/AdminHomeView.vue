<template>
  <div class="admin-home">
    <h1 class="title" >通联日志管理系统管理程序仪表板</h1>
    <div style="display: flex; justify-content: center; margin: 10px 0;">
      <el-pagination
      layout="prev, pager, next"
      :total="4"
      :page-size="1"
      :current-page="currentPage"
      @current-change="currentPage = $event"
      background="false"
      style="background: none;"
      />
    </div>
    <div v-show="currentPage === 1">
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
    <!-- 2,3,4号页面内容占位 -->
    <div v-show="currentPage === 2">
      <div style="text-align:center; color:#888; margin-top:20;">
        <el-button type="primary" :disabled="mapType === 'china'" @click="switchMap('china')">全国统计</el-button>
        <el-button type="primary" :disabled="mapType === 'world'" @click="switchMap('world')">全球统计</el-button>
        <div id="mapChart" style="width: 80vw; height: 60vh; margin: 30px auto 0;"></div>
      </div>
    </div>
    <div v-show="currentPage === 3">
      <div style="text-align:center; color:#888; margin-top:100px;">第3页内容待添加</div>
    </div>
    <div v-show="currentPage === 4">
      <div style="text-align:center; color:#888; margin-top:100px;">第4页内容待添加</div>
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
      currentPage: 1,
    };
  },
  computed: {
    // 国家名称标准化映射表
    countryTranslation() {
      return {
        "Republic of Korea": "Korea",
        "United States of America": "United States",
        "United Kingdom": "United Kingdom",
        "Iran (Islamic Republic of)": "Iran",
        "Venezuela (Bolivarian Republic of)": "Venezuela",
        "Côte d'Ivoire": "Ivory Coast",
        "Russian Federation": "Russia",
        // 欧洲的russia和亚洲的Russia合并为一个
        "European Russia": "Russia",
        "Asiatic Russia": "Russia",
        // 英格兰及其他英国组成部分合并为United Kingdom
        "England": "United Kingdom",
        "Scotland": "United Kingdom",
        "Wales": "United Kingdom",
        "Northern Ireland": "United Kingdom",
        "Fed. Rep. of Germany": "Germany",
      };
    },
    // 世界地图英文名到中文名映射
    worldNameMap() {
      return {
        "Afghanistan": "阿富汗",
        
        "Albania": "阿尔巴尼亚",
        "Algeria": "阿尔及利亚",
        "Angola": "安哥拉",
        "Argentina": "阿根廷",
        "Armenia": "亚美尼亚",
        "Australia": "澳大利亚",
        "Austria": "奥地利",
        "Azerbaijan": "阿塞拜疆",
        "Bahamas": "巴哈马",
        "Bahrain": "巴林",
        "Bangladesh": "孟加拉国",
        "Belarus": "白俄罗斯",
        "Belgium": "比利时",
        "Belize": "伯利兹",
        "Benin": "贝宁",
        "Bhutan": "不丹",
        "Bolivia": "玻利维亚",
        "Bosnia and Herz.": "波斯尼亚和黑塞哥维那",
        "Botswana": "博茨瓦纳",
        "Brazil": "巴西",
        "British Virgin Islands": "英属维京群岛",
        "Brunei": "文莱",
        "Bulgaria": "保加利亚",
        "Burkina Faso": "布基纳法索",
        "Burundi": "布隆迪",
        "Cambodia": "柬埔寨",
        "Cameroon": "喀麦隆",
        "Canada": "加拿大",
        "Cape Verde": "佛得角",
        "Cayman Islands": "开曼群岛",
        "Central African Rep.": "中非共和国",
        "Chad": "乍得",
        "Chile": "智利",
        "China": "中国",
        "Colombia": "哥伦比亚",
        "Comoros": "科摩罗",
        "Congo": "刚果",
        "Costa Rica": "哥斯达黎加",
        "Croatia": "克罗地亚",
        "Cuba": "古巴",
        "Cyprus": "塞浦路斯",
        "Czech Rep.": "捷克共和国",
        "Côte d'Ivoire": "科特迪瓦",
        "Dem. Rep. Congo": "刚果民主共和国",
        "Dem. Rep. Korea": "朝鲜",
        "Denmark": "丹麦",
        "Djibouti": "吉布提",
        "Dominican Rep.": "多米尼加共和国",
        "Ecuador": "厄瓜多尔",
        "Egypt": "埃及",
        "El Salvador": "萨尔瓦多",
        "Equatorial Guinea": "赤道几内亚",
        "Eritrea": "厄立特里亚",
        "Estonia": "爱沙尼亚",
        "Ethiopia": "埃塞俄比亚",
        "Falkland Is.": "福克兰群岛",
        "Fiji": "斐济",
        "Finland": "芬兰",
        "Fr. S. Antarctic Lands": "所罗门群岛",
        "France": "法国",
        "Gabon": "加蓬",
        "Gambia": "冈比亚",
        "Georgia": "格鲁吉亚",
        "Germany": "德国",
        "Ghana": "加纳",
        "Greece": "希腊",
        "Greenland": "格陵兰",
        "Guatemala": "危地马拉",
        "Guinea": "几内亚",
        "Guinea-Bissau": "几内亚比绍",
        "Guyana": "圭亚那",
        "Haiti": "海地",
        "Honduras": "洪都拉斯",
        "Hungary": "匈牙利",
        "Iceland": "冰岛",
        "India": "印度",
        "Indonesia": "印度尼西亚",
        "Iran": "伊朗",
        "Iraq": "伊拉克",
        "Ireland": "爱尔兰",
        "Isle of Man": "马恩岛",
        "Israel": "以色列",
        "Italy": "意大利",
        "Jamaica": "牙买加",
        "Japan": "日本",
        "Jordan": "约旦",
        "Kazakhstan": "哈萨克斯坦",
        "Kenya": "肯尼亚",
        "Korea": "韩国",
        "Kuwait": "科威特",
        "Kyrgyzstan": "吉尔吉斯斯坦",
        "Lao PDR": "老挝",
        "Latvia": "拉脱维亚",
        "Lebanon": "黎巴嫩",
        "Lesotho": "莱索托",
        "Liberia": "利比里亚",
        "Libya": "利比亚",
        "Lithuania": "立陶宛",
        "Luxembourg": "卢森堡",
        "Macedonia": "马其顿",
        "Madagascar": "马达加斯加",
        "Malawi": "马拉维",
        "Malaysia": "马来西亚",
        "Maldives": "马尔代夫",
        "Mali": "马里",
        "Malta": "马耳他",
        "Mauritania": "毛利塔尼亚",
        "Mauritius": "毛里求斯",
        "Mexico": "墨西哥",
        "Moldova": "摩尔多瓦",
        "Monaco": "摩纳哥",
        "Mongolia": "蒙古",
        "Montenegro": "黑山共和国",
        "Morocco": "摩洛哥",
        "Mozambique": "莫桑比克",
        "Myanmar": "缅甸",
        "Namibia": "纳米比亚",
        "Nepal": "尼泊尔",
        "Netherlands": "荷兰",
        "New Caledonia": "新喀里多尼亚",
        "New Zealand": "新西兰",
        "Nicaragua": "尼加拉瓜",
        "Niger": "尼日尔",
        "Nigeria": "尼日利亚",
        "Norway": "挪威",
        "Oman": "阿曼",
        "Pakistan": "巴基斯坦",
        "Panama": "巴拿马",
        "Papua New Guinea": "巴布亚新几内亚",
        "Paraguay": "巴拉圭",
        "Peru": "秘鲁",
        "Philippines": "菲律宾",
        "Poland": "波兰",
        "Portugal": "葡萄牙",
        "Puerto Rico": "波多黎各",
        "Qatar": "卡塔尔",
        "Reunion": "留尼旺",
        "Romania": "罗马尼亚",
        "European Russia": "俄罗斯",
        "Asiatic Russia": "俄罗斯",
        "Russia": "俄罗斯",
        "Rwanda": "卢旺达",
        "S. Geo. and S. Sandw. Is.": "南乔治亚和南桑威奇群岛",
        "S. Sudan": "南苏丹",
        "San Marino": "圣马力诺",
        "Saudi Arabia": "沙特阿拉伯",
        "Senegal": "塞内加尔",
        "Serbia": "塞尔维亚",
        "Sierra Leone": "塞拉利昂",
        "Singapore": "新加坡",
        "Slovakia": "斯洛伐克",
        "Slovenia": "斯洛文尼亚",
        "Solomon Is.": "所罗门群岛",
        "Somalia": "索马里",
        "South Africa": "南非",
        "Spain": "西班牙",
        "Sri Lanka": "斯里兰卡",
        "Sudan": "苏丹",
        "Suriname": "苏里南",
        "Swaziland": "斯威士兰",
        "Sweden": "瑞典",
        "Switzerland": "瑞士",
        "Syria": "叙利亚",
        "Taiwan": "中国台湾",
        "Tajikistan": "塔吉克斯坦",
        "Tanzania": "坦桑尼亚",
        "Thailand": "泰国",
        "Togo": "多哥",
        "Tonga": "汤加",
        "Trinidad and Tobago": "特立尼达和多巴哥",
        "Tunisia": "突尼斯",
        "Turkey": "土耳其",
        "Turkmenistan": "土库曼斯坦",
        "U.S. Virgin Islands": "美属维尔京群岛",
        "Uganda": "乌干达",
        "Ukraine": "乌克兰",
        "United Arab Emirates": "阿拉伯联合酋长国",
        "United Kingdom": "英国",
        "United States": "美国",
        "Uruguay": "乌拉圭",
        "Uzbekistan": "乌兹别克斯坦",
        "Vanuatu": "瓦努阿图",
        "Vatican City": "梵蒂冈城",
        "Venezuela": "委内瑞拉",
        "Vietnam": "越南",
        "W. Sahara": "西撒哈拉",
        "Yemen": "也门",
        "Yugoslavia": "南斯拉夫",
        "Zaire": "扎伊尔",
        "Zambia": "赞比亚",
        "Zimbabwe": "津巴布韦",
        "Nauru": "瑙鲁",
        "Vienna Intl Ctr" : "维也纳国际会议中心（联合国）"
      };
    }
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
      "JiLin China": "吉林省",
      "TianJin China": "天津市",
      "LiaoNing China": "辽宁省",
      "BeiJing China": "北京市",
      "GuangDong China": "广东省",
      "ShanXi China": "山西省",
      "JiangSu China": "江苏省",
      "NeiMengGu China": "内蒙古自治区",
      "XinJiang China": "新疆维吾尔自治区",
      "JiangXi China": "江西省",
      "GanSu China": "甘肃省",
      "SiChuan China": "四川省",
      "HeiLongJiang China": "黑龙江省",
      "ChongQing China": "重庆市",
      "Hong Kong China": "香港特别行政区",
      "ShanDong China": "山东省",
      "ShangHai China": "上海市",
      "ZheJiang China": "浙江省",
      "GuangXi China": "广西壮族自治区",
      "HeBei China": "河北省",
      "FuJian China": "福建省",
      "HeNan China": "河南省",
      "AnHui China": "安徽省",
      "HuBei China": "湖北省",
      "ShaanXi China": "陕西省",
      "HuNan China": "湖南省",
      "Taiwan China": "台湾省",
      "YunNan China": "云南省",
      "GuiZhou China": "贵州省",
      "NingXia China": "宁夏回族自治区",
      "Qinghai China": "青海省",
      "Xinjiang China": "新疆维吾尔自治区",
      "HaiNan China": "海南省",
      "XiZang China": "西藏自治区"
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
      let globalData = Object.entries(this.mapData).reduce((acc, [name, value]) => {
        if (name.includes("China")) {
          const chinaEntry = acc.find(item => item.name === "中国");
          if (chinaEntry) {
            chinaEntry.value += value;
          } else {
            acc.push({ name: "中国", value });
          }
        } 
        // 合并俄罗斯相关条目
        else if (name === "European Russia" || name === "Asiatic Russia") {
          const russiaEntry = acc.find(item => item.name === "俄罗斯");
          if (russiaEntry) {
            russiaEntry.value += value;
          } else {
            acc.push({ name: "俄罗斯", value });
          }
        } else {
          acc.push({ name, value });
        }
        return acc;
      }, []);

      // 应用国家名称标准化转换
      globalData.forEach(item => {
        item.name = this.countryTranslation[item.name] || item.name;
      });

      // 将国家名称转换为中文
      globalData = globalData.map(item => ({
        name: this.worldNameMap[item.name] || item.name,
        value: item.value
      }));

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
            rotate: 20,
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
    renderWorldMap(mapChart) {
      // 注册世界地图
      import('../../assets/world.json').then(worldJson => {
        echarts.registerMap('world', worldJson.default);
        // 合并所有含"China"的项为一个"China"
        let worldData = Object.entries(this.mapData).reduce((acc, [name, value]) => {
          if (name.includes("China")) {
            const chinaEntry = acc.find(item => item.name === "China");
            if (chinaEntry) {
              chinaEntry.value += value;
            } else {
              acc.push({ name: "China", value });
            }
          } 
          // 合并俄罗斯相关条目
          else if (name === "European Russia" || name === "Asiatic Russia") {
            const russiaEntry = acc.find(item => item.name === "Russia");
            if (russiaEntry) {
              russiaEntry.value += value;
            } else {
              acc.push({ name: "Russia", value });
            }
          } else {
            acc.push({ name, value });
          }
          return acc;
        }, []);

        // 应用国家名称标准化转换
        worldData.forEach(item => {
          item.name = this.countryTranslation[item.name] || item.name;
        });

        // 将国家名称转换为中文
        worldData = worldData.map(item => ({
          name: this.worldNameMap[item.name] || item.name,
          value: item.value
        }));

        mapChart.setOption({
          title: {
            text: '全球QSO分布图',
            left: 'center',
          },
          tooltip: {
            trigger: 'item',
            formatter: function(params) {
              // params.name 已经是中文
              return params.name + ' : ' + (params.value || 0);
            }
          },
          visualMap: {
            min: 0,
            max: Math.max(1, ...worldData.map(item => item.value)),
            left: 'left',
            top: 'bottom',
            text: ['高', '低'],
            calculable: true,
            inRange: {
              color: ['#ffeb3b', '#f44336']
            }
          },
          series: [
            {
              name: 'QSO数目',
              type: 'map',
              map: 'world',
              roam: true,
              emphasis: {
                label: {
                  show: true,
                },
              },
              data: worldData,
              layoutCenter: ['50%', '50%'],
              layoutSize: '90%',
              nameMap: this.worldNameMap // 关键：让地图区域也显示中文
            },
          ],
        });
      });
    },
    switchMap(type) {
      this.mapType = type;
      const mapChartDom = document.getElementById('mapChart');
      const mapChart = echarts.init(mapChartDom);
      mapChart.clear(); // 清除之前的图表内容
      if (type === 'china') {
        this.renderChinaMap(mapChart);
      } else if (type === 'world') {
        this.renderWorldMap(mapChart);
      }
    },
    renderChinaMap(mapChart) {
      // 注册中国地图
      import('../../assets/中华人民共和国.json').then(chinaJson => {
        echarts.registerMap('china', chinaJson.default);

        // 省份英文名到中文名映射
        const provinceTranslation = {
          "HeiLongJiang": "黑龙江省",
          "JiLin": "吉林省",
          "LiaoNing": "辽宁省",
          "BeiJing": "北京市",
          "TianJin": "天津市",
          "ShanXi": "山西省",
          "NeiMengGu": "内蒙古自治区",
          "XinJiang": "新疆维吾尔自治区",
          "JiangSu": "江苏省",
          "JiangXi": "江西省",
          "GanSu": "甘肃省",
          "SiChuan": "四川省",
          "ChongQing": "重庆市",
          "Hong Kong": "香港特别行政区",
          "ShanDong": "山东省",
          "ShangHai": "上海市",
          "ZheJiang": "浙江省",
          "GuangXi": "广西壮族自治区",
          "HeBei": "河北省",
          "FuJian": "福建省",
          "HeNan": "河南省",
          "AnHui": "安徽省",
          "HuBei": "湖北省",
          "ShaanXi": "陕西省",
          "HuNan": "湖南省",
          "GuangDong": "广东省",
          "Taiwan": "台湾省",
          "Macao": "澳门特别行政区",
          "YunNan": "云南省",
          "HaiNan": "海南省",
          "NingXia": "宁夏回族自治区",
          "GuiZhou": "贵州省",
          "Qinghai": "青海省",
          "XiZang": "西藏自治区"
        };

        // 处理数据
        const chinaData = Object.entries(this.mapData)
          .filter(([name, value]) => {
            return value >= 1 &&
              (name.endsWith("China") ||
                name === "Taiwan" ||
                name === "Macao");
          })
          .map(([name, value]) => {
            let provinceEn = name.replace(" China", "");
            return {
              name: provinceTranslation[provinceEn] || provinceEn,
              value
            };
          });
        
        mapChart.setOption({
          title: {
            text: '中国QSO分布图',
            left: 'center',
          },
          tooltip: {
            trigger: 'item',
          },
          visualMap: {
            min: 0,
            max: Math.max(1, ...chinaData.map(item => item.value)),
            left: 'left',
            top: 'bottom',
            text: ['高', '低'],
            calculable: true,
            inRange: {
                color: ['#ffeb3b', '#f44336']
            }
          },
          series: [
            {
              name: 'QSO数目',
              type: 'map',
              map: 'china',
              roam: true,
              emphasis: {
                label: {
                  show: true,
                },
              },
              data: chinaData,
              // 保证完整显示中国地图
              layoutCenter: ['50%', '50%'],
              layoutSize: '90%',
            },
          ],
        });

      });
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
.mapchart {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 80vw;
  max-width: 1200px;
  height: 60vh;
  max-height: 700px;
  margin: 30px auto 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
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
