<template>
  <div class="app-container user-status-container">
    <div class="page-header">
      <h3>用户状态管理</h3>
    </div>

    <el-table
      :data="userList"
      v-loading="listLoading"
      border
      fit
      highlight-current-row>
      <el-table-column type="index" label="序号" width="60" align="center">
        <template slot-scope="scope">
          <span>{{ getIndex(scope.$index) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="nickname" label="昵称" width="120" align="center"></el-table-column>
      <el-table-column prop="username" label="用户名" width="120" align="center"></el-table-column>
      <el-table-column prop="isOnline" label="在线状态" width="90" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.isOnline">
            <span class="online-dot"></span>
            <span class="online-text">在线</span>
          </span>
          <span v-else>
            <span class="offline-dot"></span>
            <span class="offline-text">离线</span>
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="150" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.email || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="loginStatus" label="登录状态" width="100" align="center">
        <template slot-scope="scope">
        <el-switch
          v-model="scope.row.loginStatus"
          :active-value="1"
          :inactive-value="0"
          @change="toggleLoginStatus(scope.row)">
        </el-switch>
        </template>
      </el-table-column>
      <el-table-column prop="passwordErrorCount" label="密码错误次数" width="120" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.passwordErrorCount > 0 ? 'danger' : 'success'" size="small">
            {{ scope.row.passwordErrorCount || 0 }} / 3
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lockUntilTime" label="锁定状态" width="120" align="center">
        <template slot-scope="scope">
          <span v-if="isLocked(scope.row.lockUntilTime)" style="color: #f56c6c">
            <el-tag type="danger" size="small">已锁定</el-tag>
          </span>
          <span v-else>
            <el-tag type="success" size="small">正常</el-tag>
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginIp" label="最后登录IP" width="140" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.lastLoginIp || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginLocation" label="最后登录地区" width="120" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.lastLoginLocation || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginTime" label="最后登录时间" width="180" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.lastLoginTime || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button
            type="text"
            size="small"
            @click="unlockUser(scope.row)"
            :disabled="!isLocked(scope.row.lockUntilTime)">
            解锁
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="listQuery.pageNum"
      :page-size="listQuery.pageRow"
      :total="totalCount"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination">
    </el-pagination>
  </div>
</template>

<script>
export default {
  data() {
    return {
      listLoading: false,
      totalCount: 0,
      userList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10
      }
    }
  },
  created() {
    this.getUserList()
  },
  methods: {
    getUserList() {
      this.listLoading = true
      this.api({
        url: '/userStatus/list',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.userList = data.list
        this.totalCount = data.totalCount
      })
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getUserList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getUserList()
    },
    getIndex($index) {
      return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
    },
    isLocked(lockUntilTime) {
      if (!lockUntilTime) return false
      const lockTime = new Date(lockUntilTime).getTime()
      return lockTime > Date.now()
    },
    toggleLoginStatus(row) {
      this.$confirm(`确定要${row.loginStatus === 1 ? '禁用' : '启用'}该用户的登录权限?`, '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/userStatus/updateLoginStatus',
          method: 'post',
          data: {
            userId: row.userId,
            loginStatus: row.loginStatus
          }
        }).then(() => {
          this.$message.success('操作成功')
        }).catch(() => {
          row.loginStatus = row.loginStatus === 1 ? 0 : 1
        })
      }).catch(() => {
        row.loginStatus = row.loginStatus === 1 ? 0 : 1
      })
    },
    unlockUser(row) {
      this.$confirm('确定要解锁此用户?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/userStatus/unlock',
          method: 'post',
          data: { userId: row.userId }
        }).then(() => {
          this.$message.success('解锁成功')
          this.getUserList()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.user-status-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.online-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #67c23a;
  margin-right: 5px;
}

.offline-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #909399;
  margin-right: 5px;
}

.online-text {
  color: #67c23a;
}

.offline-text {
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
