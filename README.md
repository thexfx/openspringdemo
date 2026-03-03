# Enterprise Online Banking System

企业网上银行系统，基于 Spring Boot + MyBatis Plus 开发。

## 功能特性

- 用户认证：登录、登出、修改密码
- 账户管理：账户列表、账户详情、余额查询、账户概览
- 交易记录：交易列表、交易详情、交易统计
- 转账功能：转账申请、审批、拒绝、取消
- 操作日志：记录所有关键操作

## 技术栈

- Java 21
- Spring Boot 3.2.0
- MyBatis Plus 3.5.5
- PostgreSQL
- Lombok

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- PostgreSQL 12+

### 数据库配置

1. 创建数据库
```bash
createdb springdemo
```

2. 初始化表结构和数据
```bash
psql -d springdemo -f src/main/resources/db/schema.sql
```

3. 修改数据库连接配置（如需要）
编辑 `src/main/resources/application.yml`

### 启动应用

```bash
mvn spring-boot:run
```

应用将在 http://localhost:8080 启动

## API 接口

### 认证模块

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 获取当前用户信息
curl -X GET http://localhost:8080/api/auth/info \
  -H "Cookie: JSESSIONID=<session_id>"

# 修改密码
curl -X POST http://localhost:8080/api/auth/password \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=<session_id>" \
  -d '{"oldPassword":"admin123","newPassword":"newpass","confirmPassword":"newpass"}'

# 登出
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Cookie: JSESSIONID=<session_id>"
```

### 账户模块

```bash
# 获取账户列表
curl -X GET http://localhost:8080/api/accounts \
  -H "Cookie: JSESSIONID=<session_id>"

# 获取账户详情
curl -X GET http://localhost:8080/api/accounts/1 \
  -H "Cookie: JSESSIONID=<session_id>"

# 获取账户余额
curl -X GET http://localhost:8080/api/accounts/1/balance \
  -H "Cookie: JSESSIONID=<session_id>"

# 获取账户概览
curl -X GET http://localhost:8080/api/accounts/1/overview \
  -H "Cookie: JSESSIONID=<session_id>"
```

### 交易模块

```bash
# 获取交易记录列表
curl -X GET "http://localhost:8080/api/transactions?page=1&size=20" \
  -H "Cookie: JSESSIONID=<session_id>"

# 获取交易统计
curl -X GET "http://localhost:8080/api/transactions/statistics?accountId=1" \
  -H "Cookie: JSESSIONID=<session_id>"
```

### 转账模块

```bash
# 创建转账订单
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=<session_id>" \
  -d '{
    "fromAccountId": 1,
    "toAccountNo": "6222000000000003",
    "toAccountName": "收款企业",
    "toBankName": "中国银行",
    "amount": 50000,
    "purpose": "货款支付"
  }'

# 获取转账订单列表
curl -X GET "http://localhost:8080/api/transfers?page=1" \
  -H "Cookie: JSESSIONID=<session_id>"

# 审批通过
curl -X POST http://localhost:8080/api/transfers/1/approve \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=<session_id>" \
  -d '{"remark":"审批通过"}'

# 审批拒绝
curl -X POST http://localhost:8080/api/transfers/1/reject \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=<session_id>" \
  -d '{"remark":"资料不齐全"}'

# 取消转账
curl -X POST http://localhost:8080/api/transfers/1/cancel \
  -H "Cookie: JSESSIONID=<session_id>"
```

### 日志模块

```bash
# 获取操作日志
curl -X GET "http://localhost:8080/api/logs?page=1" \
  -H "Cookie: JSESSIONID=<session_id>"
```

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | ADMIN (管理员) |
| manager | admin123 | MANAGER (财务主管) |
| operator | admin123 | OPERATOR (操作员) |

## 项目结构

```
src/main/java/com/example/demo/
├── common/           # 通用工具类
├── config/           # 配置类
├── controller/       # REST 控制器
├── dto/              # 数据传输对象
├── entity/           # 数据库实体
├── mapper/           # MyBatis Mapper
└── service/          # 业务逻辑层
    └── impl/         # 业务实现
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录或会话过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |
| 1001 | 用户名或密码错误 |
| 1002 | 账户已禁用 |
| 2001 | 账户不存在 |
| 2002 | 账户已冻结 |
| 2003 | 余额不足 |
| 3001 | 超过单笔限额 |
| 3002 | 超过日累计限额 |

## License

MIT