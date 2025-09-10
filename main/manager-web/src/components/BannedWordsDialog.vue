<template>
  <el-dialog
    :title="editMode ? '编辑禁用词' : '添加禁用词'"
    :visible.sync="dialogVisible"
    width="500px"
    :before-close="handleClose"
    :close-on-click-modal="false"
  >
    <el-form
      :model="formData"
      :rules="rules"
      ref="bannedWordsForm"
      label-width="100px"
      label-position="left"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入名称"
          maxlength="20"
          show-word-limit
        ></el-input>
      </el-form-item>
      
      <el-form-item label="类型" prop="type">
        <el-select
          v-model="formData.type"
          placeholder="请选择类型"
          style="width: 100%"
        >
          <el-option label="涉政" value="political"></el-option>
          <el-option label="色情" value="sexual"></el-option>
          <el-option label="暴力" value="violence"></el-option>
          <el-option label="违法" value="illegal"></el-option>
          <el-option label="广告" value="advertisement"></el-option>
          <el-option label="其他" value="other"></el-option>
        </el-select>
      </el-form-item>
      
      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="formData.remark"
          placeholder="请输入备注信息（可选）"
          maxlength="100"
          show-word-limit
        ></el-input>
      </el-form-item>
      
      <el-form-item label="禁用词" prop="words">
        <el-input
          type="textarea"
          v-model="formData.words"
          placeholder="请输入禁用词，多个词语用换行分隔"
          :rows="5"
          maxlength="1000"
          show-word-limit
        ></el-input>
                  <div class="form-help">
            多个禁用词请用换行分隔，例如：<br>词语1<br>词语2<br>词语3
          </div>
      </el-form-item>
    </el-form>
    
    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ editMode ? '保存' : '确定' }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'BannedWordsDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    editMode: {
      type: Boolean,
      default: false
    },
    editData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      dialogVisible: false,
      submitting: false,
      formData: {
        name: '',
        type: '',
        remark: '',
        words: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入禁用词名称', trigger: 'blur' },
          { min: 1, max: 20, message: '禁用词名称长度在 1 到 20 个字符', trigger: 'blur' }
        ],
        type: [
          { required: true, message: '请选择类型', trigger: 'change' }
        ],
        words: [
          { required: true, message: '请输入屏蔽词', trigger: 'blur' },
          { min: 1, max: 1000, message: '屏蔽词长度在 1 到 1000 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  watch: {
    visible: {
      handler(newVal) {
        this.dialogVisible = newVal
        if (newVal) {
          this.initFormData()
        }
      },
      immediate: true
    },
    dialogVisible(newVal) {
      if (!newVal) {
        this.$emit('close')
      }
    }
  },
  methods: {
    // 初始化表单数据
    initFormData() {
      if (this.editMode && this.editData) {
        // 编辑模式，填充现有数据
        this.formData = {
          name: this.editData.name || '',
          type: this.editData.type || '',
          remark: this.editData.remark || '',
          words: Array.isArray(this.editData.words) ? this.editData.words.join('\n') : ''
        }
      } else {
        // 新增模式，清空表单
        this.formData = {
          name: '',
          type: '',
          remark: '',
          words: ''
        }
      }
      
      // 清除验证信息
      this.$nextTick(() => {
        if (this.$refs.bannedWordsForm) {
          this.$refs.bannedWordsForm.clearValidate()
        }
      })
    },
    
    // 处理关闭
    handleClose() {
      this.dialogVisible = false
    },
    
    // 处理提交
    handleSubmit() {
      // 表单验证
      this.$refs.bannedWordsForm.validate((valid) => {
        if (!valid) {
          return
        }
        
        this.submitting = true
        
        // 处理屏蔽词：按换行分割，去除空格，过滤空值
        const wordsArray = this.formData.words
          .split('\n')
          .map(word => word.trim())
          .filter(word => word.length > 0)
        
        if (wordsArray.length === 0) {
          this.$message.error('请输入有效的屏蔽词')
          this.submitting = false
          return
        }
        
        const bannedWordsData = {
          name: this.formData.name,
          type: this.formData.type,
          remark: this.formData.remark,
          words: wordsArray
        }
        
        // 模拟提交延时
        setTimeout(() => {
          this.submitting = false
          this.$emit('submit', bannedWordsData)
          this.$message.success(this.editMode ? '禁用词修改成功' : '禁用词添加成功')
          this.handleClose()
        }, 500)
      })
    }
  }
}
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}

::v-deep .el-dialog__body {
  padding: 20px 20px 10px 20px;
}

::v-deep .el-form-item {
  margin-bottom: 20px;
}

::v-deep .el-form-item__label {
  color: #606266;
  font-weight: 500;
}

::v-deep .el-input__count {
  color: #909399;
  font-size: 12px;
}

.form-help {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

/* 移动端适配 */
@media (max-width: 768px) {
  ::v-deep .el-dialog {
    width: 90% !important;
    min-width: 320px !important;
    max-width: 400px !important;
    margin-top: 10vh !important;
  }
}
</style> 