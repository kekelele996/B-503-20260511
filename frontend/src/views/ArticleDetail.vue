<template>
  <div class="article-detail" v-loading="loading">
    <el-card class="article-card" v-if="article">
      <!-- 文章头部 -->
      <div class="article-header">
        <h1 class="article-title">{{ article.title }}</h1>
        
        <div class="article-meta">
          <div class="author-info">
            <el-avatar :src="article.authorAvatar" :size="40" />
            <div class="author-details">
              <div class="author-name">{{ article.authorName }}</div>
              <div class="publish-time">{{ formatTime(article.publishTime) }}</div>
            </div>
          </div>
          
          <div class="article-stats">
            <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
            <span><el-icon><StarFilled /></el-icon> {{ article.likeCount }}</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ article.commentCount }}</span>
          </div>
        </div>

        <!-- 分类和标签 -->
        <div class="article-tags">
          <el-tag type="primary" effect="dark">{{ article.categoryName }}</el-tag>
          <el-tag
            v-for="tag in article.tags"
            :key="tag.id"
            :color="tag.color"
            effect="plain"
          >
            {{ tag.name }}
          </el-tag>
        </div>
      </div>

      <!-- 封面图 -->
      <div class="article-cover" v-if="article.coverImage">
        <img :src="article.coverImage" :alt="article.title" />
      </div>

      <!-- 文章内容 -->
      <div class="article-content" v-html="renderedContent"></div>

      <!-- 点赞按钮 -->
      <div class="article-actions">
        <el-button
          type="primary"
          size="large"
          :icon="StarFilled"
          @click="handleLike"
          :loading="liking"
          round
        >
          点赞 ({{ article.likeCount }})
        </el-button>
      </div>
    </el-card>

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { View, StarFilled, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getArticleById, likeArticle } from '@/api'
import MarkdownIt from 'markdown-it'

const route = useRoute()
const md = new MarkdownIt()

const loading = ref(false)
const liking = ref(false)
const article = ref(null)

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  return md.render(article.value.content)
})

const loadArticle = async () => {
  loading.value = true
  try {
    const res = await getArticleById(route.params.id)
    article.value = res.data
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('加载文章失败')
  } finally {
    loading.value = false
  }
}

const handleLike = async () => {
  liking.value = true
  try {
    await likeArticle(article.value.id)
    article.value.likeCount++
    ElMessage.success('点赞成功')
  } catch (error) {
    console.error('点赞失败:', error)
  } finally {
    liking.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadArticle()
})
</script>

<style scoped>
.article-detail {
  max-width: 900px;
  margin: 0 auto;
}

.article-card {
  margin-bottom: 24px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.article-header {
  margin-bottom: 32px;
}

.article-title {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1.4;
  margin-bottom: 24px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.publish-time {
  font-size: 13px;
  color: #909399;
}

.article-stats {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #606266;
}

.article-stats span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.article-cover {
  width: 100%;
  max-height: 500px;
  overflow: hidden;
  border-radius: 12px;
  margin-bottom: 32px;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-content {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
  margin-bottom: 32px;
}

.article-content :deep(h1),
.article-content :deep(h2),
.article-content :deep(h3) {
  margin: 24px 0 16px;
  font-weight: 600;
}

.article-content :deep(p) {
  margin: 12px 0;
}

.article-content :deep(pre) {
  background: #f6f8fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 16px 0;
}

.article-content :deep(code) {
  background: #f6f8fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 14px;
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 16px 0;
}

.article-actions {
  display: flex;
  justify-content: center;
  padding: 32px 0;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .article-title {
    font-size: 24px;
  }
  
  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .article-content {
    font-size: 15px;
  }
}
</style>
