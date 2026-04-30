<template>
  <div class="app-container dashboard-container">
    <h2 class="page-title">核心数据</h2>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-header">
            <i class="el-icon-user"></i>
            <span>总用户数</span>
          </div>
          <div class="stat-value">{{ coreData.totalUsers || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-header">
            <i class="el-icon-document"></i>
            <span>总帖子数</span>
          </div>
          <div class="stat-value">{{ coreData.totalPosts || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card warning-card">
          <div class="stat-header">
            <i class="el-icon-delete-solid"></i>
            <span>回收站帖子</span>
          </div>
          <div class="stat-value">{{ coreData.totalTrashPosts || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>用户数据</span>
          </div>
          <div class="user-stats">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="总用户数">
                <span class="highlight">{{ contentStats.totalPosts || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="管理员数">
                <span class="highlight">{{ adminCount }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="用户列表" :span="2">
                <div class="user-list">
                  <el-tag v-for="user in recentUsers" :key="user.id" style="margin: 4px;">
                    {{ user.nickname }}
                  </el-tag>
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" class="card-header">
            <span>内容数据</span>
          </div>
          <div class="content-stats">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="总帖子数">
                <span class="highlight">{{ contentStats.totalPosts || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="普通帖子">
                <span class="highlight">{{ contentStats.normalPosts || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="公告数">
                <span class="highlight">{{ contentStats.announcementPosts || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="回收站">
                <span class="highlight warning">{{ contentStats.trashPosts || 0 }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <div slot="header" class="card-header">
            <span>系统概览</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="overview-item">
                <div class="overview-icon" style="background: #409EFF;">
                  <i class="el-icon-user"></i>
                </div>
                <div class="overview-info">
                  <div class="overview-label">活跃用户</div>
                  <div class="overview-value">{{ coreData.totalUsers || 0 }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="overview-item">
                <div class="overview-icon" style="background: #67C23A;">
                  <i class="el-icon-edit"></i>
                </div>
                <div class="overview-info">
                  <div class="overview-label">新增帖子</div>
                  <div class="overview-value">{{ contentStats.normalPosts || 0 }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="overview-item">
                <div class="overview-icon" style="background: #E6A23C;">
                  <i class="el-icon-bell"></i>
                </div>
                <div class="overview-info">
                  <div class="overview-label">公告数</div>
                  <div class="overview-value">{{ contentStats.announcementPosts || 0 }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="overview-item">
                <div class="overview-icon" style="background: #F56C6C;">
                  <i class="el-icon-warning"></i>
                </div>
                <div class="overview-info">
                  <div class="overview-label">待处理举报</div>
                  <div class="overview-value">{{ pendingReportCount || 0 }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'dashboard',
  data() {
    return {
      coreData: {},
      userStats: {},
      contentStats: {},
      adminCount: 0,
      recentUsers: [],
      pendingReportCount: 0,
      loading: false
    }
  },
  created() {
    this.loadCoreData()
    this.loadContentStats()
    this.loadPendingReports()
  },
  methods: {
    loadCoreData() {
      this.api({
        url: '/dashboard/coreData',
        method: 'get'
      }).then(data => {
        this.coreData = data
      })
    },
    loadContentStats() {
      this.api({
        url: '/dashboard/contentStats',
        method: 'get'
      }).then(data => {
        this.contentStats = data
      })
    },
    loadPendingReports() {
      this.api({
        url: '/report/pendingCount',
        method: 'get'
      }).then(data => {
        this.pendingReportCount = data.pendingCount || 0
      }).catch(() => {
        this.pendingReportCount = 0
      })
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.page-title {
  margin-bottom: 20px;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
}

.warning-card {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  margin-bottom: 10px;
}

.stat-header i {
  font-size: 24px;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.highlight {
  font-size: 18px;
  font-weight: 600;
  color: #409EFF;
}

.highlight.warning {
  color: #E6A23C;
}

.user-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.overview-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.overview-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.overview-icon i {
  font-size: 28px;
  color: #fff;
}

.overview-info {
  flex: 1;
}

.overview-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.overview-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}
</style>