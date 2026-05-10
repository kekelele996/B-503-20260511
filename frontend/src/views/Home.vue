<template>
  <div class="home">
    <!-- 标签过滤 -->
    <div class="filter-bar">
      <el-tag
        v-for="tag in tags"
        :key="tag.id"
        :type="selectedTagId === tag.id ? 'primary' : 'info'"
        :effect="selectedTagId === tag.id ? 'dark' : 'plain'"
        :color="selectedTagId === tag.id ? tag.color : ''"
        size="large"
        class="tag-item"
        @click="selectTag(tag.id)"
        style="cursor: pointer"
      >
        {{ tag.name }}
      </el-tag>
      <el-tag
        v-if="selectedTagId"
        size="large"
        class="tag-item"
        @click="selectTag(null)"
        style="cursor: pointer"
      >
        清除筛选
      </el-tag>
    </div>

    <!-- 文章列表 -->
    <el-row :gutter="24" v-loading="loading">
      <el-col
        v-for="article in articles"
        :key="article.id"
        :xs="24"
        :sm="12"
        :md="12"
        :lg="8"
        :xl="8"
      >
        <el-card
          class="article-card"
          :body-style="{ padding: '0' }"
          shadow="hover"
          @click="goToDetail(article.id)"
        >
          <!-- 封面图 -->
          <div class="article-cover">
            <img :src="article.coverImage" :alt="article.title" />
            <el-tag v-if="article.isTop" class="top-tag" type="danger" effect="dark">
              置顶
            </el-tag>
          </div>
          
          <!-- 文章信息 -->
          <div class="article-info">
            <h3 class="article-title">{{ article.title }}</h3>
            <p class="article-summary">{{ article.summary }}</p>
            
            <!-- 标签 -->
            <div class="article-tags">
              <el-tag
                v-for="tag in article.tags"
                :key="tag.id"
                :color="tag.color"
                size="small"
                effect="plain"
                @click.stop="selectTag(tag.id)"
                style="cursor: pointer"
              >
                {{ tag.name }}
              </el-tag>
            </div>
            
            <!-- 底部信息 -->
            <div class="article-meta">
              <div class="author-info">
                <el-avatar :src="article.authorAvatar" :size="24" />
                <span>{{ article.authorName }}</span>
              </div>
              <div class="stats">
                <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                <span><el-icon><StarFilled /></el-icon> {{ article.likeCount }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ article.commentCount }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!loading && articles.length === 0" description="暂无文章" />

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[6, 12, 24]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadArticles"
        @current-change="loadArticles"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { View, StarFilled, ChatDotRound } from '@element-plus/icons-vue'
import { getArticleList, getTagList } from '@/api'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const articles = ref([])
const tags = ref([])
const pageNum = ref(1)
const pageSize = ref(6)
const total = ref(0)
const selectedTagId = ref(null)

const loadArticles = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    if (route.params.id) {
      params.categoryId = route.params.id
    }
    
    if (selectedTagId.value) {
      params.tagId = selectedTagId.value
    }
    
    if (route.query.keyword) {
      params.keyword = route.query.keyword
    }
    
    const res = await getArticleList(params)
    articles.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

const loadTags = async () => {
  try {
    const res = await getTagList()
    tags.value = res.data
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

const selectTag = (tagId) => {
  selectedTagId.value = tagId === selectedTagId.value ? null : tagId
  pageNum.value = 1  // 重置到第一页
  loadArticles()  // 重新加载文章
}

const goToDetail = (id) => {
  router.push(`/article/${id}`)
}

watch(() => route.params.id, () => {
  pageNum.value = 1
  selectedTagId.value = null  // 切换分类时清除标签筛选
  loadArticles()
})

watch(() => route.query.keyword, () => {
  pageNum.value = 1
  selectedTagId.value = null  // 搜索时清除标签筛选
  loadArticles()
})

onMounted(() => {
  loadArticles()
  loadTags()
})
</script>

<style scoped>
.home {
  min-height: 500px;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 32px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.tag-item {
  transition: all 0.3s;
}

.tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.article-card {
  margin-bottom: 24px;
  cursor: pointer;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s;
  height: 100%;
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.article-cover {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.article-card:hover .article-cover img {
  transform: scale(1.1);
}

.top-tag {
  position: absolute;
  top: 12px;
  right: 12px;
}

.article-info {
  padding: 20px;
}

.article-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
  min-height: 24px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  font-size: 13px;
  color: #909399;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stats {
  display: flex;
  gap: 16px;
  align-items: center;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 48px;
}

@media (max-width: 768px) {
  .filter-bar {
    padding: 16px;
  }
  
  .article-cover {
    height: 180px;
  }
  
  .article-info {
    padding: 16px;
  }
}
</style>
