<script setup lang="ts"></script>

<template>
  <div style="display:flex;align-items:center;justify-content:center;min-height:50vh;flex-direction:column">
    <el-result icon="warning" title="403 Forbidden" sub-title="仅管理员可访问后台管理">
      <template #extra>
        <router-link to="/login"><el-button type="primary">前往登录</el-button></router-link>
      </template>
    </el-result>
  </div>
</template>

<style scoped></style>