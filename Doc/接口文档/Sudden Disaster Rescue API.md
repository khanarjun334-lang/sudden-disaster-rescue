# Sudden Disaster Rescue API
[toc]
## 1	环境变量

### Generated server url
| 参数名 | 字段值 |
| ------ | ------ |
|baseUrl|http://localhost:8080|


## 2	Sudden Disaster Rescue API

##### 说明
> 



##### 联系方式
- **联系人：**SDR Team
- **邮箱：**team@example.com
- **网址：**//

##### 文档版本
```
v1.0
```


## 3	create_3

> POST  /api/team-members/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| team|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
| user|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| role|string||false||
| status|string||false||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ team|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ role|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 4	注册登录集合

## 4.1	wechatMpLogin

> POST  /api/auth/wechat/mp/login
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| jsCode|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.2	sendSms

> POST  /api/auth/sms/send
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| countryCode|string||true||
| phone|string||true||
| scene|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.3	smsLogin

> POST  /api/auth/sms/login
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| countryCode|string||true||
| phone|string||true||
| scene|string||false||
| code|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.4	bindVolunteer

> POST  /api/auth/roles/bind-volunteer
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| req|object||false||
|⇥ code|string||true||
| volunteerCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.5	bindTeamMember

> POST  /api/auth/roles/bind-team-member
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| req|object||false||
|⇥ code|string||true||
| teamCode|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.6	passwordRegister

> POST  /api/auth/password/register
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| username|string||true||
| nickname|string||false||
| phone|string||false||
| email|string||false||
| password|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 4.7	passwordLogin

> POST  /api/auth/password/login
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| login|string||true||
| password|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.8	退出登录（当前设备）

> POST  /api/auth/logout
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.9	退出登录（所有设备会话）

> POST  /api/auth/logout/all
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.10	管理员注册并登录（单接口原子化）

> POST  /api/auth/admin/register-login
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| req|object||false||
|⇥ key|string||true||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ password|string||true||
| adminKey|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 4.11	createAdmin

> POST  /api/auth/admin/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| req|object||false||
|⇥ key|string||true||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ password|string||true||
| adminKey|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 5	getAll

> GET  /api/team-members/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ team|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ role|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 6	团队管理

## 6.1	更新团队

> PUT  /api/teams/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| code|string||true||
| name|string||true||
| leaderUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| status|string||true||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 6.2	创建团队

> POST  /api/teams/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| code|string||true||
| name|string||true||
| leaderUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| status|string||true||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 6.3	按ID获取团队

> GET  /api/teams/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 6.4	获取全部团队

> GET  /api/teams/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ code|string||false||
|⇥ name|string||false||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 6.5	删除团队

> DELETE  /api/teams/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 7	byTeam

> GET  /api/team-members/byTeam/{teamId}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|teamId|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ team|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ role|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 8	消息模板

## 8.1	更新消息模板

> PUT  /api/message-templates/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| code|string||true||
| channel|string||true||
| title|string||true||
| contentTemplate|string||true||
| enabled|boolean||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ contentTemplate|string||true||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 8.2	创建消息模板

> POST  /api/message-templates/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| code|string||true||
| channel|string||true||
| title|string||true||
| contentTemplate|string||true||
| enabled|boolean||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ contentTemplate|string||true||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 8.3	按ID获取消息模板

> GET  /api/message-templates/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ contentTemplate|string||true||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 8.4	获取全部消息模板

> GET  /api/message-templates/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ code|string||false||
|⇥ channel|string||false||
|⇥ title|string||false||
|⇥ contentTemplate|string||false||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 8.5	删除消息模板

> DELETE  /api/message-templates/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 9	delete_2

> DELETE  /api/team-members/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 10	OAuth账户

## 10.1	更新OAuth账户

> PUT  /api/oauth-accounts/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| user|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| provider|string||true||
| openId|string||true||
| unionId|string||false||
| sessionKey|string||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ provider|string||true||
|⇥ openId|string||true||
|⇥ unionId|string||false||
|⇥ sessionKey|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 10.2	创建OAuth账户

> POST  /api/oauth-accounts/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| user|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| provider|string||true||
| openId|string||true||
| unionId|string||false||
| sessionKey|string||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ provider|string||true||
|⇥ openId|string||true||
|⇥ unionId|string||false||
|⇥ sessionKey|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 10.3	按ID获取OAuth账户

> GET  /api/oauth-accounts/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ provider|string||true||
|⇥ openId|string||true||
|⇥ unionId|string||false||
|⇥ sessionKey|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 10.4	获取全部OAuth账户

> GET  /api/oauth-accounts/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ provider|string||false||
|⇥ openId|string||false||
|⇥ unionId|string||false||
|⇥ sessionKey|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 10.5	删除OAuth账户

> DELETE  /api/oauth-accounts/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 11	任务管理

## 11.1	更新任务

> PUT  /api/tasks/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| event|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| title|string||true||
| type|string||true||
| priority|int32||true||
| description|string||false||
| status|string||true||
| createdByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 11.2	创建任务

> POST  /api/tasks/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| event|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| title|string||true||
| type|string||true||
| priority|int32||true||
| description|string||false||
| status|string||true||
| createdByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 11.3	获取与我相关的任务

> GET  /api/tasks/my
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|userId|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||false||
|⇥ type|string||false||
|⇥ priority|int32||false||
|⇥ description|string||false||
|⇥ status|string||false||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 11.4	获取与我相关的任务指派聚合（含事件详情）

> GET  /api/tasks/my-items
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|userId|||
|status|||
|eventId|||
|includeCancelled|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ assignmentId|int32||false||
|⇥ assignmentStatus|string||false||
|⇥ assigneeType|string||false||
|⇥ assigneeUserId|int32||false||
|⇥ assigneeTeamId|int32||false||
|⇥ roleHint|string||false||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ assignmentCreatedAt|string||false||
|⇥ taskId|int32||false||
|⇥ taskTitle|string||false||
|⇥ taskType|string||false||
|⇥ taskPriority|int32||false||
|⇥ taskDescription|string||false||
|⇥ taskStatus|string||false||
|⇥ taskCreatedAt|string||false||
|⇥ taskUpdatedAt|string||false||
|⇥ eventId|int32||false||
|⇥ eventTitle|string||false||
|⇥ centerLatitude|number||false||
|⇥ centerLongitude|number||false||
|⇥ aiLevel|int32||false||
|⇥ alertRadiusM|int32||false||
|⇥ intensity|int32||false||
|⇥ eventStatus|string||false||
|⇥ eventCreatedAt|string||false||
|⇥ eventUpdatedAt|string||false||
|⇥ teamId|int32||false||
|⇥ teamName|string||false||

##### 接口描述
> 




## 11.5	按ID获取任务

> GET  /api/tasks/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 11.6	获取全部任务

> GET  /api/tasks/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||false||
|⇥ type|string||false||
|⇥ priority|int32||false||
|⇥ description|string||false||
|⇥ status|string||false||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 11.7	删除任务

> DELETE  /api/tasks/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 12	消息记录

## 12.1	更新消息记录

> PUT  /api/message-records/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| sceneCode|string||true||
| channel|string||true||
| title|string||true||
| content|string||true||
| audienceType|string||true||
| receiverUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| status|string||true||
| traceId|string||false||
| sentAt|string||false||
| deliveredAt|string||false||
| isDeleted|boolean||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ sceneCode|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ content|string||true||
|⇥ audienceType|string||true||
|⇥ receiverUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ traceId|string||false||
|⇥ sentAt|string||false||
|⇥ deliveredAt|string||false||
|⇥ isDeleted|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 12.2	批量标记已送达

> POST  /api/message-records/status/mark-all-delivered
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 12.3	单条标记为已送达

> POST  /api/message-records/status/delivered/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 12.4	软删除通知（前端隐藏）

> POST  /api/message-records/soft-delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 12.5	标记为已送达（已读）

> POST  /api/message-records/delivered/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 12.6	创建消息记录

> POST  /api/message-records/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| sceneCode|string||true||
| channel|string||true||
| title|string||true||
| content|string||true||
| audienceType|string||true||
| receiverUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| status|string||true||
| traceId|string||false||
| sentAt|string||false||
| deliveredAt|string||false||
| isDeleted|boolean||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ sceneCode|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ content|string||true||
|⇥ audienceType|string||true||
|⇥ receiverUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ traceId|string||false||
|⇥ sentAt|string||false||
|⇥ deliveredAt|string||false||
|⇥ isDeleted|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 12.7	按ID获取消息记录

> GET  /api/message-records/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ sceneCode|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ content|string||true||
|⇥ audienceType|string||true||
|⇥ receiverUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ traceId|string||false||
|⇥ sentAt|string||false||
|⇥ deliveredAt|string||false||
|⇥ isDeleted|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 12.8	获取全部消息记录

> GET  /api/message-records/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ sceneCode|string||false||
|⇥ channel|string||false||
|⇥ title|string||false||
|⇥ content|string||false||
|⇥ audienceType|string||false||
|⇥ receiverUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ traceId|string||false||
|⇥ sentAt|string||false||
|⇥ deliveredAt|string||false||
|⇥ isDeleted|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 12.9	删除消息记录

> DELETE  /api/message-records/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 13	枚举查询

## 13.1	按业务键获取枚举选项（如 key=channel）

> GET  /api/enums/key/{key}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|key|||
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|fields|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ value|string||false||
|⇥ label|string||false||
|⇥ extra|object||false||

##### 接口描述
> 




## 14	事件-上报映射

## 14.1	更新映射

> PUT  /api/event-reports/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| event|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| report|object||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||true||
|⇥ description|string||false||
|⇥ level|int32||true||
|⇥ latitude|number||true||
|⇥ longitude|number||true||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ report|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ reporter|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ templateCode|string||false||
|⇥⇥ title|string||true||
|⇥⇥ description|string||false||
|⇥⇥ level|int32||true||
|⇥⇥ latitude|number||true||
|⇥⇥ longitude|number||true||
|⇥⇥ address|string||false||
|⇥⇥ mediaUrls|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 14.2	创建映射

> POST  /api/event-reports/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| event|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| report|object||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||true||
|⇥ description|string||false||
|⇥ level|int32||true||
|⇥ latitude|number||true||
|⇥ longitude|number||true||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ report|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ reporter|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ templateCode|string||false||
|⇥⇥ title|string||true||
|⇥⇥ description|string||false||
|⇥⇥ level|int32||true||
|⇥⇥ latitude|number||true||
|⇥⇥ longitude|number||true||
|⇥⇥ address|string||false||
|⇥⇥ mediaUrls|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 14.3	按ID获取映射

> GET  /api/event-reports/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ report|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ reporter|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ templateCode|string||false||
|⇥⇥ title|string||true||
|⇥⇥ description|string||false||
|⇥⇥ level|int32||true||
|⇥⇥ latitude|number||true||
|⇥⇥ longitude|number||true||
|⇥⇥ address|string||false||
|⇥⇥ mediaUrls|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 14.4	获取全部映射

> GET  /api/event-reports/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ report|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ reporter|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ templateCode|string||false||
|⇥⇥ title|string||true||
|⇥⇥ description|string||false||
|⇥⇥ level|int32||true||
|⇥⇥ latitude|number||true||
|⇥⇥ longitude|number||true||
|⇥⇥ address|string||false||
|⇥⇥ mediaUrls|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 14.5	删除映射

> DELETE  /api/event-reports/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 15	推送策略

## 15.1	更新推送策略

> PUT  /api/push-strategies/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| role|string||false||
| user|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| template|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ contentTemplate|string||true||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| channel|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ role|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ template|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ channel|string||true||
|⇥⇥ title|string||true||
|⇥⇥ contentTemplate|string||true||
|⇥⇥ enabled|boolean||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ channel|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 15.2	创建推送策略

> POST  /api/push-strategies/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| role|string||false||
| user|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| template|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ channel|string||true||
|⇥ title|string||true||
|⇥ contentTemplate|string||true||
|⇥ enabled|boolean||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| channel|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ role|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ template|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ channel|string||true||
|⇥⇥ title|string||true||
|⇥⇥ contentTemplate|string||true||
|⇥⇥ enabled|boolean||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ channel|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 15.3	按ID获取推送策略

> GET  /api/push-strategies/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ role|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ template|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ channel|string||true||
|⇥⇥ title|string||true||
|⇥⇥ contentTemplate|string||true||
|⇥⇥ enabled|boolean||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ channel|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 15.4	获取全部推送策略

> GET  /api/push-strategies/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ role|string||false||
|⇥ user|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ template|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ channel|string||true||
|⇥⇥ title|string||true||
|⇥⇥ contentTemplate|string||true||
|⇥⇥ enabled|boolean||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ channel|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 15.5	删除推送策略

> DELETE  /api/push-strategies/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 16	志愿者申请

## 16.1	管理员审核拒绝

> POST  /api/volunteer-applications/{id}/reject
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ applicant|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ remark|string||false||
|⇥ mediaUrls|string||false||
|⇥ reviewedBy|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ reviewerComment|string||false||
|⇥ reviewedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 16.2	管理员审核通过

> POST  /api/volunteer-applications/{id}/approve
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ applicant|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ remark|string||false||
|⇥ mediaUrls|string||false||
|⇥ reviewedBy|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ reviewerComment|string||false||
|⇥ reviewedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 16.3	提交志愿者申请

> POST  /api/volunteer-applications/create
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ applicant|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ remark|string||false||
|⇥ mediaUrls|string||false||
|⇥ reviewedBy|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ reviewerComment|string||false||
|⇥ reviewedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 16.4	获取我的最新志愿者申请

> GET  /api/volunteer-applications/my
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ applicant|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ remark|string||false||
|⇥ mediaUrls|string||false||
|⇥ reviewedBy|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ reviewerComment|string||false||
|⇥ reviewedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 16.5	管理员分页查看志愿者申请

> GET  /api/volunteer-applications/list
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|status|||
|page|||
|size|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ applicant|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||false||
|⇥ remark|string||false||
|⇥ mediaUrls|string||false||
|⇥ reviewedBy|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ reviewerComment|string||false||
|⇥ reviewedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 17	任务指派

## 17.1	更新任务分配

> PUT  /api/task-assignments/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| task|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| assigneeType|string||true||
| assigneeUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| assigneeTeam|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
| roleHint|string||false||
| status|string||true||
| acceptedAt|string||false||
| startedAt|string||false||
| finishedAt|string||false||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeType|string||true||
|⇥ assigneeUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ roleHint|string||false||
|⇥ status|string||true||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 17.2	创建任务分配

> POST  /api/task-assignments/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| task|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| assigneeType|string||true||
| assigneeUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| assigneeTeam|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
| roleHint|string||false||
| status|string||true||
| acceptedAt|string||false||
| startedAt|string||false||
| finishedAt|string||false||
| createdAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeType|string||true||
|⇥ assigneeUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ roleHint|string||false||
|⇥ status|string||true||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 17.3	标记任务分配为已完成（志愿者使用）

> POST  /api/task-assignments/complete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeType|string||true||
|⇥ assigneeUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ roleHint|string||false||
|⇥ status|string||true||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 17.4	按ID获取任务分配

> GET  /api/task-assignments/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeType|string||true||
|⇥ assigneeUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ roleHint|string||false||
|⇥ status|string||true||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 17.5	获取全部任务分配

> GET  /api/task-assignments/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeType|string||false||
|⇥ assigneeUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ assigneeTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ roleHint|string||false||
|⇥ status|string||false||
|⇥ acceptedAt|string||false||
|⇥ startedAt|string||false||
|⇥ finishedAt|string||false||
|⇥ createdAt|string||false||

##### 接口描述
> 




## 17.6	删除任务分配

> DELETE  /api/task-assignments/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 18	用户管理

## 18.1	更新用户（支持部分字段）

> PUT  /api/users/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 18.2	上传用户头像并更新头像地址

> POST  /api/users/{id}/avatar
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| file|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|string||false||

##### 接口描述
> 




## 18.3	更换手机号（旧/新双验证码）

> POST  /api/users/phone/rebind
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 18.4	绑定手机号（验证码）

> POST  /api/users/phone/bind
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 18.5	短信验证码重置密码（无需登录）

> POST  /api/users/password/reset-by-sms
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 18.6	修改密码（使用旧密码）

> POST  /api/users/password/change
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 18.7	创建用户

> POST  /api/users/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| username|string||true||
| nickname|string||false||
| phone|string||false||
| email|string||false||
| passwordHash|string||true||
| userType|string||true||
| status|string||true||
| avatarUrl|string||false||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 18.8	分页查询用户

> GET  /api/users/page
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|page|||
|size|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ page|int32||false||
|⇥ size|int32||false||
|⇥ total|int32||false||
|⇥ list|array[object]||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||false||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||false||
|⇥⇥ userType|string||false||
|⇥⇥ status|string||false||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||

##### 接口描述
> 




## 18.9	按ID获取用户

> GET  /api/users/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 18.10	获取全部用户

> GET  /api/users/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ username|string||false||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||false||
|⇥ userType|string||false||
|⇥ status|string||false||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 18.11	删除用户

> DELETE  /api/users/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 19	灾情上报

## 19.1	更新上报

> PUT  /api/reports/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| reporter|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| templateCode|string||false||
| title|string||true||
| description|string||false||
| level|int32||true||
| latitude|number||true||
| longitude|number||true||
| address|string||false||
| mediaUrls|string||false||
| status|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||true||
|⇥ description|string||false||
|⇥ level|int32||true||
|⇥ latitude|number||true||
|⇥ longitude|number||true||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 19.2	创建上报

> POST  /api/reports/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| reporter|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| templateCode|string||false||
| title|string||true||
| description|string||false||
| level|int32||true||
| latitude|number||true||
| longitude|number||true||
| address|string||false||
| mediaUrls|string||false||
| status|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||true||
|⇥ description|string||false||
|⇥ level|int32||true||
|⇥ latitude|number||true||
|⇥ longitude|number||true||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 19.3	按ID获取上报

> GET  /api/reports/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||true||
|⇥ description|string||false||
|⇥ level|int32||true||
|⇥ latitude|number||true||
|⇥ longitude|number||true||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 19.4	获取全部上报

> GET  /api/reports/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ reporter|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ templateCode|string||false||
|⇥ title|string||false||
|⇥ description|string||false||
|⇥ level|int32||false||
|⇥ latitude|number||false||
|⇥ longitude|number||false||
|⇥ address|string||false||
|⇥ mediaUrls|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 19.5	删除上报

> DELETE  /api/reports/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 20	指令管理

## 20.1	更新指令

> PUT  /api/commands/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| task|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| targetUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| targetTeam|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
| content|string||true||
| status|string||true||
| issuedByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| issuedAt|string||false||
| acknowledgedAt|string||false||
| completedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ content|string||true||
|⇥ status|string||true||
|⇥ issuedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ issuedAt|string||false||
|⇥ acknowledgedAt|string||false||
|⇥ completedAt|string||false||

##### 接口描述
> 




## 20.2	创建指令

> POST  /api/commands/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| task|object||false||
|⇥ id|int32||false||
|⇥ event|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ title|string||true||
|⇥⇥ aiLevel|int32||true||
|⇥⇥ centerLatitude|number||true||
|⇥⇥ centerLongitude|number||true||
|⇥⇥ alertRadiusM|int32||true||
|⇥⇥ intensity|int32||true||
|⇥⇥ mediaMergedUrls|string||false||
|⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ verifiedAt|string||false||
|⇥⇥ verifySource|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ title|string||true||
|⇥ type|string||true||
|⇥ priority|int32||true||
|⇥ description|string||false||
|⇥ status|string||true||
|⇥ createdByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| targetUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| targetTeam|object||false||
|⇥ id|int32||false||
|⇥ code|string||true||
|⇥ name|string||true||
|⇥ leaderUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
| content|string||true||
| status|string||true||
| issuedByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| issuedAt|string||false||
| acknowledgedAt|string||false||
| completedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ content|string||true||
|⇥ status|string||true||
|⇥ issuedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ issuedAt|string||false||
|⇥ acknowledgedAt|string||false||
|⇥ completedAt|string||false||

##### 接口描述
> 




## 20.3	按ID获取指令

> GET  /api/commands/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ content|string||true||
|⇥ status|string||true||
|⇥ issuedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ issuedAt|string||false||
|⇥ acknowledgedAt|string||false||
|⇥ completedAt|string||false||

##### 接口描述
> 




## 20.4	获取全部指令

> GET  /api/commands/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ task|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ event|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ title|string||true||
|⇥⇥⇥ aiLevel|int32||true||
|⇥⇥⇥ centerLatitude|number||true||
|⇥⇥⇥ centerLongitude|number||true||
|⇥⇥⇥ alertRadiusM|int32||true||
|⇥⇥⇥ intensity|int32||true||
|⇥⇥⇥ mediaMergedUrls|string||false||
|⇥⇥⇥ verifiedByUser|object||false||
|⇥⇥⇥⇥ id|int32||false||
|⇥⇥⇥⇥ username|string||true||
|⇥⇥⇥⇥ nickname|string||false||
|⇥⇥⇥⇥ phone|string||false||
|⇥⇥⇥⇥ email|string||false||
|⇥⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥⇥ userType|string||true||
|⇥⇥⇥⇥ status|string||true||
|⇥⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥⇥ updatedAt|string||false||
|⇥⇥⇥ verifiedAt|string||false||
|⇥⇥⇥ verifySource|string||false||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ title|string||true||
|⇥⇥ type|string||true||
|⇥⇥ priority|int32||true||
|⇥⇥ description|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdByUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ targetTeam|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ code|string||true||
|⇥⇥ name|string||true||
|⇥⇥ leaderUser|object||false||
|⇥⇥⇥ id|int32||false||
|⇥⇥⇥ username|string||true||
|⇥⇥⇥ nickname|string||false||
|⇥⇥⇥ phone|string||false||
|⇥⇥⇥ email|string||false||
|⇥⇥⇥ passwordHash|string||true||
|⇥⇥⇥ userType|string||true||
|⇥⇥⇥ status|string||true||
|⇥⇥⇥ avatarUrl|string||false||
|⇥⇥⇥ createdAt|string||false||
|⇥⇥⇥ updatedAt|string||false||
|⇥⇥ status|string||true||
|⇥⇥ createdAt|string||false||
|⇥ content|string||false||
|⇥ status|string||false||
|⇥ issuedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ issuedAt|string||false||
|⇥ acknowledgedAt|string||false||
|⇥ completedAt|string||false||

##### 接口描述
> 




## 20.5	删除指令

> DELETE  /api/commands/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 21	灾情详情

## 21.1	更新事件

> PUT  /api/events/update/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| title|string||true||
| aiLevel|int32||true||
| centerLatitude|number||true||
| centerLongitude|number||true||
| alertRadiusM|int32||true||
| intensity|int32||true||
| mediaMergedUrls|string||false||
| verifiedByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| verifiedAt|string||false||
| verifySource|string||false||
| status|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 21.2	仅更新事件状态（简化接口）

> POST  /api/events/status/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 请求参数(Query Param)
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|status|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 21.3	创建事件

> POST  /api/events/create
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| id|int32||false||
| title|string||true||
| aiLevel|int32||true||
| centerLatitude|number||true||
| centerLongitude|number||true||
| alertRadiusM|int32||true||
| intensity|int32||true||
| mediaMergedUrls|string||false||
| verifiedByUser|object||false||
|⇥ id|int32||false||
|⇥ username|string||true||
|⇥ nickname|string||false||
|⇥ phone|string||false||
|⇥ email|string||false||
|⇥ passwordHash|string||true||
|⇥ userType|string||true||
|⇥ status|string||true||
|⇥ avatarUrl|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||
| verifiedAt|string||false||
| verifySource|string||false||
| status|string||true||
| createdAt|string||false||
| updatedAt|string||false||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 21.4	按ID获取事件

> GET  /api/events/getById/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||
|⇥ id|int32||false||
|⇥ title|string||true||
|⇥ aiLevel|int32||true||
|⇥ centerLatitude|number||true||
|⇥ centerLongitude|number||true||
|⇥ alertRadiusM|int32||true||
|⇥ intensity|int32||true||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||true||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 21.5	获取全部事件

> GET  /api/events/getAll
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|array[object]||false||
|⇥ id|int32||false||
|⇥ title|string||false||
|⇥ aiLevel|int32||false||
|⇥ centerLatitude|number||false||
|⇥ centerLongitude|number||false||
|⇥ alertRadiusM|int32||false||
|⇥ intensity|int32||false||
|⇥ mediaMergedUrls|string||false||
|⇥ verifiedByUser|object||false||
|⇥⇥ id|int32||false||
|⇥⇥ username|string||true||
|⇥⇥ nickname|string||false||
|⇥⇥ phone|string||false||
|⇥⇥ email|string||false||
|⇥⇥ passwordHash|string||true||
|⇥⇥ userType|string||true||
|⇥⇥ status|string||true||
|⇥⇥ avatarUrl|string||false||
|⇥⇥ createdAt|string||false||
|⇥⇥ updatedAt|string||false||
|⇥ verifiedAt|string||false||
|⇥ verifySource|string||false||
|⇥ status|string||false||
|⇥ createdAt|string||false||
|⇥ updatedAt|string||false||

##### 接口描述
> 




## 21.6	删除事件

> DELETE  /api/events/delete/{id}
### 地址参数（Path Variable）
| 参数名称 | 默认值 | 描述 |
| ------ | ------ | ------ |
|id|||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|object||false||

##### 接口描述
> 




## 22	文件上传

## 22.1	上传图片

> POST  /api/files/upload
### 请求体(Request Body)
| 参数名称 | 数据类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| file|string||true||
### 响应体
● 200 响应数据格式：JSON
| 参数名称 | 类型 | 默认值 | 不为空 | 描述 |
| ------ | ------ | ------ | ------ | ------ |
| success|boolean||false||
| code|int32||false||
| message|string||false||
| data|string||false||

##### 接口描述
> 




## 22.2	按路径读取上传文件原始内容

> GET  /api/files/view/**
### 响应体
● 200 响应数据格式：JSON

##### 接口描述
> 



