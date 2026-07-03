<template>
  <div class="editor-container">
    <!-- 顶部工具栏 -->
    <el-header class="toolbar">
      <div class="toolbar-left">
        <el-button size="small" @click="goBack">
          <i class="el-icon-back"></i> 返回
        </el-button>
        <el-divider direction="vertical"></el-divider>
        <span class="diagram-title">{{ diagramName || '未命名图表' }}</span>
      </div>
      <div class="toolbar-center">
        <el-button-group>
          <el-button size="small" @click="undo" :disabled="!canUndo">
            <i class="el-icon-refresh-left"></i>
          </el-button>
          <el-button size="small" @click="redo" :disabled="!canRedo">
            <i class="el-icon-refresh-right"></i>
          </el-button>
        </el-button-group>
        <el-divider direction="vertical"></el-divider>
        <el-button size="small" @click="zoomOut">
          <i class="el-icon-zoom-out"></i>
        </el-button>
        <span class="zoom-level">{{ zoomLevel }}%</span>
        <el-button size="small" @click="zoomIn">
          <i class="el-icon-zoom-in"></i>
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button size="small" type="success" @click="saveDiagram">
          <i class="el-icon-check"></i> 保存
        </el-button>
        <el-dropdown @command="handleExport">
          <el-button size="small" type="primary">
            <i class="el-icon-download"></i> 导出<i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="png">PNG</el-dropdown-item>
            <el-dropdown-item command="jpeg">JPEG</el-dropdown-item>
            <el-dropdown-item command="svg">SVG</el-dropdown-item>
            <el-dropdown-item command="pdf">PDF</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </el-header>

    <div class="editor-body">
      <!-- 左侧形状面板 -->
      <el-aside width="200px" class="shape-panel">
        <h3>形状库</h3>
        <el-tabs v-model="activeTab" type="border-card">
          <el-tab-pane label="基础" name="basic">
            <div class="shape-list">
              <div 
                v-for="shape in basicShapes" 
                :key="shape.type"
                class="shape-item"
                draggable="true"
                @dragstart="handleDragStart($event, shape)"
              >
                <div class="shape-preview" :style="getShapeStyle(shape)">
                  {{ shape.label }}
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="流程" name="flow">
            <div class="shape-list">
              <div 
                v-for="shape in flowShapes" 
                :key="shape.type"
                class="shape-item"
                draggable="true"
                @dragstart="handleDragStart($event, shape)"
              >
                <div class="shape-preview" :style="getShapeStyle(shape)">
                  {{ shape.label }}
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-aside>

      <!-- 中间画布区域 -->
      <el-main class="canvas-area">
        <div 
          class="canvas-wrapper"
          @drop="handleDrop"
          @dragover.prevent
          @click="handleCanvasClick"
        >
          <div 
            class="canvas"
            ref="canvas"
            :style="{ transform: `scale(${zoomLevel / 100})` }"
          >
            <div 
              v-for="element in canvasElements" 
              :key="element.id"
              class="canvas-element"
              :class="{ selected: selectedElement && selectedElement.id === element.id }"
              :style="getElementStyle(element)"
              @click.stop="selectElement(element)"
              @mousedown="startMove($event, element)"
            >
              {{ element.label }}
            </div>
          </div>
        </div>
      </el-main>

      <!-- 右侧属性面板 -->
      <el-aside width="250px" class="property-panel">
        <h3>属性设置</h3>
        <el-form v-if="selectedElement" size="small" label-width="60px">
          <el-form-item label="名称">
            <el-input v-model="selectedElement.label" @change="updateElement"></el-input>
          </el-form-item>
          <el-form-item label="填充色">
            <el-color-picker v-model="selectedElement.fillColor" @change="updateElement"></el-color-picker>
          </el-form-item>
          <el-form-item label="边框色">
            <el-color-picker v-model="selectedElement.strokeColor" @change="updateElement"></el-color-picker>
          </el-form-item>
          <el-form-item label="线宽">
            <el-slider v-model="selectedElement.strokeWidth" :min="1" :max="10" @change="updateElement"></el-slider>
          </el-form-item>
          <el-form-item label="字体大小">
            <el-input-number v-model="selectedElement.fontSize" :min="8" :max="72" @change="updateElement"></el-input-number>
          </el-form-item>
          <el-divider></el-divider>
          <el-form-item>
            <el-button type="danger" size="small" @click="deleteSelectedElement">删除</el-button>
          </el-form-item>
        </el-form>
        <el-empty v-else description="请选择一个元素"></el-empty>
      </el-aside>
    </div>
  </div>
</template>

<script>
import { getDiagramById, createDiagram, updateDiagram } from '@/api/diagram'
import { mapState, mapActions } from 'vuex'

export default {
  name: 'DiagramEditor',
  data() {
    return {
      diagramName: '',
      activeTab: 'basic',
      zoomLevel: 100,
      canUndo: false,
      canRedo: false,
      selectedElement: null,
      isDragging: false,
      dragOffset: { x: 0, y: 0 },
      basicShapes: [
        { type: 'rectangle', label: '矩形', shape: 'rectangle' },
        { type: 'circle', label: '圆形', shape: 'circle' },
        { type: 'triangle', label: '三角形', shape: 'triangle' },
        { type: 'diamond', label: '菱形', shape: 'diamond' }
      ],
      flowShapes: [
        { type: 'process', label: '流程', shape: 'rectangle' },
        { type: 'decision', label: '判断', shape: 'diamond' },
        { type: 'start', label: '开始', shape: 'circle' },
        { type: 'end', label: '结束', shape: 'circle' }
      ]
    }
  },
  computed: {
    ...mapState(['currentDiagram', 'canvasElements'])
  },
  mounted() {
    const { id } = this.$route.params
    if (id) {
      this.loadDiagram(id)
    }
  },
  methods: {
    ...mapActions(['setCurrentDiagram', 'addCanvasElement', 'updateCanvasElement', 'removeCanvasElement', 'clearCanvas']),
    
    async loadDiagram(id) {
      try {
        const res = await getDiagramById(id)
        if (res && res.code === 200) {
          const diagram = res.data
          this.diagramName = diagram.name
          this.setCurrentDiagram(diagram)
          if (diagram.content) {
            const elements = JSON.parse(diagram.content)
            elements.forEach(el => this.addCanvasElement(el))
          }
        }
      } catch (error) {
        console.error('加载图表失败:', error)
        this.$message.error('加载图表失败')
      }
    },
    
    handleDragStart(event, shape) {
      event.dataTransfer.setData('shape', JSON.stringify(shape))
    },
    
    handleDrop(event) {
      const shapeData = event.dataTransfer.getData('shape')
      if (shapeData) {
        const shape = JSON.parse(shapeData)
        const rect = this.$refs.canvas.getBoundingClientRect()
        const x = (event.clientX - rect.left) * (100 / this.zoomLevel)
        const y = (event.clientY - rect.top) * (100 / this.zoomLevel)
        
        const newElement = {
          id: Date.now().toString(),
          ...shape,
          x,
          y,
          width: 100,
          height: 60,
          fillColor: '#ffffff',
          strokeColor: '#409EFF',
          strokeWidth: 2,
          fontSize: 14
        }
        
        this.addCanvasElement(newElement)
        this.selectElement(newElement)
      }
    },
    
    handleCanvasClick() {
      this.selectedElement = null
    },
    
    selectElement(element) {
      this.selectedElement = { ...element }
    },
    
    getElementStyle(element) {
      return {
        left: `${element.x}px`,
        top: `${element.y}px`,
        width: `${element.width}px`,
        height: `${element.height}px`,
        backgroundColor: element.fillColor,
        borderColor: element.strokeColor,
        borderWidth: `${element.strokeWidth}px`,
        fontSize: `${element.fontSize}px`,
        borderRadius: element.shape === 'circle' ? '50%' : element.shape === 'rectangle' ? '4px' : '0'
      }
    },
    
    getShapeStyle(shape) {
      return {
        borderRadius: shape.shape === 'circle' ? '50%' : shape.shape === 'rectangle' ? '4px' : '0',
        border: '2px solid #409EFF',
        backgroundColor: '#fff'
      }
    },
    
    updateElement() {
      if (this.selectedElement) {
        this.updateCanvasElement({
          id: this.selectedElement.id,
          data: { ...this.selectedElement }
        })
      }
    },
    
    deleteSelectedElement() {
      if (this.selectedElement) {
        this.removeCanvasElement(this.selectedElement.id)
        this.selectedElement = null
      }
    },
    
    startMove(event, element) {
      this.isDragging = true
      this.dragOffset = {
        x: event.clientX - element.x,
        y: event.clientY - element.y
      }
      
      const onMouseMove = (e) => {
        if (this.isDragging) {
          const newX = e.clientX - this.dragOffset.x
          const newY = e.clientY - this.dragOffset.y
          this.updateCanvasElement({
            id: element.id,
            data: { x: newX, y: newY }
          })
          if (this.selectedElement && this.selectedElement.id === element.id) {
            this.selectedElement.x = newX
            this.selectedElement.y = newY
          }
        }
      }
      
      const onMouseUp = () => {
        this.isDragging = false
        document.removeEventListener('mousemove', onMouseMove)
        document.removeEventListener('mouseup', onMouseUp)
      }
      
      document.addEventListener('mousemove', onMouseMove)
      document.addEventListener('mouseup', onMouseUp)
    },
    
    zoomIn() {
      if (this.zoomLevel < 200) {
        this.zoomLevel += 10
      }
    },
    
    zoomOut() {
      if (this.zoomLevel > 50) {
        this.zoomLevel -= 10
      }
    },
    
    undo() {
      this.$message.info('撤销功能开发中...')
    },
    
    redo() {
      this.$message.info('重做功能开发中...')
    },
    
    async saveDiagram() {
      try {
        const content = JSON.stringify(this.canvasElements)
        const diagramData = {
          name: this.diagramName || '未命名图表',
          content,
          shapes: JSON.stringify(this.canvasElements.map(el => el.type)),
          size: content.length
        }
        
        if (this.currentDiagram && this.currentDiagram.id) {
          await updateDiagram(this.currentDiagram.id, diagramData)
          this.$message.success('保存成功')
        } else {
          const res = await createDiagram(diagramData)
          if (res && res.code === 200) {
            this.setCurrentDiagram(res.data)
            this.$message.success('创建成功')
          }
        }
      } catch (error) {
        console.error('保存失败:', error)
        this.$message.error('保存失败')
      }
    },
    
    handleExport(command) {
      this.$message.info(`导出为 ${command.toUpperCase()} 功能开发中...`)
    },
    
    goBack() {
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.editor-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.toolbar {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 50px;
}

.toolbar-left, .toolbar-center, .toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.diagram-title {
  font-weight: bold;
  color: #303133;
}

.zoom-level {
  min-width: 50px;
  text-align: center;
  color: #606266;
}

.editor-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.shape-panel {
  background-color: #fff;
  border-right: 1px solid #e4e7ed;
  padding: 15px;
  overflow-y: auto;
}

.shape-panel h3 {
  margin-bottom: 15px;
  color: #303133;
}

.shape-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.shape-item {
  cursor: move;
}

.shape-preview {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #409EFF;
  background-color: #fff;
  font-size: 12px;
  color: #606266;
}

.canvas-area {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background-color: #e5e5e5;
}

.canvas-wrapper {
  min-height: 100%;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.canvas {
  position: relative;
  width: 1200px;
  height: 800px;
  background-color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform-origin: top left;
}

.canvas-element {
  position: absolute;
  display: flex;
  align-items: center;
  justify-content: center;
  border-style: solid;
  cursor: move;
  user-select: none;
}

.canvas-element.selected {
  outline: 2px dashed #409EFF;
  outline-offset: 2px;
}

.property-panel {
  background-color: #fff;
  border-left: 1px solid #e4e7ed;
  padding: 15px;
  overflow-y: auto;
}

.property-panel h3 {
  margin-bottom: 15px;
  color: #303133;
}
</style>
