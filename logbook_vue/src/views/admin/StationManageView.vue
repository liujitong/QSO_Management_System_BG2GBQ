<template>
  <div class="station">
    <h1>台站地址管理</h1>
    <!-- 引入搜索框 -->
    <div style="display: flex; align-items: center; margin-bottom: 20px;">
      <el-input v-model="searchStationId" placeholder="请输入台站ID" style="width: 200px; margin-right: 10px;"></el-input>
      <el-input v-model="searchStationName" placeholder="请输入台站名称" style="width: 200px; margin-right: 10px;"></el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <!-- 引入添加按钮 -->
      <el-button type="primary" @click="handleCreate">
        <el-icon><CirclePlus /></el-icon>
        新增台站
      </el-button>
    </div>
    <!-- 引入表格 -->
    <el-table
      :data="stations"
      empty-text="暂无数据"
      :cell-style="{ textAlign: 'center' }"
      :header-cell-style="{ 'text-align': 'center' }"
      style="width: 100vw; overflow-x: auto;"
      v-loading="loading"
    >
      <el-table-column prop="stationid" label="台站ID"   min-width="70"></el-table-column>
      <el-table-column prop="stationname" label="台站名称"   min-width="200"></el-table-column>
      <el-table-column prop="grid" label="Grid" min-width="80" ></el-table-column>
      <el-table-column prop="location" label="位置" min-width="200"></el-table-column>
      <el-table-column prop="note" label="备注" min-width="150" ></el-table-column>
      <el-table-column label="操作" min-width="300">
      <template v-slot="scope">
        <el-button type="primary" @click="handleEdit(scope.row)">
        <el-icon><Edit /></el-icon>
        编辑
        </el-button>
        <el-button type="danger" @click="handleDelete(scope.row)">
        <el-icon><Delete /></el-icon>
        删除
        </el-button>
      </template>
      </el-table-column>
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[5, 10, 20]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="totalStations"
      style="margin-top: 20px; text-align: right;"
    />
  </div>
  <el-dialog
    v-model="dialogVisible"
    title="编辑台站"
    width="500"
    :before-close="handleClose"
  >
    <el-form :model="form" label-width="80px">
      <el-form-item label="台站ID">
        <el-input v-model="form.stationid" disabled></el-input>
      </el-form-item>
      <el-form-item label="台站名称">
        <el-input v-model="form.stationname"></el-input>
      </el-form-item>
      <el-form-item label="Grid">
        <el-input v-model="form.grid"></el-input>
        <el-button type="primary" @click="locationToGrid">获取当前网格</el-button>
      </el-form-item>
      <el-form-item label="位置">
        <el-input v-model="form.location"></el-input>
        <el-button type="primary" @click="getCurrentLocation">获取当前经纬度</el-button>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.note"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirm">确认</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog
  v-model="createDialogVisible"
  title="新增台站"
  width="500"
  :before-close="handleClose"
>
  <el-form :model="form" label-width="80px">
    <el-form-item label="台站ID" >
      <el-input v-model="form.stationid" disabled></el-input>
    </el-form-item>
    <el-form-item label="台站名称">
      <el-input v-model="form.stationname"></el-input>
    </el-form-item>
    <el-form-item label="Grid">
      <el-input v-model="form.grid"></el-input>
      <el-button type="primary" @click="locationToGrid">获取当前网格</el-button>
    </el-form-item>
    <el-form-item label="位置">
      <el-input v-model="form.location"></el-input>
      <el-button type="primary" @click="getCurrentLocation">获取当前经纬度</el-button>
    </el-form-item>
    <el-form-item label="备注">
      <el-input v-model="form.note"></el-input>
    </el-form-item>
  </el-form>
  <template #footer>
    <div class="dialog-footer">
      <el-button @click="createDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleCreateConfirm">确认</el-button>
    </div>
  </template>
</el-dialog>
</template>

<script>
export default {
  data() {
    return {
      stations: [],
      currentPage: 1,
      pageSize: 5,
      totalStations: 0,
      searchStationId: '',
      searchStationName: '',
      loading: true,
      dialogVisible: false,
      form: {
        stationid: '',
        stationname: '',
        grid: '',
        location: '',
        note: ''
      },
      createDialogVisible: false,

    };
  },
  methods: {
    handleCreate() {
      this.form = {
        stationid: '',
        stationname: '',
        grid: '',
        location: '',
        note: ''
      };
      this.createDialogVisible = true;
    },
    handleCreateConfirm() {
      this.$confirm('确认新增该台站信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/station/add', this.form, {
          headers: {
            'token': localStorage.getItem('token')
          }
        }).then(response => {
          if (response.data.code !== '200') {
            this.$message({
              message: response.data.message,
              type: "error",
            });
            return;
          }
          this.$message({
            message: "新增成功",
            type: "success",
          });
          this.createDialogVisible = false;
          this.fetchStations();
        }).catch(error => {
          console.error("There was an error adding the station:", error);
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消新增'
        });
      });
    },
    fetchStations() {
      //判断是否存在搜索条件
      if (this.searchStationId || this.searchStationName) {
        this.handleSearch();
        return;
      }
      this.loading = true;
      this.$axios.get('/api/station/getList', {
      params: {
        currentPage: this.currentPage,
        pageSize: this.pageSize
      },
      headers: {
        'token': localStorage.getItem('token')
      }
      }).then(response => {
      this.stations = response.data.data.records;
      this.totalStations = response.data.data.total;
      }).catch(error => {
      console.error("There was an error fetching the stations:", error);
      });
      this.loading = false;
    },
    handleEdit(row) {
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      //获取到要删除的id
      let id = row.stationid;
      //进行弹窗确认
      this.$confirm('确认删除该台站信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/station/delete',null,{
              params:{ stationId: id }, // 请求体中的数据
            headers: { 'token': localStorage.getItem('token') }, // 配置项，如headers
            }
            ).then(response => {
              if (response.data.code === '200') {
                this.$message({
                  message: "删除成功",
                  type: "success"
                });
              }
              this.fetchStations();
            }).catch(error => {
              console.error("There was an error deleting the station:", error);
            });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchStations();
    },
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchStations();
    },
    handleSearch(){
      this.loading = true;
      this.$axios.get('/api/station/getList', {
        params: {
          currentPage: this.currentPage,
          pageSize: this.pageSize,
          stationId: this.searchStationId,
          stationName: this.searchStationName
        },
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        if(response.data.message=="NoData"){
          this.$message({
            message: "没有找到相关数据",
            type: "warning",
          });
          this.stations = [];
          this.totalStations=0;
          this.loading = false;
          return;
        }
        this.stations = response.data.data.records;
        this.totalStations = response.data.data.total;
        this.loading = false;
      }).catch(error => {
        console.error("There was an error fetching the stations:", error);
      });
      // Handle search action
    },
    handleConfirm() {
      //进行弹窗确认
      this.$confirm('确认修改该台站信息吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/api/station/update', this.form, {
        headers: {
          'token': localStorage.getItem('token')
        }
      }).then(response => {
        console.log(response.data);
        this.$message({
          message: "修改成功",
          type: "success",
        });
        this.dialogVisible = false;
        this.fetchStations();
      }).catch(error => {
        console.error("There was an error updating the station:", error);
      });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消修改'
        });
      });

    },
    getCurrentLocation() {
      //调用浏览器的geolocation API获取当前位置
      navigator.geolocation.getCurrentPosition(position => {
        this.form.location = `${position.coords.latitude.toFixed(6)}, ${position.coords.longitude.toFixed(6)}`;
      });
    },
    locationToGrid() {
      if (this.form.location === "" || this.form.location === null) {
        this.$message({
          message: '位置不能为空',
          type: 'error'
        });
        return;
      }
      let location = this.form.location.split(',');
      var lon = parseFloat(location[1].trim());
      var lat = parseFloat(location[0].trim());

      let field1 = String.fromCharCode('A'.charCodeAt(0) + Math.floor((lon + 180) / 20));
      let field2 = String.fromCharCode('A'.charCodeAt(0) + Math.floor((lat + 90) / 10));
      let Field = field1 + field2;

      let square1 = Math.floor(((lon + 180) % 20) / 2);
      let square2 = Math.floor((lat + 90) % 10);
      let code = Field + square1.toString() + square2.toString();

      let subsquare1 = Math.floor(((lon + 180) % 2) * 12);
      let subsquare2 = Math.floor(((lat + 90) % 1) * 24);
      code = code + String.fromCharCode('a'.charCodeAt(0) + subsquare1) + String.fromCharCode('a'.charCodeAt(0) + subsquare2);

      this.form.grid = code;
    }
  },
  mounted() {
    this.fetchStations();
  }
};
</script>


<style>
/* 将表格和分页器居中显示 */
.el-table {
  width: 100%;
  padding: 0 0 0 0;
  display: flex;
}
.pagination {
  margin: 20px;
  justify-content: center;
  display: flex;
}
</style>
