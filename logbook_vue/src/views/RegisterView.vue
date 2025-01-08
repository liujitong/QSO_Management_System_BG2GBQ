<template>
    <div class="register-wrapper">
      <LanguageChange class="language-change" />
      <div class="register-container">
          <div class="form-header">
              <h2>{{ $t('register.title') }}</h2>
              <p>{{ $t('register.subtitle') }}</p>
          </div>
          <form @submit.prevent="handleRegister" class="floating-form">
              <div class="input-group">
                  <input type="text" id="username" v-model="username" required maxlength="20"  autocomplete="off"/>
                  <label for="username" >{{ $t('register.username') }}</label>
                  <span class="highlight"></span>
              </div>
              <div class="input-group">
                  <input type="text" id="nickname" v-model="nickname" required maxlength="20"  autocomplete="off"/>
                  <label for="nickname" >{{ $t('register.nickname') }}</label>
                  <span class="highlight"></span>
              </div>
              <div class="input-group">
                    <input type="email" id="email" v-model="email" required maxlength="50" autocomplete="off" />
                    <label for="email" v-if="this.email && isEmail(email)">{{ $t('register.email') }}</label>
                    <label for="email" v-else-if="email === ''">{{ $t('register.email') }}</label>
                    <label for="email" v-else style="color: red;" >{{ $t('register.email_tip') }}</label>
                    <span class="highlight"></span>
              </div>
                <div class="input-group verification-group">
                  <input type="text" id="verificationCode" v-model="verificationCode" required maxlength="6" pattern="\d{6}" />
                  <label for="verificationCode" v-if="verificationCode && isVerificationCode(verificationCode)">{{ $t('register.email_code') }}</label>
                  <label for="verificationCode" v-else-if="verificationCode === ''">{{ $t('register.email_code') }}</label>
                  <label for="verificationCode" v-else style="color: red;" >{{ $t('register.email_code_tip') }}</label>
                  <button type="button" @click="sendVerificationCode" class="send-code-btn" :disabled="isCodeSent" :style="{ backgroundColor: isCodeSent ? '#d3d3d3' : '#e8f5fe', color: isCodeSent ? '#a9a9a9' : '#3498db' }">{{ isCodeSent ? $t('register.waiting')+countdown+' '+$t('times.second') : $t('register.sendEmailCode') }}</button>
                  <span class="highlight"></span>
                </div>
              <div class="input-group">
                  <input type="password" id="password" v-model="password" required minlength="6" maxlength="20"  autocomplete="off" />
                  <label for="password" v-if="this.password && password.length>=6 && password.length<=20" >{{ $t('register.password') }}</label>
                  <label for="password" v-else-if="password === ''">{{ $t('register.password') }}</label>
                  <label for="password" v-else style="color: red;" >{{ $t('register.password_tip') }}</label>
                  <span class="highlight"></span>
              </div>
              <div class="input-group">
                  <input type="password" id="confirmPassword" v-model="confirmPassword" required minlength="6" maxlength="20"  autocomplete="off" />
                  <label for="confirmPassword" v-if="this.confirmPassword && this.confirmPassword===this.password" >{{ $t('register.password_confirm') }}</label>
                  <label for="confirmPassword" v-else-if="confirmPassword === ''">{{ $t('register.password_confirm') }}</label>
                  <label for="confirmPassword" v-else style="color: red;" >{{ $t('register.password_confirm_tip') }}</label>
                  <span class="highlight"></span>
              </div>
              <button type="submit" class="submit-btn" >
                  <span>{{ $t('register.registerButton') }}</span>
                  <i class="arrow-icon"></i>
              </button>
              <div class="form-footer">
                  <span>{{ $t('register.already_have_account') }}</span>
                  <a href="/login">{{ $t('register.login') }}</a>
              </div>
          </form>
      </div>
  </div>
</template>

<script>
import LanguageChange from '@/components/LanguageChange.vue'
import JSEncrypt from 'jsencrypt'
export default {
  name: 'RegisterView',
  components: {
    LanguageChange
  },
  data() {
    return {
      username: '',
      nickname: '',
      email: '',
      verificationCode: '',
      password: '',
      confirmPassword: '',
      isCodeSent: false,
      RSAPublicKey: '',
      countdown: 300
    }
  },
  methods: {
    handleRegister() {
      console.log('Register form submitted')
      //先请求RSA公钥
      //等待完全获取到密钥再进行下一步
      this.$axios.get('/api/user/getPublicKey').then(response => {
        this.RSAPublicKey = response.data.message
        this.register()
      }).catch(err => {
        console.log(err)
      })
    },
    register() {
      //加密密码和code
      var encrypt = new JSEncrypt();
      encrypt.setPublicKey(this.RSAPublicKey);
      var encryptedPassword = encrypt.encrypt(this.password);
      var encryptedCode = encrypt.encrypt(this.verificationCode);
      console.log(encryptedPassword);
      console.log(encryptedCode);
      //发送注册请求
      this.$axios.post('/api/user/register',null,{
      params:{
        username: this.username,
        nickname: this.nickname,
        email: this.email,
        password: encryptedPassword,
        code: encryptedCode
      }
    }).then(response => {
        if(response.data.code == 200){
          this.$message({
            message: this.$t('register.register_success'),
            type: 'success'
          });
          // 弹出一个提示框，询问是否跳转到登录页面
          this.$confirm(this.$t('register.register_success_tip'), this.$t('register.register_success'), {
            confirmButtonText: this.$t('register.confirm'),
            cancelButtonText: this.$t('register.cancel'),
            type: 'success'
          }).then(() => {
            this.$router.push('/login')
          }).catch(() => {
            this.$message({
              type: 'info',
              message: this.$t('register.cancel')
            });
          });
        }else{
          //有不同的提示Decrypt_error，VerificationCode_error,Username_registered,Email_registered
          if(response.data.message == 'Decrypt_error'){
            this.$message({
              message: this.$t('register.decrypt_error'),
              type: 'warning'
            });
          }else if(response.data.message == 'VerificationCode_error'){
            this.$message({
              message: this.$t('register.verification_code_error'),
              type: 'warning'
            });
          }else if(response.data.message == 'Username_registered'){
            this.$message({
              message: this.$t('register.username_registered'),
              type: 'warning'
            });
          }else if(response.data.message == 'Email_registered'){
            this.$message({
              message: this.$t('register.email_registered'),
              type: 'warning'
            });
          }
        }
      }).catch(err => {
        console.log(err)
      })
    },
    sendVerificationCode() {
      this.isCodeSent = true;
      console.log(this.email)
      this.$axios.post('/api/user/getEmailCode', null, {
        params: {
          email: this.email
        }
      }).then(res => {
        //获取验证码返回message:,Has_sent,Email_registered,Email_error,Send_error,Send_Successfully
        if(res.data.message == 'Has_sent'){
          this.isCodeSent = false;
          this.$message({
            message: this.$t('register.has_sent'),
            type: 'warning'
          });
        }else if(res.data.message == 'Email_registered'){
          this.isCodeSent = false;
          this.$message({
            message: this.$t('register.email_registered'),
            type: 'warning'
          });
        }else if(res.data.message == 'Send_error'){
          this.isCodeSent = false;
          this.$message({
            message: this.$t('register.send_error'),
            type: 'warning'
          });
        }else if(res.data.message == 'Send_Successfully'){
          this.$message({
            message: this.$t('register.send_successfully'),
            type: 'success'
          });
        }
        this.countdown = 300;
      }).catch(err => {
        console.log(err)
      })
      this.countdown = 300;
      const interval = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown--;
        } else {
          this.isCodeSent = false;
          clearInterval(interval);
        }
      }, 1000);
    },
    isEmail(str) {
      const reg = /^(\w-*\.*)+@(\w-?)+(\.\w{2,})+$/;
      return reg.test(str);
    },
    isVerificationCode(str) {
      const reg = /^\d{6}$/;
      return reg.test(str);
    }
  }
}
</script>

<style scoped>
.language-change {
  position: absolute;
  top: 20px;
  right: 30px;
}
.register-wrapper {
    min-height: 93.5vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    padding: 20px;
}
 
.register-container {
    width: 100%;
    max-width: 480px;
    background: white;
    border-radius: 20px;
    padding: 40px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
}
 
.form-header {
    text-align: center;
    margin-bottom: 40px;
}
 
.form-header h2 {
    color: #2c3e50;
    font-size: 32px;
    margin-bottom: 10px;
    font-weight: 700;
}
 
.form-header p {
    color: #95a5a6;
    font-size: 16px;
}
 
.floating-form .input-group {
    position: relative;
    margin-bottom: 30px;
}
 
.input-group input {
    width: 100%;
    padding: 12px;
    border: 2px solid #e0e0e0;
    border-radius: 12px;
    font-size: 14px;
    transition: all 0.3s ease;
    background: transparent;
}
 
.input-group label {
    position: absolute;
    left: 15px;
    top: 50%;
    transform: translateY(-50%);
    background: white;
    padding: 0 5px;
    color: #95a5a6;
    font-size: 14px;
    transition: all 0.3s ease;
    pointer-events: none;
}
 
.input-group input:focus,
.input-group input:valid {
    border-color: #3498db;
}
 
.input-group input:focus + label,
.input-group input:valid + label {
    top: 0;
    font-size: 14px;
    color: #3498db;
}
 
.verification-group {
    display: flex;
    gap: 10px;
}
 
.verification-group input {
    flex: 1;
}
 
.send-code-btn {
    padding: 0 20px;
    background: #e8f5fe;
    color: #3498db;
    border: none;
    border-radius: 12px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s ease;
    white-space: nowrap;
}
 
.send-code-btn:hover {
    background: #d0e9fd;
}
 
.submit-btn {
    width: 100%;
    padding: 12px;
    background: linear-gradient(to right, #3498db, #2980b9);
    color: white;
    border: none;
    border-radius: 12px;
    font-size: 18px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
}
 
.submit-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(52, 152, 219, 0.3);
}
 
.arrow-icon {
    border: solid white;
    border-width: 0 2px 2px 0;
    display: inline-block;
    padding: 3px;
    transform: rotate(-45deg);
}
 
.form-footer {
    text-align: center;
    margin-top: 20px;
    color: #95a5a6;
}
 
.form-footer a {
    color: #3498db;
    text-decoration: none;
    margin-left: 5px;
    font-weight: 600;
}
 
.form-footer a:hover {
    text-decoration: underline;
}
 
@media (max-width: 480px) {
    .register-container {
        padding: 20px;
    }
    
    .form-header h2 {
        font-size: 24px;
    }
    
    .input-group input {
        width: 90%;
        padding: 12px;
    }
}
 
@media (max-width: 768px) {
    .register-container {
        max-width: 400px;
        padding: 30px;
    }
 
    .form-header h2 {
        font-size: 28px;
    }
 
    .form-header p {
        font-size: 14px;
    }

}
 
@media (max-width: 480px) {
    .register-container {
        padding: 20px;
        margin: 10px;
        max-width: 100%;
    }
    
    .form-header h2 {
        font-size: 24px;
    }
    
    .form-header p {
        font-size: 14px;
    }
 
    .input-group input {
        padding: 12px;
        font-size: 14px;
    }
 
    .input-group label {
        font-size: 14px;
    }
 
    .verification-group {
        flex-direction: column;
        gap: 5px;
    }
 
    .send-code-btn {
        width: 100%;
        padding: 12px;
    }
 
    .submit-btn {
        padding: 12px;
        font-size: 16px;
    }
}
 
@media (max-width: 320px) {
    .register-container {
        padding: 15px;
    }
 
    .form-header h2 {
        font-size: 20px;
    }
 
    .input-group {
        margin-bottom: 20px;
    }
}
</style>