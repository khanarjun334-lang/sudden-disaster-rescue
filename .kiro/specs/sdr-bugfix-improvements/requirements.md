# Requirements Document

## Introduction

本文档定义了SDR（突发灾害救援系统）的BUG修复和功能改进需求，主要涉及两大核心改动：
1. 灾情上报与救援任务的逻辑闭环优化
2. 登录注册系统改造（去除手机/微信登录，改为邮箱+账号密码）

## Glossary

- **Disaster_Report**: 灾情上报记录，包含灾情信息、状态、上报人等
- **Rescue_Task**: 救援任务，由灾情上报生成，分派给救援队/志愿者执行
- **Task_Assignment**: 任务指派记录，关联任务和执行人
- **User**: 系统用户，包括管理员、救援队员、志愿者、普通群众
- **Notification_System**: 通知系统，负责发送邮箱通知
- **Admin_Backend**: 管理员后台（Web端）
- **Mini_Program**: 微信小程序端

## Requirements

### Requirement 1: 灾情上报状态流转

**User Story:** As a 管理员, I want 灾情上报状态能够根据救援任务进度自动更新, so that 我可以实时掌握灾情处理进度。

#### Acceptance Criteria

1. WHEN 用户上报灾情 THEN THE Disaster_Report SHALL 创建状态为"待确认"的记录
2. WHEN 救援人员点击"真实险情" THEN THE Disaster_Report SHALL 自动将状态更新为"已验证有效"并同步到上报反馈
3. WHEN 救援人员点击"虚假上报" THEN THE Disaster_Report SHALL 自动将状态更新为"已驳回无效"并同步到上报反馈
4. WHEN 救援人员点击"完成任务" THEN THE Disaster_Report SHALL 自动将状态更新为"已完成"
5. THE Disaster_Report SHALL 删除"已分派处理"状态选项

### Requirement 2: 救援任务状态流转

**User Story:** As a 管理员, I want 救援任务状态能够自动跟踪任务全流程, so that 我可以监控任务执行情况。

#### Acceptance Criteria

1. WHEN 用户上报灾情 THEN THE Rescue_Task SHALL 自动创建状态为"已创建待分派"的任务
2. WHEN 管理员分派救援队 THEN THE Rescue_Task SHALL 自动将状态更新为"已指派执行人"
3. WHEN 救援人员点击"真实险情" THEN THE Rescue_Task SHALL 自动将状态更新为"执行中"
4. WHEN 救援人员点击"完成任务" THEN THE Rescue_Task SHALL 自动将状态更新为"已完成"
5. WHEN 救援人员点击"虚假上报" THEN THE Rescue_Task SHALL 自动将状态更新为"已取消"

### Requirement 3: 任务指派接受/拒绝流程

**User Story:** As a 志愿者/救援队员, I want 在接收任务时可以选择接受或拒绝, so that 我可以根据实际情况决定是否执行任务。

#### Acceptance Criteria

1. WHEN 志愿者点击任务详情 THEN THE Mini_Program SHALL 首先弹出包含"接受指派"和"拒绝指派"按钮的确认窗口
2. WHEN 志愿者点击"接受指派" THEN THE Task_Assignment SHALL 将状态更新为"已接受"并自动记录接受时间
3. WHEN 志愿者点击"拒绝指派" THEN THE Task_Assignment SHALL 将状态更新为"已拒绝"
4. WHEN 任务被拒绝 THEN THE Rescue_Task SHALL 允许重新分配救援队，但排除已拒绝的志愿者
5. WHEN 志愿者点击"真实险情"或"虚假上报" THEN THE Task_Assignment SHALL 自动记录开始时间
6. WHEN 志愿者点击"完成任务" THEN THE Task_Assignment SHALL 自动记录完成时间

### Requirement 4: 救援任务界面改造

**User Story:** As a 志愿者, I want 救援任务界面能够正确显示任务状态和操作按钮, so that 我可以清晰地执行任务流程。

#### Acceptance Criteria

1. WHEN 任务未接受时 THEN THE Mini_Program SHALL 显示"接受指派"和"拒绝指派"按钮
2. WHEN 任务已接受但未验证时 THEN THE Mini_Program SHALL 显示"真实险情"和"虚假上报"按钮
3. WHEN 点击"真实险情"后 THEN THE Mini_Program SHALL 显示"完成任务"按钮
4. WHEN 任务已完成 THEN THE Mini_Program SHALL 显示已完成状态页面，不再显示操作按钮
5. WHEN 志愿者重新进入已完成任务 THEN THE Mini_Program SHALL 显示统一的已完成状态页面

### Requirement 5: 登录系统改造

**User Story:** As a 用户, I want 使用账号密码或邮箱验证码登录系统, so that 我可以安全便捷地访问系统。

#### Acceptance Criteria

1. THE User SHALL 仅支持账号密码登录方式
2. THE User SHALL 删除微信一键登录功能
3. THE User SHALL 删除短信验证码登录功能
4. WHEN 用户忘记密码 THEN THE User SHALL 支持通过邮箱验证码找回密码

### Requirement 6: 注册系统改造

**User Story:** As a 新用户, I want 使用邮箱注册账号, so that 我可以创建系统账户。

#### Acceptance Criteria

1. THE User SHALL 使用邮箱替代手机号作为注册凭证
2. WHEN 用户注册 THEN THE User SHALL 必须通过邮箱验证码验证后才能完成注册
3. IF 邮箱验证码验证失败 THEN THE User SHALL 阻止注册并提示错误信息

### Requirement 7: 个人信息邮箱绑定

**User Story:** As a 用户, I want 在个人信息中绑定邮箱, so that 我可以通过邮箱找回密码和接收通知。

#### Acceptance Criteria

1. THE User SHALL 将"绑定手机号"功能改为"绑定邮箱"
2. WHEN 用户未绑定邮箱 THEN THE User SHALL 提示用户绑定邮箱
3. WHEN 用户绑定邮箱 THEN THE User SHALL 通过邮箱验证码验证后完成绑定

### Requirement 8: 通知系统改造

**User Story:** As a 管理员, I want 系统通知通过邮箱发送, so that 用户可以及时收到重要通知。

#### Acceptance Criteria

1. THE Notification_System SHALL 将短信通知改为邮箱通知
2. THE Notification_System SHALL 更新通知模板支持邮箱格式
3. THE Notification_System SHALL 更新通知记录显示邮箱发送状态
4. WHEN 救援人员执行操作（接受/拒绝/真实险情/虚假上报/完成） THEN THE Notification_System SHALL 将操作反馈通知到管理员后台

### Requirement 9: 灾情预警推送

**User Story:** As a 用户, I want 在发生灾情时收到避险通知, so that 我可以及时采取避险措施。

#### Acceptance Criteria

1. WHEN 有新灾情被验证为真实 THEN THE Notification_System SHALL 向所有用户推送避险通知
2. THE Notification_System SHALL 根据灾情类型使用对应的通知模板

### Requirement 10: 个人信息编辑改造

**User Story:** As a 用户, I want 分别修改用户名和昵称, so that 我可以独立管理这两个信息。

#### Acceptance Criteria

1. WHEN 用户点击用户名 THEN THE Mini_Program SHALL 仅显示用户名修改界面
2. WHEN 用户点击昵称 THEN THE Mini_Program SHALL 仅显示昵称修改界面
3. THE Mini_Program SHALL 修复头像上传功能，确保选择图片后头像正确更新

### Requirement 11: 功能模块删除

**User Story:** As a 管理员, I want 删除不需要的功能模块, so that 系统更加简洁。

#### Acceptance Criteria

1. THE Admin_Backend SHALL 删除"指令管理"模块
2. THE Admin_Backend SHALL 删除"OAuth账户"模块
