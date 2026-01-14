# Implementation Plan: SDR BugFix & Improvements

## Overview

本实现计划将修改分为以下几个阶段：
1. 后端枚举和实体修改
2. 邮箱服务实现
3. 认证系统改造
4. 任务状态流转逻辑
5. 小程序端改造
6. Web管理端改造
7. 通知系统改造

## Tasks

- [x] 1. 后端枚举类修改
  - [x] 1.1 修改ReportStatus枚举，删除"已分派处理"状态
    - 文件：`SuddenDisasterRescue/src/main/java/com/niit/qgj/entity/enums/ReportStatus.java`
    - _Requirements: 1.5_
  - [x] 1.2 修改Channel枚举，确保包含邮箱通知选项
    - 文件：`SuddenDisasterRescue/src/main/java/com/niit/qgj/entity/enums/Channel.java`
    - _Requirements: 8.1_

- [x] 2. 邮箱服务实现
  - [x] 2.1 创建EmailService接口和实现类
    - 新建：`SuddenDisasterRescue/src/main/java/com/niit/qgj/email/EmailService.java`
    - 新建：`SuddenDisasterRescue/src/main/java/com/niit/qgj/email/EmailServiceImpl.java`
    - 实现发送验证码、验证验证码、发送通知功能
    - _Requirements: 6.2, 7.3_
  - [x] 2.2 配置Spring Mail
    - 修改：`SuddenDisasterRescue/src/main/resources/application.yml`
    - 添加邮箱SMTP配置
    - _Requirements: 8.1_
  - [ ]* 2.3 编写邮箱服务单元测试
    - 测试验证码发送和验证逻辑
    - _Requirements: 6.2, 6.3_

- [x] 3. 认证系统改造
  - [x] 3.1 创建邮箱注册DTO
    - 新建：`SuddenDisasterRescue/src/main/java/com/niit/qgj/dto/EmailRegisterRequest.java`
    - 包含：username, nickname, email, emailCode, password
    - _Requirements: 6.1, 6.2_
  - [x] 3.2 创建邮箱找回密码DTO
    - 新建：`SuddenDisasterRescue/src/main/java/com/niit/qgj/dto/EmailResetPasswordRequest.java`
    - 包含：email, emailCode, newPassword
    - _Requirements: 5.4_
  - [x] 3.3 修改AuthController，添加邮箱相关接口
    - 添加：`/api/auth/email/send` - 发送邮箱验证码
    - 添加：`/api/auth/email/register` - 邮箱验证码注册
    - 添加：`/api/auth/email/reset-password` - 邮箱找回密码
    - 删除或禁用：微信登录和短信登录接口
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 6.2_
  - [ ]* 3.4 编写认证接口属性测试
    - **Property 6: 邮箱验证码注册**
    - **Property 7: 邮箱找回密码**
    - **Validates: Requirements 5.4, 6.2, 6.3**

- [x] 4. Checkpoint - 确保认证模块测试通过
  - 确保所有测试通过，如有问题请询问用户

- [x] 5. 任务状态流转逻辑实现
  - [x] 5.1 修改TaskAssignmentService，添加状态流转方法
    - 添加：`acceptAssignment(Long id)` - 接受指派
    - 添加：`rejectAssignment(Long id)` - 拒绝指派
    - 添加：`confirmRealDisaster(Long id)` - 确认真实险情
    - 添加：`confirmFakeReport(Long id)` - 确认虚假上报
    - 修改：`completeAssignment(Long id)` - 完成任务
    - _Requirements: 3.2, 3.3, 3.5, 3.6_
  - [x] 5.2 修改TaskAssignmentController，添加对应接口
    - 添加：`POST /api/task-assignments/accept/{id}`
    - 添加：`POST /api/task-assignments/reject/{id}`
    - 添加：`POST /api/task-assignments/confirm-real/{id}`
    - 添加：`POST /api/task-assignments/confirm-fake/{id}`
    - _Requirements: 3.2, 3.3_
  - [x] 5.3 实现灾情状态联动更新
    - 确认真实险情时更新DisasterReport状态为"已验证为有效"
    - 确认虚假上报时更新DisasterReport状态为"已驳回无效上报"
    - 完成任务时更新DisasterReport状态为"已处置完成"
    - _Requirements: 1.2, 1.3, 1.4_
  - [x] 5.4 实现任务状态联动更新
    - 确认真实险情时更新Task状态为"执行中"
    - 确认虚假上报时更新Task状态为"已取消"
    - 完成任务时更新Task状态为"已完成"
    - _Requirements: 2.3, 2.4, 2.5_
  - [x] 5.5 实现重新分配时排除已拒绝志愿者
    - 修改任务分配查询，排除已拒绝的志愿者
    - _Requirements: 3.4_
  - [ ]* 5.6 编写状态流转属性测试
    - **Property 2: 灾情状态流转一致性**
    - **Property 3: 任务状态流转一致性**
    - **Property 4: 任务指派状态和时间记录**
    - **Property 5: 拒绝任务后重新分配排除**
    - **Validates: Requirements 1.2-1.4, 2.1-2.5, 3.2-3.6**

- [x] 6. Checkpoint - 确保状态流转测试通过
  - 确保所有测试通过，如有问题请询问用户

- [x] 7. 通知系统改造
  - [x] 7.1 修改NotificationConsumer，使用邮箱发送通知
    - 将短信发送改为邮箱发送
    - _Requirements: 8.1, 8.2_
  - [x] 7.2 实现操作反馈通知到管理员后台
    - 接受/拒绝指派、真实险情/虚假上报、完成任务时发送通知
    - _Requirements: 8.4_
  - [x] 7.3 实现灾情验证后推送避险通知
    - 确认真实险情后向所有用户发送避险通知
    - _Requirements: 9.1, 9.2_
  - [ ]* 7.4 编写通知推送属性测试
    - **Property 8: 灾情验证后通知推送**
    - **Validates: Requirements 9.1**

- [x] 8. 小程序端登录注册改造
  - [x] 8.1 修改登录页面，删除微信和短信登录
    - 文件：`SDR-WX/pages/login/login.js`
    - 文件：`SDR-WX/pages/login/login.wxml`
    - 删除微信登录和短信登录相关代码和UI
    - _Requirements: 5.2, 5.3_
  - [x] 8.2 修改注册页面，改用邮箱注册
    - 文件：`SDR-WX/pages/login/register/register.js`
    - 文件：`SDR-WX/pages/login/register/register.wxml`
    - 将手机号改为邮箱，添加邮箱验证码逻辑
    - _Requirements: 6.1, 6.2_

- [x] 9. 小程序端任务详情页改造
  - [x] 9.1 添加接受/拒绝指派弹窗
    - 文件：`SDR-WX/pages/tasks/detail/detail.js`
    - 文件：`SDR-WX/pages/tasks/detail/detail.wxml`
    - 进入任务详情时显示接受/拒绝弹窗
    - _Requirements: 3.1_
  - [x] 9.2 添加真实险情/虚假上报按钮
    - 接受指派后显示"真实险情"和"虚假上报"按钮
    - _Requirements: 4.2_
  - [x] 9.3 添加完成任务按钮
    - 确认真实险情后显示"完成任务"按钮
    - _Requirements: 4.3_
  - [x] 9.4 实现已完成状态页面
    - 任务完成后显示统一的已完成状态页面
    - _Requirements: 4.4, 4.5_

- [x] 10. 小程序端个人信息改造
  - [x] 10.1 修改个人信息页面，绑定手机号改为绑定邮箱
    - 文件：`SDR-WX/pages/profile/info/info.js`
    - 文件：`SDR-WX/pages/profile/info/info.wxml`
    - 文件：`SDR-WX/pages/profile/info/rebind-phone.js` (已改为换绑邮箱)
    - 文件：`SDR-WX/pages/profile/info/rebind-phone.wxml` (已改为换绑邮箱)
    - 文件：`SDR-WX/pages/profile/info/forgot-password.js` (已改为邮箱验证)
    - 文件：`SDR-WX/pages/profile/info/forgot-password.wxml` (已改为邮箱验证)
    - 后端新增：`/api/users/email/rebind` - 换绑邮箱接口
    - 后端新增：`/api/users/email/bind` - 绑定邮箱接口
    - _Requirements: 7.1, 7.2_
  - [x] 10.2 分离用户名和昵称修改功能
    - 创建独立的用户名修改页面
    - 创建独立的昵称修改页面
    - _Requirements: 10.1, 10.2_
  - [x] 10.3 修复头像上传功能
    - 检查并修复头像上传后不更新的问题
    - _Requirements: 10.3_

- [x] 11. Checkpoint - 确保小程序端功能正常
  - 确保所有功能正常，如有问题请询问用户

- [x] 12. Web管理端改造
  - [x] 12.1 删除指令管理模块
    - 删除：`SDR-Vue/src/views/admin/Commands.vue`
    - 删除：`SDR-Vue/src/api/commandService.ts`
    - 修改路由配置删除相关路由
    - _Requirements: 11.1_
  - [x] 12.2 删除OAuth账户模块
    - 删除：`SDR-Vue/src/views/admin/OAuthAccounts.vue`
    - 删除：`SDR-Vue/src/api/oauthAccountService.ts`
    - 修改路由配置删除相关路由
    - _Requirements: 11.2_
  - [x] 12.3 修改通知模板页面，短信改为邮箱
    - 文件：`SDR-Vue/src/views/admin/NotificationTemplates.vue`
    - 将短信通知选项改为邮箱通知
    - _Requirements: 8.1, 8.2_

- [x] 13. 后端删除无用代码
  - [x] 13.1 删除或禁用Command相关代码
    - 可选择删除或添加@Deprecated注解
    - _Requirements: 11.1_
  - [x] 13.2 删除或禁用OauthAccount相关代码
    - 可选择删除或添加@Deprecated注解
    - _Requirements: 11.2_
  - [x] 13.3 删除或禁用短信服务相关代码
    - 可选择删除或添加@Deprecated注解
    - _Requirements: 5.3_
  - [x] 13.4 删除或禁用微信服务相关代码
    - 可选择删除或添加@Deprecated注解
    - _Requirements: 5.2_

- [x] 14. Final Checkpoint - 确保所有测试通过
  - 确保所有测试通过，如有问题请询问用户

## Notes

- 任务标记 `*` 的为可选测试任务，可跳过以加快MVP进度
- 每个任务都引用了具体的需求编号以便追溯
- Checkpoint任务用于阶段性验证
- 属性测试验证核心业务逻辑的正确性
