<template>
  <div class="inquiry-list">
    <div class="page-header">
      <h2>询价管理</h2>
      <el-button type="primary" @click="handleCreate">新增询价</el-button>
    </div>
    
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入询价单号、客户名称"
          style="width: 300px; margin-right: 10px;"
          @keyup.enter.native="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        
        <el-select v-model="searchStatus" placeholder="状态筛选" style="width: 120px; margin-right: 10px;" clearable>
          <el-option label="待处理" :value="1"></el-option>
          <el-option label="已报价" :value="2"></el-option>
          <el-option label="已关闭" :value="3"></el-option>
        </el-select>
        
        <el-button @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table
        :data="inquiryList"
        v-loading="loading"
        style="width: 100%">
        <el-table-column prop="inquiryCode" label="询价单号" width="150"></el-table-column>
        <el-table-column label="客户信息" width="200">
          <template slot-scope="scope">
            <div>{{ scope.row.customer?.customerName }}</div>
            <div style="font-size: 12px; color: #999;">{{ scope.row.customer?.companyName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="联系人" width="120">
          <template slot-scope="scope">
            {{ scope.row.contact?.contactName }}
          </template>
        </el-table-column>
        <el-table-column prop="inquiryDate" label="询价日期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.inquiryDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="validUntil" label="有效期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.validUntil) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleView(scope.row)">查看</el-button>
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              size="mini" 
              type="success" 
              @click="handleConvertToQuotation(scope.row)"
              :disabled="scope.row.status !== 1">
              转报价
            </el-button>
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
  name: 'InquiryList',
  data() {
    return {
      inquiryList: [],
      loading: false,
      searchKeyword: '',
      searchStatus: null,
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  created() {
    this.loadInquiries()
  },
  methods: {
    async loadInquiries() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/inquiries', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchKeyword,
            status: this.searchStatus
          }
        })
        
        if (response.code === 200) {
          this.inquiryList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        console.error('加载询价单列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.currentPage = 1
      this.loadInquiries()
    },
    
    handleReset() {
      this.searchKeyword = ''
      this.searchStatus = null
      this.currentPage = 1
      this.loadInquiries()
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadInquiries()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadInquiries()
    },
    
    handleCreate() {
      this.$router.push('/inquiries/create')
    },
    
    handleView(row) {
      this.$router.push(`/inquiries/view/${row.id}`)
    },
    
    handleEdit(row) {
      this.$router.push(`/inquiries/edit/${row.id}`)
    },
    
    async handleConvertToQuotation(row) {
      try {
        await this.$confirm('确定要将此询价单转换为报价单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http.post(`/api/inquiries/${row.id}/convert-to-quotation`)
        if (response.code === 200) {
          this.$message.success('转换成功')
          this.loadInquiries()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('转换失败:', error)
        }
      }
    },
    
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这个询价单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http.delete(`/api/inquiries/${row.id}`)
        if (response.code === 200) {
          this.$message.success('删除成功')
          this.loadInquiries()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除询价单失败:', error)
        }
      }
    },
    
    getStatusType(status) {
      const statusMap = {
        1: 'warning',
        2: 'success',
        3: 'info'
      }
      return statusMap[status] || 'info'
    },
    
    getStatusText(status) {
      const statusMap = {
        1: '待处理',
        2: '已报价',
        3: '已关闭'
      }
      return statusMap[status] || '未知'
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    },
    
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.inquiry-list {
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
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style> 