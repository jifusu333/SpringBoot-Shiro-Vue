<template>
  <div class="app-container">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>个人中心</span>
      </div>
      <el-form :model="userForm" :rules="rules" ref="userForm" label-width="100px">
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleAvatarChange"
            accept="image/*">
            <img v-if="userForm.avatar" :src="userForm.avatar" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname"></el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input type="password" v-model="userForm.password" placeholder="不填则不修改密码"></el-input>
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input type="password" v-model="userForm.confirmPassword" placeholder="不填则不修改密码"></el-input>
        </el-form-item>
        <el-divider content-position="left">显示设置</el-divider>
        <el-form-item label="主题">
          <el-radio-group v-model="userForm.theme" @change="handleThemeChange">
            <el-radio label="light">
              <span class="theme-preview">
                <span class="theme-dot light"></span>
                浅色主题
              </span>
            </el-radio>
            <el-radio label="dark">
              <span class="theme-preview">
                <span class="theme-dot dark"></span>
                深色主题
              </span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="语言">
          <el-radio-group v-model="userForm.language" @change="handleLanguageChange">
            <el-radio label="zh">
              <span class="lang-option">
                <span class="lang-icon">🇨🇳</span>
                中文
              </span>
            </el-radio>
            <el-radio label="en">
              <span class="lang-option">
                <span class="lang-icon">🇺🇸</span>
                English
              </span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">保存修改</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Profile',
  data() {
    const validatePassword = (rule, value, callback) => {
      if (value && this.userForm.password) {
        if (value !== this.userForm.password) {
          callback(new Error('两次输入的密码不一致!'))
        } else {
          callback()
        }
      } else {
        callback()
      }
    }
    return {
      userForm: {
        username: '',
        nickname: '',
        password: '',
        confirmPassword: '',
        avatar: '',
        theme: 'light',
        language: 'zh'
      },
      rules: {
        nickname: [
          { required: true, message: '请输入昵称', trigger: 'blur' }
        ],
        confirmPassword: [
          { validator: validatePassword, trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  computed: {
    ...mapGetters([
      'nickname',
      'userId',
      'avatar',
      'theme',
      'language'
    ])
  },
  created() {
    this.userForm.username = this.$store.state.user.username || ''
    this.userForm.nickname = this.nickname
    this.userForm.avatar = this.avatar || ''
    this.userForm.theme = this.theme || 'light'
    this.userForm.language = this.language || 'zh'
  },
  methods: {
    handleAvatarChange(file) {
      const isImage = file.raw.type.indexOf('image/') === 0
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('上传头像图片只能是 JPG/PNG/GIF 格式!')
        return
      }
      if (!isLt2M) {
        this.$message.error('上传头像图片大小不能超过 2MB!')
        return
      }
      this.getImageUrl(file.raw).then(url => {
        this.userForm.avatar = url
      })
    },
    getImageUrl(file) {
      return new Promise((resolve) => {
        const reader = new FileReader()
        reader.onload = (e) => {
          resolve(e.target.result)
        }
        reader.readAsDataURL(file)
      })
    },
    handleThemeChange(val) {
      this.userForm.theme = val
      this.applyTheme(val)
      this.$message.success(this.userForm.language === 'zh' ? '主题已切换' : 'Theme changed')
    },
    handleLanguageChange(val) {
      this.userForm.language = val
      this.applyLanguage(val)
      this.$message.success(val === 'zh' ? '语言已切换' : 'Language changed')
    },
    applyTheme(theme) {
      this.$store.commit('SET_THEME', theme)
      localStorage.setItem('theme', theme)
      const body = document.body
      if (theme === 'dark') {
        body.classList.add('dark-theme')
      } else {
        body.classList.remove('dark-theme')
      }
    },
    applyLanguage(language) {
      this.$store.commit('SET_LANGUAGE', language)
      localStorage.setItem('language', language)
    },
    submitForm() {
      this.$refs.userForm.validate((valid) => {
        if (valid) {
          this.loading = true
          const updateData = {
            nickname: this.userForm.nickname,
            theme: this.userForm.theme,
            language: this.userForm.language
          }
          if (this.userForm.avatar) {
            updateData.avatar = this.userForm.avatar
          }
          if (this.userForm.password) {
            updateData.password = this.userForm.password
          }
          this.api({
            url: '/login/updateInfo',
            method: 'post',
            data: updateData
          }).then(() => {
            this.$message.success('修改成功')
            this.$store.commit('SET_USER', {
              ...this.$store.state.user,
              nickname: this.userForm.nickname,
              avatar: this.userForm.avatar,
              theme: this.userForm.theme,
              language: this.userForm.language
            })
            this.loading = false
          }).catch(() => {
            this.loading = false
          })
        } else {
          return false
        }
      })
    },
    resetForm() {
      this.userForm.nickname = this.nickname
      this.userForm.avatar = this.avatar || ''
      this.userForm.password = ''
      this.userForm.confirmPassword = ''
      this.userForm.theme = this.theme || 'light'
      this.userForm.language = this.language || 'zh'
      this.$refs.userForm.resetFields()
    }
  }
}
</script>

<style scoped>
.box-card {
  width: 550px;
  margin: 0 auto;
}

.avatar-uploader {
  text-align: center;
}

.avatar-uploader >>> .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader >>> .el-upload:hover {
  border-color: #409EFF;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  border-radius: 6px;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.theme-preview {
  display: flex;
  align-items: center;
  gap: 8px;
}

.theme-dot {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid #dcdfe6;
}

.theme-dot.light {
  background: linear-gradient(135deg, #ffffff 0%, #f5f7fa 100%);
}

.theme-dot.dark {
  background: linear-gradient(135deg, #303133 0%, #1e1e1e 100%);
}

.lang-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.lang-icon {
  font-size: 18px;
}
</style>