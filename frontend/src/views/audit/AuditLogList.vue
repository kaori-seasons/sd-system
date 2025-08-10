<template>
  <div class="audit-log-list">
    <div class="page-header">
      <h2>审计日志</h2>
    </div>
    
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchUserId"
          placeholder="用户ID"
          style="width: 150px; margin-right: 10px;">
        </el-input>
        
        <el-select v-model="searchOperation" placeholder="操作类型" style="width: 120px; margin-right: 10px;" clearable>
          <el-option label="创建" value="CREATE"></el-option>
          <el-option label="更新" value="UPDATE"></el-option>
          <el-option label="删除" value="DELETE"></el-option>
          <el-option label="审批" value="APPROVE"></el-option>
          <el-option label="拒绝" value="REJECT"></el-option>
        </el-select>
        
        <el-select v-model="searchModule" placeholder="模块" style="width: 120px; margin-right: 10px;" clearable>
          <el-option label="客户" value="CUSTOMER"></el-option>
          <el-option label="产品" value="PRODUCT"></el-option>
          <el-option label="询价" value="INQUIRY"></el-option>
          <el-option label="报价" value="QUOTATION"></el-option>
          <el-option label="订单" value="ORDER"></el-option>
        </el-select>
        
        <el-date-picker
          v-model="searchDateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 250px; margin-right: 10px;">
        </el-date-picker>
        
        <el-button @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table
        :data="auditLogList"
        v-loading="loading"
        style="width: 100%">
        <el-table-column prop="username" label="用户" width="100"></el-table-column>
        <el-table-column prop="operation" label="操作" width="100">
          <template slot-scope="scope">
            <el-tag :type="getOperationType(scope.row.operation)">
              {{ getOperationText(scope.row.operation) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="100">
          <template slot-scope="scope">
            <el-tag type="info">{{ getModuleText(scope.row.module) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetType" label="目标类型" width="100"></el-table-column>
        <el-table-column prop="targetCode" label="目标编号" width="150"></el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="120"></el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleViewDetail(scope.row)">详情</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog title="审计日志详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户">{{ currentLog?.username }}</el-descriptions-item>
        <el-descriptions-item label="操作">{{ getOperationText(currentLog?.operation) }}</el-descriptions-item>
        <el-descriptions-item label="模块">{{ getModuleText(currentLog?.module) }}</el-descriptions-item>
        <el-descriptions-item label="目标类型">{{ currentLog?.targetType }}</el-descriptions-item>
        <el-descriptions-item label="目标编号">{{ currentLog?.targetCode }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentLog?.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ formatDateTime(currentLog?.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="用户代理">{{ currentLog?.userAgent }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentLog?.remarks }}</el-descriptions-item>
      </el-descriptions>
      
      <div v-if="currentLog?.oldValue || currentLog?.newValue" style="margin-top: 20px;">
        <h4>数据变更</h4>
        <el-row :gutter="20">
          <el-col :span="12">
            <h5>变更前</h5>
            <pre style="background: #f5f5f5; padding: 10px; border-radius: 4px; max-height: 200px; overflow-y: auto;">{{ formatJson(currentLog?.oldValue) }}</pre>
          </el-col>
          <el-col :span="12">
            <h5>变更后</h5>
            <pre style="background: #f5f5f5; padding: 10px; border-radius: 4px; max-height: 200px; overflow-y: auto;">{{ formatJson(currentLog?.newValue) }}</pre>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'AuditLogList',
  data() {
    return {
      auditLogList: [],
      loading: false,
      searchUserId: '',
      searchOperation: '',
      searchModule: '',
      searchDateRange: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      
      // 详情对话框
      detailDialogVisible: false,
      currentLog: null
    }
  },
  created() {
    this.loadAuditLogs()
  },
  methods: {
    async loadAuditLogs() {
      this.loading = true
      try {
        const params = {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          userId: this.searchUserId,
          operation: this.searchOperation,
          module: this.searchModule
        }
        
        if (this.searchDateRange && this.searchDateRange.length === 2) {
          params.startTime = this.formatDate(this.searchDateRange[0])
          params.endTime = this.formatDate(this.searchDateRange[1])
        }
        
        const response = await this.$http.get('/api/audit-logs', { params })
        
        if (response.code === 200) {
          this.auditLogList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        console.error('加载审计日志失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.currentPage = 1
      this.loadAuditLogs()
    },
    
    handleReset() {
      this.searchUserId = ''
      this.searchOperation = ''
      this.searchModule = ''
      this.searchDateRange = []
      this.currentPage = 1
      this.loadAuditLogs()
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadAuditLogs()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadAuditLogs()
    },
    
    handleViewDetail(row) {
      this.currentLog = row
      this.detailDialogVisible = true
    },
    
    getOperationType(operation) {
      const typeMap = {
        'CREATE': 'success',
        'UPDATE': 'warning',
        'DELETE': 'danger',
        'APPROVE': 'success',
        'REJECT': 'danger'
      }
      return typeMap[operation] || 'info'
    },
    
    getOperationText(operation) {
      const textMap = {
        'CREATE': '创建',
        'UPDATE': '更新',
        'DELETE': '删除',
        'APPROVE': '审批',
        'REJECT': '拒绝'
      }
      return textMap[operation] || operation
    },
    
    getModuleText(module) {
      const textMap = {
        'CUSTOMER': '客户',
        'PRODUCT': '产品',
        'INQUIRY': '询价',
        'QUOTATION': '报价',
        'ORDER': '订单'
      }
      return textMap[module] || module
    },
    
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return d.toISOString().split('T')[0]
    },
    
    formatJson(jsonStr) {
      if (!jsonStr) return ''
      try {
        return JSON.stringify(JSON.parse(jsonStr), null, 2)
      } catch (e) {
        return jsonStr
      }
    }
  }
}
</script>

<style scoped>
.audit-log-list {
  padding: 20px;
}

.page-header {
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

pre {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  line-height: 1.4;
}
</style> 