<template>
  <div class="app-container mail-container">
    <div class="mail-header">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick" type="card">
        <el-tab-pane label="收件箱" name="inbox">
        </el-tab-pane>
        <el-tab-pane label="发件箱" name="sent">
        </el-tab-pane>
      </el-tabs>
      <div class="header-actions">
        <el-button v-if="activeTab === 'inbox' && unreadCount > 0" icon="check" @click="markAllAsRead">
          全部标为已读 ({{ unreadCount }})
        </el-button>
        <el-button type="primary" icon="edit" @click="showComposeDialog">
          写邮件
        </el-button>
      </div>
    </div>

    <el-table
      :data="mailList"
      v-loading="listLoading"
      border
      fit
      highlight-current-row
      @row-click="handleRowClick">
      <el-table-column type="index" label="序号" width="60" align="center">
        <template slot-scope="scope">
          <span>{{ getIndex(scope.$index) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'inbox'" prop="fromNickname" label="发件人" width="120" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.fromNickname || '系统' }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'sent'" prop="toNickname" label="收件人" width="120" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.toNickname }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'inbox'" prop="isRead" label="状态" width="80" align="center">
        <template slot-scope="scope">
          <el-badge :is-dot="!scope.row.isRead" :hidden="scope.row.isRead"></el-badge>
          <span>{{ scope.row.isRead ? '已读' : '未读' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" align="center">
        <template slot-scope="scope">
          <span :class="{'unread-text': activeTab === 'inbox' && !scope.row.isRead}">{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="mailType" label="类型" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.mailType === 1" size="small">系统通知</el-tag>
          <el-tag v-else-if="scope.row.mailType === 2" size="small" type="warning">安全提醒</el-tag>
          <el-tag v-else size="small" type="info">普通邮件</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" :label="activeTab === 'inbox' ? '接收时间' : '发送时间'" width="180" align="center"></el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click.stop="viewMail(scope.row)">查看</el-button>
          <el-button
            v-if="activeTab === 'inbox' && scope.row.fromUserId && scope.row.fromUserId !== currentUserId"
            type="text"
            size="small"
            @click.stop="showReplyDialog(scope.row)">
            回复
          </el-button>
          <el-button type="text" size="small" @click.stop="deleteMail(scope.row)">删除</el-button>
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

    <el-dialog title="邮件详情" :visible.sync="detailVisible" width="650px">
      <div v-if="currentMail" class="mail-detail">
        <div class="mail-detail-header">
          <span class="mail-title">{{ currentMail.title }}</span>
          <el-tag v-if="currentMail.mailType === 1" size="small">系统通知</el-tag>
          <el-tag v-else-if="currentMail.mailType === 2" size="small" type="warning">安全提醒</el-tag>
          <el-tag v-else size="small" type="info">普通邮件</el-tag>
        </div>
        <div class="mail-detail-info">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="发件人">
              {{ currentMail.fromNickname || '系统' }}
            </el-descriptions-item>
            <el-descriptions-item label="收件人">
              {{ currentMail.toNickname }}
            </el-descriptions-item>
            <el-descriptions-item label="发送时间" :span="2">
              {{ currentMail.createTime }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <el-divider></el-divider>
        <div class="mail-detail-content" v-html="formatContent(currentMail.content)"></div>
        <div class="mail-detail-footer">
          <el-button
            v-if="currentMail.fromUserId && currentMail.fromUserId !== currentUserId"
            type="primary"
            size="small"
            icon="reply"
            @click="showReplyDialog(currentMail)">
            回复
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog title="写邮件" :visible.sync="composeVisible" width="600px" top="5vh">
      <el-form :model="composeForm" label-width="80px" ref="composeForm">
        <el-form-item label="收件人" required>
          <el-select
            v-model="composeForm.toUserId"
            filterable
            placeholder="请输入用户名搜索"
            style="width: 100%">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.username + ' (' + user.nickname + ')'"
              :value="user.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="composeForm.title" placeholder="请输入标题" maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input
            type="textarea"
            v-model="composeForm.content"
            :rows="8"
            placeholder="请输入邮件内容"
            maxlength="2000"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="composeVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitCompose" :loading="composeLoading">发 送</el-button>
      </div>
    </el-dialog>

    <el-dialog title="回复邮件" :visible.sync="replyVisible" width="600px" top="5vh">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="收件人">
          <el-input v-model="replyToUser" disabled></el-input>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="replyForm.title" disabled></el-input>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input
            type="textarea"
            v-model="replyForm.content"
            :rows="8"
            placeholder="请输入回复内容"
            maxlength="2000"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="replyVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replyLoading">发 送</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'inbox',
      listLoading: false,
      totalCount: 0,
      mailList: [],
      unreadCount: 0,
      currentUserId: null,
      listQuery: {
        pageNum: 1,
        pageRow: 10
      },
      detailVisible: false,
      currentMail: null,
      composeVisible: false,
      composeLoading: false,
      composeForm: {
        toUserId: null,
        title: '',
        content: ''
      },
      replyVisible: false,
      replyLoading: false,
      replyForm: {
        originalMailId: null,
        title: '',
        content: ''
      },
      replyToUser: '',
      userList: []
    }
  },
  created() {
    this.getUserInfo()
    this.getMailList()
    this.getUnreadCount()
  },
  methods: {
    getUserInfo() {
      this.api({
        url: '/forum/getUserPermissions',
        method: 'get'
      }).then(data => {
        this.currentUserId = data.userId
      })
    },
    handleTabClick(tab) {
      this.activeTab = tab.name
      this.listQuery.pageNum = 1
      this.getMailList()
    },
    getMailList() {
      this.listLoading = true
      const url = this.activeTab === 'inbox' ? '/mail/listInbox' : '/mail/listSent'
      this.api({
        url: url,
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.mailList = data.list
        this.totalCount = data.totalCount
      }).catch(() => {
        this.listLoading = false
      })
    },
    getUnreadCount() {
      this.api({
        url: '/mail/unreadCount',
        method: 'get'
      }).then(data => {
        this.unreadCount = data.unreadCount
      })
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getMailList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getMailList()
    },
    getIndex($index) {
      return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
    },
    handleRowClick(row) {
      this.viewMail(row)
    },
    viewMail(row) {
      this.api({
        url: '/mail/detail',
        method: 'get',
        params: { id: row.id }
      }).then(data => {
        this.currentMail = data
        this.detailVisible = true
        if (this.activeTab === 'inbox') {
          this.getMailList()
          this.getUnreadCount()
        }
      })
    },
    deleteMail(row) {
      this.$confirm('确定删除此邮件?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/mail/delete',
          method: 'post',
          data: { id: row.id }
        }).then(() => {
          this.$message.success('删除成功')
          this.getMailList()
          this.getUnreadCount()
        })
      }).catch(() => {})
    },
    markAllAsRead() {
      this.api({
        url: '/mail/markAllAsRead',
        method: 'post'
      }).then(() => {
        this.$message.success('已全部标为已读')
        this.getMailList()
        this.getUnreadCount()
      })
    },
    showComposeDialog() {
      this.composeForm = {
        toUserId: null,
        title: '',
        content: ''
      }
      this.loadUsers()
      this.composeVisible = true
    },
    loadUsers() {
      this.api({
        url: '/mail/users',
        method: 'get'
      }).then(data => {
        this.userList = data
      })
    },
    submitCompose() {
      if (!this.composeForm.toUserId) {
        this.$message.warning('请选择收件人')
        return
      }
      if (!this.composeForm.title.trim()) {
        this.$message.warning('请输入标题')
        return
      }
      if (!this.composeForm.content.trim()) {
        this.$message.warning('请输入邮件内容')
        return
      }
      this.composeLoading = true
      this.api({
        url: '/mail/send',
        method: 'post',
        data: this.composeForm
      }).then(() => {
        this.composeLoading = false
        this.$message.success('发送成功')
        this.composeVisible = false
      }).catch(() => {
        this.composeLoading = false
      })
    },
    showReplyDialog(mail) {
      this.replyForm = {
        originalMailId: mail.id,
        title: '回复: ' + mail.title,
        content: ''
      }
      this.replyToUser = mail.fromNickname || '系统'
      this.replyVisible = true
      this.detailVisible = false
    },
    submitReply() {
      if (!this.replyForm.content.trim()) {
        this.$message.warning('请输入回复内容')
        return
      }
      this.replyLoading = true
      this.api({
        url: '/mail/reply',
        method: 'post',
        data: this.replyForm
      }).then(() => {
        this.replyLoading = false
        this.$message.success('回复成功')
        this.replyVisible = false
      }).catch(() => {
        this.replyLoading = false
      })
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br/>')
    }
  }
}
</script>

<style scoped>
.mail-container {
  padding: 20px;
}

.mail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.unread-text {
  font-weight: 600;
  color: #303133;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.mail-detail {
  padding: 10px;
}

.mail-detail-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.mail-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.mail-detail-info {
  margin-bottom: 16px;
}

.mail-detail-time {
  font-size: 14px;
  color: #909399;
}

.mail-detail-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
  min-height: 100px;
}

.mail-detail-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}
</style>