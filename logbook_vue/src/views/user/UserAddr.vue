<template>
  <div class="user-addr">
    <!-- 放一个卡片显示出该用户的地址信息 -->
    <el-card>
      <template v-slot:header>
        <h1>{{ this.$t('userAddr.title') }}</h1>
        <el-button type="primary" @click="handleEdit">{{ this.$t('userAddr.EditTitle') }}</el-button>
      </template>
      <el-descriptions :title="this.$t('userAddr.title')" :column="1" size="large" border>
        <el-descriptions-item :label="this.$t('userAddr.UserID')"  width="20%">
          {{ userAddr.userid }}
        </el-descriptions-item>
        <el-descriptions-item :label="this.$t('userAddr.Name')"  width="20%">
          {{ userAddr.name }}
        </el-descriptions-item>
        <el-descriptions-item :label="this.$t('userAddr.TelephoneNumber')"  width="20%">
          {{ userAddr.telephone }}
        </el-descriptions-item>
        <el-descriptions-item :label="this.$t('userAddr.Addr')"  width="20%">
          {{ userAddr.address }}
        </el-descriptions-item>
        <el-descriptions-item :label="this.$t('userAddr.Zipcode')"  width="20%">
          {{ userAddr.zipCode }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
  <!-- 修改地址对话框 -->
  <el-dialog :title="this.$t('userAddr.EditTitle')" v-model="EditDialogVisible">
    <el-form>
      <el-form-item :label="this.$t('userAddr.Recipient')">
        <el-input v-model="form.name" :placeholder="this.$t('userAddr.EnterRecipientName')"></el-input>
      </el-form-item>
      <el-form-item :label="this.$t('userAddr.ContactNumber')">
        <el-input v-model="form.telephone" :placeholder="this.$t('userAddr.EnterContactNumber')"></el-input>
      </el-form-item>
      <el-form-item :label="this.$t('userAddr.Address')">
        <el-input v-model="form.address" :placeholder="this.$t('userAddr.EnterAddress')"></el-input>
      </el-form-item>
      <el-form-item :label="this.$t('userAddr.ZipCode')">
        <el-input v-model="form.zipCode" :placeholder="this.$t('userAddr.EnterZipCode')"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="EditDialogVisible = false">{{ this.$t('userAddr.Cancel') }}</el-button>
        <el-button type="primary" @click="handleEditConfirm">{{ this.$t('userAddr.Confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>

</template>

<script>
import { jwtDecode } from 'jwt-decode';

export default {
  name: "UserAddr",
  data() {
    return {
      EditDialogVisible: false,
      userid: "",
      userAddr: {
        userid: "",
        name: "",
        telephone: "",
        address: "",
        zipCode: "",
      },
      form: {
        userid: "",
        name: "",
        telephone: "",
        address: "",
        zipCode: "",
      },
    };
  },
  mounted(){
    this.userid = jwtDecode(localStorage.getItem("token")).userid;
    this.fetchUserAddr();
  },
  methods: {
    fetchUserAddr() {
      this.$axios
        .get("/api/addr/getAddr", {
          params: {
            userId: this.userid,
          },
          headers: {
            "token": localStorage.getItem("token")
          }
        }).then(response => {
          if(response.data.message=="NoData")
          {
            this.$message({
              message: this.$t('userAddr.NoData'),
              type: "warning"
            });
            // userAddr的内容全部置为No data
            this.userAddr = {
              userid: "No data",
              name: "No data",
              telephone: "No data",
              address: "No data",
              zipCode: "No data",
            };
            this.EditDialogVisible = true;
            return; 
          }else if(response.data.code=='200'){
            this.userAddr = response.data.data;
            this.form = response.data.data;

          }
        })
        .catch(error => {
          console.error("Error fetching user address:", error);
        });
    },
    handleEdit(){
      this.form = this.userAddr; 
      this.EditDialogVisible = true;
    },
    handleEditConfirm(){
      //二次弹窗确认
      this.$confirm(this.$t('userAddr.confirmEditTips'), this.$t('userAddr.tips'), {
        confirmButtonText: this.$t('userAddr.Confirm'),
        cancelButtonText: this.$t('userAddr.Cancel'),
        type: 'warning'
      }).then(() => {
        this.form.userid = this.userid; //将用户id传入form
        this.$axios
          .post("/api/addr/update",this.form,{
            headers: {
              "token": localStorage.getItem("token")
            }
          }).then(response => {
            if(response.data.code=='200'){
              this.$message({
                message: this.$t('userAddr.EditSuccess'),
                type: "success"
              });
              this.EditDialogVisible = false;
              this.fetchUserAddr();
            }
          })
          .catch(error => {
            console.error("Error updating user address:", error);
          });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: this.$t('userAddr.CancelEdit')
        });          
      });
    }
  }
}
</script>