<template>
  <router-view />
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
  transition: background 0.3s ease;
}

::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

/* 表格全局样式优化 */
.el-table {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.el-table .el-table__header-wrapper th {
  background: #f8fafc !important;
  color: #374151;
  font-weight: 600;
  font-size: 13px;
  padding: 14px 0;
}

.el-table .el-table__row {
  transition: all 0.2s ease;
}

.el-table .el-table__row:hover > td {
  background: #f0f9ff !important;
}

.el-table--striped .el-table__body tr.el-table__row--striped td {
  background: #fafbfc;
}

.el-table--striped .el-table__body tr.el-table__row--striped:hover td {
  background: #f0f9ff !important;
}

/* 按钮统一圆角 */
.el-button {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.el-button:not(.is-link):hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.el-button--primary {
  background: linear-gradient(135deg, #1890ff, #36cfc9);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #40a9ff, #5cdbd3);
}

/* 操作按钮样式 */
.el-button.is-link {
  font-weight: 500;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.el-button.is-link:hover {
  background: rgba(24, 144, 255, 0.08);
}

.el-button.is-link.el-button--danger:hover {
  background: rgba(239, 68, 68, 0.08);
}

/* 卡片样式优化 */
.el-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.el-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.el-card__header {
  padding: 16px 20px;
  border-bottom: 1px solid #f1f5f9;
}

/* 输入框样式 */
.el-input__wrapper {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04) !important;
}

/* 分页样式 */
.el-pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.el-pagination .el-pager li {
  border-radius: 8px;
  transition: all 0.2s ease;
}

.el-pagination .el-pager li.is-active {
  background: linear-gradient(135deg, #1890ff, #36cfc9);
}

/* 标签样式 */
.el-tag {
  border-radius: 6px;
  font-weight: 500;
  padding: 0 10px;
}

/* 弹窗样式 */
.el-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.el-dialog__header {
  padding: 20px 24px;
  border-bottom: 1px solid #f1f5f9;
}

.el-dialog__body {
  padding: 24px;
}

.el-dialog__footer {
  padding: 16px 24px;
  border-top: 1px solid #f1f5f9;
}

/* 下拉选择框 */
.el-select-dropdown {
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

/* 消息提示 */
.el-message {
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}
</style>
