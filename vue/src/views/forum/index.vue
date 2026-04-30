<template>
  <div class="app-container forum-container">
    <div class="forum-header">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="全部帖子" name="all">
        </el-tab-pane>
        <el-tab-pane label="公告" name="announcement">
        </el-tab-pane>
      </el-tabs>
      <el-button type="primary" icon="edit" @click="showCreatePost">发布帖子</el-button>
      <el-button v-if="isAdmin" type="warning" icon="notification" @click="showCreateAnnouncement">发布公告</el-button>
    </div>

    <div class="post-list" v-loading="listLoading">
      <el-card class="post-card" v-for="(post, index) in postList" :key="post.id" shadow="hover">
        <div class="post-header">
          <div class="post-user">
            <el-avatar :size="40" icon="el-icon-user-solid"></el-avatar>
            <div class="user-info">
              <span class="nickname">{{ post.nickname }}</span>
              <span class="post-time">{{ post.createTime }}</span>
            </div>
          </div>
          <div class="post-actions">
            <el-tag v-if="post.type === 2" type="danger" effect="dark">公告</el-tag>
            <el-button v-if="isAdmin" type="text" size="small" @click="handleDeletePost(post)">
              <i class="el-icon-delete"></i> 删除
            </el-button>
          </div>
        </div>
        <div class="post-title" @click="showPostDetail(post)">
          {{ post.title }}
        </div>
        <div class="post-content" @click="showPostDetail(post)">
          {{ post.content }}
        </div>
        <div class="post-footer">
          <el-button type="text" size="small" @click="showPostDetail(post)">
            <i class="el-icon-chat-dot-round"></i> 查看回复
          </el-button>
        </div>
      </el-card>

      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="listQuery.pageNum"
        :page-size="listQuery.pageRow"
        :total="totalCount"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination">
      </el-pagination>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogFormVisible" width="600px">
      <el-form :model="postForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="postForm.title" placeholder="请输入标题" maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            type="textarea"
            v-model="postForm.content"
            :rows="6"
            placeholder="请输入内容"
            maxlength="1000"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitPost">提 交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="举报回复" :visible.sync="reportDialogVisible" width="500px">
      <el-form :model="reportForm" label-width="80px">
        <el-form-item label="被举报用户">
          <span>@{{ currentReportReply ? currentReportReply.nickname : '' }}</span>
        </el-form-item>
        <el-form-item label="被举报内容">
          <el-input
            type="textarea"
            :value="currentReportReply ? currentReportReply.content : ''"
            :rows="3"
            readonly>
          </el-input>
        </el-form-item>
        <el-form-item label="举报原因" required>
          <el-radio-group v-model="reportForm.reportReason">
            <el-radio label="垃圾广告">垃圾广告</el-radio>
            <el-radio label="违法违规">违法违规</el-radio>
            <el-radio label="人身攻击">人身攻击</el-radio>
            <el-radio label="其他">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="详细说明" v-if="reportForm.reportReason === '其他'">
          <el-input
            type="textarea"
            v-model="reportForm.otherReason"
            :rows="3"
            placeholder="请详细说明举报原因"
            maxlength="200"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="reportDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitReport" :loading="reportLoading">提 交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="帖子详情" :visible.sync="postDetailVisible" width="750px">
      <div v-if="currentPost" class="post-detail">
        <div class="post-detail-header">
          <div class="post-user">
            <el-avatar :size="40" icon="el-icon-user-solid"></el-avatar>
            <div class="user-info">
              <span class="nickname">{{ currentPost.nickname }}</span>
              <span class="post-time">{{ currentPost.createTime }}</span>
            </div>
          </div>
          <el-tag v-if="currentPost.type === 2" type="danger" effect="dark">公告</el-tag>
        </div>
        <div class="post-detail-title">{{ currentPost.title }}</div>
        <div class="post-detail-content">{{ currentPost.content }}</div>

        <el-divider>回复</el-divider>

        <div class="reply-section">
          <div class="reply-form-wrapper" v-if="replyToUser">
            <el-alert
              :title="'回复 @' + replyToUser.nickname"
              type="info"
              show-icon
              :closable="false">
              <el-button type="text" size="small" @click="cancelReplyTo">取消回复</el-button>
            </el-alert>
          </div>

          <el-form :model="replyForm" class="reply-form">
            <el-form-item>
              <el-input
                type="textarea"
                v-model="replyForm.content"
                :rows="3"
                :placeholder="replyToUser ? '回复 @' + replyToUser.nickname + '...' : '写下你的回复...'"
                maxlength="500"
                show-word-limit>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitReply">
                {{ replyToUser ? '回复' : '发表评论' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="reply-list" v-loading="replyLoading">
            <div class="reply-item" v-for="reply in replyList" :key="reply.id">
              <div class="reply-header">
                <div class="reply-user">
                  <el-avatar :size="30" icon="el-icon-user-solid"></el-avatar>
                  <div class="reply-user-info">
                    <span class="nickname">{{ reply.nickname }}</span>
                    <span class="reply-to" v-if="reply.parentId && reply.parentNickname">
                      回复 <span class="at-user">@{{ reply.parentNickname }}</span>
                    </span>
                    <span class="reply-time">{{ reply.createTime }}</span>
                  </div>
                </div>
                <div class="reply-actions">
                  <el-button type="text" size="small" @click="replyTo(reply)">
                    <i class="el-icon-chat-dot-round"></i> 回复
                  </el-button>
                  <el-button
                    v-if="!isAdmin && currentUserId !== reply.userId"
                    type="text"
                    size="small"
                    class="report-btn"
                    @click="showReportDialog(reply)">
                    <i class="el-icon-warning"></i> 举报
                  </el-button>
                  <el-button
                    v-if="isAdmin || currentUserId === reply.userId"
                    type="text"
                    size="small"
                    @click="handleDeleteReply(reply)">
                    <i class="el-icon-delete"></i> 删除
                  </el-button>
                </div>
              </div>
              <div class="reply-content">{{ reply.content }}</div>
            </div>

            <el-pagination
              @size-change="handleReplySizeChange"
              @current-change="handleReplyCurrentChange"
              :current-page="replyQuery.pageNum"
              :page-size="replyQuery.pageRow"
              :total="replyTotalCount"
              :page-sizes="[10, 20, 50]"
              layout="prev, pager, next"
              small
              class="reply-pagination">
            </el-pagination>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'all',
      isAdmin: false,
      currentUserId: null,
      listLoading: false,
      totalCount: 0,
      postList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10,
        type: null
      },
      dialogFormVisible: false,
      dialogTitle: '',
      postType: 1,
      postForm: {
        title: '',
        content: ''
      },
      postDetailVisible: false,
      currentPost: null,
      replyLoading: false,
      replyList: [],
      replyTotalCount: 0,
      replyQuery: {
        pageNum: 1,
        pageRow: 10,
        postId: null
      },
      replyForm: {
        content: ''
      },
      replyToUser: null,
      reportDialogVisible: false,
      currentReportReply: null,
      reportForm: {
        reportReason: '',
        otherReason: ''
      },
      reportLoading: false
    }
  },
  created() {
    this.getUserPermissions()
    this.getPostList()
  },
  methods: {
    getUserPermissions() {
      this.api({
        url: '/forum/getUserPermissions',
        method: 'get'
      }).then(data => {
        this.isAdmin = data.isAdmin
        this.currentUserId = data.userId
      })
    },
    handleTabClick(tab) {
      if (tab.name === 'all') {
        this.listQuery.type = null
      } else if (tab.name === 'announcement') {
        this.listQuery.type = 2
      }
      this.listQuery.pageNum = 1
      this.getPostList()
    },
    getPostList() {
      this.listLoading = true
      const params = { ...this.listQuery }
      if (params.type === null) {
        delete params.type
      }
      this.api({
        url: '/forum/listPosts',
        method: 'get',
        params: params
      }).then(data => {
        this.listLoading = false
        this.postList = data.list
        this.totalCount = data.totalCount
      })
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getPostList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getPostList()
    },
    showCreatePost() {
      this.postType = 1
      this.dialogTitle = '发布帖子'
      this.postForm = { title: '', content: '' }
      this.dialogFormVisible = true
    },
    showCreateAnnouncement() {
      this.postType = 2
      this.dialogTitle = '发布公告'
      this.postForm = { title: '', content: '' }
      this.dialogFormVisible = true
    },
    submitPost() {
      if (!this.postForm.title.trim()) {
        this.$message.warning('请输入标题')
        return
      }
      if (!this.postForm.content.trim()) {
        this.$message.warning('请输入内容')
        return
      }

      const url = this.postType === 2 ? '/forum/addAnnouncement' : '/forum/addPost'
      this.api({
        url: url,
        method: 'post',
        data: this.postForm
      }).then(() => {
        this.$message.success('发布成功')
        this.dialogFormVisible = false
        this.getPostList()
      })
    },
    showPostDetail(post) {
      this.currentPost = post
      this.replyQuery.postId = post.id
      this.replyQuery.pageNum = 1
      this.replyForm.content = ''
      this.replyToUser = null
      this.getReplyList()
      this.postDetailVisible = true
    },
    getReplyList() {
      this.replyLoading = true
      this.api({
        url: '/forum/listReplies',
        method: 'get',
        params: this.replyQuery
      }).then(data => {
        this.replyLoading = false
        this.replyList = data.list
        this.replyTotalCount = data.totalCount
      })
    },
    handleReplySizeChange(val) {
      this.replyQuery.pageRow = val
      this.getReplyList()
    },
    handleReplyCurrentChange(val) {
      this.replyQuery.pageNum = val
      this.getReplyList()
    },
    replyTo(reply) {
      this.replyToUser = {
        id: reply.id,
        nickname: reply.nickname,
        userId: reply.userId
      }
    },
    cancelReplyTo() {
      this.replyToUser = null
    },
    submitReply() {
      if (!this.replyForm.content.trim()) {
        this.$message.warning('请输入回复内容')
        return
      }

      const data = {
        postId: this.replyQuery.postId,
        content: this.replyForm.content
      }

      if (this.replyToUser) {
        data.parentId = this.replyToUser.id
      }

      this.api({
        url: '/forum/addReply',
        method: 'post',
        data: data
      }).then(() => {
        this.$message.success('回复成功')
        this.replyForm.content = ''
        this.replyToUser = null
        this.replyQuery.pageNum = 1
        this.getReplyList()
      })
    },
    handleDeletePost(post) {
      this.$confirm('确定删除此帖子?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/forum/deletePost',
          method: 'post',
          data: { id: post.id }
        }).then(() => {
          this.$message.success('删除成功')
          this.getPostList()
          if (this.currentPost && this.currentPost.id === post.id) {
            this.postDetailVisible = false
          }
        })
      }).catch(() => {})
    },
    handleDeleteReply(reply) {
      this.$confirm('确定删除此回复?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/forum/deleteReply',
          method: 'post',
          data: { id: reply.id }
        }).then(() => {
          this.$message.success('删除成功')
          this.getReplyList()
        })
      }).catch(() => {})
    },
    showReportDialog(reply) {
      this.currentReportReply = reply
      this.reportForm = {
        reportReason: '',
        otherReason: ''
      }
      this.reportDialogVisible = true
    },
    submitReport() {
      if (!this.reportForm.reportReason) {
        this.$message.warning('请选择举报原因')
        return
      }
      let reportReason = this.reportForm.reportReason
      if (reportReason === '其他' && this.reportForm.otherReason) {
        reportReason = this.reportForm.otherReason
      }
      this.reportLoading = true
      this.api({
        url: '/report/submit',
        method: 'post',
        data: {
          targetType: 2,
          targetId: this.currentReportReply.id,
          reportReason: reportReason
        }
      }).then(() => {
        this.reportLoading = false
        this.$message.success('举报提交成功，管理员会尽快处理')
        this.reportDialogVisible = false
      }).catch(() => {
        this.reportLoading = false
      })
    }
  }
}
</script>

<style scoped>
.forum-container {
  padding: 20px;
}

.forum-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.forum-header .el-tabs {
  flex: 1;
}

.post-list {
  max-width: 900px;
}

.post-card {
  margin-bottom: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.post-user {
  display: flex;
  align-items: center;
}

.user-info {
  margin-left: 12px;
  display: flex;
  flex-direction: column;
}

.nickname {
  font-weight: 600;
  color: #303133;
}

.post-time, .reply-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.post-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  line-height: 1.5;
}

.post-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.post-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #f0f2f5;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.post-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.post-detail-title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 16px;
  line-height: 1.5;
}

.post-detail-content {
  font-size: 15px;
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.reply-section {
  margin-top: 20px;
}

.reply-form-wrapper {
  margin-bottom: 16px;
}

.reply-form {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.reply-item {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 12px;
  border-left: 3px solid #e4e7ed;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.reply-user {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.reply-user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.reply-to {
  font-size: 12px;
  color: #909399;
}

.at-user {
  color: #667eea;
  font-weight: 500;
}

.reply-actions {
  display: flex;
  gap: 4px;
}

.report-btn {
  color: #e6a23c;
}

.reply-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.reply-pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
