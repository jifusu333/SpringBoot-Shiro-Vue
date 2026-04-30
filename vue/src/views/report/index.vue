<template>
  <div class="app-container">
    <div class="page-header">
      <h3>举报管理</h3>
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="待处理" name="pending">
        </el-tab-pane>
        <el-tab-pane label="已处理" name="handled">
        </el-tab-pane>
        <el-tab-pane label="全部" name="all">
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-table
      :data="reportList"
      v-loading="listLoading"
      border
      fit
      highlight-current-row>
      <el-table-column type="index" label="序号" width="60" align="center">
        <template slot-scope="scope">
          <span>{{ getIndex(scope.$index) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === 0" type="warning">待处理</el-tag>
          <el-tag v-else-if="scope.row.handleResult === 0" type="info">已驳回</el-tag>
          <el-tag v-else-if="scope.row.handleResult === 1" type="danger">已禁言</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reporterNickname" label="举报人" width="120" align="center">
        <template slot-scope="scope">
          <span>@{{ scope.row.reporterNickname }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="targetType" label="举报类型" width="100" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.targetType === 2 ? '回复' : '帖子' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="targetNickname" label="被举报用户" width="120" align="center">
        <template slot-scope="scope">
          <span>@{{ scope.row.targetNickname }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="reportReason" label="举报原因" min-width="200" show-overflow-tooltip>
      </el-table-column>
      <el-table-column prop="createTime" label="举报时间" width="180" align="center">
      </el-table-column>
      <el-table-column label="操作" width="150" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="viewDetail(scope.row)">查看</el-button>
          <el-button
            v-if="scope.row.status === 0"
            type="text"
            size="small"
            class="handle-btn"
            @click="handleReport(scope.row)">
            处理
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

    <el-dialog title="举报详情" :visible.sync="detailVisible" width="600px">
      <div v-if="currentReport" class="report-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="状态">
            <el-tag v-if="currentReport.status === 0" type="warning">待处理</el-tag>
            <el-tag v-else-if="currentReport.handleResult === 0" type="info">已驳回</el-tag>
            <el-tag v-else-if="currentReport.handleResult === 1" type="danger">已禁言</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="举报人">
            @{{ currentReport.reporterNickname }}
          </el-descriptions-item>
          <el-descriptions-item label="被举报用户">
            @{{ currentReport.targetNickname }}
          </el-descriptions-item>
          <el-descriptions-item label="举报类型">
            {{ currentReport.targetType === 2 ? '回复' : '帖子' }}
          </el-descriptions-item>
          <el-descriptions-item label="举报原因">
            {{ currentReport.reportReason }}
          </el-descriptions-item>
          <el-descriptions-item label="被举报内容">
            <div style="white-space: pre-wrap;">{{ currentReport.reportContent }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="举报时间">
            {{ currentReport.createTime }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentReport.status === 1" label="处理结果">
            <span v-if="currentReport.handleResult === 0">驳回举报</span>
            <span v-else>禁言 {{ currentReport.banDays }} 天</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentReport.status === 1" label="处理备注">
            {{ currentReport.handleRemark }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentReport.status === 1" label="处理时间">
            {{ currentReport.handleTime }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <el-dialog title="处理举报" :visible.sync="handleVisible" width="500px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="handleForm.handleResult">
            <el-radio :label="0">驳回举报</el-radio>
            <el-radio :label="1">禁言用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="handleForm.handleResult === 1" label="禁言天数">
          <el-input-number v-model="handleForm.banDays" :min="1" :max="365" placeholder="请输入禁言天数"></el-input-number>
          <span style="margin-left: 10px; color: #909399;">天</span>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input
            type="textarea"
            v-model="handleForm.handleRemark"
            :rows="4"
            placeholder="请输入处理备注"
            maxlength="500"
            show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="handleVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'pending',
      listLoading: false,
      totalCount: 0,
      reportList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10,
        status: 0
      },
      detailVisible: false,
      currentReport: null,
      handleVisible: false,
      handleForm: {
        id: null,
        handleResult: 0,
        banDays: 7,
        handleRemark: ''
      },
      submitLoading: false
    }
  },
  created() {
    this.getReportList()
  },
  methods: {
    getReportList() {
      this.listLoading = true
      this.api({
        url: '/report/list',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.reportList = data.list
        this.totalCount = data.totalCount
      }).catch(() => {
        this.listLoading = false
      })
    },
    handleTabClick(tab) {
      if (tab.name === 'pending') {
        this.listQuery.status = 0
      } else if (tab.name === 'handled') {
        this.listQuery.status = 1
      } else {
        this.listQuery.status = null
      }
      this.listQuery.pageNum = 1
      this.getReportList()
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getReportList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getReportList()
    },
    getIndex($index) {
      return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
    },
    viewDetail(row) {
      this.currentReport = row
      this.detailVisible = true
    },
    handleReport(row) {
      this.handleForm = {
        id: row.id,
        handleResult: 0,
        banDays: 7,
        handleRemark: ''
      }
      this.handleVisible = true
    },
    submitHandle() {
      if (!this.handleForm.handleRemark.trim()) {
        this.$message.warning('请输入处理备注')
        return
      }
      if (this.handleForm.handleResult === 1 && (!this.handleForm.banDays || this.handleForm.banDays <= 0)) {
        this.$message.warning('请输入有效的禁言天数')
        return
      }
      this.submitLoading = true
      this.api({
        url: '/report/handle',
        method: 'post',
        data: this.handleForm
      }).then(() => {
        this.submitLoading = false
        this.$message.success('处理成功')
        this.handleVisible = false
        this.getReportList()
      }).catch(() => {
        this.submitLoading = false
      })
    }
  }
}
</script>

<style scoped>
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

.report-detail {
  padding: 10px;
}

.handle-btn {
  color: #e6a23c;
}
</style>