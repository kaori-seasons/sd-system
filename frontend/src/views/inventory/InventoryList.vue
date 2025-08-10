<template>
  <div class="inventory-list">
    <div class="page-header">
      <h2>库存管理</h2>
      <el-button type="primary" @click="handleCreate">新增库存</el-button>
    </div>
    
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入产品名称或编码"
          style="width: 300px;"
          @keyup.enter.native="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
      </div>
      
      <el-table
        :data="inventoryList"
        v-loading="loading"
        style="width: 100%">
        <el-table-column label="产品信息" width="250">
          <template slot-scope="scope">
            <div>{{ scope.row.product?.productName }}</div>
            <div style="font-size: 12px; color: #999;">{{ scope.row.product?.productCode }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="库存数量" width="120">
          <template slot-scope="scope">
            <span :class="{ 'low-stock': scope.row.quantity < 10 }">{{ scope.row.quantity }}</span>
            <span style="font-size: 12px; color: #999;">{{ scope.row.product?.unit }}</span>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template slot-scope="scope">
            ¥{{ scope.row.product?.price }}
          </template>
        </el-table-column>
        <el-table-column label="库存金额" width="120">
          <template slot-scope="scope">
            ¥{{ (scope.row.quantity * scope.row.product?.price).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="updatedTime" label="更新时间" width="180">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.updatedTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="success" @click="handleIncrease(scope.row)">入库</el-button>
            <el-button size="mini" type="warning" @click="handleDecrease(scope.row)">出库</el-button>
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

    <!-- 入库对话框 -->
    <el-dialog title="入库操作" :visible.sync="increaseDialogVisible" width="400px">
      <el-form :model="increaseForm" label-width="100px">
        <el-form-item label="产品名称">
          <span>{{ currentInventory?.product?.productName }}</span>
        </el-form-item>
        <el-form-item label="当前库存">
          <span>{{ currentInventory?.quantity }} {{ currentInventory?.product?.unit }}</span>
        </el-form-item>
        <el-form-item label="入库数量" required>
          <el-input-number v-model="increaseForm.quantity" :min="1" style="width: 200px;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="increaseDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmIncrease" :loading="increaseLoading">确定</el-button>
      </div>
    </el-dialog>

    <!-- 出库对话框 -->
    <el-dialog title="出库操作" :visible.sync="decreaseDialogVisible" width="400px">
      <el-form :model="decreaseForm" label-width="100px">
        <el-form-item label="产品名称">
          <span>{{ currentInventory?.product?.productName }}</span>
        </el-form-item>
        <el-form-item label="当前库存">
          <span>{{ currentInventory?.quantity }} {{ currentInventory?.product?.unit }}</span>
        </el-form-item>
        <el-form-item label="出库数量" required>
          <el-input-number v-model="decreaseForm.quantity" :min="1" :max="currentInventory?.quantity" style="width: 200px;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="decreaseDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDecrease" :loading="decreaseLoading">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'InventoryList',
  data() {
    return {
      inventoryList: [],
      loading: false,
      searchKeyword: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      
      // 入库相关
      increaseDialogVisible: false,
      increaseLoading: false,
      increaseForm: {
        quantity: 1
      },
      
      // 出库相关
      decreaseDialogVisible: false,
      decreaseLoading: false,
      decreaseForm: {
        quantity: 1
      },
      
      currentInventory: null
    }
  },
  created() {
    this.loadInventory()
  },
  methods: {
    async loadInventory() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/inventory', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchKeyword
          }
        })
        
        if (response.code === 200) {
          this.inventoryList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        console.error('加载库存列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.currentPage = 1
      this.loadInventory()
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadInventory()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadInventory()
    },
    
    handleCreate() {
      this.$router.push('/inventory/create')
    },
    
    handleEdit(row) {
      this.$router.push(`/inventory/edit/${row.id}`)
    },
    
    handleIncrease(row) {
      this.currentInventory = row
      this.increaseForm.quantity = 1
      this.increaseDialogVisible = true
    },
    
    handleDecrease(row) {
      this.currentInventory = row
      this.decreaseForm.quantity = 1
      this.decreaseDialogVisible = true
    },
    
    async confirmIncrease() {
      if (!this.increaseForm.quantity || this.increaseForm.quantity <= 0) {
        this.$message.error('请输入有效的入库数量')
        return
      }
      
      this.increaseLoading = true
      try {
        const response = await this.$http.post(`/api/inventory/product/${this.currentInventory.productId}/increase`, null, {
          params: { quantity: this.increaseForm.quantity }
        })
        
        if (response.code === 200) {
          this.$message.success('入库成功')
          this.increaseDialogVisible = false
          this.loadInventory()
        }
      } catch (error) {
        console.error('入库失败:', error)
      } finally {
        this.increaseLoading = false
      }
    },
    
    async confirmDecrease() {
      if (!this.decreaseForm.quantity || this.decreaseForm.quantity <= 0) {
        this.$message.error('请输入有效的出库数量')
        return
      }
      
      if (this.decreaseForm.quantity > this.currentInventory.quantity) {
        this.$message.error('出库数量不能大于当前库存')
        return
      }
      
      this.decreaseLoading = true
      try {
        const response = await this.$http.post(`/api/inventory/product/${this.currentInventory.productId}/decrease`, null, {
          params: { quantity: this.decreaseForm.quantity }
        })
        
        if (response.code === 200) {
          this.$message.success('出库成功')
          this.decreaseDialogVisible = false
          this.loadInventory()
        }
      } catch (error) {
        console.error('出库失败:', error)
      } finally {
        this.decreaseLoading = false
      }
    },
    
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这个库存记录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http.delete(`/api/inventory/${row.id}`)
        if (response.code === 200) {
          this.$message.success('删除成功')
          this.loadInventory()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除库存记录失败:', error)
        }
      }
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
.inventory-list {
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

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}
</style> 