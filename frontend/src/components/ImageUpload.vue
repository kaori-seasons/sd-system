<template>
  <div class="image-upload">
    <!-- 图片上传区域 -->
    <el-upload
      class="upload-demo"
      drag
      action="#"
      :http-request="handleUpload"
      :before-upload="beforeUpload"
      :show-file-list="false"
      :disabled="uploading"
      accept="image/*">
      
      <!-- 上传区域显示内容 -->
      <div v-if="!uploading && !imageUrl" class="upload-area">
        <i class="el-icon-upload upload-icon"></i>
        <div class="el-upload__text">
          将图片拖到此处，或<em>点击上传</em>
        </div>
        <div class="el-upload__tip">
          支持 JPG、JPEG、PNG、GIF 格式，文件大小不超过 2MB
        </div>
      </div>
      
      <!-- 上传中状态 -->
      <div v-if="uploading" class="uploading-area">
        <i class="el-icon-loading upload-icon"></i>
        <div class="upload-text">正在上传中...</div>
        <el-progress :percentage="uploadProgress" :show-text="false"></el-progress>
      </div>
      
      <!-- 图片预览 -->
      <div v-if="imageUrl && !uploading" class="image-preview">
        <img :src="fullImageUrl" alt="发票图片" class="preview-image">
        <div class="image-actions">
          <el-button type="text" @click="previewImage" size="small">
            <i class="el-icon-view"></i> 预览
          </el-button>
          <el-button type="text" @click="deleteImage" size="small">
            <i class="el-icon-delete"></i> 删除
          </el-button>
        </div>
      </div>
    </el-upload>
    
    <!-- 图片预览对话框 -->
    <el-dialog title="图片预览" :visible.sync="previewVisible" width="60%">
      <div class="preview-dialog">
        <img :src="fullImageUrl" alt="发票图片" class="full-preview-image">
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ImageUpload',
  props: {
    invoiceId: {
      type: Number,
      required: true
    },
    value: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      uploading: false,
      uploadProgress: 0,
      imageUrl: this.value,
      previewVisible: false
    }
  },
  computed: {
    fullImageUrl() {
      if (!this.imageUrl) return ''
      // 如果是完整URL，直接返回
      if (this.imageUrl.startsWith('http')) {
        return this.imageUrl
      }
      // 如果是相对路径，添加服务器地址
      return `http://localhost:8080${this.imageUrl}`
    }
  },
  watch: {
    value(newVal) {
      this.imageUrl = newVal
    }
  },
  methods: {
    beforeUpload(file) {
      // 检查文件类型
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        this.$message.error('只能上传图片文件!')
        return false
      }
      
      // 检查文件大小
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB!')
        return false
      }
      
      // 检查文件格式
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
      if (!allowedTypes.includes(file.type)) {
        this.$message.error('只支持 JPG、JPEG、PNG、GIF 格式的图片!')
        return false
      }
      
      return true
    },
    
    async handleUpload(options) {
      this.uploading = true
      this.uploadProgress = 0
      
      const formData = new FormData()
      formData.append('file', options.file)
      
      try {
        // 模拟上传进度
        const progressInterval = setInterval(() => {
          if (this.uploadProgress < 90) {
            this.uploadProgress += 10
          }
        }, 100)
        
        const response = await this.$http.post(
          `/api/invoices/${this.invoiceId}/upload-image`, 
          formData, 
          {
            headers: {
              'Content-Type': 'multipart/form-data'
            },
            onUploadProgress: (progressEvent) => {
              if (progressEvent.lengthComputable) {
                this.uploadProgress = Math.round(
                  (progressEvent.loaded * 100) / progressEvent.total
                )
              }
            }
          }
        )
        
        clearInterval(progressInterval)
        this.uploadProgress = 100
        
        if (response.code === 200) {
          this.imageUrl = response.data
          this.$emit('input', response.data)
          this.$emit('upload-success', response.data)
          this.$message.success('图片上传成功')
        } else {
          throw new Error(response.message || '上传失败')
        }
        
      } catch (error) {
        console.error('图片上传错误:', error)
        let errorMessage = '图片上传失败'
        
        if (error.response) {
          // 服务器返回错误
          if (error.response.data && error.response.data.message) {
            errorMessage = error.response.data.message
          } else if (error.response.status === 413) {
            errorMessage = '文件太大，请选择小于2MB的图片'
          } else if (error.response.status === 415) {
            errorMessage = '不支持的文件格式'
          }
        } else if (error.message) {
          errorMessage = error.message
        }
        
        this.$message.error(errorMessage)
        this.$emit('upload-error', error)
        
      } finally {
        this.uploading = false
        this.uploadProgress = 0
      }
    },
    
    previewImage() {
      if (this.imageUrl) {
        this.previewVisible = true
      }
    },
    
    deleteImage() {
      this.$confirm('确定要删除这张图片吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.imageUrl = ''
        this.$emit('input', '')
        this.$emit('image-deleted')
        this.$message.success('图片已删除')
      })
    }
  }
}
</script>

<style scoped>
.image-upload {
  width: 100%;
}

.upload-demo {
  width: 100%;
}

.upload-area {
  padding: 40px;
  text-align: center;
}

.uploading-area {
  padding: 40px;
  text-align: center;
}

.upload-icon {
  font-size: 67px;
  color: #c0c4cc;
  margin-bottom: 16px;
  line-height: 50px;
}

.upload-text {
  color: #606266;
  margin-bottom: 16px;
}

.image-preview {
  position: relative;
  text-align: center;
  padding: 20px;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 6px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.image-actions {
  margin-top: 10px;
}

.image-actions .el-button {
  margin: 0 5px;
}

.preview-dialog {
  text-align: center;
}

.full-preview-image {
  max-width: 100%;
  max-height: 60vh;
  border-radius: 6px;
}

.el-upload__tip {
  font-size: 12px;
  color: #606266;
  margin-top: 7px;
}
</style> 