<template>
  <div class="app-container">
    <div class="filter-container">
      <el-form>
        <el-form-item>
          <el-input v-model="listQuery.content" placeholder="请输入文章内容" style="width: 200px;" class="filter-item" @keyup.enter.native="handleFilter"/>
          <el-button v-waves class="filter-item" type="primary" icon="search" @click="handleFilter">搜索</el-button>
          <el-button v-waves class="filter-item" type="primary" icon="plus" @click="showCreate" v-permission="'article:add'">添加</el-button>
          <el-button v-waves class="filter-item" type="danger" icon="delete" :disabled="multipleSelection.length === 0" @click="batchDelete" v-permission="'article:delete'">批量删除</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="list" v-loading="listLoading" border fit
              highlight-current-row
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" v-if="hasPerm('article:delete')"/>
      <el-table-column align="center" label="序号" width="80">
        <template slot-scope="scope">
          <span v-text="getIndex(scope.$index)"> </span>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="content" label="文章" style="width: 60px;"></el-table-column>
      <el-table-column align="center" prop="createTime" label="创建时间" width="170"/>
      <el-table-column align="center" prop="updateTime" label="最近修改时间" width="170"/>
      <el-table-column align="center" label="管理" width="200" v-if="hasPerm('article:add') || hasPerm('article:update') || hasPerm('article:delete')">
        <template slot-scope="scope">
          <el-button type="primary" icon="edit" @click="showUpdate(scope.$index)" v-permission="'article:update'">修改</el-button>
          <el-button type="danger" icon="delete" @click="handleDelete(scope.$index)" v-permission="'article:delete'">删除</el-button>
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
      layout="total, sizes, prev, pager, next, jumper">
    </el-pagination>
    <el-dialog :title="textMap[dialogStatus]" :visible.sync="dialogFormVisible">
      <el-form class="small-space" :model="tempArticle" label-position="left" label-width="60px"
               style='width: 500px; margin-left:50px;'>
        <el-form-item label="文章">
          <el-input type="textarea" style="width:100%" show-word-limit v-model="tempArticle.content" maxlength="100">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button v-if="dialogStatus==='create'" type="success" @click="createArticle">创 建</el-button>
        <el-button type="primary" v-else @click="updateArticle">修 改</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
  export default {
    data() {
      return {
        totalCount: 0,
        list: [],
        listLoading: false,
        listQuery: {
          pageNum: 1,
          pageRow: 50,
          content: ''
        },
        multipleSelection: [],
        dialogStatus: 'create',
        dialogFormVisible: false,
        textMap: {
          update: '编辑',
          create: '创建文章'
        },
        tempArticle: {
          id: "",
          content: ""
        }
      }
    },
    created() {
      this.getList();
    },
    methods: {
      getList() {
        if (!this.hasPerm('article:list')) {
          return
        }
        this.listLoading = true;
        this.api({
          url: "/article/listArticle",
          method: "get",
          params: this.listQuery
        }).then(data => {
          this.listLoading = false;
          this.list = data.list;
          this.totalCount = data.totalCount;
        })
      },
      handleSelectionChange(val) {
        this.multipleSelection = val;
      },
      handleSizeChange(val) {
        this.listQuery.pageRow = val
        this.handleFilter();
      },
      handleCurrentChange(val) {
        this.listQuery.pageNum = val
        this.getList();
      },
      handleFilter() {
        this.listQuery.pageNum = 1
        this.getList()
      },
      getIndex($index) {
        return (this.listQuery.pageNum - 1) * this.listQuery.pageRow + $index + 1
      },
      showCreate() {
        this.tempArticle.content = "";
        this.dialogStatus = "create"
        this.dialogFormVisible = true
      },
      showUpdate($index) {
        this.tempArticle.id = this.list[$index].id;
        this.tempArticle.content = this.list[$index].content;
        this.dialogStatus = "update"
        this.dialogFormVisible = true
      },
      createArticle() {
        this.api({
          url: "/article/addArticle",
          method: "post",
          data: this.tempArticle
        }).then(() => {
          this.getList();
          this.dialogFormVisible = false
        })
      },
      updateArticle() {
        this.api({
          url: "/article/updateArticle",
          method: "post",
          data: this.tempArticle
        }).then(() => {
          this.getList();
          this.dialogFormVisible = false
        })
      },
      handleDelete($index) {
        this.$confirm('确定删除此文章?', '提示', {
          confirmButtonText: '确定',
          showCancelButton: true,
          type: 'warning'
        }).then(() => {
          let article = this.list[$index];
          this.api({
            url: "/article/deleteArticle",
            method: "post",
            data: { id: article.id }
          }).then(() => {
            this.$message.success('删除成功')
            this.getList()
          })
        }).catch(() => {
        })
      },
      batchDelete() {
        this.$confirm('确定删除选中的 ' + this.multipleSelection.length + ' 篇文章?', '提示', {
          confirmButtonText: '确定',
          showCancelButton: true,
          type: 'warning'
        }).then(() => {
          let ids = this.multipleSelection.map(item => item.id);
          this.api({
            url: "/article/batchDeleteArticle",
            method: "post",
            data: { ids: ids }
          }).then(() => {
            this.$message.success('批量删除成功')
            this.multipleSelection = []
            this.getList()
          })
        }).catch(() => {
        })
      }
    }
  }
</script>
