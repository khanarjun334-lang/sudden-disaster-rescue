# Design Document: SDR BugFix & Improvements

## Overview

本设计文档描述SDR系统的BUG修复和功能改进方案，主要涉及：
1. 灾情上报与救援任务的状态流转逻辑闭环
2. 登录注册系统改造（去除手机/微信登录，改为邮箱+账号密码）
3. 通知系统从短信改为邮箱
4. 小程序端任务流程UI改造
5. 个人信息编辑功能优化

## Architecture

### 系统架构概览

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   SDR-WX        │     │   SDR-Vue       │     │ SuddenDisaster  │
│  (小程序端)      │────▶│  (Web管理端)     │────▶│   Rescue        │
│                 │     │                 │     │  (后端服务)      │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                                                        │
                                    ┌───────────────────┼───────────────────┐
                                    ▼                   ▼                   ▼
                              ┌──────────┐       ┌──────────┐       ┌──────────┐
                              │  MySQL   │       │  Redis   │       │  Email   │
                              │ Database │       │  Cache   │       │ Service  │
                              └──────────┘       └──────────┘       └──────────┘
```

### 状态流转架构

```mermaid
stateDiagram-v2
    [*] --> 待确认: 用户上报灾情
    待确认 --> 已验证有效: 救援人员点击"真实险情"
    待确认 --> 已驳回无效: 救援人员点击"虚假上报"
    已验证有效 --> 已完成: 救援人员点击"完成任务"
    已驳回无效 --> [*]
    已完成 --> [*]
```

## Components and Interfaces

### 1. 后端组件改造

#### 1.1 枚举类修改

**ReportStatus.java** - 删除"已分派处理"状态：
```java
public enum ReportStatus {
    待审核待验证("待审核/待验证"),
    已验证为有效("已验证为有效"),
    // 删除: 已分派处理("已分派处理"),
    已处置完成("已处置完成"),
    已驳回无效上报("已驳回/无效上报");
}
```

#### 1.2 新增邮箱服务

**EmailService.java** - 邮箱发送服务接口：
```java
public interface EmailService {
    void sendVerificationCode(String email, String code);
    void sendNotification(String email, String subject, String content);
    boolean verifyCode(String email, String code);
}
```

**EmailServiceImpl.java** - 使用Spring Mail实现：
```java
@Service
public class EmailServiceImpl implements EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    // 验证码有效期5分钟
    private static final long CODE_EXPIRE_MINUTES = 5;
}
```

#### 1.3 认证控制器改造

**AuthController.java** - 改造要点：
- 删除微信登录接口 `/api/auth/wechat/mp/login`
- 删除短信登录接口 `/api/auth/sms/login` 和 `/api/auth/sms/send`
- 新增邮箱验证码发送接口 `/api/auth/email/send`
- 新增邮箱验证码注册接口 `/api/auth/email/register`
- 新增邮箱找回密码接口 `/api/auth/email/reset-password`

#### 1.4 任务指派服务改造

**TaskAssignmentService.java** - 新增方法：
```java
// 接受任务指派
void acceptAssignment(Long assignmentId);

// 拒绝任务指派
void rejectAssignment(Long assignmentId);

// 确认真实险情
void confirmRealDisaster(Long assignmentId);

// 确认虚假上报
void confirmFakeReport(Long assignmentId);

// 完成任务
void completeAssignment(Long assignmentId);
```

### 2. 小程序端组件改造

#### 2.1 登录页面改造

**login.js** - 改造要点：
- 删除微信登录方法 `loginWithWeChat()`
- 删除短信登录方法 `loginWithSms()` 和 `sendCode()`
- 保留账号密码登录 `loginWithPassword()`
- 删除登录方式切换UI

#### 2.2 注册页面改造

**register.js** - 改造要点：
- 将手机号字段改为邮箱字段
- 新增邮箱验证码发送和验证逻辑
- 验证码验证通过后才能提交注册

#### 2.3 任务详情页面改造

**detail.js** - 新增方法：
```javascript
// 接受指派
acceptAssignment() { ... }

// 拒绝指派
rejectAssignment() { ... }

// 确认真实险情
confirmRealDisaster() { ... }

// 确认虚假上报
confirmFakeReport() { ... }
```

**detail.wxml** - UI改造：
- 新增接受/拒绝指派弹窗
- 根据任务状态显示不同操作按钮
- 已完成任务显示统一的完成状态页面

#### 2.4 个人信息页面改造

**info.js** - 改造要点：
- 将绑定手机号改为绑定邮箱
- 用户名和昵称分开独立修改
- 修复头像上传功能

### 3. Web管理端组件改造

#### 3.1 删除模块

- 删除 `Commands.vue` (指令管理)
- 删除 `OAuthAccounts.vue` (OAuth账户)
- 删除相关路由配置
- 删除相关API服务

#### 3.2 通知模板改造

**NotificationTemplates.vue** - 改造要点：
- 将短信通知选项改为邮箱通知
- 更新通知渠道下拉选项

## Data Models

### 1. 用户实体扩展

User实体已有email字段，无需修改数据模型，但需要：
- 注册时email为必填
- 删除phone字段的必填约束

### 2. 任务指派时间字段

TaskAssignment实体已有以下时间字段：
- `acceptedAt` - 接受时间
- `startedAt` - 开始时间（点击真实险情/虚假上报时记录）
- `finishedAt` - 完成时间

### 3. 邮箱验证码存储

使用Redis存储验证码：
```
Key: email:code:{email}
Value: {code}
TTL: 5分钟
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: 灾情上报初始状态
*For any* 新创建的灾情上报记录，其初始状态应为"待审核待验证"
**Validates: Requirements 1.1**

### Property 2: 灾情状态流转一致性
*For any* 灾情上报记录，当救援人员执行操作时：
- 点击"真实险情"后状态应变为"已验证为有效"
- 点击"虚假上报"后状态应变为"已驳回无效上报"
- 点击"完成任务"后状态应变为"已处置完成"
**Validates: Requirements 1.2, 1.3, 1.4**

### Property 3: 任务状态流转一致性
*For any* 救援任务，状态流转应遵循：
- 创建时状态为"已创建待分派"
- 分派后状态为"已指派执行人"
- 确认真实险情后状态为"执行中"
- 完成后状态为"已完成"
- 确认虚假上报后状态为"已取消"
**Validates: Requirements 2.1, 2.2, 2.3, 2.4, 2.5**

### Property 4: 任务指派状态和时间记录
*For any* 任务指派记录：
- 接受指派后状态为"已接受"且acceptedAt不为空
- 拒绝指派后状态为"已拒绝"
- 确认真实险情/虚假上报后startedAt不为空
- 完成任务后finishedAt不为空
**Validates: Requirements 3.2, 3.3, 3.5, 3.6**

### Property 5: 拒绝任务后重新分配排除
*For any* 被拒绝的任务指派，重新分配时已拒绝的志愿者不应出现在候选列表中
**Validates: Requirements 3.4**

### Property 6: 邮箱验证码注册
*For any* 用户注册请求：
- 未提供邮箱验证码时应拒绝注册
- 验证码错误时应拒绝注册
- 验证码正确时应允许注册
**Validates: Requirements 6.2, 6.3**

### Property 7: 邮箱找回密码
*For any* 密码重置请求，验证码正确后应能成功重置密码，且新密码可用于登录
**Validates: Requirements 5.4**

### Property 8: 灾情验证后通知推送
*For any* 被验证为真实的灾情，系统应向所有用户发送避险通知
**Validates: Requirements 9.1**

## Error Handling

### 1. 邮箱服务错误处理
- 邮箱发送失败时记录日志并返回友好错误信息
- 验证码过期时提示用户重新获取
- 邮箱格式错误时前端校验拦截

### 2. 状态流转错误处理
- 非法状态转换时抛出业务异常
- 并发操作时使用乐观锁防止状态冲突
- 操作失败时回滚事务

### 3. 任务指派错误处理
- 重复接受/拒绝时返回已处理提示
- 任务已取消时禁止操作
- 权限不足时返回403错误

## Testing Strategy

### 单元测试
- 测试枚举类状态值正确性
- 测试邮箱服务发送和验证逻辑
- 测试状态流转服务方法
- 测试时间记录逻辑

### 集成测试
- 测试完整的灾情上报→任务创建→指派→完成流程
- 测试邮箱注册→登录→找回密码流程
- 测试通知推送流程

### 属性测试
- 使用JUnit 5 + jqwik进行属性测试
- 每个属性测试运行100次以上
- 测试标签格式：**Feature: sdr-bugfix-improvements, Property {number}: {property_text}**

