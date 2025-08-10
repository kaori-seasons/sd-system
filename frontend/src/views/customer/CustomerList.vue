<template>
  <div class="customer-list">
    <div class="page-header">
      <h2>客户管理</h2>
      <el-button type="primary" @click="handleCreate">新增客户</el-button>
    </div>
    
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入客户名称、编码或公司名称"
          style="width: 300px;"
          @keyup.enter.native="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
      </div>
      
      <el-table
        :data="customerList"
        v-loading="loading"
        style="width: 100%">
        <el-table-column prop="customerCode" label="客户编码" width="120"></el-table-column>
        <el-table-column prop="customerName" label="客户名称" width="200"></el-table-column>
        <el-table-column prop="companyName" label="公司名称" width="200"></el-table-column>
        <el-table-column prop="phone" label="电话" width="150"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'CustomerList',
  data() {
    return {
      customerList: [],
      loading: false,
      searchKeyword: '',
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  created() {
    this.loadCustomers()
  },
  methods: {
    async loadCustomers() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/customers', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchKeyword
          }
        })
        
        if (response.code === 200) {
          this.customerList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        console.error('加载客户列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.currentPage = 1
      this.loadCustomers()
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadCustomers()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadCustomers()
    },
    
    handleCreate() {
      this.$router.push('/customers/create')
    },
    
    handleEdit(row) {
      this.$router.push(`/customers/edit/${row.id}`)
    },
    
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这个客户吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http.delete(`/api/customers/${row.id}`)
        if (response.code === 200) {
          this.$message.success('删除成功')
          this.loadCustomers()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除客户失败:', error)
        }
      }
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.customer-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.search-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style> 