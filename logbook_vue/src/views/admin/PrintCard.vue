<template>
  <div class="qrcode-container">
    <h2>通联确认/卡片签收二维码生成</h2>
    
    <!-- 通联日志搜索和选择 -->
    <el-form :model="searchForm" label-width="120px" style="max-width: 800px; margin: 0 auto 30px;">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="呼号">
            <el-input v-model="searchForm.callsign" placeholder="请输入呼号"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="开始日期">
            <el-date-picker v-model="searchForm.startDate" type="date" placeholder="选择开始日期"></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="结束日期">
            <el-date-picker v-model="searchForm.endDate" type="date" placeholder="选择结束日期"></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item>
        <el-button type="primary" @click="searchLogs">搜索日志</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 通联日志列表 -->
    <div v-if="logs.length > 0" class="log-list" style="max-width: 800px; margin: 0 auto 30px;">
      <el-table :data="logs" style="width: 100%" @row-click="selectLog">
        <el-table-column prop="id" label="日志ID" width="120"></el-table-column>
        <el-table-column prop="callsign" label="呼号" width="120"></el-table-column>
        <el-table-column prop="freq" label="频率" width="100"></el-table-column>
        <el-table-column prop="mode" label="模式" width="80"></el-table-column>
        <el-table-column prop="time" label="时间" width="180"></el-table-column>
      </el-table>
      <el-pagination
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; text-align: center;"
      ></el-pagination>
    </div>
    
    <!-- 二维码生成表单 -->
    <el-form :model="form" label-width="120px" style="max-width: 600px; margin: 0 auto;">
      <el-form-item label="选中日志ID">
        <el-input v-model="form.logId" placeholder="请从上方列表选择日志" disabled></el-input>
      </el-form-item>
      <el-form-item label="二维码类型">
        <el-radio-group v-model="form.qrType">
          <el-radio label="sign">卡片签收</el-radio>
          <el-radio label="confirm">通联确认</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="generateQRCode" :disabled="!form.logId">生成二维码</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 二维码结果 -->
    <div v-if="qrCodeUrl" class="qrcode-result">
      <h3>生成的二维码</h3>
      <div class="qrcode-image">
        <img :src="qrCodeUrl" alt="二维码">
      </div>
      <div class="qrcode-info">
        <p>链接: <el-link :href="qrLink" target="_blank">{{ qrLink }}</el-link></p>
        <el-button type="success" @click="copyLink">复制链接</el-button>
        <el-button type="info" @click="downloadQRCode">下载二维码</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.qrcode-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.qrcode-container h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.qrcode-result {
  margin-top: 40px;
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #f5f7fa;
}

.qrcode-result h3 {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

.qrcode-image {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.qrcode-image img {
  width: 200px;
  height: 200px;
}

.qrcode-info {
  text-align: center;
}

.qrcode-info p {
  margin-bottom: 15px;
  word-break: break-all;
}

.log-list {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 20px;
  background-color: #fff;
}
</style>

<script>
import QRCode from 'qrcode';

export default {
  name: 'QRCodeGenerator',
  data() {
    return {
      form: {
        logId: '',
        qrType: 'sign'
      },
      searchForm: {
        callsign: '',
        startDate: '',
        endDate: ''
      },
      logs: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      qrCodeUrl: '',
      qrLink: ''
    };
  },
  mounted() {
    // 初始加载日志列表
    this.searchLogs();
  },
  methods: {
    // 搜索通联日志
    searchLogs() {
      const params = {
        callsign: this.searchForm.callsign,
        start: this.searchForm.startDate ? this.searchForm.startDate.toISOString().split('T')[0] : '',
        end: this.searchForm.endDate ? this.searchForm.endDate.toISOString().split('T')[0] : '',
        page: this.currentPage,
        size: this.pageSize
      };
      
      this.$axios.get('/api/log/getList_admin', {
        params,
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(res => {
        if (res.data.data) {
          this.logs = res.data.data.records;
          this.total = res.data.data.total;
        }
      }).catch(() => {
        this.$message.error('获取日志失败');
      });
    },
    
    // 重置搜索
    resetSearch() {
      this.searchForm = {
        callsign: '',
        startDate: '',
        endDate: ''
      };
      this.currentPage = 1;
      this.searchLogs();
    },
    
    // 分页处理
    handleCurrentChange(page) {
      this.currentPage = page;
      this.searchLogs();
    },
    
    // 选择日志
    selectLog(row) {
      this.form.logId = row.id;
      this.$message.success(`已选择日志ID: ${row.id}`);
    },
    
    // 生成二维码
    async generateQRCode() {
      if (!this.form.logId) {
        this.$message.error('请选择日志');
        return;
      }
      
      // 生成base64编码的ID
      const base64Id = btoa(this.form.logId);
      
      // 构建链接
      const baseUrl = window.location.origin;
      this.qrLink = `${baseUrl}/${this.form.qrType}/${base64Id}`;
      
      try {
        // 生成二维码
        const canvas = await QRCode.toCanvas(this.qrLink, {
          width: 200,
          margin: 1
        });
        
        // 将canvas转换为data URL
        this.qrCodeUrl = canvas.toDataURL('image/png');
        
        this.$message.success('二维码生成成功');
      } catch (error) {
        console.error('生成二维码失败:', error);
        this.$message.error('生成二维码失败');
      }
    },
    
    // 复制链接
    copyLink() {
      navigator.clipboard.writeText(this.qrLink).then(() => {
        this.$message.success('链接已复制到剪贴板');
      }).catch(() => {
        this.$message.error('复制失败，请手动复制');
      });
    },
    
    // 下载二维码
    downloadQRCode() {
      if (!this.qrCodeUrl) return;
      
      const link = document.createElement('a');
      link.href = this.qrCodeUrl;
      link.download = `qrcode_${this.form.qrType}_${this.form.logId}.png`;
      link.click();
      
      this.$message.success('二维码已下载');
    }
  }
};
</script>