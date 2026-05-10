<template>
  <div class="tag-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">标签管理</span>
          <el-button type="primary" :icon="Plus" @click="showCreateDialog">
            添加标签
          </el-button>
        </div>
      </template>

      <el-table :data="tags" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" min-width="150" />
        <el-table-column label="颜色" width="150">
          <template #default="{ row }">
            <el-tag :color="row.color" effect="plain">
              {{ row.name }}
            </el-tag>
            <span style="margin-left: 10px; color: #909399; font-size: 12px;">
              {{ row.color }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="editTag(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除这个标签吗?"
              @confirm="deleteTag(row.id)"
            >
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建/编辑标签对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑标签' : '添加标签'"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>

        <el-form-item label="标签颜色" prop="color">
          <div style="display: flex; align-items: center; gap: 12px;">
            <el-color-picker v-model="form.color" />
            <el-input
              v-model="form.color"
              placeholder="#409EFF"
              style="flex: 1;"
            />
            <el-tag :color="form.color" effect="plain" v-if="form.color">
              {{ form.name || '预览' }}
            </el-tag>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">
          {{ isEdit ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getTagList,
  createTag,
  updateTag,
  deleteTag as deleteTagApi
} from '@/api'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const tags = ref([])

const form = reactive({
  id: null,
  name: '',
  color: '#409EFF'
})

const rules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { max: 50, message: '标签名称不能超过50个字符', trigger: 'blur' }
  ],
  color: [
    { required: true, message: '请选择标签颜色', trigger: 'blur' }
  ]
}

const loadTags = async () => {
  loading.value = true
  try {
    const res = await getTagList()
    tags.value = res.data
  } catch (error) {
    console.error('加载标签失败:', error)
    ElMessage.error('加载标签失败')
  } finally {
    loading.value = false
  }
}

const showCreateDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editTag = (tag) => {
  isEdit.value = true
  form.id = tag.id
  form.name = tag.name
  form.color = tag.color
  dialogVisible.value = true
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.color = '#409EFF'
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (isEdit.value) {
        await updateTag(form.id, form)
        ElMessage.success('更新成功')
      } else {
        await createTag(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadTags()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    } finally {
      submitting.value = false
    }
  })
}

const deleteTag = async (id) => {
  try {
    await deleteTagApi(id)
    ElMessage.success('删除成功')
    loadTags()
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error(error.response?.data?.message || '删除失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.tag-manage {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
</style>
