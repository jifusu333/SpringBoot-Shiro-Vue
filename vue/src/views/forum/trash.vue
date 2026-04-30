<template>
  <div class="app-container forum-container">
    <div class="forum-header">
      <h3>帖子回收站</h3>
      <el-tag type="info">删除的帖子会在这里保存7天，之后自动删除</el-tag>
    </div>

    <div class="post-list" v-loading="listLoading">
      <el-card class="post-card" v-for="(post, index) in postList" :key="post.id" shadow="hover">
        <div class="post-header">
          <div class="post-user">
            <el-avatar :size="40" icon="el-icon-user-solid"></el-avatar>
            <div class="user-info">
              <span class="nickname">{{ post.nickname }}</span>
              <span class="post-time">删除时间：{{ post.deleteTime }}</span>
            </div>
          </div>
          <div class="post-actions">
            <el-tag v-if="post.type === 2" type="danger" effect="dark">公告</el-tag>
            <el-button type="text" size="small" @click="handleRestorePost(post)">
              <i class="el-icon-refresh"></i> 恢复
            </el-button>
            <el-button type="text" size="small" class="delete-btn" @click="handlePermanentDelete(post)">
              <i class="el-icon-delete"></i> 永久删除
            </el-button>
          </div>
        </div>
        <div class="post-title">
          {{ post.title }}
        </div>
        <div class="post-content">
          {{ post.content }}
        </div>
        <div class="post-footer">
          <span class="create-time">创建时间：{{ post.createTime }}</span>
        </div>
      </el-card>

      <el-empty v-if="postList.length === 0 && !listLoading" description="回收站为空"></el-empty>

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
  </div>
</template>

<script>
export default {
  data() {
    return {
      listLoading: false,
      totalCount: 0,
      postList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10
      }
    }
  },
  created() {
    this.getTrashList()
  },
  methods: {
    getTrashList() {
      this.listLoading = true
      this.api({
        url: '/forum/listTrashPosts',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.postList = data.list
        this.totalCount = data.totalCount
      }).catch(() => {
        this.listLoading = false
      })
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getTrashList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getTrashList()
    },
    handleRestorePost(post) {
      this.$confirm('确定要恢复此帖子吗?', '提示', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'info'
      }).then(() => {
        this.api({
          url: '/forum/restorePost',
          method: 'post',
          data: { id: post.id }
        }).then(() => {
          this.$message.success('恢复成功')
          this.getTrashList()
        })
      }).catch(() => {})
    },
    handlePermanentDelete(post) {
      this.$confirm('此操作将永久删除该帖子，无法恢复，确定继续吗?', '警告', {
        confirmButtonText: '确定',
        showCancelButton: true,
        type: 'warning'
      }).then(() => {
        this.api({
          url: '/forum/permanentDeletePost',
          method: 'post',
          data: { id: post.id }
        }).then(() => {
          this.$message.success('永久删除成功')
          this.getTrashList()
        })
      }).catch(() => {})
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

.forum-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.post-list {
  max-width: 900px;
}

.post-card {
  margin-bottom: 16px;
  border-radius: 8px;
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

.post-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.post-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.post-actions .delete-btn {
  color: #f56c6c;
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

.create-time {
  font-size: 12px;
  color: #c0c4cc;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>