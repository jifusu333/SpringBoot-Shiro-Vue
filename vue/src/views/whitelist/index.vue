<template>
  <div class="app-container whitelist-container">
    <div class="page-header">
      <h3>白名单管理</h3>
      <el-button type="primary" icon="plus" @click="showCreate">添加白名单</el-button>
    </div>

    <el-table
      :data="whitelistList"
      v-loading="listLoading"
      border
      fit
      highlight-current-row>
      <el-table-column type="index" label="序号" width="60" align="center">
        <template slot-scope="scope">
          <span>{{ getIndex(scope.$index) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="nickname" label="用户昵称" width="120" align="center"></el-table-column>
      <el-table-column prop="whitelistType" label="白名单类型" width="120" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.whitelistType === 1" type="primary" size="small">IP/地区</el-tag>
          <el-tag v-else type="success" size="small">时间段</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="限制内容" min-width="250" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.whitelistType === 1">
            <span v-if="scope.row.ipAddress">IP: {{ scope.row.ipAddress }}</span>
            <span v-if="scope.row.ipAddress && scope.row.location"> | </span>
            <span v-if="scope.row.location">地区: {{ scope.row.location }}</span>
            <span v-if="!scope.row.ipAddress && !scope.row.location">未设置</span>
          </div>
          <div v-else>
            <span>时间段: {{ scope.row.startTime || '-' }} - {{ scope.row.endTime || '-' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="150" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.description || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="isEnabled" label="状态" width="80" align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.isEnabled"
            :active-value="1"
            :inactive-value="0"
            @change="toggleEnabled(scope.row)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" align="center"></el-table-column>
      <el-table-column label="操作" width="150" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="showEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" @click="deleteWhitelist(scope.row)">删除</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogFormVisible" width="500px">
      <el-form :model="whitelistForm" label-width="100px">
        <el-form-item label="用户" required>
          <el-select v-model="whitelistForm.userId" placeholder="请选择用户" style="width: 100%">
            <el-option
              v-for="item in userList"
              :key="item.userId"
              :label="item.nickname + ' (' + item.username + ')'"
              :value="item.userId">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="白名单类型" required>
          <el-radio-group v-model="whitelistForm.whitelistType">
            <el-radio :label="1">IP/地区限制</el-radio>
            <el-radio :label="2">时间段限制</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="whitelistForm.whitelistType === 1">
          <el-form-item label="IP地址">
            <el-input v-model="whitelistForm.ipAddress" placeholder="如: 192.168.1.* 或 192.168.1.1"></el-input>
            <span class="form-tip">支持通配符，如: 192.168.1.*</span>
          </el-form-item>
          <el-form-item label="地区">
            <el-input v-model="whitelistForm.location" placeholder="如: 北京市, 上海市"></el-input>
            <span class="form-tip">支持模糊匹配</span>
          </el-form-item>
        </template>
        <template v-else>
          <el-form-item label="时间段">
            <el-time-picker
              v-model="whitelistForm.startTime"
              value-format="HH:mm"
              placeholder="开始时间"
              style="width: 140px;">
            </el-time-picker>
            <span style="margin: 0 10px;">至</span>
            <el-time-picker
              v-model="whitelistForm.endTime"
              value-format="HH:mm"
              placeholder="结束时间"
              style="width: 140px;">
            </el-time-picker>
          </el-form-item>
        </template>
        <el-form-item label="描述">
          <el-input v-model="whitelistForm.description" type="textarea" :rows="2" placeholder="请输入描述"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="whitelistForm.isEnabled"
            :active-value="1"
            :inactive-value="0">
          </el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      listLoading: false,
      totalCount: 0,
      whitelistList: [],
      userList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10
      },
      dialogFormVisible: false,
      dialogTitle: '添加白名单',
      isEdit: false,
      whitelistForm: {
        userId: null,
        nickname: '',
        whitelistType: 1,
        ipAddress: '',
        location: '',
        startTime: '',
        endTime: '',
        description: '',
        isEnabled: 1
      }
    }
  },
  created() {
    this.getWhitelistList()
    this.getUserList()
  },
  methods: {
    getWhitelistList() {
      this.listLoading = true
      this.api({
        url: '/whitelist/list',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.whitelistList = data.list
        this.totalCount = data.totalCount
      })
    },
    getUserList() {
      this.api({
        url: '/user/list',
        method: 'get',
        params: { pageNum: 1, pageRow: 1000 }
      }).then(data => {
        this.userList = data.list
      })
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getWhitelistList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getWhitelistList()
    },
    getIndex($index) {
      return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
    },
    showCreate() {
      this.isEdit = false
      this.dialogTitle = '添加白名单'
      this.whitelistForm = {
        userId: null,
        nickname: '',
        whitelistType: 1,
        ipAddress: '',
        location: '',
        startTime: '',
        endTime: '',
        description: '',
        isEnabled: 1
      }
      this.dialogFormVisible = true
    },
    showEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑白名单'
      this.whitelistForm = {
        id: row.id,
        userId: row.userId,
        nickname: row.nickname,
        whitelistType: row.whitelistType,
        ipAddress: row.ipAddress || '',
        location: row.location || '',
        startTime: row.startTime || '',
        endTime: row.endTime || '',
        description: row.description || '',
        isEnabled: row.isEnabled
      }
      this.dialogFormVisible = true
    },
    submitForm() {
      if (!this.whitelistForm.userId) {
        this.$message.warning('请选择用户')
        return
      }
      const selectedUser = this.userList.find(u => u.userId === this.whitelistForm.userId)
      if (selectedUser) {
        this.whitelistForm.nickname = selectedUser.nickname
      }

      const url = this.isEdit ? '/whitelist/update' : '/whitelist/add'
      this.api({
        url: url,
        method: 'post',
        data: this.whitelistForm
      }).then(() => {
        this.$message.success(this.isEdit ? '修改成功' : '添加成功')
        this.dialogFormVisible = false
        this.getWhitelistList()
      })
    },
    deleteWhitelist(row) {
      this.$confirm('确定删除此白名单?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/whitelist/delete',
          method: 'post',
          data: { id: row.id }
        }).then(() => {
          this.$message.success('删除成功')
          this.getWhitelistList()
        })
      }).catch(() => {})
    },
    toggleEnabled(row) {
      this.api({
        url: '/whitelist/update',
        method: 'post',
        data: {
          id: row.id,
          isEnabled: row.isEnabled
        }
      }).then(() => {
        this.$message.success('状态更新成功')
      }).catch(() => {
        row.isEnabled = row.isEnabled === 1 ? 0 : 1
      })
    }
  }
}
</script>

<style scoped>
.whitelist-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
}
</style>
