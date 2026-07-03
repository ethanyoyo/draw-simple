<template>
  <div class="home-container">
    <el-header class="header">
      <div class="logo">
        <i class="el-icon-s-operation"></i>
        <span>Draw Simple</span>
      </div>
      <el-menu mode="horizontal" background-color="#409EFF" text-color="#fff" active-text-color="#ffd04b">
        <el-menu-item index="1">首页</el-menu-item>
        <el-menu-item index="2">我的图表</el-menu-item>
        <el-menu-item index="3">帮助</el-menu-item>
      </el-menu>
    </el-header>

    <el-main class="main-content">
      <div class="welcome-section">
        <h1>欢迎使用 Draw Simple</h1>
        <p>简单易用的在线绘图工具，支持流程图、组织结构图、UML 图等多种图表类型</p>
      </div>

      <div class="quick-actions">
        <el-card class="action-card" shadow="hover" @click.native="createNewDiagram">
          <div class="card-icon">
            <i class="el-icon-plus"></i>
          </div>
          <h3>新建图表</h3>
          <p>从零开始创建新图表</p>
        </el-card>

        <el-card class="action-card" shadow="hover" @click.native="openTemplateGallery">
          <div class="card-icon">
            <i class="el-icon-collection"></i>
          </div>
          <h3>使用模板</h3>
          <p>从预设模板快速开始</p>
        </el-card>

        <el-card class="action-card" shadow="hover" @click.native="importDiagram">
          <div class="card-icon">
            <i class="el-icon-upload"></i>
          </div>
          <h3>导入图表</h3>
          <p>从本地文件导入</p>
        </el-card>
      </div>

      <div class="recent-diagrams" v-if="recentDiagrams.length > 0">
        <h2>最近编辑</h2>
        <el-table :data="recentDiagrams" style="width: 100%" @row-click="openDiagram">
          <el-table-column prop="name" label="名称" width="300"></el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="200"></el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click.stop="openDiagram(scope.row)">编辑</el-button>
              <el-button size="mini" type="danger" @click.stop="deleteDiagram(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-main>
  </div>
</template>

<script>
import { getDiagrams, deleteDiagram } from '@/api/diagram'

export default {
  name: 'Home',
  data() {
    return {
      recentDiagrams: []
    }
  },
  mounted() {
    this.loadRecentDiagrams()
  },
  methods: {
    async loadRecentDiagrams() {
      try {
        const res = await getDiagrams()
        if (res && res.code === 200) {
          this.recentDiagrams = res.data || []
        }
      } catch (error) {
        console.error('加载图表列表失败:', error)
      }
    },
    createNewDiagram() {
      this.$router.push('/editor')
    },
    openTemplateGallery() {
      this.$message.info('模板功能开发中...')
    },
    importDiagram() {
      this.$message.info('导入功能开发中...')
    },
    openDiagram(row) {
      this.$router.push(`/editor/${row.id}`)
    },
    async deleteDiagram(row) {
      try {
        await this.$confirm(`确定要删除图表"${row.name}"吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteDiagram(row.id)
        this.$message.success('删除成功')
        this.loadRecentDiagrams()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          this.$message.error('删除失败')
        }
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #409EFF;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.logo {
  color: #fff;
  font-size: 24px;
  font-weight: bold;
  margin-right: 40px;
  display: flex;
  align-items: center;
}

.logo i {
  margin-right: 10px;
}

.main-content {
  padding: 40px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-section h1 {
  color: #303133;
  margin-bottom: 16px;
}

.welcome-section p {
  color: #909399;
  font-size: 16px;
}

.quick-actions {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 50px;
}

.action-card {
  width: 250px;
  height: 200px;
  cursor: pointer;
  text-align: center;
  transition: transform 0.3s;
}

.action-card:hover {
  transform: translateY(-5px);
}

.card-icon {
  font-size: 48px;
  color: #409EFF;
  margin-bottom: 20px;
}

.action-card h3 {
  color: #303133;
  margin-bottom: 10px;
}

.action-card p {
  color: #909399;
  font-size: 14px;
}

.recent-diagrams {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}

.recent-diagrams h2 {
  color: #303133;
  margin-bottom: 20px;
}
</style>
