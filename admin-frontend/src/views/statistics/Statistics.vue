<template>
  <div class="statistics">
    <div class="page-header">
      <h2>统计分析</h2>
    </div>
    <el-card>
      <div class="placeholder-content">
        <el-icon><TrendCharts /></el-icon>
        <p>统计分析功能开发中...</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { TrendCharts } from '@element-plus/icons-vue'
</script>

<style scoped>
.statistics {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.placeholder-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #909399;
}

.placeholder-content .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.placeholder-content p {
  font-size: 16px;
  margin: 0;
}
</style>