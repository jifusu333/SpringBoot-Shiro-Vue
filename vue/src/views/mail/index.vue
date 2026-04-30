<template>
  <div class="app-container mail-container">
    <div class="mail-header">
      <h3>我的邮件</h3>
      <el-button type="primary" icon="check" @click="markAllAsRead" v-if="unreadCount > 0">
        全部标为已读 ({{ unreadCount }})
      </el-button>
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
      <el-table-column prop="isRead" label="状态" width="80" align="center">
        <template slot-scope="scope">
          <el-badge :is-dot="!scope.row.isRead" :hidden="scope.row.isRead"></el-badge>
          <span>{{ scope.row.isRead ? '已读' : '未读' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" align="center">
        <template slot-scope="scope">
          <span :class="{'unread-text': !scope.row.isRead}">{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="mailType" label="类型" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.mailType === 1" size="small">系统通知</el-tag>
          <el-tag v-else-if="scope.row.mailType === 2" size="small" type="warning">安全提醒</el-tag>
          <el-tag v-else size="small" type="info">普通邮件</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="接收时间" width="180" align="center"></el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click.stop="viewMail(scope.row)">查看</el-button>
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

    <el-dialog title="邮件详情" :visible.sync="detailVisible" width="600px">
      <div v-if="currentMail" class="mail-detail">
        <div class="mail-detail-header">
          <span class="mail-title">{{ currentMail.title }}</span>
          <el-tag v-if="currentMail.mailType === 1" size="small">系统通知</el-tag>
          <el-tag v-else-if="currentMail.mailType === 2" size="small" type="warning">安全提醒</el-tag>
          <el-tag v-else size="small" type="info">普通邮件</el-tag>
        </div>
        <div class="mail-detail-time">接收时间：{{ currentMail.createTime }}</div>
        <el-divider></el-divider>
        <div class="mail-detail-content" v-html="formatContent(currentMail.content)"></div>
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
      mailList: [],
      unreadCount: 0,
      listQuery: {
        pageNum: 1,
        pageRow: 10
      },
      detailVisible: false,
      currentMail: null
    }
  },
  created() {
    this.getMailList()
    this.getUnreadCount()
  },
  methods: {
    getMailList() {
      this.listLoading = true
      this.api({
        url: '/mail/list',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.mailList = data.list
        this.totalCount = data.totalCount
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
        this.getMailList()
        this.getUnreadCount()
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
}

.mail-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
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
  margin-bottom: 10px;
}

.mail-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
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
}
</style>
