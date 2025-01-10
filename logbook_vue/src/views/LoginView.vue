<template>  
  <div class="login-wrapper">
    <LanguageChange class="language-change" />
      <div class="login-container">
          <div class="form-header">
              <h2>{{ $t('login.title') }}</h2>
              <p>{{ $t('login.welcomeMessage') }}</p>
          </div>
          <form @submit.prevent="handleLogin" class="floating-form">
              <div class="input-group">
                  <input id="username" v-model.trim="loginForm.username" type="text" autocomplete="off" @input="validateInput" required />
                  <label for="username">{{ $t('login.username') }}</label>
                  <span class="highlight"></span>
              </div>
              <div class="input-group">
                  <input id="password" v-model.trim="loginForm.password" type="password" autocomplete="off" @input="validateInput" required />
                  <label for="password">{{ $t('login.password') }}</label>
                  <span class="highlight"></span>
              </div>
              <div class="error-message" v-if="errorMsg">{{ errorMsg }}</div>
              <button type="submit" class="submit-btn" >
                  <span>{{ $t('login.loginButton') }}</span>
                  <i class="arrow-icon"></i>
              </button>
              <div class="form-footer">
                  <span>{{ $t('login.noAccount') }}</span>
                  <a href="/register">{{ $t('login.register') }}</a>
              </div>
          </form>
      </div>
  </div>
</template>

<script>
import { jwtDecode } from "jwt-decode";
import LanguageChange from '@/components/LanguageChange.vue'
import JSEncrypt from 'jsencrypt'

export default{
  name: 'LoginView',
  components: {
    LanguageChange
  },
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      RSAPublicKey: '',
      errorMsg: ''
    }
  },
  methods: {
    
    login(){
      //加密密码
      var encrypt = new JSEncrypt();
      encrypt.setPublicKey(this.RSAPublicKey);
      var encryptedPassword = encrypt.encrypt(this.loginForm.password);
      this.$axios.post('/api/user/login',null,
      {
        params: {
        username: this.loginForm.username,
        password:  encryptedPassword,
      }}
    ).then(response => {
      console.log(response.data);
        if (response.data.code === '200') {
        // 存储于localStorage
          localStorage.setItem('token', response.data.message);
          //弹窗提示登录成功
          this.$message({
            message: this.$t('login.loginSuccess'),
            type: 'success'
          });
          //解析token的
          var userInfo = jwtDecode(response.data.message);
          if(userInfo.groupid==='0')
          {
            this.$router.push('/admin');
          }
        else
        {
            this.$router.push('/user');
        }   
        }
        else{
            if(response.data.message ==='Username_or_password_error')
            {
              this.$message({
                message: this.$t('login.usernameOrPasswordError'),
                type: 'error'
              });
            }
            else{
                this.$message({
                    message: this.$t('login.loginFailed'),
                    type: 'error'
                });
            }
        }
    }).catch(() => {
        this.errorMsg = this.$t('login.serverError');
        });
    },
    handleLogin() {
      //首先获取RSA公钥
      this.$axios.get('/api/user/getPublicKey').then(response => {
        this.RSAPublicKey = response.data.message;
        //调用Login方法
        this.login()
      }).catch(() => {
        this.errorMsg = this.$t('login.serverError');
      });
    }
  }
}
</script>

<style scoped>
/* Your existing styles */
.language-change {
  position: absolute;
  top: 20px;
  right: 30px;
}
.login-wrapper {
    min-height: 93.5vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    padding: 20px;
}
 
.login-container {
    width: 100%;
    max-width: 480px;
    background: white;
    border-radius: 20px;
    padding: 40px;
    padding-right: 80px;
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
    width: 90%;
    padding: 15px;
    border: 2px solid #e0e0e0;
    border-radius: 12px;
    font-size: 16px;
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
    font-size: 16px;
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
 
.submit-btn {
    width: 100%;
    padding: 15px;
    margin-left: 15px;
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
 
.error-message {
    color: #f56c6c;
    font-size: 14px;
    text-align: center;
    margin-bottom: 20px;
}
 
@media (max-width: 480px) {
    .login-container {
        padding: 20px;
    }
    
    .form-header h2 {
        font-size: 24px;
    }
    
    .input-group input {
        padding: 12px;
    }
}
 
@media (max-width: 768px) {
    .login-container {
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
    .login-container {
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
 
    .submit-btn {
        padding: 12px;
        font-size: 16px;
    }
}
 
@media (max-width: 320px) {
    .login-container {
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
