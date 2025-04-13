<template>
  <div>
    <el-select v-model="selectedQslNo" placeholder="请选择">
      <el-option
        v-for="qslNo in QslNoList"
        :key="qslNo"
        :label="qslNo"
        :value="qslNo"
      />
    </el-select>
  </div>
</template>

<script>
export default {
  data() {
    return {
      selectedQslNo: null,
      QslNoList: [], // 示例数据，请根据实际情况填充
    };
  },
  created() {
    this.fetchQslNoList();
  },
  methods: {
    fetchQslNoList() {
      this.$axios.get('/api/qsl/GetAllQslNo',{
        headers:{
          token:localStorage.getItem('token')
        }
      })
        .then((response) => {
          this.QslNoList = response.data.data;
        })
        .catch((error) => {
          console.error('Error fetching QSL numbers:', error);
        });
    },
  },
};
</script>