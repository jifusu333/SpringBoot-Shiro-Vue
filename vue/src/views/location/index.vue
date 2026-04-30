<template>
  <div class="app-container location-container">
    <div class="location-header">
      <h3>用户定位管理</h3>
      <el-button type="primary" icon="refresh" @click="refreshList">刷新</el-button>
    </div>

    <el-table
      :data="locationList"
      v-loading="listLoading"
      border
      fit
      highlight-current-row>
      <el-table-column type="index" label="序号" width="80" align="center">
        <template slot-scope="scope">
          <span>{{ getIndex(scope.$index) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="nickname" label="用户昵称" width="150" align="center"></el-table-column>
      <el-table-column prop="latitude" label="纬度" width="150" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.latitude || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="longitude" label="经度" width="150" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.longitude || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址描述" min-width="200" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.address || '暂无地址信息' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="最后更新时间" width="180" align="center"></el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button
            type="text"
            size="small"
            @click="viewLocation(scope.row)"
            :disabled="!scope.row.latitude || !scope.row.longitude">
            查看地图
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

    <el-dialog title="位置地图" :visible.sync="mapDialogVisible" width="600px" height="500px">
      <div v-if="currentLocation" class="map-container">
        <div class="location-info">
          <p><strong>用户：</strong>{{ currentLocation.nickname }}</p>
          <p><strong>纬度：</strong>{{ currentLocation.latitude }}</p>
          <p><strong>经度：</strong>{{ currentLocation.longitude }}</p>
          <p><strong>地址：</strong>{{ currentLocation.address || '暂无地址信息' }}</p>
          <p><strong>更新时间：</strong>{{ currentLocation.updateTime }}</p>
        </div>
        <div class="map-placeholder">
          <i class="el-icon-location"></i>
          <p>地图位置：{{ currentLocation.latitude }}, {{ currentLocation.longitude }}</p>
          <p class="map-hint">提示：可根据经纬度在地图服务中查看具体位置</p>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="mapDialogVisible = false">关 闭</el-button>
        <el-button
          type="primary"
          @click="openMap"
          :disabled="!currentLocation || !currentLocation.latitude">
          打开在线地图
        </el-button>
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
      locationList: [],
      listQuery: {
        pageNum: 1,
        pageRow: 10
      },
      mapDialogVisible: false,
      currentLocation: null
    }
  },
  created() {
    this.getLocationList()
  },
  methods: {
    getLocationList() {
      this.listLoading = true
      this.api({
        url: '/location/listLocations',
        method: 'get',
        params: this.listQuery
      }).then(data => {
        this.listLoading = false
        this.locationList = data.list
        this.totalCount = data.totalCount
      })
    },
    refreshList() {
      this.listQuery.pageNum = 1
      this.getLocationList()
    },
    getIndex($index) {
      return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
    },
    handleSizeChange(val) {
      this.listQuery.pageRow = val
      this.getLocationList()
    },
    handleCurrentChange(val) {
      this.listQuery.pageNum = val
      this.getLocationList()
    },
    viewLocation(row) {
      this.currentLocation = row
      this.mapDialogVisible = true
    },
    openMap() {
      if (this.currentLocation && this.currentLocation.latitude && this.currentLocation.longitude) {
        const url = `https://www.amap.com/search?query=${this.currentLocation.latitude},${this.currentLocation.longitude}`
        window.open(url, '_blank')
      }
    }
  }
}
</script>

<style scoped>
.location-container {
  padding: 20px;
}

.location-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.location-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.map-container {
  padding: 10px;
}

.location-info {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.location-info p {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}

.map-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.map-placeholder .el-icon-location {
  font-size: 48px;
  margin-bottom: 16px;
}

.map-placeholder p {
  margin: 4px 0;
  font-size: 14px;
}

.map-placeholder .map-hint {
  font-size: 12px;
  opacity: 0.8;
}
</style>
