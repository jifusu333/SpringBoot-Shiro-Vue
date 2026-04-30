<template>
  <div class="login-container">
    <el-form autoComplete="on" :model="loginForm" :rules="loginRules" ref="loginForm" label-position="left"
             label-width="0px"
             class="card-box login-form">
      <h3 class="title">{{ $t('login.title') }}</h3>

      <el-alert
        v-if="loginError && errorMessage"
        :title="errorMessage"
        :type="errorType"
        :closable="false"
        show-icon
        class="error-alert">
      </el-alert>

      <el-form-item v-if="!isRegister">
        <el-radio-group v-model="loginForm.loginType">
          <el-radio label="admin">管理员登录</el-radio>
          <el-radio label="user">普通用户登录</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item prop="username">
        <span class="svg-container svg-container_login">
          <svg-icon icon-class="user"/>
        </span>
        <el-input v-model="loginForm.username" autoComplete="on" :placeholder="$t('login.username')"/>
      </el-form-item>
      <el-form-item prop="password">
        <span class="svg-container">
          <svg-icon icon-class="password"></svg-icon>
        </span>
        <el-input type="password" @keyup.enter.native="handleSubmit" v-model="loginForm.password"
                  autoComplete="on" :placeholder="$t('login.password')"></el-input>
      </el-form-item>
      <el-form-item v-if="isRegister" prop="confirmPassword">
        <span class="svg-container">
          <svg-icon icon-class="password"></svg-icon>
        </span>
        <el-input type="password" v-model="loginForm.confirmPassword"
                  autoComplete="on" :placeholder="$t('register.confirmPassword')"></el-input>
      </el-form-item>
      <el-form-item v-if="isRegister" prop="nickname">
        <span class="svg-container svg-container_login">
          <svg-icon icon-class="user"/>
        </span>
        <el-input v-model="loginForm.nickname" autoComplete="on" :placeholder="$t('register.nickname')"/>
      </el-form-item>
      <el-form-item v-if="isRegister">
        <el-radio-group v-model="loginForm.roleType">
          <el-radio label="admin">{{ $t('register.admin') }}</el-radio>
          <el-radio label="user">{{ $t('register.user') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="isRegister && loginForm.roleType === 'admin'" prop="inviteCode">
        <span class="svg-container svg-container_login">
          <svg-icon icon-class="password"/>
        </span>
        <el-input v-model="loginForm.inviteCode" autoComplete="on" :placeholder="$t('register.inviteCode')"/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" style="width:100%;" :loading="loading" @click.native.prevent="handleSubmit">
          {{ isRegister ? $t('register.register') : $t('login.login') }}
        </el-button>
      </el-form-item>
      <el-form-item>
        <el-button type="text" style="width:100%;" @click.native.prevent="toggleForm">
          {{ isRegister ? $t('register.backToLogin') : $t('login.register') }}
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>
<script>
export default {
  name: 'login',
  data() {
    return {
      isRegister: false,
      loginError: false,
      errorMessage: '',
      errorType: 'error',
      loginForm: {
        username: 'admin',
        password: '123456',
        confirmPassword: '',
        nickname: '',
        loginType: 'admin',
        roleType: 'user',
        inviteCode: ''
      },
      loginRules: {
        username: [{required: true, trigger: 'blur', message: this.$i18n.t('common.pleaseInput') + this.$i18n.t('login.username')}],
        password: [{required: true, trigger: 'blur', message: this.$i18n.t('common.pleaseInput') + this.$i18n.t('login.password')}]
      },
      loading: false
    }
  },
  watch: {
    'loginForm.username'(newVal) {
      if (newVal) {
        this.loginError = false
      }
    },
    'loginForm.password'(newVal) {
      if (newVal) {
        this.loginError = false
      }
    }
  },
  methods: {
    toggleForm() {
      this.isRegister = !this.isRegister;
      this.loginForm.username = '';
      this.loginForm.password = '';
      this.loginForm.confirmPassword = '';
      this.loginForm.nickname = '';
      this.loginForm.inviteCode = '';
      this.loginError = false;
      this.$refs.loginForm.clearValidate();
    },
    validateRegister() {
      if (this.loginForm.password !== this.loginForm.confirmPassword) {
        this.$message.warning(this.$t('common.failed'));
        return false;
      }
      if (this.loginForm.nickname.trim().length === 0) {
        this.$message.warning(this.$t('common.pleaseInput') + this.$t('register.nickname'));
        return false;
      }
      if (this.loginForm.roleType === 'admin' && this.loginForm.inviteCode.trim().length === 0) {
        this.$message.warning(this.$t('common.pleaseInput') + this.$t('register.inviteCode'));
        return false;
      }
      return true;
    },
    handleSubmit() {
      if (this.isRegister) {
        this.handleRegister();
      } else {
        this.handleLogin();
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          this.loginError = false
          this.$store.dispatch('Login', this.loginForm).then(data => {
            this.loading = false
            this.$router.push({path: '/'})
          }).catch(err => {
            this.loading = false
            if (err && err.response && err.response.data) {
              this.errorMessage = err.response.data.msg || this.$t('common.failed')
              const code = err.response.data.code
              if (code === '30001' || code === '30002' || code === '30003' || code === '30004') {
                this.errorType = 'warning'
              } else {
                this.errorType = 'error'
              }
            } else {
              this.errorMessage = this.$t('common.failed')
              this.errorType = 'error'
            }
            this.loginError = true
          })
        } else {
          return false
        }
      })
    },
    handleRegister() {
      this.$refs.loginForm.validate(valid => {
        if (valid && this.validateRegister()) {
          this.loading = true;
          let registerData = {
            username: this.loginForm.username,
            password: this.loginForm.password,
            nickname: this.loginForm.nickname,
            roleType: this.loginForm.roleType,
            inviteCode: this.loginForm.inviteCode
          };
          this.api({
            url: "/login/register",
            method: "post",
            data: registerData
          }).then(() => {
            this.$message.success(this.$t('common.success'));
            this.loading = false;
            this.toggleForm();
          }).catch(() => {
            this.loading = false;
          });
        } else {
          return false
        }
      })
    }
  }
}
</script>
<style rel="stylesheet/scss" lang="scss">
@import "../../styles/mixin.scss";

$bg: #2d3a4b;
$dark_gray: #889aa4;
$light_gray: #eee;

.login-container {
  @include relative;
  height: 100vh;
  background-color: $bg;

  input:-webkit-autofill {
    -webkit-box-shadow: 0 0 0px 1000px #293444 inset !important;
    -webkit-text-fill-color: #fff !important;
  }

  input {
    background: transparent;
    border: 0px;
    -webkit-appearance: none;
    border-radius: 0px;
    padding: 12px 5px 12px 15px;
    color: $light_gray;
    height: 47px;
  }

  .el-input {
    display: inline-block;
    height: 47px;
    width: 85%;
  }

  .tips {
    font-size: 14px;
    color: #fff;
    margin-bottom: 10px;
  }

  .error-alert {
    margin-bottom: 15px;
  }

  .info-alert {
    margin-bottom: 15px;
  }

  .svg-container {
    padding: 6px 5px 6px 15px;
    color: $dark_gray;
    vertical-align: middle;
    width: 30px;
    display: inline-block;

    &_login {
      font-size: 20px;
    }
  }

  .title {
    font-size: 26px;
    color: $light_gray;
    margin: 0px auto 40px auto;
    text-align: center;
    font-weight: bold;
  }

  .login-form {
    position: absolute;
    left: 0;
    right: 0;
    width: 400px;
    padding: 35px 35px 15px 35px;
    margin: 80px auto;
  }

  .el-form-item {
    border: 1px solid rgba(255, 255, 255, 0.1);
    background: rgba(0, 0, 0, 0.1);
    border-radius: 5px;
    color: #454545;
  }

  .el-radio-group {
    display: flex;
    justify-content: center;
    width: 100%;
  }

  .el-radio {
    color: $light_gray;
  }

  .el-button--text {
    color: $light_gray;
  }

  .show-pwd {
    position: absolute;
    right: 10px;
    top: 7px;
    font-size: 16px;
    color: $dark_gray;
    cursor: pointer;
  }

  .thirdparty-button {
    position: absolute;
    right: 35px;
    bottom: 28px;
  }
}
</style>