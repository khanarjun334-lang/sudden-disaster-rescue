<script setup lang="ts">
</script>

<template>
  <router-view />
</template>

<style>
/* Global reset: fill viewport and remove default margins */
html, body, #app { height: 100%; margin: 0; }
/* Global reset: remove Element Plus container paddings/margins */
.el-container, .el-main, .el-header, .el-aside { padding: 0 !important; margin: 0 !important; }
/* Ensure #app perfectly matches viewport size */
#app { width: 100vw; height: 100vh; }

:deep(.el-header){
  background: #f5f7fa;
}
</style>

