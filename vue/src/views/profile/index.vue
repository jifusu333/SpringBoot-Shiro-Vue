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
        avatar: ''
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
      'avatar'
    ])
  },
  created() {
    this.userForm.username = this.$store.state.user.username || ''
    this.userForm.nickname = this.nickname
    this.userForm.avatar = this.avatar || ''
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
    submitForm() {
      this.$refs.userForm.validate((valid) => {
        if (valid) {
          this.loading = true
          const updateData = {
            nickname: this.userForm.nickname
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
              avatar: this.userForm.avatar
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
      this.$refs.userForm.resetFields()
    }
  }
}
</script>

<style scoped>
.box-card {
  width: 500px;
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
</style>
